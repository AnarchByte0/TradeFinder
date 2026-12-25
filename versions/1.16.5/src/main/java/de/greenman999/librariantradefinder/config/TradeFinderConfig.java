package de.greenman999.librariantradefinder.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import de.greenman999.librariantradefinder.LibrarianTradeFinder;
import de.greenman999.librariantradefinder.util.EnchantmentMeta;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.enchantment.Enchantment;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class TradeFinderConfig {
    public static final TradeFinderConfig INSTANCE = new TradeFinderConfig();

    public final Path configFile = FabricLoader.getInstance().getConfigDir().resolve("librarian-trade-finder.json");
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public boolean preventAxeBreaking = true;
    public boolean tpToVillager = false;
    public boolean legitMode = true;
    public boolean slowMode = false;
    public boolean playSoundOnFound = true;
    public boolean matchAllSelected = false;
    public boolean autoBuy = false;
    public boolean autoDisconnect = false;
    public int actionDelayTicks = 0;
    public int maxTries = 0;

    public HashMap<Enchantment, EnchantmentOption> enchantments = new HashMap<Enchantment, EnchantmentOption>();
    public final HashMap<String, EnchantmentOption> enchantmentsById = new HashMap<String, EnchantmentOption>();
    public LinkedHashMap<String, LinkedHashMap<String, EnchantmentOption>> presets = new LinkedHashMap<String, LinkedHashMap<String, EnchantmentOption>>();

    private final HashMap<String, EnchantmentOption> enchantmentConfigs = new HashMap<String, EnchantmentOption>();

    public void save() {
        try {
            if (configFile.getParent() != null) {
                Files.createDirectories(configFile.getParent());
            }
            Files.deleteIfExists(configFile);

            JsonObject json = new JsonObject();
            json.addProperty("configVersion", 2);
            json.addProperty("preventAxeBreaking", preventAxeBreaking);
            json.addProperty("tpToVillager", tpToVillager);
            json.addProperty("legitMode", legitMode);
            json.addProperty("slowMode", actionDelayTicks > 0);
            json.addProperty("autoBuy", autoBuy);
            json.addProperty("autoDisconnect", autoDisconnect);
            json.addProperty("actionDelayTicks", Math.max(0, Math.min(100, actionDelayTicks)));
            json.addProperty("playSoundOnFound", playSoundOnFound);
            json.addProperty("matchAllSelected", matchAllSelected);
            json.addProperty("maxTries", Math.max(0, maxTries));

            JsonObject enchantmentsJson = new JsonObject();
            enchantmentConfigs.forEach((resLocation, opt) -> {
                JsonObject optJson = opt.toJson();
                if (optJson != null) enchantmentsJson.add(resLocation, optJson);
            });
            enchantments.forEach((enchantment, opt) -> {
                JsonObject optJson = opt.toJson();
                if (optJson != null) {
                    Optional<ResourceKey<Enchantment>> key = Registry.ENCHANTMENT.getResourceKey(enchantment);
                    key.ifPresent(k -> enchantmentsJson.add(k.location().toString(), optJson));
                }
            });
            json.add("enchantments", enchantmentsJson);

            JsonObject presetsJson = new JsonObject();
            presets.forEach((name, presetMap) -> {
                JsonObject p = new JsonObject();
                presetMap.forEach((key, opt) -> {
                    JsonObject optJson = opt.toJson();
                    if (optJson != null) p.add(key, optJson);
                });
                presetsJson.add(name, p);
            });
            json.add("presets", presetsJson);

            Files.write(configFile, gson.toJson(json).getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            LibrarianTradeFinder.LOGGER.error("Failed to save config file", e);
        }
    }

    public void load() {
        try {
            if (configFile.getParent() != null) {
                Files.createDirectories(configFile.getParent());
            }
            if (!Files.exists(configFile)) {
                Files.createFile(configFile);
                Files.write(configFile, "{}".getBytes(StandardCharsets.UTF_8));
            }
            String raw = new String(Files.readAllBytes(configFile), StandardCharsets.UTF_8);
            JsonObject json = gson.fromJson(raw, JsonObject.class);

            enchantments.clear();
            enchantmentsById.clear();
            enchantmentConfigs.clear();
            presets.clear();

            if (json != null) {
                if (json.has("preventAxeBreaking")) preventAxeBreaking = json.getAsJsonPrimitive("preventAxeBreaking").getAsBoolean();
                if (json.has("tpToVillager")) tpToVillager = json.getAsJsonPrimitive("tpToVillager").getAsBoolean();
                if (json.has("legitMode")) legitMode = json.getAsJsonPrimitive("legitMode").getAsBoolean();
                if (json.has("slowMode")) slowMode = json.getAsJsonPrimitive("slowMode").getAsBoolean();
                if (json.has("playSoundOnFound")) playSoundOnFound = json.getAsJsonPrimitive("playSoundOnFound").getAsBoolean();
                if (json.has("matchAllSelected")) matchAllSelected = json.getAsJsonPrimitive("matchAllSelected").getAsBoolean();
                if (json.has("actionDelayTicks")) { actionDelayTicks = Math.max(0, Math.min(100, json.getAsJsonPrimitive("actionDelayTicks").getAsInt())); slowMode = actionDelayTicks > 0; } else if (slowMode) { actionDelayTicks = 3; }
                if (json.has("autoBuy")) autoBuy = json.getAsJsonPrimitive("autoBuy").getAsBoolean();
                if (json.has("autoDisconnect")) autoDisconnect = json.getAsJsonPrimitive("autoDisconnect").getAsBoolean();
                if (json.has("maxTries")) maxTries = Math.max(0, json.getAsJsonPrimitive("maxTries").getAsInt());
                if (json.has("enchantments")) {
                    JsonObject enchantmentsJson = json.getAsJsonObject("enchantments");
                    for (Map.Entry<String, JsonElement> entry : enchantmentsJson.entrySet()) {
                        EnchantmentOption opt = EnchantmentOption.fromJson(entry.getValue().getAsJsonObject());
                        if (opt != null) enchantmentConfigs.put(entry.getKey(), opt);
                    }
                }
                if (json.has("presets")) {
                    JsonObject presetsJson = json.getAsJsonObject("presets");
                    for (Map.Entry<String, JsonElement> entry : presetsJson.entrySet()) {
                        LinkedHashMap<String, EnchantmentOption> map = new LinkedHashMap<String, EnchantmentOption>();
                        JsonObject p = entry.getValue().getAsJsonObject();
                        for (Map.Entry<String, JsonElement> e2 : p.entrySet()) {
                            EnchantmentOption opt = EnchantmentOption.fromJson(e2.getValue().getAsJsonObject());
                            if (opt != null) map.put(e2.getKey(), opt);
                        }
                        if (!map.isEmpty()) presets.put(entry.getKey(), map);
                    }
                }
            }

            for (Enchantment enchantment : Registry.ENCHANTMENT) {
                if (!enchantment.isTradeable()) continue;
                Optional<ResourceKey<Enchantment>> keyOpt = Registry.ENCHANTMENT.getResourceKey(enchantment);
                if (!keyOpt.isPresent()) continue;
                String resLocation = keyOpt.get().location().toString();
                EnchantmentOption opt = enchantmentConfigs.containsKey(resLocation)
                        ? enchantmentConfigs.get(resLocation)
                        : new EnchantmentOption(enchantment, false);
                enchantments.put(enchantment, opt);
            }

            sortEnchantmentsMap();
            save();
            LibrarianTradeFinder.LOGGER.info("Config file loaded successfully. Enchantments size: {}", enchantments.size());
        } catch (IOException e) {
            LibrarianTradeFinder.LOGGER.error("Failed to load config file", e);
        }
    }

    public boolean applyPreset(String name) {
        LinkedHashMap<String, EnchantmentOption> preset = presets.get(name);
        if (preset == null) return false;
        for (Map.Entry<Enchantment, EnchantmentOption> entry : enchantments.entrySet()) {
            Optional<ResourceKey<Enchantment>> keyOpt = Registry.ENCHANTMENT.getResourceKey(entry.getKey());
            if (!keyOpt.isPresent()) continue;
            EnchantmentOption p = preset.get(keyOpt.get().location().toString());
            if (p != null) {
                entry.getValue().setEnabled(p.isEnabled());
                entry.getValue().setLevel(p.getLevel());
                entry.getValue().setMaxPrice(p.getMaxPrice());
            } else {
                entry.getValue().setEnabled(false);
            }
        }
        save();
        return true;
    }

    public void savePreset(String name) {
        LinkedHashMap<String, EnchantmentOption> preset = new LinkedHashMap<String, EnchantmentOption>();
        for (Map.Entry<Enchantment, EnchantmentOption> entry : enchantments.entrySet()) {
            Optional<ResourceKey<Enchantment>> keyOpt = Registry.ENCHANTMENT.getResourceKey(entry.getKey());
            if (keyOpt.isPresent()) {
                EnchantmentOption opt = entry.getValue();
                preset.put(keyOpt.get().location().toString(),
                        new EnchantmentOption(entry.getKey(), opt.isEnabled(), opt.getLevel(), opt.getMaxPrice()));
            }
        }
        presets.put(name, preset);
        save();
    }

    public boolean deletePreset(String name) {
        if (presets.remove(name) != null) {
            save();
            return true;
        }
        return false;
    }

    public int applyBuiltInPreset(String presetId) {
        Set<String> ids = EnchantmentMeta.getBuiltInPresetIds(presetId);
        if (ids.isEmpty()) return 0;
        int count = 0;
        for (Map.Entry<Enchantment, EnchantmentOption> entry : enchantments.entrySet()) {
            Enchantment ench = entry.getKey();
            EnchantmentOption opt = entry.getValue();
            if (ids.contains(EnchantmentMeta.getPathId(ench))) {
                int maxLvl = ench.getMaxLevel();
                opt.setEnabled(true);
                opt.setLevel(maxLvl);
                opt.setMaxPrice(EnchantmentMeta.getMinEmeraldPrice(ench, maxLvl));
                count++;
            } else {
                opt.setEnabled(false);
            }
        }
        save();
        return count;
    }

    public int applyMinPriceMaxLevelToSelected() {
        int count = 0;
        for (Map.Entry<Enchantment, EnchantmentOption> entry : enchantments.entrySet()) {
            EnchantmentOption opt = entry.getValue();
            if (!opt.isEnabled()) continue;
            Enchantment ench = entry.getKey();
            int maxLvl = ench.getMaxLevel();
            opt.setLevel(maxLvl);
            opt.setMaxPrice(EnchantmentMeta.getMinEmeraldPrice(ench, maxLvl));
            count++;
        }
        if (count > 0) save();
        return count;
    }

    public String getEnchantmentId(Enchantment enchantment) {
        if (enchantment == null) return null;
        return Registry.ENCHANTMENT.getResourceKey(enchantment)
                .map(k -> k.location().toString())
                .orElse(null);
    }

    public EnchantmentOption findOptionByEnchantment(Enchantment enchantment) {
        if (enchantment == null) return null;
        EnchantmentOption direct = enchantments.get(enchantment);
        if (direct != null) return direct;
        String id = getEnchantmentId(enchantment);
        return id != null ? enchantmentsById.get(id) : null;
    }

    public boolean matchesEnchantment(Enchantment candidate, Enchantment target) {
        if (candidate == null || target == null) return false;
        if (candidate == target) return true;
        String candId = getEnchantmentId(candidate);
        String targetId = getEnchantmentId(target);
        if (candId != null && targetId != null) return candId.equals(targetId);
        return candidate.getFullname(candidate.getMaxLevel()).equals(target.getFullname(target.getMaxLevel()));
    }

    private void sortEnchantmentsMap() {
        enchantments = enchantments.entrySet().stream()
                .sorted(Map.Entry.comparingByKey(
                        Comparator.comparingInt((Enchantment e) -> EnchantmentMeta.getSortOrder(e))
                                .thenComparing(e -> e.getFullname(e.getMaxLevel()).copy().withStyle(ChatFormatting.WHITE).getString())
                ))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (e1, e2) -> e1, LinkedHashMap::new));
    }

    public static class EnchantmentOption {
        public Enchantment enchantment;
        public boolean enabled;
        public int level;
        public int maxPrice;

        EnchantmentOption(Enchantment enchantment, boolean enabled, int level, int maxPrice) {
            this.enchantment = enchantment;
            this.enabled = enabled;
            this.level = level;
            this.maxPrice = maxPrice;
        }

        public EnchantmentOption(Enchantment enchantment, boolean enabled) {
            this(enchantment, enabled, enchantment.getMaxLevel(), 64);
        }

        public static EnchantmentOption fromJson(JsonObject json) {
            if (json == null || !json.has("enchantment")) return null;
            ResourceLocation id = ResourceLocation.tryParse(json.getAsJsonPrimitive("enchantment").getAsString());
            if (id == null) return null;
            Enchantment enchantment = Registry.ENCHANTMENT.get(id);
            if (enchantment == null) return null;
            return new EnchantmentOption(
                    enchantment,
                    json.getAsJsonPrimitive("enabled").getAsBoolean(),
                    json.getAsJsonPrimitive("level").getAsInt(),
                    json.getAsJsonPrimitive("maxPrice").getAsInt()
            );
        }

        public JsonObject toJson() {
            Optional<ResourceKey<Enchantment>> keyOpt = Registry.ENCHANTMENT.getResourceKey(enchantment);
            if (!keyOpt.isPresent()) return null;
            JsonObject json = new JsonObject();
            json.addProperty("enchantment", keyOpt.get().location().toString());
            json.addProperty("enabled", enabled);
            json.addProperty("level", level);
            json.addProperty("maxPrice", maxPrice);
            return json;
        }

        public void setLevel(int level) { this.level = level; }
        public void setMaxPrice(int maxPrice) { this.maxPrice = maxPrice; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
        public boolean isEnabled() { return enabled; }
        public int getLevel() { return level; }
        public int getMaxPrice() { return maxPrice; }
        public String getName() {
            return enchantment.getFullname(level).copy().withStyle(ChatFormatting.WHITE).getString();
        }
    }
}
