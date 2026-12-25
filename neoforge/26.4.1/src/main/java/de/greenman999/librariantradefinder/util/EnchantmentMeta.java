package de.greenman999.librariantradefinder.util;

import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.Collections;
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
        private final net.minecraft.world.item.Item iconItem;

        Category(String translationKey, int color, net.minecraft.world.item.Item iconItem) {
            this.translationKey = translationKey;
            this.color = color;
            this.iconItem = iconItem;
        }

        public Component getDisplayName() {
            return Component.translatable(translationKey);
        }

        public ItemStack getIcon() {
            return new ItemStack(iconItem);
        }
    }

    public static final String[] BUILT_IN_PRESETS = {"mending", "tools", "armor", "sword", "bow", "trident_mace"};

    private static final Set<String> PRESET_MENDING = Set.of("mending");
    private static final Set<String> PRESET_TOOLS = Set.of("mending", "unbreaking", "efficiency", "fortune", "silk_touch");
    private static final Set<String> PRESET_ARMOR = Set.of(
            "protection", "unbreaking", "mending", "feather_falling",
            "thorns", "respiration", "aqua_affinity", "depth_strider"
    );
    private static final Set<String> PRESET_SWORD = Set.of(
            "sharpness", "looting", "sweeping_edge", "fire_aspect", "unbreaking", "mending"
    );
    private static final Set<String> PRESET_BOW = Set.of(
            "power", "punch", "flame", "infinity", "unbreaking", "mending"
    );
    private static final Set<String> PRESET_TRIDENT_MACE = Set.of(
            "loyalty", "impaling", "riptide", "channeling", "density", "breach", "wind_burst", "lunge"
    );

    private EnchantmentMeta() {}

    public static String getPathId(Enchantment enchantment) {
        if (enchantment == null) return "";
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.level == null) return "";
        try {
            var reg = mc.level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
            return reg.wrapAsHolder(enchantment).unwrapKey()
                    .map(k -> k.identifier().getPath().toLowerCase(Locale.ROOT))
                    .orElse("");
        } catch (Exception ignored) {
            return "";
        }
    }

    public static Category getCategory(Enchantment enchantment) {
        String id = getPathId(enchantment);
        return switch (id) {
            case "mending", "unbreaking" -> Category.UNIVERSAL;
            case "efficiency", "silk_touch", "fortune" -> Category.TOOL;
            case "sharpness", "smite", "bane_of_arthropods", "knockback", "fire_aspect",
                 "looting", "sweeping_edge", "breach", "density", "wind_burst", "lunge" -> Category.WEAPON;
            case "protection", "fire_protection", "blast_protection", "projectile_protection",
                 "feather_falling", "thorns", "respiration", "aqua_affinity",
                 "depth_strider", "frost_walker", "soul_speed", "swift_sneak" -> Category.ARMOR;
            case "power", "punch", "flame", "infinity", "multishot", "piercing", "quick_charge" -> Category.BOW;
            case "loyalty", "riptide", "channeling", "impaling" -> Category.TRIDENT;
            case "lure", "luck_of_the_sea" -> Category.FISHING;
            case "binding_curse", "vanishing_curse" -> Category.CURSE;
            default -> Category.OTHER;
        };
    }

    public static int getSortOrder(Enchantment enchantment) {
        int base = getCategory(enchantment).ordinal() * 100;
        String id = getPathId(enchantment);
        int sub = switch (id) {
            case "mending", "efficiency", "protection", "power", "loyalty", "luck_of_the_sea" -> 0;
            case "unbreaking", "fortune" -> 1;
            case "silk_touch" -> 2;
            case "breach", "density", "wind_burst" -> 10;
            case "lunge" -> 20;
            case "aqua_affinity", "respiration" -> 10;
            case "swift_sneak" -> 20;
            case "feather_falling", "depth_strider", "frost_walker", "soul_speed" -> 30;
            case "multishot", "piercing", "quick_charge" -> 10;
            default -> 0;
        };
        return base + sub;
    }

    public static ItemStack getIcon(Enchantment enchantment) {
        String id = getPathId(enchantment);
        return switch (id) {
            case "mending", "unbreaking" -> new ItemStack(Items.ENCHANTED_BOOK);
            case "efficiency", "silk_touch", "fortune" -> new ItemStack(Items.DIAMOND_PICKAXE);
            case "sharpness", "smite", "bane_of_arthropods", "knockback",
                 "fire_aspect", "looting", "sweeping_edge" -> new ItemStack(Items.DIAMOND_SWORD);
            case "breach", "density", "wind_burst" -> new ItemStack(Items.MACE);
            case "lunge" -> new ItemStack(Items.DIAMOND_SPEAR);
            case "respiration", "aqua_affinity" -> new ItemStack(Items.DIAMOND_HELMET);
            case "swift_sneak" -> new ItemStack(Items.DIAMOND_LEGGINGS);
            case "feather_falling", "depth_strider", "frost_walker", "soul_speed" -> new ItemStack(Items.DIAMOND_BOOTS);
            case "protection", "fire_protection", "blast_protection", "projectile_protection", "thorns" ->
                    new ItemStack(Items.DIAMOND_CHESTPLATE);
            case "power", "punch", "flame", "infinity" -> new ItemStack(Items.BOW);
            case "multishot", "piercing", "quick_charge" -> new ItemStack(Items.CROSSBOW);
            case "loyalty", "riptide", "channeling", "impaling" -> new ItemStack(Items.TRIDENT);
            case "lure", "luck_of_the_sea" -> new ItemStack(Items.FISHING_ROD);
            case "binding_curse", "vanishing_curse" -> new ItemStack(Items.WITHER_SKELETON_SKULL);
            default -> new ItemStack(Items.ENCHANTED_BOOK);
        };
    }

    public static boolean isDoublePriceTreasure(Enchantment enchantment) {
        String id = getPathId(enchantment);
        return switch (id) {
            case "mending", "frost_walker", "binding_curse", "vanishing_curse", "soul_speed", "swift_sneak" -> true;
            default -> false;
        };
    }

    public static int getMinEmeraldPrice(Enchantment enchantment, int level) {
        int lvl = Math.max(1, level);
        int base = 2 + 3 * lvl;
        if (isDoublePriceTreasure(enchantment)) {
            base *= 2;
        }
        return Math.clamp(base, 5, 64);
    }

    public static int getMaxEmeraldPrice(Enchantment enchantment, int level) {
        int lvl = Math.max(1, level);
        int base = 6 + 13 * lvl;
        if (isDoublePriceTreasure(enchantment)) {
            base *= 2;
        }
        return Math.clamp(base, 5, 64);
    }

    public static Set<String> getBuiltInPresetIds(String presetId) {
        if (presetId == null) return Collections.emptySet();
        return switch (presetId) {
            case "mending" -> PRESET_MENDING;
            case "tools" -> PRESET_TOOLS;
            case "armor" -> PRESET_ARMOR;
            case "sword" -> PRESET_SWORD;
            case "bow" -> PRESET_BOW;
            case "trident_mace" -> PRESET_TRIDENT_MACE;
            default -> Collections.emptySet();
        };
    }
}
