package de.greenman999.librariantradefinder.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import de.greenman999.librariantradefinder.LibrarianTradeFinder;
import de.greenman999.librariantradefinder.util.EnchantmentMeta;
import de.greenman999.librariantradefinder.compat.PlatformCompat;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.enchantment.Enchantment;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

public class TradeFinderConfig {
    public static final TradeFinderConfig INSTANCE = new TradeFinderConfig();

    public final Path configFile = PlatformCompat.getConfigDir().resolve("librarian-trade-finder.json");
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public boolean preventAxeBreaking = true;
    public boolean tpToVillager = false;
    public boolean legitMode = true;
    public boolean slowMode = false;
    public boolean playSoundOnFound = true;
    public boolean matchAllSelected = false; // false = any selected match, true = villager must have all selected
    public boolean autoBuy = false;
    public boolean autoDisconnect = false;
    public int actionDelayTicks = 0; // 0..100 ticks delay between actions
    public int maxTries = 0; // 0 = unlimited

    public HashMap<Enchantment, EnchantmentOption> enchantments = new HashMap<>();
    public final HashMap<String, EnchantmentOption> enchantmentsById = new HashMap<>();
    public LinkedHashMap<String, LinkedHashMap<String, EnchantmentOption>> presets = new LinkedHashMap<>();

    private final HashMap<String, EnchantmentOption> enchantmentConfigs = new HashMap<>();

    private static Registry<Enchantment> currentEnchantmentRegistry;

    private static Registry<Enchantment> getEnchantmentRegistry(boolean refresh) {
        Minecraft mc = Minecraft.getInstance();
        if (refresh || currentEnchantmentRegistry == null) {
            if (mc != null && mc.level != null) {
                currentEnchantmentRegistry = mc.level
                        .registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
            } else if (currentEnchantmentRegistry == null) {
                LibrarianTradeFinder.LOGGER.warn("Enchantment registry is unavailable (world not loaded).");
                return null;
            }
        }
        return currentEnchantmentRegistry;
    }

    private static Registry<Enchantment> getEnchantmentRegistry() {
        return getEnchantmentRegistry(false);
    }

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
            json.addProperty("playSoundOnFound", playSoundOnFound);
            json.addProperty("matchAllSelected", matchAllSelected);
            json.addProperty("autoBuy", autoBuy);
            json.addProperty("autoDisconnect", autoDisconnect);
            json.addProperty("actionDelayTicks", Math.max(0, Math.min(100, actionDelayTicks)));
            json.addProperty("maxTries", Math.max(0, maxTries));

            Registry<Enchantment> enchantmentRegistry = getEnchantmentRegistry();
            JsonObject enchantmentsJson = new JsonObject();
            enchantmentConfigs.forEach((resLocation, enchantmentOption) -> {
                JsonObject optJson = enchantmentOption.toJson();
                if (optJson != null) {
                    enchantmentsJson.add(resLocation, optJson);
                }
            });

            if (enchantmentRegistry != null && Minecraft.getInstance().level != null) {
                enchantments.forEach((enchantment, enchantmentOption) -> {
                    JsonObject optJson = enchantmentOption.toJson();
                    if (optJson != null) {
                        enchantmentRegistry.wrapAsHolder(enchantment).unwrapKey()
                                .ifPresent(key -> enchantmentsJson.add(key.identifier().toString(), optJson));
                    }
                });
            }
            json.add("enchantments", enchantmentsJson);

            JsonObject presetsJson = new JsonObject();
            presets.forEach((name, presetMap) -> {
                JsonObject p = new JsonObject();
                presetMap.forEach((key, opt) -> {
                    JsonObject optJson = opt.toJson();
                    if (optJson != null) {
                        p.add(key, optJson);
                    }
                });
                presetsJson.add(name, p);
            });
            json.add("presets", presetsJson);

            Files.writeString(configFile, gson.toJson(json));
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
                Files.writeString(configFile, "{}");
            }
            JsonObject json = gson.fromJson(Files.readString(configFile), JsonObject.class);

            Registry<Enchantment> enchantmentRegistry = getEnchantmentRegistry(true);

            enchantments.clear();
            enchantmentsById.clear();
            enchantmentConfigs.clear();
            presets.clear();

            if (json != null) {
                if (json.has("preventAxeBreaking"))
                    preventAxeBreaking = json.getAsJsonPrimitive("preventAxeBreaking").getAsBoolean();
                if (json.has("tpToVillager"))
                    tpToVillager = json.getAsJsonPrimitive("tpToVillager").getAsBoolean();
                if (json.has("legitMode"))
                    legitMode = json.getAsJsonPrimitive("legitMode").getAsBoolean();
                if (json.has("slowMode"))
                    slowMode = json.getAsJsonPrimitive("slowMode").getAsBoolean();
                if (json.has("actionDelayTicks")) {
                    actionDelayTicks = Math.max(0, Math.min(100, json.getAsJsonPrimitive("actionDelayTicks").getAsInt()));
                    slowMode = actionDelayTicks > 0;
                } else if (slowMode) {
                    actionDelayTicks = 3;
                }
                if (json.has("playSoundOnFound"))
                    playSoundOnFound = json.getAsJsonPrimitive("playSoundOnFound").getAsBoolean();
                if (json.has("matchAllSelected"))
                    matchAllSelected = json.getAsJsonPrimitive("matchAllSelected").getAsBoolean();
                if (json.has("autoBuy"))
                    autoBuy = json.getAsJsonPrimitive("autoBuy").getAsBoolean();
                if (json.has("autoDisconnect"))
                    autoDisconnect = json.getAsJsonPrimitive("autoDisconnect").getAsBoolean();
                if (json.has("maxTries"))
                    maxTries = Math.max(0, json.getAsJsonPrimitive("maxTries").getAsInt());
                if (enchantmentRegistry != null) {
                    if (json.has("enchantments")) {
                        JsonObject enchantmentsJson = json.getAsJsonObject("enchantments");
                        enchantmentsJson.entrySet().forEach(entry -> {
                            EnchantmentOption enchantmentOption = EnchantmentOption.fromJson(entry.getValue().getAsJsonObject());
                            if (enchantmentOption != null) {
                                enchantmentConfigs.put(entry.getKey(), enchantmentOption);
                            }
                        });
                    }
                    if (json.has("presets")) {
                        JsonObject presetsJson = json.getAsJsonObject("presets");
                        presetsJson.entrySet().forEach(entry -> {
                            LinkedHashMap<String, EnchantmentOption> map = new LinkedHashMap<>();
                            JsonObject p = entry.getValue().getAsJsonObject();
                            p.entrySet().forEach(e2 -> {
                                EnchantmentOption opt = EnchantmentOption.fromJson(e2.getValue().getAsJsonObject());
                                if (opt != null) map.put(e2.getKey(), opt);
                            });
                            if (!map.isEmpty()) presets.put(entry.getKey(), map);
                        });
                    }
                }
            }

            if (enchantmentRegistry != null) {
                final TagKey<Enchantment> tradeableTag = TagKey.create(enchantmentRegistry.key(),
                        Identifier.fromNamespaceAndPath("minecraft", "tradeable"));
                for (Enchantment enchantment : enchantmentRegistry) {
                    ResourceKey<Enchantment> enchantmentKey = enchantmentRegistry.getResourceKey(enchantment).orElseThrow();
                    boolean availableAsTrade = enchantmentRegistry.getOrThrow(enchantmentKey).is(tradeableTag);
                    if (!availableAsTrade) continue;
                    String resLocation = enchantmentKey.identifier().toString();
                    EnchantmentOption enchantmentOption =
                            enchantmentConfigs.containsKey(resLocation)
                                    ? enchantmentConfigs.get(resLocation)
                                    : new EnchantmentOption(enchantment, false);
                    enchantments.put(enchantment, enchantmentOption);
                    enchantmentsById.put(resLocation, enchantmentOption);
                }

                sortEnchantmentsMap();
                save();
                LibrarianTradeFinder.LOGGER.info("Config file loaded successfully. Enchantments size: {}", enchantments.size());
            }
        } catch (IOException e) {
            LibrarianTradeFinder.LOGGER.error("Failed to load config file", e);
        }
    }

    public boolean applyPreset(String name) {
        LinkedHashMap<String, EnchantmentOption> preset = presets.get(name);
        if (preset == null) return false;
        Registry<Enchantment> enchantmentRegistry = getEnchantmentRegistry();
        if (enchantmentRegistry == null) return false;
        enchantments.forEach((enchantment, opt) -> {
            String key = enchantmentRegistry.wrapAsHolder(enchantment).unwrapKey()
                    .map(k -> k.identifier().toString()).orElse(null);
            if (key == null) return;
            EnchantmentOption p = preset.get(key);
            if (p != null) {
                opt.setEnabled(p.isEnabled());
                opt.setLevel(p.getLevel());
                opt.setMaxPrice(p.getMaxPrice());
            } else {
                opt.setEnabled(false);
            }
        });
        save();
        return true;
    }

    public void savePreset(String name) {
        Registry<Enchantment> enchantmentRegistry = getEnchantmentRegistry();
        if (enchantmentRegistry == null) return;
        LinkedHashMap<String, EnchantmentOption> preset = new LinkedHashMap<>();
        enchantments.forEach((enchantment, opt) -> enchantmentRegistry.wrapAsHolder(enchantment).unwrapKey()
                .ifPresent(k -> preset.put(k.identifier().toString(),
                        new EnchantmentOption(enchantment, opt.isEnabled(), opt.getLevel(), opt.getMaxPrice()))));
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
        var ids = EnchantmentMeta.getBuiltInPresetIds(presetId);
        if (ids.isEmpty()) return 0;
        int count = 0;
        for (Map.Entry<Enchantment, EnchantmentOption> entry : enchantments.entrySet()) {
            Enchantment ench = entry.getKey();
            EnchantmentOption opt = entry.getValue();
            String path = EnchantmentMeta.getPathId(ench);
            if (ids.contains(path)) {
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
        if (count > 0) {
            save();
        }
        return count;
    }

    public String getEnchantmentId(Holder<Enchantment> holder) {
        if (holder == null) return null;
        var keyOpt = holder.unwrapKey();
        if (keyOpt.isPresent()) {
            return keyOpt.get().identifier().toString();
        }
        return getEnchantmentId(holder.value());
    }

    public String getEnchantmentId(Enchantment enchantment) {
        if (enchantment == null) return null;
        Registry<Enchantment> registry = getEnchantmentRegistry();
        if (registry == null) return null;
        return registry.getResourceKey(enchantment)
                .map(k -> k.identifier().toString())
                .orElse(null);
    }

    public EnchantmentOption findOption(Holder<Enchantment> holder) {
        if (holder == null) return null;
        EnchantmentOption direct = enchantments.get(holder.value());
        if (direct != null) return direct;
        String id = getEnchantmentId(holder);
        if (id != null) {
            return enchantmentsById.get(id);
        }
        return null;
    }

    public boolean matchesEnchantment(Holder<Enchantment> candidate, Enchantment target) {
        if (candidate == null || target == null) return false;
        if (candidate.value() == target) return true;
        String candId = getEnchantmentId(candidate);
        String targetId = getEnchantmentId(target);
        if (candId != null && targetId != null) {
            return candId.equals(targetId);
        }
        return Enchantment.getFullname(candidate, candidate.value().getMaxLevel()).equals(
                Enchantment.getFullname(Holder.direct(target), target.getMaxLevel()));
    }

    private void sortEnchantmentsMap() {
        enchantments = enchantments.entrySet().stream()
                .sorted(Map.Entry.comparingByKey(
                        Comparator.comparingInt((Enchantment e) -> EnchantmentMeta.getSortOrder(e))
                                .thenComparing(enchantment -> Enchantment.getFullname(Holder.direct(enchantment), enchantment.getMaxLevel())
                                        .copy().withStyle(ChatFormatting.WHITE).getString())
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
            Registry<Enchantment> registry = getEnchantmentRegistry();
            if (registry == null || json == null || !json.has("enchantment")) return null;
            Identifier id = Identifier.tryParse(json.getAsJsonPrimitive("enchantment").getAsString());
            if (id == null) return null;
            ResourceKey<Enchantment> enchantmentKey = ResourceKey.create(Registries.ENCHANTMENT, id);
            Enchantment enchantment = registry.getValue(enchantmentKey);
            if (enchantment == null) return null;
            return new EnchantmentOption(enchantment, json.getAsJsonPrimitive("enabled").getAsBoolean(), json.getAsJsonPrimitive("level").getAsInt(), json.getAsJsonPrimitive("maxPrice").getAsInt());
        }

        public JsonObject toJson() {
            Registry<Enchantment> registry = getEnchantmentRegistry();
            if (registry == null) return null;
            var keyOpt = registry.wrapAsHolder(enchantment).unwrapKey();
            if (keyOpt.isEmpty()) return null;
            JsonObject json = new JsonObject();
            json.addProperty("enchantment", keyOpt.get().identifier().toString());
            json.addProperty("enabled", enabled);
            json.addProperty("level", level);
            json.addProperty("maxPrice", maxPrice);
            return json;
        }

        public void setLevel(int level) {
            this.level = level;
        }

        public void setMaxPrice(int maxPrice) {
            this.maxPrice = maxPrice;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public boolean isEnabled() {
            return enabled;
        }

        public int getLevel() {
            return level;
        }

        public int getMaxPrice() {
            return maxPrice;
        }

        public String getName() {
            return Enchantment.getFullname(Holder.direct(enchantment), level).copy().withStyle(ChatFormatting.WHITE).getString();
        }
    }

}
