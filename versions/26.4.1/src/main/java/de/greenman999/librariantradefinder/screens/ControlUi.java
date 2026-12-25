package de.greenman999.librariantradefinder.screens;

import de.greenman999.librariantradefinder.LibrarianTradeFinder;
import de.greenman999.librariantradefinder.TradeFinder;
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
import net.minecraft.network.chat.Component;

public class ControlUi extends Screen {

    private final Screen parent;
    private EnchantmentsListWidget enchantmentsListWidget;
    private EditBox maxTriesField;
    private EditBox presetNameField;

    public ControlUi(Screen parent) {
        super(Component.translatable("tradefinderui.screen.title"));
        this.parent = parent;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context) {
        this.extractBackground(context);
        context.fill(this.width / 2, 4, this.width / 2 + 1, this.height - 5, 0xFFC7C0C0);

        context.fill(this.width / 2 + 6, 5, this.width - 5, 20, 0x3FC7C0C0);
        context.text(Minecraft.getInstance().font, Component.translatable("tradefinderui.options.title"), this.width / 2 + 10, 9, 0xFFFFFFFF);
        for (Renderable drawable : this.renderables) {
            drawable.extractRenderState(context);
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor context) {
        if (this.minecraft != null && this.minecraft.level == null) {
            this.extractPanorama(context);
        } else {
            context.fill(0, 0, this.width, this.height, 0x90202020);
        }

        this.extractMenuBackground(context);
    }

    @Override
    protected void init() {
        this.addRenderableWidget(GrayButtonWidget.builder(Component.translatable("tradefinderui.buttons.save"), (buttonWidget) -> {
                    if (this.minecraft != null) {
                        this.minecraft.gui.setScreen(this.parent);
                    }
                    LibrarianTradeFinder.getConfig().save();
                })
                        .bounds(this.width / 2 + 6, this.height - 25, width / 2 / 2 - 6 - 3, 20)
                        .color(0x4FC7C0C0)
                        .id(0)
                .build());
        this.addRenderableWidget(GrayButtonWidget.builder(Component.translatable("tradefinderui.buttons.start").withStyle(ChatFormatting.GREEN), (buttonWidget) -> {
                            if((TradeFinder.villager == null || TradeFinder.lecternPos == null) && minecraft != null) {
                                minecraft.player.sendSystemMessage(
                                        Component.translatable("commands.tradefinder.start.not-selected")
                                                .withStyle(ChatFormatting.RED)
                                );

                                minecraft.gui.setScreen(this.parent);
                            }else {
                                TradeFinder.searchList();
                                if (this.minecraft != null) {
                                    this.minecraft.gui.setScreen(this.parent);
                                }
                                LibrarianTradeFinder.getConfig().save();
                            }
                        })
                .bounds(this.width / 2 + this.width / 2 / 2 + 3, this.height - 25, width / 2 / 2 - 6, 20)
                .color(0x4FC7C0C0)
                .id(1)
                .build());

        enchantmentsListWidget = new EnchantmentsListWidget(this.minecraft, this.width / 2 - 10, this.height - 30, 45, 20);
        enchantmentsListWidget.searchField.setX(8);
        enchantmentsListWidget.searchField.setY(24);
        enchantmentsListWidget.searchField.setWidth(this.width / 2 - 20);
        this.addRenderableWidget(enchantmentsListWidget);
        this.addRenderableWidget(enchantmentsListWidget.resetButton);
        this.addRenderableWidget(enchantmentsListWidget.searchField);
        this.addRenderableWidget(enchantmentsListWidget.filterButton);

        int rx = this.width / 2 + 6;
        int rw = this.width / 2 - 10;
        this.addRenderableWidget(GrayButtonWidget.builder(getButtonText("tradefinderui.options.tp-to-villager", LibrarianTradeFinder.getConfig().tpToVillager), (buttonWidget) -> {
                    LibrarianTradeFinder.getConfig().tpToVillager = !LibrarianTradeFinder.getConfig().tpToVillager;
                    updateButtonTexts();
                })
                .bounds(rx, 25, rw, 20)
                .color(0x4FC7C0C0)
                .id(2)
                .tooltip(Tooltip.create(Component.translatable("tradefinderui.options.tp-to-villager.tooltip")))
                .build());
        this.addRenderableWidget(GrayButtonWidget.builder(getButtonText("tradefinderui.options.prevent-axe-break", LibrarianTradeFinder.getConfig().preventAxeBreaking), (buttonWidget) -> {
                    LibrarianTradeFinder.getConfig().preventAxeBreaking = !LibrarianTradeFinder.getConfig().preventAxeBreaking;
                    updateButtonTexts();
                })
                .bounds(rx, 50, rw, 20)
                .color(0x4FC7C0C0)
                .id(3)
                .tooltip(Tooltip.create(Component.translatable("tradefinderui.options.prevent-axe-break.tooltip")))
                .build());
        this.addRenderableWidget(GrayButtonWidget.builder(getButtonText("tradefinderui.options.legit-mode", LibrarianTradeFinder.getConfig().legitMode), (buttonWidget) -> {
                    LibrarianTradeFinder.getConfig().legitMode = !LibrarianTradeFinder.getConfig().legitMode;
                    if(!LibrarianTradeFinder.getConfig().legitMode) {
                        LibrarianTradeFinder.getConfig().slowMode = false;
                    }
                    updateButtonTexts();
                })
                .bounds(rx, 75, rw, 20)
                .color(0x4FC7C0C0)
                .id(4)
                .tooltip(Tooltip.create(Component.translatable("tradefinderui.options.legit-mode.tooltip")))
                .build());
        this.addRenderableWidget(GrayButtonWidget.builder(getButtonText("tradefinderui.options.slow-mode", LibrarianTradeFinder.getConfig().slowMode), (buttonWidget) -> {
                    LibrarianTradeFinder.getConfig().slowMode = !LibrarianTradeFinder.getConfig().slowMode;
                    LibrarianTradeFinder.getConfig().legitMode = LibrarianTradeFinder.getConfig().slowMode || LibrarianTradeFinder.getConfig().legitMode;
                    updateButtonTexts();
                })
                .bounds(rx, 100, rw, 20)
                .color(0x4FC7C0C0)
                .id(5)
                .tooltip(Tooltip.create(Component.translatable("tradefinderui.options.slow-mode.tooltip")))
                .build());

        this.addRenderableWidget(GrayButtonWidget.builder(getButtonText("tradefinderui.options.play-sound", LibrarianTradeFinder.getConfig().playSoundOnFound), (buttonWidget) -> {
                    LibrarianTradeFinder.getConfig().playSoundOnFound = !LibrarianTradeFinder.getConfig().playSoundOnFound;
                    updateButtonTexts();
                })
                .bounds(rx, 125, rw, 20)
                .color(0x4FC7C0C0)
                .id(6)
                .tooltip(Tooltip.create(Component.translatable("tradefinderui.options.play-sound.tooltip")))
                .build());

        this.addRenderableWidget(GrayButtonWidget.builder(getMatchModeText(), (buttonWidget) -> {
                    LibrarianTradeFinder.getConfig().matchAllSelected = !LibrarianTradeFinder.getConfig().matchAllSelected;
                    updateButtonTexts();
                })
                .bounds(rx, 150, rw, 20)
                .color(0x4FC7C0C0)
                .id(7)
                .tooltip(Tooltip.create(Component.translatable("tradefinderui.options.match-all.tooltip")))
                .build());

        maxTriesField = new EditBox(Minecraft.getInstance().font, rx + rw - 60, 175, 60, 20, Component.translatable("tradefinderui.options.max-tries"));
        maxTriesField.setMaxLength(6);
        maxTriesField.setValue(String.valueOf(LibrarianTradeFinder.getConfig().maxTries));
        maxTriesField.setTooltip(Tooltip.create(Component.translatable("tradefinderui.options.max-tries.tooltip")));
        this.addRenderableWidget(maxTriesField);

        this.addRenderableWidget(GrayButtonWidget.builder(Component.translatable("tradefinderui.options.auto-detect"), (buttonWidget) -> {
                    boolean ok = TradeFinder.autoDetect();
                    if (!ok && minecraft != null && minecraft.player != null) {
                        minecraft.player.sendSystemMessage(Component.translatable("commands.tradefinder.select.no-librarian-found").withStyle(ChatFormatting.RED));
                    }
                })
                .bounds(rx, 200, rw, 20)
                .color(0x4FC7C0C0)
                .id(8)
                .tooltip(Tooltip.create(Component.translatable("tradefinderui.options.auto-detect.tooltip")))
                .build());

        presetNameField = new EditBox(Minecraft.getInstance().font, rx, 225, rw - 110, 20, Component.translatable("tradefinderui.preset.name"));
        presetNameField.setMaxLength(32);
        presetNameField.setValue("default");
        this.addRenderableWidget(presetNameField);

        this.addRenderableWidget(GrayButtonWidget.builder(Component.translatable("tradefinderui.preset.save"), (b) -> {
                    String name = presetNameField.getValue().trim();
                    if (!name.isEmpty()) { LibrarianTradeFinder.getConfig().savePreset(name); updateButtonTexts(); }
                }).bounds(rx + rw - 106, 225, 50, 20).color(0x4FC7C0C0).id(9).build());
        this.addRenderableWidget(GrayButtonWidget.builder(Component.translatable("tradefinderui.preset.load"), (b) -> {
                    String name = presetNameField.getValue().trim();
                    if (!name.isEmpty()) { LibrarianTradeFinder.getConfig().applyPreset(name); enchantmentsListWidget.reloadFromConfig(); updateButtonTexts(); }
                }).bounds(rx + rw - 52, 225, 52, 20).color(0x4FC7C0C0).id(10).build());

        super.init();
    }

    private void updateButtonTexts() {
        for(GuiEventListener element : this.children()) {
            if(!(element instanceof GrayButtonWidget buttonWidget)) continue;
            switch (buttonWidget.getId()) {
                case 2 -> buttonWidget.setMessage(getButtonText("tradefinderui.options.tp-to-villager", LibrarianTradeFinder.getConfig().tpToVillager));
                case 3 -> buttonWidget.setMessage(getButtonText("tradefinderui.options.prevent-axe-break", LibrarianTradeFinder.getConfig().preventAxeBreaking));
                case 4 -> buttonWidget.setMessage(getButtonText("tradefinderui.options.legit-mode", LibrarianTradeFinder.getConfig().legitMode));
                case 5 -> buttonWidget.setMessage(getButtonText("tradefinderui.options.slow-mode", LibrarianTradeFinder.getConfig().slowMode));
                case 6 -> buttonWidget.setMessage(getButtonText("tradefinderui.options.play-sound", LibrarianTradeFinder.getConfig().playSoundOnFound));
                case 7 -> buttonWidget.setMessage(getMatchModeText());
            }
        }
    }

    private Component getMatchModeText() {
        String mode = LibrarianTradeFinder.getConfig().matchAllSelected ? "ALL" : "ANY";
        ChatFormatting color = LibrarianTradeFinder.getConfig().matchAllSelected ? ChatFormatting.GOLD : ChatFormatting.GREEN;
        return Component.translatable("tradefinderui.options.match-all", color + mode);
    }

    public Component getButtonText(String key, boolean enabled) {
        return Component.translatable(key, (enabled ? ChatFormatting.GREEN + "Enabled" : ChatFormatting.RED + "Disabled"));
    }

    @Override
    public boolean keyPressed(KeyEvent input) {
        if(super.keyPressed(input)) {
            return true;
        }else {
            return enchantmentsListWidget.keyPressed(input);
        }
    }

    @Override
    public boolean charTyped(CharacterEvent input) {
        if (maxTriesField.charTyped(input)) {
            if (!maxTriesField.getValue().isEmpty()) {
                try { LibrarianTradeFinder.getConfig().maxTries = Integer.parseInt(maxTriesField.getValue()); } catch (NumberFormatException ignored) {}
            } else {
                LibrarianTradeFinder.getConfig().maxTries = 0;
            }
            return true;
        }
        if (presetNameField.charTyped(input)) return true;
        return enchantmentsListWidget.charTyped(input);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
        maxTriesField.mouseClicked(click, doubled);
        presetNameField.mouseClicked(click, doubled);
        maxTriesField.setFocused(maxTriesField.isMouseOver(click.x(), click.y()));
        presetNameField.setFocused(presetNameField.isMouseOver(click.x(), click.y()));
        for(EnchantmentEntry enchantmentEntry : enchantmentsListWidget.children()) {
            boolean maxPriceFieldSuccess = enchantmentEntry.maxPriceField.mouseClicked(click, doubled);
            boolean levelFieldSuccess = enchantmentEntry.levelField.mouseClicked(click, doubled);
            enchantmentEntry.maxPriceField.setFocused(maxPriceFieldSuccess);
            enchantmentEntry.levelField.setFocused(levelFieldSuccess);
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        for(EnchantmentEntry enchantmentEntry : enchantmentsListWidget.children()) {
            if (enchantmentEntry.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount)) return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public void onClose() {
        if (!maxTriesField.getValue().isEmpty()) {
            try { LibrarianTradeFinder.getConfig().maxTries = Integer.parseInt(maxTriesField.getValue()); } catch (NumberFormatException ignored) {}
        } else {
            LibrarianTradeFinder.getConfig().maxTries = 0;
        }
        LibrarianTradeFinder.getConfig().save();
        super.onClose();
    }

}