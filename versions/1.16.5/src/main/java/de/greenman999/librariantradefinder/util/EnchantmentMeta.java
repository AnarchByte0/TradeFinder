package de.greenman999.librariantradefinder.util;

import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public final class EnchantmentMeta {

    public enum Category {
        UNIVERSAL("tradefinderui.filter.universal", 0xFFFFD700, Items.ENCHANTED_BOOK),
        TOOL("tradefinderui.filter.tool", 0xFF55FF55, Items.NETHERITE_PICKAXE),
        WEAPON("tradefinderui.filter.weapon", 0xFFFF5555, Items.DIAMOND_SWORD),
        ARMOR("tradefinderui.filter.armor", 0xFF55AAFF, Items.DIAMOND_CHESTPLATE),
        BOW("tradefinderui.filter.bow", 0xFFFFAA00, Items.BOW),
        TRIDENT("tradefinderui.filter.trident", 0xFF00DDDD, Items.TRIDENT),
        FISHING("tradefinderui.filter.fishing", 0xFF33BBFF, Items.FISHING_ROD),
        CURSE("tradefinderui.filter.curse", 0xFFAA55FF, Items.WITHER_SKELETON_SKULL),
        OTHER("tradefinderui.filter.other", 0xFFAAAAAA, Items.BOOK);

        public final String translationKey;
        public final int color;
        private final Item iconItem;

        Category(String translationKey, int color, Item iconItem) {
            this.translationKey = translationKey;
            this.color = color;
            this.iconItem = iconItem;
        }

        public Component getDisplayName() {
            return new TranslatableComponent(translationKey);
        }

        public ItemStack getIcon() {
            return new ItemStack(iconItem);
        }
    }

    public static final String[] BUILT_IN_PRESETS = {"mending", "tools", "armor", "sword", "bow", "trident_mace"};

    private static final Set<String> PRESET_MENDING = new HashSet<String>(Collections.singletonList("mending"));
    private static final Set<String> PRESET_TOOLS = new HashSet<String>(Arrays.asList("mending", "unbreaking", "efficiency", "fortune", "silk_touch"));
    private static final Set<String> PRESET_ARMOR = new HashSet<String>(Arrays.asList(
            "protection", "unbreaking", "mending", "feather_falling",
            "thorns", "respiration", "aqua_affinity", "depth_strider"
    ));
    private static final Set<String> PRESET_SWORD = new HashSet<String>(Arrays.asList(
            "sharpness", "looting", "sweeping_edge", "fire_aspect", "unbreaking", "mending"
    ));
    private static final Set<String> PRESET_BOW = new HashSet<String>(Arrays.asList(
            "power", "punch", "flame", "infinity", "unbreaking", "mending"
    ));
    private static final Set<String> PRESET_TRIDENT_MACE = new HashSet<String>(Arrays.asList(
            "loyalty", "impaling", "riptide", "channeling", "density", "breach", "wind_burst"
    ));

    private EnchantmentMeta() {}

    public static String getPathId(Enchantment enchantment) {
        if (enchantment == null) return "";
        ResourceLocation key = Registry.ENCHANTMENT.getKey(enchantment);
        return key == null ? "" : key.getPath().toLowerCase(Locale.ROOT);
    }

    public static Category getCategory(Enchantment enchantment) {
        String id = getPathId(enchantment);
        switch (id) {
            case "mending": case "unbreaking": return Category.UNIVERSAL;
            case "efficiency": case "silk_touch": case "fortune": return Category.TOOL;
            case "sharpness": case "smite": case "bane_of_arthropods": case "knockback":
            case "fire_aspect": case "looting": case "sweeping_edge": case "breach":
            case "density": case "wind_burst":
                return Category.WEAPON;
            case "protection": case "fire_protection": case "blast_protection": case "projectile_protection":
            case "feather_falling": case "thorns": case "respiration": case "aqua_affinity":
            case "depth_strider": case "frost_walker": case "soul_speed": case "swift_sneak":
                return Category.ARMOR;
            case "power": case "punch": case "flame": case "infinity":
            case "multishot": case "piercing": case "quick_charge":
                return Category.BOW;
            case "loyalty": case "riptide": case "channeling": case "impaling": return Category.TRIDENT;
            case "lure": case "luck_of_the_sea": return Category.FISHING;
            case "binding_curse": case "vanishing_curse":
                return Category.CURSE;
            default:
                return Category.OTHER;
        }
    }

    public static int getSortOrder(Enchantment enchantment) {
        int base = getCategory(enchantment).ordinal() * 100;
        String id = getPathId(enchantment);
        int sub = 0;
        switch (id) {
            case "mending": case "efficiency": case "protection": case "power": case "loyalty": case "luck_of_the_sea":
                sub = 0; break;
            case "unbreaking": case "fortune":
                sub = 1; break;
            case "silk_touch":
                sub = 2; break;
            case "breach": case "density": case "wind_burst": case "aqua_affinity": case "respiration": case "multishot": case "piercing": case "quick_charge":
                sub = 10; break;
            case "lunge": case "swift_sneak":
                sub = 20; break;
            case "feather_falling": case "depth_strider": case "frost_walker": case "soul_speed":
                sub = 30; break;
            default:
                sub = 0; break;
        }
        return base + sub;
    }

    public static ItemStack getIcon(Enchantment enchantment) {
        String id = getPathId(enchantment);
        switch (id) {
            case "mending": case "unbreaking": return new ItemStack(Items.ENCHANTED_BOOK);
            case "efficiency": case "silk_touch": case "fortune": return new ItemStack(Items.DIAMOND_PICKAXE);
            case "sharpness": case "smite": case "bane_of_arthropods": case "knockback":
            case "fire_aspect": case "looting": case "sweeping_edge":
                return new ItemStack(Items.DIAMOND_SWORD);
            case "respiration": case "aqua_affinity":
                return new ItemStack(Items.DIAMOND_HELMET);
            case "swift_sneak":
                return new ItemStack(Items.DIAMOND_LEGGINGS);
            case "feather_falling": case "depth_strider": case "frost_walker": case "soul_speed":
                return new ItemStack(Items.DIAMOND_BOOTS);
            case "protection": case "fire_protection": case "blast_protection": case "projectile_protection": case "thorns":
                return new ItemStack(Items.DIAMOND_CHESTPLATE);
            case "power": case "punch": case "flame": case "infinity":
                return new ItemStack(Items.BOW);
            case "multishot": case "piercing": case "quick_charge":
                return new ItemStack(Items.CROSSBOW);
            case "loyalty": case "riptide": case "channeling": case "impaling":
                return new ItemStack(Items.TRIDENT);
            case "lure": case "luck_of_the_sea":
                return new ItemStack(Items.FISHING_ROD);
            case "binding_curse": case "vanishing_curse":
                return new ItemStack(Items.WITHER_SKELETON_SKULL);
            default:
                return new ItemStack(Items.ENCHANTED_BOOK);
        }
    }

    public static boolean isDoublePriceTreasure(Enchantment enchantment) {
        String id = getPathId(enchantment);
        switch (id) {
            case "mending": case "frost_walker": case "binding_curse":
            case "vanishing_curse": case "soul_speed": case "swift_sneak":
                return true;
            default:
                return false;
        }
    }

    public static int getMinEmeraldPrice(Enchantment enchantment, int level) {
        int lvl = Math.max(1, level);
        int base = 2 + 3 * lvl;
        if (isDoublePriceTreasure(enchantment)) base *= 2;
        return Math.max(5, Math.min(64, base));
    }

    public static int getMaxEmeraldPrice(Enchantment enchantment, int level) {
        int lvl = Math.max(1, level);
        int base = 6 + 13 * lvl;
        if (isDoublePriceTreasure(enchantment)) base *= 2;
        return Math.max(5, Math.min(64, base));
    }

    public static Set<String> getBuiltInPresetIds(String presetId) {
        if (presetId == null) return Collections.emptySet();
        switch (presetId) {
            case "mending": return PRESET_MENDING;
            case "tools": return PRESET_TOOLS;
            case "armor": return PRESET_ARMOR;
            case "sword": return PRESET_SWORD;
            case "bow": return PRESET_BOW;
            case "trident_mace": return PRESET_TRIDENT_MACE;
            default: return Collections.emptySet();
        }
    }
}
