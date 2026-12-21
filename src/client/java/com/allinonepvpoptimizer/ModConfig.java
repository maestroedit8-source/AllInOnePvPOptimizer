package com.allinonepvpoptimizer;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;

/** Built-in Gson configuration; no external configuration library is required. */
public final class ModConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final List<String> TOGGLE_KEYS = List.of(
            "crystalOptimizer", "anchorOptimizer", "totemOptimizer", "pearlOptimizer",
            "pearlCooldownCalculation", "potionNameCalculation",
            "blockFastPlace", "xpBottleFastUse", "swingDelayOptimizer",
            "noAtmosphericFog", "noWaterFog", "noLavaFog", "noBlindnessFog", "noDarknessFog",
            "suppressCritParticles", "suppressEnchantedHitParticles", "suppressExplosionSmoke",
            "consumableOptimizer", "potOptimizer", "shieldOptimizer", "crossbowOptimizer",
            "entityCulling", "xpClumps", "hideFallingBlocks",
            "noHurtCam", "hideWeather", "fastXp", "elytraSwap",
            "obsidianQuickSelect", "sprintModeHotkey",
            "maceOptimizer", "spearOptimizer", "windChargeOptimizer", "fireworkOptimizer",
            "preventGroundBlockPlacementWhileGliding", "resourcePackOptimizer", "inventoryOptimizer", "cartOptimizer");
    private static final List<String> UI_THEMES = List.of("Holiday", "Crimson", "Emerald", "Clean Dark");
    private static final List<String> COMMAND_TOGGLE_KEYS;

    static {
        List<String> suggestions = new ArrayList<>(TOGGLE_KEYS);
        suggestions.add("crossbow");
        COMMAND_TOGGLE_KEYS = List.copyOf(suggestions);
    }

    private static JsonObject persisted = new JsonObject();
    private static Path configPath;
    private static String uiTheme = "Holiday";

    private ModConfig() {
    }

    public static synchronized void load() {
        configPath = FabricLoader.getInstance().getConfigDir().resolve("allinonepvpoptimizer.json");
        persisted = new JsonObject();
        try {
            Files.createDirectories(configPath.getParent());
            if (Files.exists(configPath)) {
                JsonElement root = JsonParser.parseString(Files.readString(configPath));
                if (root.isJsonObject()) {
                    persisted = root.getAsJsonObject();
                }
            }
        } catch (IOException | RuntimeException exception) {
            System.err.println("[AllInOnePvPOptimizer] Could not read config; using defaults: " + exception.getMessage());
            persisted = new JsonObject();
        }

        setLoaded("crystalOptimizer", readBoolean("crystalOptimizer", "crystal_visual_prediction", true));
        setLoaded("anchorOptimizer", readBoolean("anchorOptimizer", "anchor_prediction", true));
        boolean legacyTotem = readBoolean("reduce_totem_particles", null, true)
                || readBoolean("reduce_totem_pop_overlay", null, true);
        setLoaded("totemOptimizer", readBoolean("totemOptimizer", null, legacyTotem));
        setLoaded("pearlOptimizer", readBoolean("pearlOptimizer", "ender_pearl_optimizer_enabled", true));
        setLoaded("pearlCooldownCalculation", readBoolean("pearlCooldownCalculation", null, false));
        setLoaded("potionNameCalculation", readBoolean("potionNameCalculation", null, false));
        setLoaded("blockFastPlace", readBoolean("blockFastPlace", null, true));
        setLoaded("xpBottleFastUse", readBoolean("xpBottleFastUse", null, true));
        setLoaded("swingDelayOptimizer", readBoolean("swingDelayOptimizer", null, true));
        setLoaded("noAtmosphericFog", readBoolean("noAtmosphericFog", null, false));
        setLoaded("noWaterFog", readBoolean("noWaterFog", null, false));
        setLoaded("noLavaFog", readBoolean("noLavaFog", null, false));
        setLoaded("noBlindnessFog", readBoolean("noBlindnessFog", null, false));
        setLoaded("noDarknessFog", readBoolean("noDarknessFog", null, false));
        setLoaded("suppressCritParticles", readBoolean("suppressCritParticles", null, false));
        setLoaded("suppressEnchantedHitParticles", readBoolean("suppressEnchantedHitParticles", null, false));
        setLoaded("suppressExplosionSmoke", readBoolean("suppressExplosionSmoke", null, false));
        setLoaded("consumableOptimizer", readBoolean("consumableOptimizer", "consumable_optimizer_enabled", true));
        setLoaded("potOptimizer", readBoolean("potOptimizer", null, true));
        setLoaded("shieldOptimizer", readBoolean("shieldOptimizer", null, true));
        setLoaded("crossbowOptimizer", readBoolean("crossbowOptimizer", null, true));
        setLoaded("entityCulling", readBoolean("entityCulling", "entity_culling_enabled", true));
        setLoaded("xpClumps", readBoolean("xpClumps", "xp_clumps_enabled", true));
        setLoaded("hideFallingBlocks", readBoolean("hideFallingBlocks", "hide_falling_blocks", false));
        setLoaded("noHurtCam", readBoolean("noHurtCam", "no_hurt_cam", false));
        setLoaded("hideWeather", readBoolean("hideWeather", "hide_weather", false));
        setLoaded("fastXp", readBoolean("fastXp", "fast_xp_enabled", true));
        setLoaded("elytraSwap", readBoolean("elytraSwap", "elytra_swap_enabled", true));
        setLoaded("obsidianQuickSelect", readBoolean("obsidianQuickSelect", "obsidian_quick_select_enabled", true));
        setLoaded("sprintModeHotkey", readBoolean("sprintModeHotkey", "sprint_mode_hotkey_enabled", true));
        setLoaded("maceOptimizer", readBoolean("maceOptimizer", null, true));
        setLoaded("spearOptimizer", readBoolean("spearOptimizer", null, true));
        setLoaded("windChargeOptimizer", readBoolean("windChargeOptimizer", null, true));
        setLoaded("fireworkOptimizer", readBoolean("fireworkOptimizer", null, true));
        setLoaded("preventGroundBlockPlacementWhileGliding", readBoolean("preventGroundBlockPlacementWhileGliding", null, true));
        setLoaded("resourcePackOptimizer", readBoolean("resourcePackOptimizer", null, true));
        setLoaded("inventoryOptimizer", readBoolean("inventoryOptimizer", null, true));
        setLoaded("cartOptimizer", readBoolean("cartOptimizer", null, true));
        uiTheme = normalizeUiTheme(readString("uiTheme", "Holiday"));
        AllInOnePvPOptimizerClient.setEnchantmentGlintPercent(readInt("enchantGlintPercent", "enchant_glint_percent", 100));
        AllInOnePvPOptimizerClient.setPredictionWindowMsFromConfig(readInt("prediction_window_ms", null, 550));
        save();
    }

    private static boolean readBoolean(String key, String legacyKey, boolean fallback) {
        JsonElement value = persisted.get(key);
        if (value == null && legacyKey != null) {
            value = persisted.get(legacyKey);
        }
        try {
            return value == null ? fallback : value.getAsBoolean();
        } catch (RuntimeException ignored) {
            return fallback;
        }
    }

    private static int readInt(String key, String legacyKey, int fallback) {
        JsonElement value = persisted.get(key);
        if (value == null && legacyKey != null) {
            value = persisted.get(legacyKey);
        }
        try {
            return value == null ? fallback : value.getAsInt();
        } catch (RuntimeException ignored) {
            return fallback;
        }
    }

    private static String readString(String key, String fallback) {
        JsonElement value = persisted.get(key);
        try {
            return value == null ? fallback : value.getAsString();
        } catch (RuntimeException ignored) {
            return fallback;
        }
    }

    private static void setLoaded(String key, boolean value) {
        AllInOnePvPOptimizerClient.setModuleEnabled(key, value);
    }

    public static synchronized void save() {
        if (configPath == null) {
            configPath = FabricLoader.getInstance().getConfigDir().resolve("allinonepvpoptimizer.json");
        }
        try {
            Files.createDirectories(configPath.getParent());
            for (String key : TOGGLE_KEYS) {
                persisted.addProperty(key, AllInOnePvPOptimizerClient.isModuleEnabled(key));
            }
            persisted.addProperty("enchantGlintPercent", AllInOnePvPOptimizerClient.getEnchantmentGlintPercent());
            persisted.addProperty("prediction_window_ms", AllInOnePvPOptimizerClient.getPredictionWindowMs());
            persisted.addProperty("uiTheme", uiTheme);

            // Maintain legacy key names so earlier project builds can read the same preferences.
            persisted.addProperty("crystal_visual_prediction", AllInOnePvPOptimizerClient.isModuleEnabled("crystalOptimizer"));
            persisted.addProperty("anchor_prediction", AllInOnePvPOptimizerClient.isModuleEnabled("anchorOptimizer"));
            persisted.addProperty("reduce_totem_particles", AllInOnePvPOptimizerClient.isModuleEnabled("totemOptimizer"));
            persisted.addProperty("reduce_totem_pop_overlay", AllInOnePvPOptimizerClient.isModuleEnabled("totemOptimizer"));
            persisted.addProperty("ender_pearl_optimizer_enabled", AllInOnePvPOptimizerClient.isModuleEnabled("pearlOptimizer"));
            persisted.addProperty("consumable_optimizer_enabled", AllInOnePvPOptimizerClient.isModuleEnabled("consumableOptimizer"));
            persisted.addProperty("entity_culling_enabled", AllInOnePvPOptimizerClient.isModuleEnabled("entityCulling"));
            persisted.addProperty("xp_clumps_enabled", AllInOnePvPOptimizerClient.isModuleEnabled("xpClumps"));
            persisted.addProperty("hide_falling_blocks", AllInOnePvPOptimizerClient.isModuleEnabled("hideFallingBlocks"));
            persisted.addProperty("no_hurt_cam", AllInOnePvPOptimizerClient.isModuleEnabled("noHurtCam"));
            persisted.addProperty("hide_weather", AllInOnePvPOptimizerClient.isModuleEnabled("hideWeather"));
            persisted.addProperty("fast_xp_enabled", AllInOnePvPOptimizerClient.isModuleEnabled("fastXp"));
            persisted.addProperty("elytra_swap_enabled", AllInOnePvPOptimizerClient.isModuleEnabled("elytraSwap"));
            persisted.addProperty("obsidian_quick_select_enabled", AllInOnePvPOptimizerClient.isModuleEnabled("obsidianQuickSelect"));
            persisted.addProperty("sprint_mode_hotkey_enabled", AllInOnePvPOptimizerClient.isModuleEnabled("sprintModeHotkey"));
            persisted.addProperty("enchant_glint_percent", AllInOnePvPOptimizerClient.getEnchantmentGlintPercent());
            Files.writeString(configPath, GSON.toJson(persisted) + System.lineSeparator());
        } catch (IOException | RuntimeException exception) {
            System.err.println("[AllInOnePvPOptimizer] Could not save config: " + exception.getMessage());
        }
    }

    public static List<String> toggleKeys() {
        return TOGGLE_KEYS;
    }

    public static List<String> commandToggleKeys() {
        return COMMAND_TOGGLE_KEYS;
    }

    public static boolean isKnownToggle(String key) {
        return TOGGLE_KEYS.contains(canonicalToggleKey(key));
    }

    public static boolean getToggle(String key) {
        String canonical = canonicalToggleKey(key);
        if (!TOGGLE_KEYS.contains(canonical)) {
            throw new IllegalArgumentException("Unknown option: " + key);
        }
        return AllInOnePvPOptimizerClient.isModuleEnabled(canonical);
    }

    public static void setToggle(String key, boolean enabled) {
        String canonical = canonicalToggleKey(key);
        if (!TOGGLE_KEYS.contains(canonical)) {
            throw new IllegalArgumentException("Unknown option: " + key);
        }
        AllInOnePvPOptimizerClient.setModuleEnabled(canonical, enabled);
        save();
    }

    public static void toggle(String key) {
        setToggle(key, !getToggle(key));
    }

    private static String canonicalToggleKey(String key) {
        return "crossbow".equals(key) ? "crossbowOptimizer" : key;
    }

    public static List<String> uiThemes() {
        return UI_THEMES;
    }

    public static String getUiTheme() {
        return uiTheme;
    }

    public static String nextUiTheme(String currentTheme) {
        String current = normalizeUiTheme(currentTheme);
        return UI_THEMES.get((UI_THEMES.indexOf(current) + 1) % UI_THEMES.size());
    }

    private static String normalizeUiTheme(String theme) {
        return UI_THEMES.contains(theme) ? theme : "Holiday";
    }

    public static void apply(Map<String, Boolean> options, int glintPercent, String theme) {
        for (String key : TOGGLE_KEYS) {
            Boolean value = options.get(key);
            if (value != null) {
                AllInOnePvPOptimizerClient.setModuleEnabled(key, value);
            }
        }
        AllInOnePvPOptimizerClient.setEnchantmentGlintPercent(glintPercent);
        uiTheme = normalizeUiTheme(theme);
        save();
    }

    public static Map<String, Boolean> snapshotToggles() {
        Map<String, Boolean> result = new LinkedHashMap<>();
        for (String key : TOGGLE_KEYS) {
            result.put(key, AllInOnePvPOptimizerClient.isModuleEnabled(key));
        }
        return result;
    }
}
