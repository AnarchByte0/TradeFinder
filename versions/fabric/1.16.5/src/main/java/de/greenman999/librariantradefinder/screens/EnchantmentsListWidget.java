package de.greenman999.librariantradefinder.screens;

import org.lwjgl.glfw.GLFW;
import com.mojang.blaze3d.vertex.PoseStack;
import de.greenman999.librariantradefinder.LibrarianTradeFinder;
import de.greenman999.librariantradefinder.config.TradeFinderConfig;
import de.greenman999.librariantradefinder.util.EnchantmentMeta;
import de.greenman999.librariantradefinder.util.HudUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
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
        super(client, width, height, top, top + height, itemHeight);
        this.top = top;
        this.setRenderBackground(false);
        this.setRenderTopAndBottom(false);

        rebuildEntries();

        String hint = new TranslatableComponent("tradefinderui.search").getString();
        this.searchField = new EditBox(Minecraft.getInstance().font, 5, 24, Math.max(40, width - 18), 16, new TranslatableComponent("tradefinderui.search"));
        this.searchField.setMaxLength(64);
        this.searchField.setSuggestion(hint);
        this.searchField.setResponder(s -> {
            this.searchField.setSuggestion(s.isEmpty() ? hint : "");
            this.query = s.toLowerCase(Locale.ROOT).trim();
            rebuildEntries();
        });

        this.clearSearchButton = GrayButtonWidget.builder(new net.minecraft.network.chat.TextComponent("×").withStyle(ChatFormatting.GRAY), (buttonWidget) -> {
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
                .tooltip(null)
                .build();

        int rightEdge = width + 5;
        int resetW = 50;
        int minMaxW = 48;
        int filterW = 66;

        this.resetButton = GrayButtonWidget.builder(new TranslatableComponent("tradefinderui.reset"), b -> {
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
                .tooltip(new TranslatableComponent("tradefinderui.reset.tooltip"))
                .build();

        this.minMaxButton = GrayButtonWidget.builder(new TranslatableComponent("tradefinderui.minmax"), b -> {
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
                .tooltip(new TranslatableComponent("tradefinderui.minmax.tooltip"))
                .build();

        this.filterButton = GrayButtonWidget.builder(filterLabel(), b -> {
                    cycleFilter();
                    b.setMessage(filterLabel());
                    if (b instanceof GrayButtonWidget) ((GrayButtonWidget) b).setIcon(filterIcon());
                    rebuildEntries();
                })
                .color(0x55222238)
                .borderColor(0x55AAAAAA)
                .icon(filterIcon())
                .bounds(rightEdge - resetW - 2 - minMaxW - 2 - filterW, 4, filterW, 17)
                .tooltip(new TranslatableComponent("tradefinderui.filter.tooltip"))
                .build();
    }

    private Component filterLabel() {
        switch (filter) {
            case "selected": return new TranslatableComponent("tradefinderui.filter.selected");
            case "tool": return new TranslatableComponent("tradefinderui.filter.tool");
            case "weapon": return new TranslatableComponent("tradefinderui.filter.weapon");
            case "armor": return new TranslatableComponent("tradefinderui.filter.armor");
            case "bow": return new TranslatableComponent("tradefinderui.filter.bow");
            case "trident": return new TranslatableComponent("tradefinderui.filter.trident");
            case "curse": return new TranslatableComponent("tradefinderui.filter.curse");
            case "treasure": return new TranslatableComponent("tradefinderui.filter.treasure");
            default: return new TranslatableComponent("tradefinderui.filter.all");
        }
    }

    private ItemStack filterIcon() {
        switch (filter) {
            case "selected": return new ItemStack(Items.SLIME_BALL);
            case "universal": return EnchantmentMeta.Category.UNIVERSAL.getIcon();
            case "tool": return EnchantmentMeta.Category.TOOL.getIcon();
            case "weapon": return EnchantmentMeta.Category.WEAPON.getIcon();
            case "armor": return EnchantmentMeta.Category.ARMOR.getIcon();
            case "bow": return EnchantmentMeta.Category.BOW.getIcon();
            case "trident": return EnchantmentMeta.Category.TRIDENT.getIcon();
            case "fishing": return EnchantmentMeta.Category.FISHING.getIcon();
            case "curse": return EnchantmentMeta.Category.CURSE.getIcon();
            case "treasure": return new ItemStack(Items.EMERALD);
            default: return new ItemStack(Items.BOOK);
        }
    }

    private void cycleFilter() {
        switch (filter) {
            case "all": filter = "selected"; break;
            case "selected": filter = "universal"; break;
            case "universal": filter = "tool"; break;
            case "tool": filter = "weapon"; break;
            case "weapon": filter = "armor"; break;
            case "armor": filter = "bow"; break;
            case "bow": filter = "trident"; break;
            case "trident": filter = "fishing"; break;
            case "fishing": filter = "curse"; break;
            case "curse": filter = "treasure"; break;
            default: filter = "all"; break;
        }
    }

    public void reloadFromConfig() { rebuildEntries(); }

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
        String name = enchantment.getFullname(enchantment.getMaxLevel()).getString().toLowerCase(Locale.ROOT);
        String id = EnchantmentMeta.getPathId(enchantment);
        String cat = EnchantmentMeta.getCategory(enchantment).getDisplayName().getString().toLowerCase(Locale.ROOT);
        return name.contains(query) || id.contains(query) || cat.contains(query);
    }

    private boolean matchesFilter(Enchantment enchantment) {
        if ("all".equals(filter)) return true;
        if ("selected".equals(filter)) {
            TradeFinderConfig.EnchantmentOption opt = LibrarianTradeFinder.getConfig().enchantments.get(enchantment);
            return opt != null && opt.isEnabled();
        }
        if ("treasure".equals(filter)) return EnchantmentMeta.isDoublePriceTreasure(enchantment);
        EnchantmentMeta.Category cat = EnchantmentMeta.getCategory(enchantment);
        switch (filter) {
            case "universal": return cat == EnchantmentMeta.Category.UNIVERSAL;
            case "tool": return cat == EnchantmentMeta.Category.TOOL;
            case "weapon": return cat == EnchantmentMeta.Category.WEAPON;
            case "armor": return cat == EnchantmentMeta.Category.ARMOR;
            case "bow": return cat == EnchantmentMeta.Category.BOW;
            case "trident": return cat == EnchantmentMeta.Category.TRIDENT;
            case "fishing": return cat == EnchantmentMeta.Category.FISHING;
            case "curse": return cat == EnchantmentMeta.Category.CURSE;
            default: return true;
        }
    }

    private int countSelected() {
        int c = 0;
        for (TradeFinderConfig.EnchantmentOption opt : LibrarianTradeFinder.getConfig().enchantments.values()) {
            if (opt.isEnabled()) c++;
        }
        return c;
    }

    @Override
    public void render(PoseStack context, int mouseX, int mouseY, float delta) {
        this.setSelected(null);
        GuiComponent.fill(context, 5, 4, this.width + 5, 21, 0xCC1E1E28);
        GrayButtonWidget.drawBorder(context, 5, 4, this.width, 17, 0x55FFFFFF);
        Minecraft.getInstance().getItemRenderer().renderAndDecorateItem(HEADER_ICON, 7, 4);
        int selected = countSelected();
        Component title = new TranslatableComponent("tradefinderui.enchantments.title");
        String suffix = selected > 0 ? " (" + selected + ")" : "";
        GuiComponent.drawString(context, Minecraft.getInstance().font, title.getString() + suffix, 26, 9, selected > 0 ? 0xFF88FF88 : 0xFFFFFFFF);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public int getRowWidth() { return this.width - 10; }

    public int getRight() { return this.width + 7; }

    @Override
    protected int getScrollbarPosition() { return this.width + 1; }

    @Override
    public int getRowTop(int index) { return this.y0 - (int) this.getScrollAmount() + index * this.itemHeight; }

    @Override
    public int getRowLeft() { return this.x0 + this.width / 2 - this.getRowWidth() / 2 - 1; }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (this.searchField != null && this.searchField.isFocused()) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                this.searchField.setFocus(false);
                return true;
            }
            return this.searchField.keyPressed(keyCode, scanCode, modifiers);
        }
        if (!(keyCode == GLFW.GLFW_KEY_BACKSPACE || keyCode == GLFW.GLFW_KEY_DELETE || (keyCode >= GLFW.GLFW_KEY_0 && keyCode <= GLFW.GLFW_KEY_9) || keyCode == GLFW.GLFW_KEY_LEFT || keyCode == GLFW.GLFW_KEY_RIGHT)) {
            return false;
        }
        for (EnchantmentEntry entry : children()) {
            if (entry.maxPriceField.isFocused()) return entry.maxPriceField.keyPressed(keyCode, scanCode, modifiers);
            if (entry.levelField.isFocused()) return entry.levelField.keyPressed(keyCode, scanCode, modifiers);
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        if (this.searchField != null && this.searchField.isFocused()) return this.searchField.keyReleased(keyCode, scanCode, modifiers);
        if (!(keyCode == GLFW.GLFW_KEY_BACKSPACE || keyCode == GLFW.GLFW_KEY_DELETE || (keyCode >= GLFW.GLFW_KEY_0 && keyCode <= GLFW.GLFW_KEY_9) || keyCode == GLFW.GLFW_KEY_LEFT || keyCode == GLFW.GLFW_KEY_RIGHT)) {
            return false;
        }
        for (EnchantmentEntry entry : this.children()) {
            entry.maxPriceField.keyReleased(keyCode, scanCode, modifiers);
            entry.levelField.keyReleased(keyCode, scanCode, modifiers);
        }
        return super.keyReleased(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (this.searchField != null && this.searchField.isFocused()) return this.searchField.charTyped(chr, modifiers);
        if (!Character.isDefined(chr) || !Character.isDigit(chr)) return false;
        for (EnchantmentEntry entry : this.children()) {
            if (entry.maxPriceField.isFocused()) return entry.maxPriceField.charTyped(chr, modifiers);
            if (entry.levelField.isFocused()) return entry.levelField.charTyped(chr, modifiers);
        }
        return super.charTyped(chr, modifiers);
    }
}
