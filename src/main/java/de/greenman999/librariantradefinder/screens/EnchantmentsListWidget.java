package de.greenman999.librariantradefinder.screens;

import com.mojang.blaze3d.platform.InputConstants;
import de.greenman999.librariantradefinder.LibrarianTradeFinder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.Locale;

public class EnchantmentsListWidget extends AbstractSelectionList<EnchantmentEntry> {

    public GrayButtonWidget resetButton;
    public EditBox searchField;
    public GrayButtonWidget filterButton;
    public int top;
    private String filter = "all";
    private String query = "";

    public EnchantmentsListWidget(Minecraft client, int width, int height, int top, int itemHeight) {
        super(client, width, height, top, itemHeight);
        this.top = top;

        rebuildEntries();

        this.searchField = new EditBox(Minecraft.getInstance().font, 6, 6, width - 60, 14, Component.translatable("tradefinderui.search"));
        this.searchField.setMaxLength(64);
        this.searchField.setHint(Component.translatable("tradefinderui.search").withStyle(s -> s.withColor(0x888888)));
        this.searchField.setResponder(s -> { this.query = s.toLowerCase(Locale.ROOT).trim(); rebuildEntries(); });

        this.filterButton = GrayButtonWidget.builder(filterLabel(), (buttonWidget) -> {
                    cycleFilter();
                    buttonWidget.setMessage(filterLabel());
                    rebuildEntries();
                })
                .color(0x5FC7C0C0)
                .bounds(this.width - 100, 5, 52, 15)
                .tooltip(Tooltip.create(Component.literal("Filter by item/category")))
                .build();

        this.resetButton = GrayButtonWidget.builder(Component.translatable("tradefinderui.reset"), (buttonWidget) -> {
            for(EnchantmentEntry enchantmentEntry : this.children()) {
                        enchantmentEntry.maxPriceField.setValue("64");
                        enchantmentEntry.levelField.setValue(String.valueOf(enchantmentEntry.enchantment.getMaxLevel()));
                        enchantmentEntry.enabled = false;
                    }
            rebuildEntries();
                })
                .color(0x5FC7C0C0)
                .bounds(this.width - 45, 5, 50, 15)
                .tooltip(Tooltip.create(Component.translatable("tradefinderui.reset.tooltip")))
                .build();

    }

    private Component filterLabel() {
        String key = switch (filter) {
            case "weapon" -> "tradefinderui.filter.weapon";
            case "armor" -> "tradefinderui.filter.armor";
            case "tool" -> "tradefinderui.filter.tool";
            case "bow" -> "tradefinderui.filter.bow";
            case "trident" -> "tradefinderui.filter.trident";
            case "curse" -> "tradefinderui.filter.curse";
            case "treasure" -> "tradefinderui.filter.treasure";
            default -> "tradefinderui.filter.all";
        };
        return Component.translatable(key);
    }

    private void cycleFilter() {
        filter = switch (filter) {
            case "all" -> "weapon";
            case "weapon" -> "armor";
            case "armor" -> "tool";
            case "tool" -> "bow";
            case "bow" -> "trident";
            case "trident" -> "curse";
            case "curse" -> "treasure";
            default -> "all";
        };
    }

    public void reloadFromConfig() {
        for (EnchantmentEntry e : this.children()) {
            var opt = LibrarianTradeFinder.getConfig().enchantments.get(e.enchantment);
            if (opt != null) {
                e.enabled = opt.isEnabled();
                e.maxPriceField.setValue(String.valueOf(opt.getMaxPrice()));
                e.levelField.setValue(String.valueOf(opt.getLevel()));
            }
        }
        rebuildEntries();
    }

    public void rebuildEntries() {
        // preserve state from existing entries
        this.clearEntries();
        for(Enchantment enchantment : LibrarianTradeFinder.getConfig().enchantments.keySet()) {
            if (!matchesFilter(enchantment)) continue;
            if (!matchesQuery(enchantment)) continue;
            this.addEntry(new EnchantmentEntry(enchantment));
        }
    }

    private boolean matchesQuery(Enchantment enchantment) {
        if (query.isEmpty()) return true;
        String name = Enchantment.getFullname(net.minecraft.core.Holder.direct(enchantment), enchantment.getMaxLevel()).getString().toLowerCase(Locale.ROOT);
        String id = "";
        try { id = LibrarianTradeFinder.getConfig().enchantments.get(enchantment).enchantment.toString().toLowerCase(Locale.ROOT); } catch (Exception ignored) {}
        // also try registry key
        try {
            var reg = Minecraft.getInstance().level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT);
            id = reg.wrapAsHolder(enchantment).unwrapKey().map(k -> k.identifier().toString().toLowerCase(Locale.ROOT)).orElse(id);
        } catch (Exception ignored) {}
        return name.contains(query) || id.contains(query);
    }

    private boolean matchesFilter(Enchantment enchantment) {
        if ("all".equals(filter)) return true;
        String id = "";
        try {
            var reg = Minecraft.getInstance().level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT);
            id = reg.wrapAsHolder(enchantment).unwrapKey().map(k -> k.identifier().getPath().toLowerCase(Locale.ROOT)).orElse("");
        } catch (Exception ignored) {}
        return switch (filter) {
            case "weapon" -> containsAny(id, "sharpness","smite","bane_of_arthropods","knockback","fire_aspect","looting","sweeping","breach","density","wind_burst");
            case "armor" -> containsAny(id, "protection","fire_protection","blast_protection","projectile_protection","feather_falling","thorns","respiration","aqua_affinity","depth_strider","frost_walker","soul_speed","swift_sneak");
            case "tool" -> containsAny(id, "efficiency","silk_touch","fortune","unbreaking","mending");
            case "bow" -> containsAny(id, "power","punch","flame","infinity","multishot","piercing","quick_charge");
            case "trident" -> containsAny(id, "loyalty","riptide","channeling","impaling","lure","luck_of_the_sea");
            case "curse" -> containsAny(id, "binding_curse","vanishing_curse");
            case "treasure" -> containsAny(id, "mending","frost_walker","soul_speed","swift_sneak","wind_burst");
            default -> true;
        };
    }

    private static boolean containsAny(String id, String... parts) {
        for (String p : parts) if (id.equals(p)) return true;
        return false;
    }

    @Override
    protected void extractListBackground(GuiGraphicsExtractor context) {
        this.setSelected(null);
        context.fill(5, 5, this.width + 5, 20, 0xAFC7C0C0);
        context.text(Minecraft.getInstance().font, Component.translatable("tradefinderui.enchantments.title"), 9, 24, 0xFFFFFFFF);
    }

    @Override
    protected void extractListSeparators(GuiGraphicsExtractor context) {
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput builder) {

    }

    @Override
    public int getRowWidth() {
        return this.width - 12;
    }

    @Override
    public int getRight() {
        return this.width + 7;
    }

    @Override
    protected int scrollBarX() {
        return this.width;
    }

    @Override
    public int getRowTop(int index) {
        return this.getY() - (int)this.scrollAmount() + index * this.defaultEntryHeight;
    }

    @Override
    public int getRowLeft() {
        return this.getX() + this.width / 2 - this.getRowWidth() / 2 - 1;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
        if (this.searchField != null && this.searchField.mouseClicked(click, doubled)) {
            this.searchField.setFocused(true);
            return true;
        }
        if (this.filterButton != null) this.filterButton.mouseClicked(click, doubled);
        resetButton.mouseClicked(click, doubled);
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean keyPressed(KeyEvent input) {
        if (this.searchField != null && this.searchField.isFocused()) {
            if (input.input() == InputConstants.KEY_ESCAPE) {
                this.searchField.setFocused(false);
                return true;
            }
            return this.searchField.keyPressed(input);
        }
        int keyCode = input.input();
        if(!(keyCode == InputConstants.KEY_BACKSPACE || (keyCode >= InputConstants.KEY_0 && keyCode <= InputConstants.KEY_9) || keyCode == InputConstants.KEY_LEFT || keyCode == InputConstants.KEY_RIGHT)) return false;
        for(EnchantmentEntry enchantmentEntry : children()) {
            if(enchantmentEntry.maxPriceField.isFocused()) return enchantmentEntry.maxPriceField.keyPressed(input);
            if(enchantmentEntry.levelField.isFocused()) return enchantmentEntry.levelField.keyPressed(input);
        }
        return super.keyPressed(input);
    }

    @Override
    public boolean keyReleased(KeyEvent input) {
        if (this.searchField != null && this.searchField.isFocused()) return this.searchField.keyReleased(input);
        int keyCode = input.input();
        if(!(keyCode == InputConstants.KEY_BACKSPACE || (keyCode >= InputConstants.KEY_0 && keyCode <= InputConstants.KEY_9) || keyCode == InputConstants.KEY_LEFT || keyCode == InputConstants.KEY_RIGHT)) return false;
        for (EnchantmentEntry enchantmentEntry : this.children()) {
            enchantmentEntry.maxPriceField.keyReleased(input);
            enchantmentEntry.levelField.keyReleased(input);
        }
        return super.keyReleased(input);
    }

    @Override
    public boolean charTyped(CharacterEvent input) {
        if (this.searchField != null && this.searchField.isFocused()) return this.searchField.charTyped(input);
        if(!input.isAllowedChatCharacter()) return false;
        for (EnchantmentEntry enchantmentEntry : this.children()) {
            enchantmentEntry.maxPriceField.charTyped(input);
            enchantmentEntry.levelField.charTyped(input);
        }
        return super.charTyped(input);
    }
}