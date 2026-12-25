package de.greenman999.librariantradefinder.screens;

import com.mojang.blaze3d.platform.InputConstants;
import de.greenman999.librariantradefinder.LibrarianTradeFinder;
import de.greenman999.librariantradefinder.TradeFinder;
import de.greenman999.librariantradefinder.TradeState;
import de.greenman999.librariantradefinder.util.EnchantmentMeta;
import de.greenman999.librariantradefinder.util.HudUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;

public class ControlUi extends Screen {

    private static final ItemStack ICON_OPTIONS = new ItemStack(Items.COMPARATOR);
    private static final ItemStack ICON_DELAY = new ItemStack(Items.CLOCK);
    private static final ItemStack ICON_MAX_TRIES = new ItemStack(Items.NAME_TAG);
    private static final ItemStack ICON_QUICK = new ItemStack(Items.NETHER_STAR);
    private static final ItemStack ICON_CUSTOM = new ItemStack(Items.WRITABLE_BOOK);

    private final Screen parent;
    private EnchantmentsListWidget enchantmentsListWidget;
    private EditBox delayField;
    private EditBox maxTriesField;
    private EditBox presetNameField;

    public ControlUi(Screen parent) {
        super(Component.translatable("tradefinderui.screen.title"));
        this.parent = parent;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context) {
        this.extractBackground(context);

        int divX = this.width / 2;
        context.fill(divX, 4, divX + 1, this.height - 4, 0x66C7C0C0);

        int rx = divX + 6;
        int rw = this.width - rx - 5;
        int hw = (rw - 4) / 2;
        int rx2 = rx + hw + 4;
        int hw2 = rw - hw - 4;
        var font = Minecraft.getInstance().font;

        // Options header
        context.fill(rx, 4, rx + rw, 21, 0xCC1E1E28);
        context.outline(rx, 4, rw, 17, 0x55FFFFFF);
        context.item(ICON_OPTIONS, rx + 2, 4);
        context.text(font, Component.translatable("tradefinderui.options.title"), rx + 21, 9, 0xFFFFFFFF);

        // Delay label box (right half of row 2)
        context.fill(rx2, 44, rx2 + hw2 - 34, 62, 0x55222222);
        context.outline(rx2, 44, hw2 - 34, 18, 0x55FFFFFF);
        context.item(ICON_DELAY, rx2 + 2, 45);
        context.text(font, Component.translatable("tradefinderui.options.delay"), rx2 + 20, 49, 0xFFFFFFFF);

        // Max tries label box (left half of row 5)
        context.fill(rx, 104, rx + hw - 42, 122, 0x55222222);
        context.outline(rx, 104, hw - 42, 18, 0x55FFFFFF);
        context.item(ICON_MAX_TRIES, rx + 2, 105);
        context.text(font, Component.translatable("tradefinderui.options.max-tries"), rx + 20, 109, 0xFFFFFFFF);

        // Quick Presets header
        context.fill(rx, 126, rx + rw, 141, 0xCC1E2820);
        context.outline(rx, 126, rw, 15, 0x5555FF55);
        context.item(ICON_QUICK, rx + 2, 125);
        context.text(font, Component.translatable("tradefinderui.quick-presets.title"), rx + 21, 130, 0xFFAAFFAA);

        // Custom Presets header
        context.fill(rx, 205, rx + rw, 220, 0xCC22202E);
        context.outline(rx, 205, rw, 15, 0x55AAAADD);
        context.item(ICON_CUSTOM, rx + 2, 204);
        context.text(font, Component.translatable("tradefinderui.custom-presets.title"), rx + 21, 209, 0xFFD0D8FF);

        // Live Status & Controls panel (shown only when there is vertical space)
        int statusY = 244;
        int statusH = (this.height - 28) - statusY;
        if (statusH >= 34) {
            context.fill(rx, statusY, rx + rw, statusY + statusH, 0x66161820);
            context.outline(rx, statusY, rw, statusH, 0x55667799);
            context.fill(rx, statusY, rx + rw, statusY + 15, 0xCC1B2230);
            context.outline(rx, statusY, rw, 15, 0x5566AAFF);
            context.item(new ItemStack(Items.LECTERN), rx + 2, statusY - 1);
            context.text(font, Component.translatable("tradefinderui.status.title"), rx + 21, statusY + 4, 0xFF99CCFF);

            if (TradeFinder.hasValidTarget()) {
                var p = TradeFinder.lecternPos;
                context.text(font, Component.translatable("tradefinderui.status.target-ready", p.getX(), p.getY(), p.getZ()), rx + 5, statusY + 19, 0xFF66FF66);
            } else {
                context.text(font, Component.translatable("tradefinderui.status.target-auto"), rx + 5, statusY + 19, 0xFFFFDD66);
            }

            if (statusH >= 44) {
                long enabledCount = LibrarianTradeFinder.getConfig().enchantments.values().stream().filter(e -> e.enabled).count();
                Component modeText = LibrarianTradeFinder.getConfig().matchAllSelected
                        ? Component.translatable("tradefinderui.options.match.all")
                        : Component.translatable("tradefinderui.options.match.any");
                if (enabledCount > 0) {
                    context.text(font, Component.translatable("tradefinderui.status.selected-count", enabledCount, modeText), rx + 5, statusY + 31, 0xFF66DDDD);
                } else {
                    context.text(font, Component.translatable("tradefinderui.status.none-selected"), rx + 5, statusY + 31, 0xFFFFAA55);
                }
            }

            if (statusH >= 56) {
                context.text(font, Component.translatable("tradefinderui.status.controls-hint",
                        LibrarianTradeFinder.getSelectKeyName(),
                        LibrarianTradeFinder.getToggleKeyName(),
                        LibrarianTradeFinder.getConfigKeyName()), rx + 5, statusY + 43, 0xFFBBBBCC);
            }
        }

        for (Renderable drawable : this.renderables) {
            drawable.extractRenderState(context);
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor context) {
        if (this.minecraft != null && this.minecraft.level == null) {
            this.extractPanorama(context);
        } else {
            context.fill(0, 0, this.width, this.height, 0xA8121218);
        }

        this.extractMenuBackground(context);
    }

    @Override
    protected void init() {
        int divX = this.width / 2;
        int rx = divX + 6;
        int rw = this.width - rx - 5;
        int hw = (rw - 4) / 2;
        int rx2 = rx + hw + 4;
        int hw2 = rw - hw - 4;

        // Bottom bar
        this.addRenderableWidget(GrayButtonWidget.builder(Component.translatable("tradefinderui.buttons.save"), (buttonWidget) -> {
                    syncMaxTriesFromField();
                    if (this.minecraft != null) {
                        this.minecraft.gui.setScreen(this.parent);
                    }
                    LibrarianTradeFinder.getConfig().save();
                })
                .bounds(rx, this.height - 24, hw, 20)
                .color(0x66303038)
                .borderColor(0x66C7C0C0)
                .icon(new ItemStack(Items.LECTERN))
                .id(0)
                .build());
        boolean isRunning = TradeFinder.state != TradeState.IDLE;
        this.addRenderableWidget(GrayButtonWidget.builder(
                        isRunning
                                ? Component.translatable("tradefinderui.buttons.stop").withStyle(ChatFormatting.RED)
                                : Component.translatable("tradefinderui.buttons.start").withStyle(ChatFormatting.GREEN),
                        (buttonWidget) -> {
                            syncMaxTriesFromField();
                            if (TradeFinder.state != TradeState.IDLE) {
                                TradeFinder.stop();
                                HudUtils.chatMessage(HudUtils.textTranslatable(ChatFormatting.GREEN, "commands.tradefinder.stop.success"));
                                refreshStartStopButton();
                            } else {
                                LibrarianTradeFinder.getConfig().save();
                                TradeFinder.searchList();
                                if (TradeFinder.state != TradeState.IDLE && this.minecraft != null) {
                                    this.minecraft.gui.setScreen(this.parent);
                                } else {
                                    refreshStartStopButton();
                                }
                            }
                        })
                .bounds(rx2, this.height - 24, hw2, 20)
                .color(isRunning ? 0x66441818 : 0x66184422)
                .borderColor(isRunning ? 0x88FF5555 : 0x8855FF55)
                .icon(new ItemStack(isRunning ? Items.BARRIER : Items.EMERALD))
                .id(1)
                .build());

        // Left panel: Enchantments list
        int leftWidth = divX - 10;
        enchantmentsListWidget = new EnchantmentsListWidget(this.minecraft, leftWidth, Math.max(44, this.height - 48), 44, 22);
        enchantmentsListWidget.searchField.setX(5);
        enchantmentsListWidget.searchField.setY(24);
        enchantmentsListWidget.searchField.setWidth(Math.max(40, leftWidth - 18));
        enchantmentsListWidget.searchField.setHeight(16);
        enchantmentsListWidget.clearSearchButton.setX(5 + leftWidth - 16);
        enchantmentsListWidget.clearSearchButton.setY(24);
        this.addRenderableWidget(enchantmentsListWidget);
        this.addRenderableWidget(enchantmentsListWidget.resetButton);
        this.addRenderableWidget(enchantmentsListWidget.minMaxButton);
        this.addRenderableWidget(enchantmentsListWidget.filterButton);
        this.addRenderableWidget(enchantmentsListWidget.searchField);
        this.addRenderableWidget(enchantmentsListWidget.clearSearchButton);

        // Right panel: 2x3 Settings toggle grid
        this.addRenderableWidget(GrayButtonWidget.builder(getShortToggle("tradefinderui.options.short.tp", LibrarianTradeFinder.getConfig().tpToVillager), (b) -> {
                    LibrarianTradeFinder.getConfig().tpToVillager = !LibrarianTradeFinder.getConfig().tpToVillager;
                    updateButtonTexts();
                })
                .bounds(rx, 24, hw, 18)
                .color(toggleColor(LibrarianTradeFinder.getConfig().tpToVillager))
                .borderColor(toggleBorder(LibrarianTradeFinder.getConfig().tpToVillager))
                .icon(new ItemStack(Items.ENDER_PEARL))
                .id(2)
                .tooltip(Tooltip.create(Component.translatable("tradefinderui.options.tp-to-villager.tooltip")))
                .build());

        this.addRenderableWidget(GrayButtonWidget.builder(getShortToggle("tradefinderui.options.short.safe-axe", LibrarianTradeFinder.getConfig().preventAxeBreaking), (b) -> {
                    LibrarianTradeFinder.getConfig().preventAxeBreaking = !LibrarianTradeFinder.getConfig().preventAxeBreaking;
                    updateButtonTexts();
                })
                .bounds(rx2, 24, hw2, 18)
                .color(toggleColor(LibrarianTradeFinder.getConfig().preventAxeBreaking))
                .borderColor(toggleBorder(LibrarianTradeFinder.getConfig().preventAxeBreaking))
                .icon(new ItemStack(Items.DIAMOND_AXE))
                .id(3)
                .tooltip(Tooltip.create(Component.translatable("tradefinderui.options.prevent-axe-break.tooltip")))
                .build());

        this.addRenderableWidget(GrayButtonWidget.builder(getShortToggle("tradefinderui.options.short.legit", LibrarianTradeFinder.getConfig().legitMode), (b) -> {
                    LibrarianTradeFinder.getConfig().legitMode = !LibrarianTradeFinder.getConfig().legitMode;
                    updateButtonTexts();
                })
                .bounds(rx, 44, hw, 18)
                .color(toggleColor(LibrarianTradeFinder.getConfig().legitMode))
                .borderColor(toggleBorder(LibrarianTradeFinder.getConfig().legitMode))
                .icon(new ItemStack(Items.COMPASS))
                .id(4)
                .tooltip(Tooltip.create(Component.translatable("tradefinderui.options.legit-mode.tooltip")))
                .build());

        delayField = new EditBox(Minecraft.getInstance().font, rx2 + hw2 - 32, 44, 32, 18, Component.translatable("tradefinderui.options.delay"));
        delayField.setMaxLength(3);
        delayField.setValue(String.valueOf(LibrarianTradeFinder.getConfig().actionDelayTicks));
        delayField.setTooltip(Tooltip.create(Component.translatable("tradefinderui.options.delay.tooltip")));
        delayField.setResponder(s -> syncNumericFields());
        this.addRenderableWidget(delayField);

        this.addRenderableWidget(GrayButtonWidget.builder(getShortToggle("tradefinderui.options.short.sound", LibrarianTradeFinder.getConfig().playSoundOnFound), (b) -> {
                    LibrarianTradeFinder.getConfig().playSoundOnFound = !LibrarianTradeFinder.getConfig().playSoundOnFound;
                    updateButtonTexts();
                })
                .bounds(rx, 64, hw, 18)
                .color(toggleColor(LibrarianTradeFinder.getConfig().playSoundOnFound))
                .borderColor(toggleBorder(LibrarianTradeFinder.getConfig().playSoundOnFound))
                .icon(new ItemStack(Items.NOTE_BLOCK))
                .id(6)
                .tooltip(Tooltip.create(Component.translatable("tradefinderui.options.play-sound.tooltip")))
                .build());

        this.addRenderableWidget(GrayButtonWidget.builder(getMatchModeText(), (b) -> {
                    LibrarianTradeFinder.getConfig().matchAllSelected = !LibrarianTradeFinder.getConfig().matchAllSelected;
                    updateButtonTexts();
                })
                .bounds(rx2, 64, hw2, 18)
                .color(0x55242430)
                .borderColor(LibrarianTradeFinder.getConfig().matchAllSelected ? 0x88FFAA00 : 0x6655FF55)
                .icon(new ItemStack(Items.HOPPER))
                .id(7)
                .tooltip(Tooltip.create(Component.translatable("tradefinderui.options.match-all.tooltip")))
                .build());

        // Row 4: Auto-Buy & Auto-Disconnect
        this.addRenderableWidget(GrayButtonWidget.builder(getShortToggle("tradefinderui.options.short.autobuy", LibrarianTradeFinder.getConfig().autoBuy), (b) -> {
                    LibrarianTradeFinder.getConfig().autoBuy = !LibrarianTradeFinder.getConfig().autoBuy;
                    updateButtonTexts();
                })
                .bounds(rx, 84, hw, 18)
                .color(toggleColor(LibrarianTradeFinder.getConfig().autoBuy))
                .borderColor(toggleBorder(LibrarianTradeFinder.getConfig().autoBuy))
                .icon(new ItemStack(Items.EMERALD))
                .id(19)
                .tooltip(Tooltip.create(Component.translatable("tradefinderui.options.auto-buy.tooltip")))
                .build());

        this.addRenderableWidget(GrayButtonWidget.builder(getShortToggle("tradefinderui.options.short.autodc", LibrarianTradeFinder.getConfig().autoDisconnect), (b) -> {
                    LibrarianTradeFinder.getConfig().autoDisconnect = !LibrarianTradeFinder.getConfig().autoDisconnect;
                    updateButtonTexts();
                })
                .bounds(rx2, 84, hw2, 18)
                .color(toggleColor(LibrarianTradeFinder.getConfig().autoDisconnect))
                .borderColor(toggleBorder(LibrarianTradeFinder.getConfig().autoDisconnect))
                .icon(new ItemStack(Items.OAK_DOOR))
                .id(20)
                .tooltip(Tooltip.create(Component.translatable("tradefinderui.options.auto-disconnect.tooltip")))
                .build());

        // Row 5: Max tries + Auto Detect
        maxTriesField = new EditBox(Minecraft.getInstance().font, rx + hw - 40, 104, 40, 18, Component.translatable("tradefinderui.options.max-tries"));
        maxTriesField.setMaxLength(6);
        maxTriesField.setValue(String.valueOf(LibrarianTradeFinder.getConfig().maxTries));
        maxTriesField.setTooltip(Tooltip.create(Component.translatable("tradefinderui.options.max-tries.tooltip")));
        maxTriesField.setResponder(s -> syncNumericFields());
        this.addRenderableWidget(maxTriesField);

        this.addRenderableWidget(GrayButtonWidget.builder(Component.translatable("tradefinderui.options.auto-detect"), (b) -> {
                    boolean ok = TradeFinder.autoDetect();
                    if (!ok) {
                        HudUtils.chatMessage(HudUtils.textTranslatable(ChatFormatting.RED, "commands.tradefinder.select.no-librarian-found"));
                    }
                })
                .bounds(rx2, 104, hw2, 18)
                .color(0x55203044)
                .borderColor(0x6655AAFF)
                .icon(new ItemStack(Items.SPYGLASS))
                .id(8)
                .tooltip(Tooltip.create(Component.translatable("tradefinderui.options.auto-detect.tooltip")))
                .build());

        // Built-in Quick Presets (Min emerald price + Max level)
        addQuickPresetButton(12, rx, 143, hw, "mending", "tradefinderui.quick-preset.mending", Items.ENCHANTED_BOOK);
        addQuickPresetButton(13, rx2, 143, hw2, "tools", "tradefinderui.quick-preset.tools", Items.NETHERITE_PICKAXE);
        addQuickPresetButton(14, rx, 163, hw, "armor", "tradefinderui.quick-preset.armor", Items.NETHERITE_CHESTPLATE);
        addQuickPresetButton(15, rx2, 163, hw2, "sword", "tradefinderui.quick-preset.sword", Items.NETHERITE_SWORD);
        addQuickPresetButton(16, rx, 183, hw, "bow", "tradefinderui.quick-preset.bow", Items.BOW);
        addQuickPresetButton(17, rx2, 183, hw2, "trident_mace", "tradefinderui.quick-preset.trident_mace", Items.TRIDENT);

        // Custom Presets Row
        int btnCycleW = 16;
        int btnSaveW = 46;
        int btnLoadW = 46;
        int btnDelW = 18;
        int presetFieldWidth = Math.max(32, rw - btnCycleW - btnSaveW - btnLoadW - btnDelW - 8);
        presetNameField = new EditBox(Minecraft.getInstance().font, rx, 222, presetFieldWidth, 18, Component.translatable("tradefinderui.preset.name"));
        presetNameField.setMaxLength(32);
        presetNameField.setValue("default");
        this.addRenderableWidget(presetNameField);

        int btnX = rx + presetFieldWidth + 2;
        this.addRenderableWidget(GrayButtonWidget.builder(Component.literal("▾"), (b) -> {
                    var keys = new java.util.ArrayList<>(LibrarianTradeFinder.getConfig().presets.keySet());
                    if (keys.isEmpty()) {
                        HudUtils.chatMessage(HudUtils.textTranslatable(ChatFormatting.GRAY, "tradefinderui.preset.cycle.empty"));
                        return;
                    }
                    String cur = presetNameField.getValue().trim();
                    int idx = keys.indexOf(cur);
                    presetNameField.setValue(keys.get((idx + 1) % keys.size()));
                })
                .bounds(btnX, 222, btnCycleW, 18)
                .color(0x55222238)
                .borderColor(0x55AAAADD)
                .id(18)
                .tooltip(Tooltip.create(Component.translatable("tradefinderui.preset.cycle")))
                .build());
        btnX += btnCycleW + 2;
        this.addRenderableWidget(GrayButtonWidget.builder(Component.translatable("tradefinderui.preset.save"), (b) -> {
                    String name = presetNameField.getValue().trim();
                    if (!name.isEmpty()) {
                        LibrarianTradeFinder.getConfig().savePreset(name);
                        HudUtils.chatMessage(HudUtils.textTranslatable(ChatFormatting.GREEN, "commands.tradefinder.preset.saved", name));
                    }
                })
                .bounds(btnX, 222, btnSaveW, 18)
                .color(0x55183820)
                .borderColor(0x5555FF55)
                .icon(new ItemStack(Items.WRITABLE_BOOK))
                .id(9)
                .build());
        this.addRenderableWidget(GrayButtonWidget.builder(Component.translatable("tradefinderui.preset.load"), (b) -> {
                    String name = presetNameField.getValue().trim();
                    if (!name.isEmpty()) {
                        if (LibrarianTradeFinder.getConfig().applyPreset(name)) {
                            enchantmentsListWidget.reloadFromConfig();
                            HudUtils.chatMessage(HudUtils.textTranslatable(ChatFormatting.GREEN, "commands.tradefinder.preset.loaded", name));
                        } else {
                            HudUtils.chatMessage(HudUtils.textTranslatable(ChatFormatting.RED, "commands.tradefinder.preset.not-found", name));
                        }
                    }
                })
                .bounds(btnX + btnSaveW + 2, 222, btnLoadW, 18)
                .color(0x55202840)
                .borderColor(0x5555AAFF)
                .icon(new ItemStack(Items.BOOK))
                .id(10)
                .build());
        this.addRenderableWidget(GrayButtonWidget.builder(Component.literal("X").withStyle(ChatFormatting.RED), (b) -> {
                    String name = presetNameField.getValue().trim();
                    if (!name.isEmpty()) {
                        if (LibrarianTradeFinder.getConfig().deletePreset(name)) {
                            HudUtils.chatMessage(HudUtils.textTranslatable(ChatFormatting.YELLOW, "commands.tradefinder.preset.deleted", name));
                        } else {
                            HudUtils.chatMessage(HudUtils.textTranslatable(ChatFormatting.RED, "commands.tradefinder.preset.not-found", name));
                        }
                    }
                })
                .bounds(btnX + btnSaveW + 2 + btnLoadW + 2, 222, btnDelW, 18)
                .color(0x55402020)
                .borderColor(0x55FF5555)
                .id(11)
                .tooltip(Tooltip.create(Component.translatable("tradefinderui.preset.delete")))
                .build());

        super.init();
    }

    private void addQuickPresetButton(int id, int x, int y, int width, String presetId, String langKey, net.minecraft.world.item.Item iconItem) {
        this.addRenderableWidget(GrayButtonWidget.builder(Component.translatable(langKey), (b) -> {
                    int count = LibrarianTradeFinder.getConfig().applyBuiltInPreset(presetId);
                    enchantmentsListWidget.reloadFromConfig();
                    HudUtils.chatMessage(HudUtils.textTranslatable(ChatFormatting.GREEN, "commands.tradefinder.preset.quick-applied", Component.translatable(langKey), count));
                })
                .bounds(x, y, width, 18)
                .color(0x55182820)
                .borderColor(0x5555DD88)
                .icon(new ItemStack(iconItem))
                .id(id)
                .tooltip(Tooltip.create(buildQuickPresetTooltip(presetId, langKey)))
                .build());
    }

    private Component buildQuickPresetTooltip(String presetId, String langKey) {
        var ids = EnchantmentMeta.getBuiltInPresetIds(presetId);
        var enchs = LibrarianTradeFinder.getConfig().enchantments;
        if (ids.isEmpty() || enchs.isEmpty()) {
            return Component.translatable(langKey + ".tooltip");
        }
        MutableComponent tip = Component.empty();
        boolean first = true;
        for (Enchantment ench : enchs.keySet()) {
            if (!ids.contains(EnchantmentMeta.getPathId(ench))) continue;
            int maxLvl = ench.getMaxLevel();
            int minPrice = EnchantmentMeta.getMinEmeraldPrice(ench, maxLvl);
            if (!first) {
                tip.append(Component.literal(", ").withStyle(ChatFormatting.DARK_GRAY));
            }
            first = false;
            tip.append(Enchantment.getFullname(Holder.direct(ench), maxLvl).copy().withStyle(ChatFormatting.AQUA))
               .append(Component.literal(" (" + minPrice + " ").withStyle(ChatFormatting.YELLOW))
               .append(Component.translatable("item.minecraft.emerald").withStyle(ChatFormatting.GREEN))
               .append(Component.literal(")").withStyle(ChatFormatting.YELLOW));
        }
        return first ? Component.translatable(langKey + ".tooltip") : tip;
    }

    private static int toggleColor(boolean enabled) {
        return enabled ? 0x55163620 : 0x55341A1A;
    }

    private static int toggleBorder(boolean enabled) {
        return enabled ? 0x6655FF55 : 0x55FF6666;
    }

    private void refreshStartStopButton() {
        boolean isRunning = TradeFinder.state != TradeState.IDLE;
        for (GuiEventListener element : this.children()) {
            if (element instanceof GrayButtonWidget buttonWidget && buttonWidget.getId() == 1) {
                buttonWidget.setMessage(isRunning
                        ? Component.translatable("tradefinderui.buttons.stop").withStyle(ChatFormatting.RED)
                        : Component.translatable("tradefinderui.buttons.start").withStyle(ChatFormatting.GREEN));
                buttonWidget.setColor(isRunning ? 0x66441818 : 0x66184422);
                buttonWidget.setBorderColor(isRunning ? 0x88FF5555 : 0x8855FF55);
                buttonWidget.setIcon(new ItemStack(isRunning ? Items.BARRIER : Items.EMERALD));
                break;
            }
        }
    }

    private void syncMaxTriesFromField() {
        syncNumericFields();
    }

    private void syncNumericFields() {
        if (maxTriesField != null) {
            String val = maxTriesField.getValue();
            if (val.isEmpty()) {
                LibrarianTradeFinder.getConfig().maxTries = 0;
            } else {
                try {
                    LibrarianTradeFinder.getConfig().maxTries = Math.max(0, Integer.parseInt(val));
                } catch (NumberFormatException ignored) {}
            }
        }
        if (delayField != null) {
            String val = delayField.getValue();
            if (val.isEmpty()) {
                LibrarianTradeFinder.getConfig().actionDelayTicks = 0;
            } else {
                try {
                    LibrarianTradeFinder.getConfig().actionDelayTicks = Math.max(0, Math.min(100, Integer.parseInt(val)));
                } catch (NumberFormatException ignored) {}
            }
            LibrarianTradeFinder.getConfig().slowMode = LibrarianTradeFinder.getConfig().actionDelayTicks > 0;
        }
    }

    private void updateButtonTexts() {
        var cfg = LibrarianTradeFinder.getConfig();
        for (GuiEventListener element : this.children()) {
            if (!(element instanceof GrayButtonWidget buttonWidget)) continue;
            switch (buttonWidget.getId()) {
                case 2 -> {
                    buttonWidget.setMessage(getShortToggle("tradefinderui.options.short.tp", cfg.tpToVillager));
                    buttonWidget.setColor(toggleColor(cfg.tpToVillager));
                    buttonWidget.setBorderColor(toggleBorder(cfg.tpToVillager));
                }
                case 3 -> {
                    buttonWidget.setMessage(getShortToggle("tradefinderui.options.short.safe-axe", cfg.preventAxeBreaking));
                    buttonWidget.setColor(toggleColor(cfg.preventAxeBreaking));
                    buttonWidget.setBorderColor(toggleBorder(cfg.preventAxeBreaking));
                }
                case 4 -> {
                    buttonWidget.setMessage(getShortToggle("tradefinderui.options.short.legit", cfg.legitMode));
                    buttonWidget.setColor(toggleColor(cfg.legitMode));
                    buttonWidget.setBorderColor(toggleBorder(cfg.legitMode));
                }
                case 5 -> {
                    buttonWidget.setMessage(getShortToggle("tradefinderui.options.short.slow", cfg.slowMode));
                    buttonWidget.setColor(toggleColor(cfg.slowMode));
                    buttonWidget.setBorderColor(toggleBorder(cfg.slowMode));
                }
                case 6 -> {
                    buttonWidget.setMessage(getShortToggle("tradefinderui.options.short.sound", cfg.playSoundOnFound));
                    buttonWidget.setColor(toggleColor(cfg.playSoundOnFound));
                    buttonWidget.setBorderColor(toggleBorder(cfg.playSoundOnFound));
                }
                case 7 -> {
                    buttonWidget.setMessage(getMatchModeText());
                    buttonWidget.setBorderColor(cfg.matchAllSelected ? 0x88FFAA00 : 0x6655FF55);
                }
                case 19 -> {
                    buttonWidget.setMessage(getShortToggle("tradefinderui.options.short.autobuy", cfg.autoBuy));
                    buttonWidget.setColor(toggleColor(cfg.autoBuy));
                    buttonWidget.setBorderColor(toggleBorder(cfg.autoBuy));
                }
                case 20 -> {
                    buttonWidget.setMessage(getShortToggle("tradefinderui.options.short.autodc", cfg.autoDisconnect));
                    buttonWidget.setColor(toggleColor(cfg.autoDisconnect));
                    buttonWidget.setBorderColor(toggleBorder(cfg.autoDisconnect));
                }
            }
        }
    }

    private Component getMatchModeText() {
        Component mode = LibrarianTradeFinder.getConfig().matchAllSelected
                ? Component.translatable("tradefinderui.options.match.all").withStyle(ChatFormatting.GOLD)
                : Component.translatable("tradefinderui.options.match.any").withStyle(ChatFormatting.GREEN);
        return Component.translatable("tradefinderui.options.short.match", mode);
    }

    public Component getShortToggle(String key, boolean enabled) {
        Component stateText = enabled
                ? Component.translatable("options.on").withStyle(ChatFormatting.GREEN)
                : Component.translatable("options.off").withStyle(ChatFormatting.RED);
        return Component.translatable(key, stateText);
    }

    private void clearEntryFocus() {
        if (enchantmentsListWidget == null) return;
        for (EnchantmentEntry entry : enchantmentsListWidget.children()) {
            entry.maxPriceField.setFocused(false);
            entry.levelField.setFocused(false);
        }
    }

    @Override
    public boolean keyPressed(KeyEvent input) {
        if (input.input() == InputConstants.KEY_ESCAPE) {
            if (delayField != null && delayField.isFocused()) {
                delayField.setFocused(false);
                return true;
            }
            if (maxTriesField != null && maxTriesField.isFocused()) {
                maxTriesField.setFocused(false);
                return true;
            }
            if (presetNameField != null && presetNameField.isFocused()) {
                presetNameField.setFocused(false);
                return true;
            }
            if (enchantmentsListWidget != null && enchantmentsListWidget.searchField.isFocused()) {
                enchantmentsListWidget.searchField.setFocused(false);
                return true;
            }
        }
        if (delayField != null && delayField.isFocused()) {
            return delayField.keyPressed(input);
        }
        if (maxTriesField != null && maxTriesField.isFocused()) {
            return maxTriesField.keyPressed(input);
        }
        if (presetNameField != null && presetNameField.isFocused()) {
            return presetNameField.keyPressed(input);
        }
        if (enchantmentsListWidget != null && enchantmentsListWidget.searchField.isFocused()) {
            return enchantmentsListWidget.searchField.keyPressed(input);
        }
        if (enchantmentsListWidget != null && enchantmentsListWidget.keyPressed(input)) {
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public boolean charTyped(CharacterEvent input) {
        if (delayField != null && delayField.isFocused()) {
            if (!Character.isDigit(input.codepoint())) return false;
            return delayField.charTyped(input);
        }
        if (maxTriesField != null && maxTriesField.isFocused()) {
            if (!Character.isDigit(input.codepoint())) return false;
            return maxTriesField.charTyped(input);
        }
        if (presetNameField != null && presetNameField.isFocused()) {
            return presetNameField.charTyped(input);
        }
        if (enchantmentsListWidget != null && enchantmentsListWidget.searchField.isFocused()) {
            return enchantmentsListWidget.searchField.charTyped(input);
        }
        return enchantmentsListWidget != null && enchantmentsListWidget.charTyped(input);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
        boolean handled = super.mouseClicked(click, doubled);

        boolean delayFocused = delayField != null && delayField.isMouseOver(click.x(), click.y());
        boolean maxTriesFocused = maxTriesField != null && maxTriesField.isMouseOver(click.x(), click.y());
        boolean presetFocused = presetNameField != null && presetNameField.isMouseOver(click.x(), click.y());
        boolean searchFocused = enchantmentsListWidget != null && enchantmentsListWidget.searchField.isMouseOver(click.x(), click.y());

        if (delayField != null) delayField.setFocused(delayFocused);
        if (maxTriesField != null) maxTriesField.setFocused(maxTriesFocused);
        if (presetNameField != null) presetNameField.setFocused(presetFocused);
        if (enchantmentsListWidget != null) enchantmentsListWidget.searchField.setFocused(searchFocused);

        if (delayFocused || maxTriesFocused || presetFocused || searchFocused) {
            clearEntryFocus();
            return true;
        }

        boolean entryFieldClicked = false;
        if (enchantmentsListWidget != null) {
            for (EnchantmentEntry enchantmentEntry : enchantmentsListWidget.children()) {
                boolean maxPriceFieldSuccess = enchantmentEntry.enabled && enchantmentEntry.maxPriceField.mouseClicked(click, doubled);
                boolean levelFieldSuccess = enchantmentEntry.enabled && enchantmentEntry.levelField.mouseClicked(click, doubled);
                enchantmentEntry.maxPriceField.setFocused(maxPriceFieldSuccess);
                enchantmentEntry.levelField.setFocused(levelFieldSuccess);
                if (maxPriceFieldSuccess || levelFieldSuccess) {
                    entryFieldClicked = true;
                }
            }
        }
        return handled || entryFieldClicked;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (enchantmentsListWidget != null) {
            for (EnchantmentEntry enchantmentEntry : enchantmentsListWidget.children()) {
                if (enchantmentEntry.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount)) return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public void onClose() {
        syncMaxTriesFromField();
        LibrarianTradeFinder.getConfig().save();
        super.onClose();
    }

}
