package de.greenman999.librariantradefinder.mixin;

import de.greenman999.librariantradefinder.LibrarianTradeFinder;
import de.greenman999.librariantradefinder.TradeFinder;
import de.greenman999.librariantradefinder.TradeState;
import de.greenman999.librariantradefinder.config.TradeFinderConfig;
import de.greenman999.librariantradefinder.util.HudUtils;
import io.netty.channel.ChannelHandlerContext;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.Holder;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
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
            if (openScreenS2CPacket.getType() == MenuType.MERCHANT && !(TradeFinder.state.equals(TradeState.IDLE) || TradeFinder.state.equals(TradeState.BUY))) {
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
            final Component[] seenBookSummary = new Component[]{null};
            int offerIdx = 0;
            final int[] firstMatchOfferIdx = new int[]{-1};
            List<FoundTrade> matches = new ArrayList<>();
            for (MerchantOffer tradeOffer : setTradeOffersS2CPacket.getOffers()) {
                int curOfferIdx = offerIdx++;
                if (!tradeOffer.getResult().getItem().equals(Items.ENCHANTED_BOOK)) continue;
                EnchantmentHelper.getEnchantments(tradeOffer.getResult()).entrySet().forEach((enchantmentEntry) -> {
                    Enchantment enchantment = enchantmentEntry.getKey();
                    int level = enchantmentEntry.getValue();
                    if (seenBookSummary[0] == null) { seenBookSummary[0] = enchantment.getFullname(level).copy().withStyle(ChatFormatting.YELLOW).append(new TextComponent(" (" + tradeOffer.getCostA().getCount() + ")").withStyle(ChatFormatting.GREEN)); }
                    int maxBookPrice;
                    int minLevel;
                    if (TradeFinder.searchAll) {
                        TradeFinderConfig.EnchantmentOption enchantmentOption = LibrarianTradeFinder.getConfig().findOptionByEnchantment(enchantment);
                        if (enchantmentOption == null || !enchantmentOption.isEnabled()) return;
                        maxBookPrice = enchantmentOption.getMaxPrice();
                        minLevel = enchantmentOption.getLevel();
                    } else {
                        if (TradeFinder.enchantment == null) return;
                        if (!enchantment.getFullname(enchantment.getMaxLevel()).equals(
                                TradeFinder.enchantment.getFullname(TradeFinder.enchantment.getMaxLevel()))) return;
                        maxBookPrice = TradeFinder.maxBookPrice;
                        minLevel = TradeFinder.minLevel;
                    }
                    if (tradeOffer.getCostA().getCount() <= maxBookPrice && level >= minLevel) {
                        if (firstMatchOfferIdx[0] < 0) firstMatchOfferIdx[0] = curOfferIdx;
                        matches.add(new FoundTrade(enchantment, level, tradeOffer.getCostA().getCount(), tradeOffer.getCostB().getCount()));
                    }
                });
            }

            TradeFinder.lastRolledTrade = seenBookSummary[0] != null ? seenBookSummary[0] : new TranslatableComponent("librarian-trade-finder.actionbar.no-book").withStyle(ChatFormatting.DARK_GRAY);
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
                            if (m.enchantment.getFullname(m.enchantment.getMaxLevel()).equals(
                                    e.getKey().getFullname(e.getKey().getMaxLevel()))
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
                int attempts = TradeFinder.tries;
                TradeFinder.targetBuyOfferIndex = firstMatchOfferIdx[0];
                TradeFinderConfig cfg = LibrarianTradeFinder.getConfig();
                if (cfg.autoBuy) { TradeFinder.state = TradeState.WAITING_TO_BUY; reportFound(matches, attempts, false); } else { TradeFinder.stop(); reportFound(matches, attempts, cfg.autoDisconnect); }
            } else {
                int max = LibrarianTradeFinder.getConfig().maxTries;
                if (max > 0 && TradeFinder.tries >= max) {
                    int attempts = TradeFinder.tries;
                    TradeFinder.stop();
                    Minecraft.getInstance().execute(() -> {
                        if (Minecraft.getInstance().player != null) {
                            HudUtils.chatMessage(new TranslatableComponent("commands.tradefinder.stop.max-tries", attempts).withStyle(ChatFormatting.YELLOW));
                        }
                    });
                } else {
                    TradeFinder.state = TradeState.BREAK;
                }
            }
        }
    }

    @Unique
    private void reportFound(List<FoundTrade> matches, int attempts, boolean shouldDisconnect) {

        Minecraft.getInstance().execute(() -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null) return;
            MutableComponent msg = new TranslatableComponent("librarian-trade-finder.found", new TextComponent(String.valueOf(attempts)).withStyle(s -> s.withColor(0xcc1141)));
            for (FoundTrade m : matches) {
                Component name = m.enchantment.getFullname(m.level);
                int curedPrice = Math.max(1, m.price - 20);
                MutableComponent line = new TextComponent("\n - ").withStyle(ChatFormatting.GRAY)
                   .append(name.copy().withStyle(ChatFormatting.AQUA))
                   .append(new TextComponent(" | ").withStyle(ChatFormatting.GRAY)).append(new TranslatableComponent("librarian-trade-finder.found.trade", m.price, new TranslatableComponent("item.minecraft.emerald"), curedPrice).withStyle(ChatFormatting.YELLOW)); if (m.bookPrice > 0) { line.append(new TextComponent(" + " + m.bookPrice + " ").withStyle(ChatFormatting.GRAY)).append(new TranslatableComponent("item.minecraft.book").withStyle(ChatFormatting.WHITE)); } msg.append(line);
            }
            HudUtils.chatMessage(msg.withStyle(ChatFormatting.GREEN));

            if (LibrarianTradeFinder.getConfig().playSoundOnFound) { mc.player.playSound(SoundEvents.PLAYER_LEVELUP, 1.0f, 1.0f); }
            if (shouldDisconnect) { TradeFinder.disconnectAfterFound(); }
        });
    }

    @Unique
    private record FoundTrade(Enchantment enchantment, int level, int price, int bookPrice) {}
}
