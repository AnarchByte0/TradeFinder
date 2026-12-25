package de.greenman999.librariantradefinder.screens;

import com.mojang.blaze3d.platform.InputConstants;
import de.greenman999.librariantradefinder.LibrarianTradeFinder;
import de.greenman999.librariantradefinder.config.TradeFinderConfig;
import de.greenman999.librariantradefinder.util.EnchantmentMeta;
import de.greenman999.librariantradefinder.util.HudUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.Locale;

public class EnchantmentsListWidget extends AbstractSelectionList<EnchantmentEntry> {

    private static final ItemStack HEADER_ICON = new ItemStack(Items.ENCHANTED_BOOK);

    public GrayButtonWidget resetButton;
    public GrayButtonWidget minMaxButton;
    public GrayButtonWidget clearSearchButton;
    public EditBox searchField;
    public GrayButtonWidget filterButton;
    public int top;
    private String filter = "all";
    private String query = "";

    public EnchantmentsListWidget(Minecraft client, int width, int height, int top, int itemHeight) {
        super(client, width, height, top, itemHeight);
        this.top = top;

        rebuildEntries();

        this.searchField = new EditBox(Minecraft.getInstance().font, 5, 24, Math.max(40, width - 18), 16, Component.translatable("tradefinderui.search"));
        this.searchField.setMaxLength(64);
        this.searchField.setHint(Component.translatable("tradefinderui.search").withStyle(s -> s.withColor(0x888888)));
        this.searchField.setResponder(s -> {
            this.query = s.toLowerCase(Locale.ROOT).trim();
            rebuildEntries();
        });

        this.clearSearchButton = GrayButtonWidget.builder(Component.literal("×").withStyle(ChatFormatting.GRAY), (buttonWidget) -> {
                    this.searchField.setValue("");
                    this.query = "";
                    this.filter = "all";
                    if (this.filterButton != null) {
                        this.filterButton.setMessage(filterLabel());
                        this.filterButton.setIcon(filterIcon());
                    }
                    rebuildEntries();
                })
                .color(0x552A2024)
                .borderColor(0x55999999)
                .bounds(width - 11, 24, 16, 16)
                .tooltip(Tooltip.create(Component.translatable("tradefinderui.search.clear")))
                .build();

        int rightEdge = width + 5;
        int resetW = 50;
        int minMaxW = 48;
        int filterW = 66;

        this.resetButton = GrayButtonWidget.builder(Component.translatable("tradefinderui.reset"), (buttonWidget) -> {
                    for (TradeFinderConfig.EnchantmentOption opt : LibrarianTradeFinder.getConfig().enchantments.values()) {
                        opt.setMaxPrice(64);
                        opt.setLevel(opt.enchantment.getMaxLevel());
                        opt.setEnabled(false);
                    }
                    rebuildEntries();
                })
                .color(0x55402020)
                .borderColor(0x55FF6666)
                .icon(new ItemStack(Items.BARRIER))
                .bounds(rightEdge - resetW, 4, resetW, 17)
                .tooltip(Tooltip.create(Component.translatable("tradefinderui.reset.tooltip")))
                .build();

        this.minMaxButton = GrayButtonWidget.builder(Component.translatable("tradefinderui.minmax"), (buttonWidget) -> {
                    int updated = LibrarianTradeFinder.getConfig().applyMinPriceMaxLevelToSelected();
                    if (updated > 0) {
                        rebuildEntries();
                        HudUtils.chatMessage(HudUtils.textTranslatable(ChatFormatting.GREEN, "commands.tradefinder.minmax.applied", updated));
                    } else {
                        HudUtils.chatMessage(HudUtils.textTranslatable(ChatFormatting.RED, "commands.tradefinder.search.no-enchantments"));
                    }
                })
                .color(0x55183820)
                .borderColor(0x5555FF55)
                .icon(new ItemStack(Items.EMERALD))
                .bounds(rightEdge - resetW - 2 - minMaxW, 4, minMaxW, 17)
                .tooltip(Tooltip.create(Component.translatable("tradefinderui.minmax.tooltip")))
                .build();

        this.filterButton = GrayButtonWidget.builder(filterLabel(), (buttonWidget) -> {
                    cycleFilter();
                    buttonWidget.setMessage(filterLabel());
                    if (buttonWidget instanceof GrayButtonWidget gb) {
                        gb.setIcon(filterIcon());
                    }
                    rebuildEntries();
                })
                .color(0x55222238)
                .borderColor(0x55AAAAAA)
                .icon(filterIcon())
                .bounds(rightEdge - resetW - 2 - minMaxW - 2 - filterW, 4, filterW, 17)
                .tooltip(Tooltip.create(Component.translatable("tradefinderui.filter.tooltip")))
                .build();
    }

    private Component filterLabel() {
        String key = switch (filter) {
            case "selected" -> "tradefinderui.filter.selected";
            case "universal" -> "tradefinderui.filter.universal";
            case "tool" -> "tradefinderui.filter.tool";
            case "weapon" -> "tradefinderui.filter.weapon";
            case "armor" -> "tradefinderui.filter.armor";
            case "bow" -> "tradefinderui.filter.bow";
            case "trident" -> "tradefinderui.filter.trident";
            case "fishing" -> "tradefinderui.filter.fishing";
            case "curse" -> "tradefinderui.filter.curse";
            case "treasure" -> "tradefinderui.filter.treasure";
            default -> "tradefinderui.filter.all";
        };
        return Component.translatable(key);
    }

    private ItemStack filterIcon() {
        return switch (filter) {
            case "selected" -> new ItemStack(Items.SLIME_BALL);
            case "universal" -> EnchantmentMeta.Category.UNIVERSAL.getIcon();
            case "tool" -> EnchantmentMeta.Category.TOOL.getIcon();
            case "weapon" -> EnchantmentMeta.Category.WEAPON.getIcon();
            case "armor" -> EnchantmentMeta.Category.ARMOR.getIcon();
            case "bow" -> EnchantmentMeta.Category.BOW.getIcon();
            case "trident" -> EnchantmentMeta.Category.TRIDENT.getIcon();
            case "fishing" -> EnchantmentMeta.Category.FISHING.getIcon();
            case "curse" -> EnchantmentMeta.Category.CURSE.getIcon();
            case "treasure" -> new ItemStack(Items.EMERALD);
            default -> new ItemStack(Items.BOOK);
        };
    }

    private void cycleFilter() {
        filter = switch (filter) {
            case "all" -> "selected";
            case "selected" -> "universal";
            case "universal" -> "tool";
            case "tool" -> "weapon";
            case "weapon" -> "armor";
            case "armor" -> "bow";
            case "bow" -> "trident";
            case "trident" -> "fishing";
            case "fishing" -> "curse";
            case "curse" -> "treasure";
            default -> "all";
        };
    }

    public void reloadFromConfig() {
        rebuildEntries();
    }

    public void rebuildEntries() {
        this.clearEntries();
        for (Enchantment enchantment : LibrarianTradeFinder.getConfig().enchantments.keySet()) {
            if (!matchesFilter(enchantment)) continue;
            if (!matchesQuery(enchantment)) continue;
            this.addEntry(new EnchantmentEntry(enchantment));
        }
    }

    private boolean matchesQuery(Enchantment enchantment) {
        if (query.isEmpty()) return true;
        String name = Enchantment.getFullname(Holder.direct(enchantment), enchantment.getMaxLevel()).getString().toLowerCase(Locale.ROOT);
        String id = EnchantmentMeta.getPathId(enchantment);
        String cat = EnchantmentMeta.getCategory(enchantment).getDisplayName().getString().toLowerCase(Locale.ROOT);
        return name.contains(query) || id.contains(query) || cat.contains(query);
    }

    private boolean matchesFilter(Enchantment enchantment) {
        if ("all".equals(filter)) return true;
        if ("selected".equals(filter)) {
            var opt = LibrarianTradeFinder.getConfig().enchantments.get(enchantment);
            return opt != null && opt.isEnabled();
        }
        if ("treasure".equals(filter)) {
            return EnchantmentMeta.isDoublePriceTreasure(enchantment);
        }
        EnchantmentMeta.Category cat = EnchantmentMeta.getCategory(enchantment);
        return switch (filter) {
            case "universal" -> cat == EnchantmentMeta.Category.UNIVERSAL;
            case "tool" -> cat == EnchantmentMeta.Category.TOOL;
            case "weapon" -> cat == EnchantmentMeta.Category.WEAPON;
            case "armor" -> cat == EnchantmentMeta.Category.ARMOR;
            case "bow" -> cat == EnchantmentMeta.Category.BOW;
            case "trident" -> cat == EnchantmentMeta.Category.TRIDENT;
            case "fishing" -> cat == EnchantmentMeta.Category.FISHING;
            case "curse" -> cat == EnchantmentMeta.Category.CURSE;
            default -> true;
        };
    }

    private int countSelected() {
        int c = 0;
        for (var opt : LibrarianTradeFinder.getConfig().enchantments.values()) {
            if (opt.isEnabled()) c++;
        }
        return c;
    }

    @Override
    public void renderWidget(GuiGraphics context, int mouseX, int mouseY, float delta) {
        this.setSelected(null);
        context.fill(5, 4, this.width + 5, 21, 0xCC1E1E28);
        GrayButtonWidget.drawBorder(context, 5, 4, this.width, 17, 0x55FFFFFF);
        context.renderItem(HEADER_ICON, 7, 4);
        int selected = countSelected();
        Component title = Component.translatable("tradefinderui.enchantments.title");
        String suffix = selected > 0 ? " (" + selected + ")" : "";
        context.drawString(Minecraft.getInstance().font, title.getString() + suffix, 26, 9, selected > 0 ? 0xFF88FF88 : 0xFFFFFFFF);
        super.renderWidget(context, mouseX, mouseY, delta);
    }

    @Override
    protected void renderListBackground(GuiGraphics context) {}
    @Override protected void renderListSeparators(GuiGraphics context) {
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput builder) {
    }

    @Override
    public int getRowWidth() {
        return this.width - 10;
    }

    @Override
    public int getRight() {
        return this.width + 7;
    }

    @Override
    protected int getScrollbarPosition() {
        return this.width + 1;
    }

    @Override
    public int getRowTop(int index) {
        return this.getY() - (int) this.getScrollAmount() + index * this.itemHeight;
    }

    @Override
    public int getRowLeft() {
        return this.getX() + this.width / 2 - this.getRowWidth() / 2 - 1;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (this.searchField != null && this.searchField.isFocused()) {
            if (keyCode == InputConstants.KEY_ESCAPE) {
                this.searchField.setFocused(false);
                return true;
            }
            return this.searchField.keyPressed(keyCode, scanCode, modifiers);
        }
        if (!(keyCode == InputConstants.KEY_BACKSPACE || keyCode == InputConstants.KEY_DELETE || (keyCode >= InputConstants.KEY_0 && keyCode <= InputConstants.KEY_9) || keyCode == InputConstants.KEY_LEFT || keyCode == InputConstants.KEY_RIGHT)) {
            return false;
        }
        for (EnchantmentEntry enchantmentEntry : children()) {
            if (enchantmentEntry.maxPriceField.isFocused()) return enchantmentEntry.maxPriceField.keyPressed(keyCode, scanCode, modifiers);
            if (enchantmentEntry.levelField.isFocused()) return enchantmentEntry.levelField.keyPressed(keyCode, scanCode, modifiers);
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        if (this.searchField != null && this.searchField.isFocused()) return this.searchField.keyReleased(keyCode, scanCode, modifiers);
        if (!(keyCode == InputConstants.KEY_BACKSPACE || keyCode == InputConstants.KEY_DELETE || (keyCode >= InputConstants.KEY_0 && keyCode <= InputConstants.KEY_9) || keyCode == InputConstants.KEY_LEFT || keyCode == InputConstants.KEY_RIGHT)) {
            return false;
        }
        for (EnchantmentEntry enchantmentEntry : this.children()) {
            enchantmentEntry.maxPriceField.keyReleased(keyCode, scanCode, modifiers);
            enchantmentEntry.levelField.keyReleased(keyCode, scanCode, modifiers);
        }
        return super.keyReleased(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (this.searchField != null && this.searchField.isFocused()) return this.searchField.charTyped(chr, modifiers);
        if (!Character.isDefined(chr)) return false;
        if (!Character.isDigit(chr)) return false;
        for (EnchantmentEntry enchantmentEntry : this.children()) {
            if (enchantmentEntry.maxPriceField.isFocused()) return enchantmentEntry.maxPriceField.charTyped(chr, modifiers);
            if (enchantmentEntry.levelField.isFocused()) return enchantmentEntry.levelField.charTyped(chr, modifiers);
        }
        return super.charTyped(chr, modifiers);
    }
}
