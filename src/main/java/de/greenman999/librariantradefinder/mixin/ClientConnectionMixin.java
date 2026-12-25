package de.greenman999.librariantradefinder.mixin;

import de.greenman999.librariantradefinder.LibrarianTradeFinder;
import de.greenman999.librariantradefinder.TradeFinder;
import de.greenman999.librariantradefinder.TradeState;
import de.greenman999.librariantradefinder.config.TradeFinderConfig;
import io.netty.channel.ChannelHandlerContext;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.Holder;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundMerchantOffersPacket;
import net.minecraft.network.protocol.game.ClientboundOpenScreenPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.trading.MerchantOffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Environment(net.fabricmc.api.EnvType.CLIENT)
@Mixin(Connection.class)
public class ClientConnectionMixin {

    @Inject(method = "channelRead0(Lio/netty/channel/ChannelHandlerContext;Lnet/minecraft/network/protocol/Packet;)V", at = @At("HEAD"), cancellable = true)
    private void onChannelRead0(ChannelHandlerContext channelHandlerContext, Packet<?> packet, CallbackInfo ci) {
        if (packet instanceof ClientboundOpenScreenPacket openScreenS2CPacket) {
            if (openScreenS2CPacket.getType() == MenuType.MERCHANT && !(TradeFinder.state.equals(TradeState.IDLE))) {
                Minecraft.getInstance().execute(() -> {
                    ClientPacketListener networkHandler = Minecraft.getInstance().getConnection();
                    if (networkHandler != null) {
                        networkHandler.send(new ServerboundContainerClosePacket(openScreenS2CPacket.getContainerId()));
                    }
                });
                ci.cancel();
            }
        } else if (packet instanceof ClientboundMerchantOffersPacket setTradeOffersS2CPacket && TradeFinder.state.equals(TradeState.WAITING_FOR_PACKET)) {
            TradeFinder.tries++;
            List<FoundTrade> matches = new ArrayList<>();
            for (MerchantOffer tradeOffer : setTradeOffersS2CPacket.getOffers()) {
                if (!tradeOffer.getResult().getItem().equals(Items.ENCHANTED_BOOK)) continue;
                EnchantmentHelper.getEnchantmentsForCrafting(tradeOffer.getResult()).entrySet().forEach((enchantmentEntry) -> {
                    Enchantment enchantment = enchantmentEntry.getKey().value();
                    int level = enchantmentEntry.getIntValue();
                    int maxBookPrice;
                    int minLevel;
                    if (TradeFinder.searchAll) {
                        TradeFinderConfig.EnchantmentOption enchantmentOption = LibrarianTradeFinder.getConfig().enchantments.get(enchantment);
                        if (enchantmentOption == null || !enchantmentOption.isEnabled()) return;
                        maxBookPrice = enchantmentOption.getMaxPrice();
                        minLevel = enchantmentOption.getLevel();
                    } else {
                        if (TradeFinder.enchantment == null) return;
                        if (!Enchantment.getFullname(Holder.direct(enchantment), enchantment.getMaxLevel()).equals(
                                Enchantment.getFullname(Holder.direct(TradeFinder.enchantment), TradeFinder.enchantment.getMaxLevel()))) return;
                        maxBookPrice = TradeFinder.maxBookPrice;
                        minLevel = TradeFinder.minLevel;
                    }
                    if (tradeOffer.getBaseCostA().getCount() <= maxBookPrice && level >= minLevel) {
                        matches.add(new FoundTrade(enchantment, level, tradeOffer.getBaseCostA().getCount(), tradeOffer.getCostB().getCount()));
                    }
                });
            }

            boolean found = false;
            if (!matches.isEmpty()) {
                if (!TradeFinder.searchAll || !LibrarianTradeFinder.getConfig().matchAllSelected) {
                    found = true;
                } else {
                    // matchAllSelected: all enabled enchantments must be present in this villager's offers
                    int needed = 0;
                    int got = 0;
                    for (Map.Entry<Enchantment, TradeFinderConfig.EnchantmentOption> e : LibrarianTradeFinder.getConfig().enchantments.entrySet()) {
                        TradeFinderConfig.EnchantmentOption opt = e.getValue();
                        if (opt == null || !opt.isEnabled()) continue;
                        needed++;
                        boolean has = false;
                        for (FoundTrade m : matches) {
                            if (Enchantment.getFullname(Holder.direct(m.enchantment), m.enchantment.getMaxLevel()).equals(
                                    Enchantment.getFullname(Holder.direct(e.getKey()), e.getKey().getMaxLevel()))
                                    && m.level >= opt.getLevel() && m.price <= opt.getMaxPrice()) {
                                has = true;
                                break;
                            }
                        }
                        if (has) got++;
                    }
                    found = needed > 0 && got == needed;
                }
            }

            if (found) {
                reportFound(matches);
            } else {
                int max = LibrarianTradeFinder.getConfig().maxTries;
                if (max > 0 && TradeFinder.tries >= max) {
                    int attempts = TradeFinder.tries;
                    TradeFinder.stop();
                    Minecraft.getInstance().execute(() -> {
                        if (Minecraft.getInstance().player != null) {
                            Minecraft.getInstance().player.sendSystemMessage(Component.translatable("commands.tradefinder.stop.max-tries", attempts).withStyle(ChatFormatting.YELLOW));
                        }
                    });
                } else {
                    TradeFinder.state = TradeState.BREAK;
                }
            }
        }
    }

    @Unique
    private void reportFound(List<FoundTrade> matches) {
        int attempts = TradeFinder.tries;
        TradeFinder.stop();

        Minecraft.getInstance().execute(() -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null) return;
            MutableComponent msg = Component.translatable("librarian-trade-finder.found", Component.literal(String.valueOf(attempts)).withStyle(s -> s.withColor(0xcc1141)));
            for (FoundTrade m : matches) {
                Component name = Enchantment.getFullname(Holder.direct(m.enchantment), m.level);
                int curedPrice = Math.max(1, m.price - 20);
                MutableComponent line = Component.literal("\n - ").withStyle(ChatFormatting.GRAY)
                        .append(name.copy().withStyle(ChatFormatting.AQUA))
                        .append(Component.literal(" | ").withStyle(ChatFormatting.GRAY))
                        .append(Component.translatable("librarian-trade-finder.found.trade", m.price, Component.translatable("item.minecraft.emerald"), curedPrice).withStyle(ChatFormatting.YELLOW));
                if (m.bookPrice > 0) {
                    line.append(Component.literal(" + " + m.bookPrice + " ").withStyle(ChatFormatting.GRAY))
                        .append(Component.translatable("item.minecraft.book").withStyle(ChatFormatting.WHITE));
                }
                msg.append(line);
            }
            mc.player.sendSystemMessage(msg.withStyle(ChatFormatting.GREEN));

            if (LibrarianTradeFinder.getConfig().playSoundOnFound) {
                mc.player.playSound(SoundEvents.PLAYER_LEVELUP, 1.0f, 1.0f);
            }
        });
    }

    @Unique
    private record FoundTrade(Enchantment enchantment, int level, int price, int bookPrice) {}
}
