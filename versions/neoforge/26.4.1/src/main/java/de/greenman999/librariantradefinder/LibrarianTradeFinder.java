package de.greenman999.librariantradefinder;

import com.mojang.blaze3d.platform.InputConstants;
import de.greenman999.librariantradefinder.config.TradeFinderConfig;
import de.greenman999.librariantradefinder.screens.ControlUi;
import de.greenman999.librariantradefinder.util.HudUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderHudEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(value = "librariantradefinder", dist = Dist.CLIENT)
public class LibrarianTradeFinder {

    public static final Logger LOGGER = LoggerFactory.getLogger("librarian-trade-finder");
    public static final KeyMapping.Category CATEGORY = new KeyMapping.Category(Identifier.parse("librarian-trade-finder"));

    private static KeyMapping selectKeyBinding;
    private static KeyMapping toggleKeyBinding;
    private static KeyMapping configKeyBinding;

    private static boolean scheduleOpenConfig = false;

    public LibrarianTradeFinder(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerExtensionPoint(IConfigScreenFactory.class, (mc, parent) -> new ControlUi(parent));

        modEventBus.addListener(this::onRegisterKeyMappings);
        NeoForge.EVENT_BUS.addListener(this::onRegisterClientCommands);
        NeoForge.EVENT_BUS.addListener(this::onClientTick);
        NeoForge.EVENT_BUS.addListener(this::onRenderGui);
        NeoForge.EVENT_BUS.addListener(this::onLoggingIn);
        NeoForge.EVENT_BUS.addListener(this::onTagsUpdated);
        NeoForge.EVENT_BUS.addListener(this::onEntityInteract);
        NeoForge.EVENT_BUS.addListener(this::onRightClickBlock);

        LOGGER.info("Librarian Trade Finder (NeoForge) initialized.");
    }

    private void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        event.registerCategory(CATEGORY);

        selectKeyBinding = new KeyMapping(
                "key.librarian-trade-finder.select",
                InputConstants.KEY_I,
                CATEGORY
        );
        toggleKeyBinding = new KeyMapping(
                "key.librarian-trade-finder.toggle",
                InputConstants.KEY_O,
                CATEGORY
        );
        configKeyBinding = new KeyMapping(
                "key.librarian-trade-finder.config",
                InputConstants.KEY_C,
                CATEGORY
        );

        event.register(selectKeyBinding);
        event.register(toggleKeyBinding);
        event.register(configKeyBinding);
    }

    private void onRegisterClientCommands(RegisterClientCommandsEvent event) {
        Commands.registerCommands(event.getDispatcher(), event.getBuildContext());
    }

    private void onClientTick(ClientTickEvent.Post event) {
        Minecraft client = Minecraft.getInstance();
        TradeFinder.tick();
        if (scheduleOpenConfig) {
            client.gui.setScreen(new ControlUi(client.gui.screen()));
            scheduleOpenConfig = false;
        }
        LocalPlayer player = client.player;
        if (player == null) return;

        while (selectKeyBinding != null && selectKeyBinding.consumeClick()) {
            TradeFinder.select();
        }

        while (toggleKeyBinding != null && toggleKeyBinding.consumeClick()) {
            if (TradeFinder.state == TradeState.IDLE) {
                TradeFinder.searchList();
            } else {
                TradeFinder.stop();
                player.sendSystemMessage(
                        Component.translatable("commands.tradefinder.stop.success")
                                .withStyle(ChatFormatting.GREEN)
                );
            }
        }

        while (configKeyBinding != null && configKeyBinding.consumeClick()) {
            if (client.gui.screen() == null) {
                client.gui.setScreen(new ControlUi(null));
            }
        }
    }

    private void onRenderGui(RenderHudEvent.Post event) {
        RotationTools.render();
    }

    private void onLoggingIn(ClientPlayerNetworkEvent.LoggingIn event) {
        getConfig().load();
    }

    private void onTagsUpdated(TagsUpdatedEvent.ClientPacketReceived event) {
        if (Minecraft.getInstance().level != null) {
            getConfig().load();
        }
    }

    private void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getHand() == InteractionHand.OFF_HAND || !event.getLevel().isClientSide()) return;
        if (event.getTarget() instanceof Villager villager
                && villager.getVillagerData().profession().is(VillagerProfession.LIBRARIAN)
                && TradeFinder.state == TradeState.SELECT_MANUAL
                && TradeFinder.villager == null) {
            TradeFinder.villager = villager;
            HudUtils.chatMessage(HudUtils.textTranslatable(ChatFormatting.GREEN, "commands.tradefinder.select.librarian"));
            event.setCanceled(true);
        }
    }

    private void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getHand() == InteractionHand.OFF_HAND || !event.getLevel().isClientSide()) return;
        BlockPos blockPos = event.getPos();
        if (event.getLevel().getBlockState(blockPos).getBlock() == Blocks.LECTERN
                && TradeFinder.state == TradeState.SELECT_MANUAL
                && TradeFinder.lecternPos == null) {
            TradeFinder.lecternPos = blockPos;
            HudUtils.chatMessage(HudUtils.textTranslatable(ChatFormatting.GREEN, "commands.tradefinder.select.lectern"));
            event.setCanceled(true);
        }
    }

    public static TradeFinderConfig getConfig() {
        return TradeFinderConfig.INSTANCE;
    }

    public static void openConfig() {
        scheduleOpenConfig = true;
    }

    public static Component getSelectKeyName() {
        return selectKeyBinding != null ? selectKeyBinding.getTranslatedKeyMessage() : Component.literal("I");
    }

    public static Component getToggleKeyName() {
        return toggleKeyBinding != null ? toggleKeyBinding.getTranslatedKeyMessage() : Component.literal("O");
    }

    public static Component getConfigKeyName() {
        return configKeyBinding != null ? configKeyBinding.getTranslatedKeyMessage() : Component.literal("C");
    }
}
