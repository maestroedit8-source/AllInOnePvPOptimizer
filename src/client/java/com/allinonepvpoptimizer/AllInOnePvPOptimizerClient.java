package com.allinonepvpoptimizer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.item.Items;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import org.lwjgl.glfw.GLFW;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Vec3d;

public final class AllInOnePvPOptimizerClient implements ClientModInitializer {
    private static boolean crystalPredictionEnabled = true;
    private static boolean reduceTotemParticles = true;
    private static boolean reduceTotemPopOverlay = true;
    private static boolean anchorPredictionEnabled = true;
    private static boolean elytraSwapEnabled = true;
    private static boolean fastXpEnabled = true;
    private static boolean enderPearlOptimizerEnabled = true;
    private static boolean consumableOptimizerEnabled = true;
    private static boolean potOptimizerEnabled = true;
    private static boolean shieldOptimizerEnabled = true;
    private static boolean crossbowOptimizerEnabled = true;
    private static boolean pearlCooldownCalculationEnabled;
    private static boolean potionNameCalculationEnabled;
    private static boolean blockFastPlaceEnabled = true;
    private static boolean xpBottleFastUseEnabled = true;
    private static boolean swingDelayOptimizerEnabled = true;
    private static boolean noAtmosphericFogEnabled;
    private static boolean noWaterFogEnabled;
    private static boolean noLavaFogEnabled;
    private static boolean noBlindnessFogEnabled;
    private static boolean noDarknessFogEnabled;
    private static boolean suppressCritParticlesEnabled;
    private static boolean suppressEnchantedHitParticlesEnabled;
    private static boolean suppressExplosionSmokeEnabled;
    private static boolean entityCullingEnabled = true;
    private static boolean xpClumpsEnabled = true;
    private static boolean hideFallingBlocksEnabled;
    private static boolean hideWeatherEnabled;
    private static boolean noHurtCamEnabled;
    private static boolean obsidianQuickSelectEnabled = true;
    private static boolean sprintModeHotkeyEnabled = true;
    private static boolean maceOptimizerEnabled = true;
    private static boolean spearOptimizerEnabled = true;
    private static boolean windChargeOptimizerEnabled = true;
    private static boolean fireworkOptimizerEnabled = true;
    private static boolean preventGroundBlockPlacementWhileGlidingEnabled = true;
    private static boolean resourcePackOptimizerEnabled = true;
    private static boolean inventoryOptimizerEnabled = true;
    private static boolean cartOptimizerEnabled = true;
    private static KeyBinding elytraSwapKey;
    private static KeyBinding obsidianQuickSelectKey;
    private static KeyBinding sprintModeKey;
    private static KeyBinding settingsGuiKey;
    private static int predictionWindowMs = 550;
    private static int enchantmentGlintPercent = 100;
    private static final Map<Integer, CrystalPrediction> predictedCrystals = new LinkedHashMap<>();

    private record CrystalPrediction(Vec3d position, long expiresAt) {}

    @Override
    public void onInitializeClient() {
        loadConfig();
        registerSmallTotemPack();
        registerLowFirePack();
        registerNoExplosionParticlesPack();
        registerNoExplosionSoundsPack();
        OptimizerCommand.register();
        HudRenderCallback.EVENT.register(EnderPearlOptimizer::renderHud);
        HudRenderCallback.EVENT.register(PotOptimizer::renderHud);
        elytraSwapKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.allinonepvpoptimizer.swap_elytra", GLFW.GLFW_KEY_G, KeyBinding.Category.INVENTORY));
        obsidianQuickSelectKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.allinonepvpoptimizer.quick_select_obsidian", GLFW.GLFW_KEY_V, KeyBinding.Category.INVENTORY));
        sprintModeKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.allinonepvpoptimizer.toggle_sprint_mode", GLFW.GLFW_KEY_B, KeyBinding.Category.MOVEMENT));
        settingsGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.allinonepvpoptimizer.open_settings", GLFW.GLFW_KEY_RIGHT_SHIFT, KeyBinding.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(AllInOnePvPOptimizerClient::onClientTick);
    }

    private static void registerSmallTotemPack() {
        FabricLoader.getInstance().getModContainer("allinonepvpoptimizer").ifPresent(container -> {
            boolean registered = ResourceManagerHelper.registerBuiltinResourcePack(
                    Identifier.of("allinonepvpoptimizer", "smalltotempack"),
                    container,
                    "AllInOnePvPOptimizer: Small Totem Pack v2",
                    ResourcePackActivationType.DEFAULT_ENABLED);
            if (!registered) {
                System.err.println("[AllInOnePvPOptimizer] Could not register the bundled Small Totem Pack.");
            }
        });
    }

    private static void registerLowFirePack() {
        FabricLoader.getInstance().getModContainer("allinonepvpoptimizer").ifPresent(container -> {
            boolean registered = ResourceManagerHelper.registerBuiltinResourcePack(
                    Identifier.of("allinonepvpoptimizer", "lowfire"),
                    container,
                    "AllInOnePvPOptimizer: LowFire (by Oculie)",
                    ResourcePackActivationType.ALWAYS_ENABLED);
            if (!registered) {
                System.err.println("[AllInOnePvPOptimizer] Could not register the bundled LowFire pack.");
            }
        });
    }

    private static void registerNoExplosionParticlesPack() {
        FabricLoader.getInstance().getModContainer("allinonepvpoptimizer").ifPresent(container -> {
            boolean registered = ResourceManagerHelper.registerBuiltinResourcePack(
                    Identifier.of("allinonepvpoptimizer", "noexplosionparticles"),
                    container,
                    "AllInOnePvPOptimizer: No Explosion Particles",
                    ResourcePackActivationType.ALWAYS_ENABLED);
            if (!registered) {
                System.err.println("[AllInOnePvPOptimizer] Could not register No Explosion Particles.");
            }
        });
    }

    private static void registerNoExplosionSoundsPack() {
        FabricLoader.getInstance().getModContainer("allinonepvpoptimizer").ifPresent(container -> {
            boolean registered = ResourceManagerHelper.registerBuiltinResourcePack(
                    Identifier.of("allinonepvpoptimizer", "noexplosionsounds"),
                    container,
                    "AllInOnePvPOptimizer: No Explosion Sounds",
                    ResourcePackActivationType.ALWAYS_ENABLED);
            if (!registered) {
                System.err.println("[AllInOnePvPOptimizer] Could not register No Explosion Sounds.");
            }
        });
    }

    public static void beginPrediction(MinecraftClient client, EndCrystalEntity crystal) {
        if (!crystalPredictionEnabled || client.world == null || client.player == null || crystal.isRemoved()) {
            return;
        }
        long now = System.currentTimeMillis();
        pruneExpiredCrystalPredictions(now);
        predictedCrystals.put(crystal.getId(), new CrystalPrediction(
                new Vec3d(crystal.getX(), crystal.getY(), crystal.getZ()), now + predictionWindowMs));
        applyPredictedTarget(client, 1.0F);
    }

    /** Called after vanilla recalculates the crosshair. This only predicts local targeting. */
    public static void applyPredictedTarget(MinecraftClient client, float tickProgress) {
        if (client.world == null || client.player == null) {
            predictedCrystals.clear();
            return;
        }
        pruneCrystalPredictions(client);

        if (client.crosshairTarget instanceof EntityHitResult hit
                && isPredictedCrystal(hit.getEntity())) {
            Entity camera = client.getCameraEntity() == null ? client.player : client.getCameraEntity();
            client.crosshairTarget = camera.raycast(client.player.getBlockInteractionRange(), tickProgress, false);
            client.targetedEntity = client.crosshairTarget instanceof EntityHitResult nextHit
                    ? nextHit.getEntity() : null;
        }
    }

    private static void pruneCrystalPredictions(MinecraftClient client) {
        long now = System.currentTimeMillis();
        if (client.world == null) {
            predictedCrystals.clear();
            return;
        }
        for (Iterator<Map.Entry<Integer, CrystalPrediction>> iterator = predictedCrystals.entrySet().iterator(); iterator.hasNext();) {
            Map.Entry<Integer, CrystalPrediction> entry = iterator.next();
            Entity entity = client.world.getEntityById(entry.getKey());
            if (now >= entry.getValue().expiresAt() || entity == null || entity.isRemoved()) {
                iterator.remove();
            }
        }
    }

    private static void onClientTick(MinecraftClient client) {
        while (settingsGuiKey.wasPressed()) {
            toggleSettingsScreen(client);
        }
        while (elytraSwapKey.wasPressed()) {
            swapElytraWithSelectedHotbar(client);
        }
        while (obsidianQuickSelectKey.wasPressed()) {
            quickSelectObsidian(client);
        }
        while (sprintModeKey.wasPressed()) {
            toggleSprintMode(client);
        }
    }

    private static void toggleSettingsScreen(MinecraftClient client) {
        Runnable toggle = () -> {
            if (client.currentScreen instanceof OptimizerConfigScreen screen) {
                screen.close();
            } else {
                client.setScreen(new OptimizerConfigScreen(client.currentScreen));
            }
        };
        if (client.isOnThread()) {
            toggle.run();
        } else {
            client.execute(toggle);
        }
    }

    private static void quickSelectObsidian(MinecraftClient client) {
        if (!obsidianQuickSelectEnabled || client.player == null || client.interactionManager == null
                || client.currentScreen != null || client.player.currentScreenHandler != client.player.playerScreenHandler) {
            return;
        }

        var inventory = client.player.getInventory();
        for (int hotbarIndex = 0; hotbarIndex < 9; hotbarIndex++) {
            if (inventory.getStack(hotbarIndex).isOf(Items.OBSIDIAN)) {
                inventory.setSelectedSlot(hotbarIndex);
                return;
            }
        }

        PlayerScreenHandler handler = client.player.playerScreenHandler;
        int selectedHotbarIndex = inventory.getSelectedSlot();
        for (int inventorySlotId = 9; inventorySlotId <= 35; inventorySlotId++) {
            if (handler.getSlot(inventorySlotId).getStack().isOf(Items.OBSIDIAN)) {
                client.interactionManager.clickSlot(handler.syncId, inventorySlotId, selectedHotbarIndex,
                        SlotActionType.SWAP, client.player);
                return;
            }
        }
    }

    private static void toggleSprintMode(MinecraftClient client) {
        if (!sprintModeHotkeyEnabled || client.player == null || client.currentScreen != null) {
            return;
        }
        var sprintToggled = client.options.getSprintToggled();
        sprintToggled.setValue(!sprintToggled.getValue());
        client.options.write();
    }

    private static void swapElytraWithSelectedHotbar(MinecraftClient client) {
        if (!elytraSwapEnabled || client.player == null || client.interactionManager == null
                || client.currentScreen != null || client.player.currentScreenHandler != client.player.playerScreenHandler) {
            return;
        }
        PlayerScreenHandler handler = client.player.playerScreenHandler;
        int selectedSlot = client.player.getInventory().getSelectedSlot();
        int chestSlotId = 6;
        int hotbarSlotId = 36 + selectedSlot;
        var chestStack = handler.getSlot(chestSlotId).getStack();
        var hotbarStack = handler.getSlot(hotbarSlotId).getStack();
        if (!chestStack.isOf(Items.ELYTRA) && !hotbarStack.isOf(Items.ELYTRA)) {
            return;
        }
        client.interactionManager.clickSlot(handler.syncId, chestSlotId, selectedSlot, SlotActionType.SWAP, client.player);
    }

    public static boolean shouldPredictAnchorDetonation() {
        return anchorPredictionEnabled;
    }

    public static boolean isFastXpEnabled() {
        return fastXpEnabled;
    }

    public static boolean isEnderPearlOptimizerEnabled() {
        return enderPearlOptimizerEnabled;
    }

    public static boolean isConsumableOptimizerEnabled() {
        return consumableOptimizerEnabled;
    }

    public static boolean isPotOptimizerEnabled() {
        return potOptimizerEnabled;
    }

    public static boolean isShieldOptimizerEnabled() {
        return shieldOptimizerEnabled;
    }

    public static boolean isEntityCullingEnabled() {
        return entityCullingEnabled;
    }

    public static boolean isXpClumpsEnabled() {
        return xpClumpsEnabled;
    }

    public static boolean isHideFallingBlocksEnabled() {
        return hideFallingBlocksEnabled;
    }

    public static boolean isHideWeatherEnabled() {
        return hideWeatherEnabled;
    }

    public static boolean isNoHurtCamEnabled() {
        return noHurtCamEnabled;
    }

    public static int getEnchantmentGlintPercent() {
        return enchantmentGlintPercent;
    }

    public static void setEnchantmentGlintPercent(int percent) {
        enchantmentGlintPercent = Math.max(0, Math.min(300, percent));
    }

    public static int getPredictionWindowMs() {
        return predictionWindowMs;
    }

    public static void setPredictionWindowMsFromConfig(int value) {
        predictionWindowMs = Math.max(100, Math.min(1200, value));
    }

    public static boolean isModuleEnabled(String option) {
        return switch (option) {
            case "crystalOptimizer" -> crystalPredictionEnabled;
            case "anchorOptimizer" -> anchorPredictionEnabled;
            case "totemOptimizer" -> reduceTotemParticles || reduceTotemPopOverlay;
            case "pearlOptimizer" -> enderPearlOptimizerEnabled;
            case "pearlCooldownCalculation" -> pearlCooldownCalculationEnabled;
            case "potionNameCalculation" -> potionNameCalculationEnabled;
            case "blockFastPlace" -> blockFastPlaceEnabled;
            case "xpBottleFastUse" -> xpBottleFastUseEnabled;
            case "swingDelayOptimizer" -> swingDelayOptimizerEnabled;
            case "noAtmosphericFog" -> noAtmosphericFogEnabled;
            case "noWaterFog" -> noWaterFogEnabled;
            case "noLavaFog" -> noLavaFogEnabled;
            case "noBlindnessFog" -> noBlindnessFogEnabled;
            case "noDarknessFog" -> noDarknessFogEnabled;
            case "suppressCritParticles" -> suppressCritParticlesEnabled;
            case "suppressEnchantedHitParticles" -> suppressEnchantedHitParticlesEnabled;
            case "suppressExplosionSmoke" -> suppressExplosionSmokeEnabled;
            case "consumableOptimizer" -> consumableOptimizerEnabled;
            case "potOptimizer" -> potOptimizerEnabled;
            case "shieldOptimizer" -> shieldOptimizerEnabled;
            case "crossbowOptimizer" -> crossbowOptimizerEnabled;
            case "entityCulling" -> entityCullingEnabled;
            case "xpClumps" -> xpClumpsEnabled;
            case "hideFallingBlocks" -> hideFallingBlocksEnabled;
            case "noHurtCam" -> noHurtCamEnabled;
            case "hideWeather" -> hideWeatherEnabled;
            case "fastXp" -> fastXpEnabled;
            case "elytraSwap" -> elytraSwapEnabled;
            case "obsidianQuickSelect" -> obsidianQuickSelectEnabled;
            case "sprintModeHotkey" -> sprintModeHotkeyEnabled;
            case "maceOptimizer" -> maceOptimizerEnabled;
            case "spearOptimizer" -> spearOptimizerEnabled;
            case "windChargeOptimizer" -> windChargeOptimizerEnabled;
            case "fireworkOptimizer" -> fireworkOptimizerEnabled;
            case "preventGroundBlockPlacementWhileGliding" -> preventGroundBlockPlacementWhileGlidingEnabled;
            case "resourcePackOptimizer" -> resourcePackOptimizerEnabled;
            case "inventoryOptimizer" -> inventoryOptimizerEnabled;
            case "cartOptimizer" -> cartOptimizerEnabled;
            default -> throw new IllegalArgumentException("Unknown option: " + option);
        };
    }

    public static void setModuleEnabled(String option, boolean enabled) {
        switch (option) {
            case "crystalOptimizer" -> crystalPredictionEnabled = enabled;
            case "anchorOptimizer" -> anchorPredictionEnabled = enabled;
            case "totemOptimizer" -> {
                reduceTotemParticles = enabled;
                reduceTotemPopOverlay = enabled;
            }
            case "pearlOptimizer" -> enderPearlOptimizerEnabled = enabled;
            case "pearlCooldownCalculation" -> pearlCooldownCalculationEnabled = enabled;
            case "potionNameCalculation" -> potionNameCalculationEnabled = enabled;
            case "blockFastPlace" -> blockFastPlaceEnabled = enabled;
            case "xpBottleFastUse" -> xpBottleFastUseEnabled = enabled;
            case "swingDelayOptimizer" -> swingDelayOptimizerEnabled = enabled;
            case "noAtmosphericFog" -> noAtmosphericFogEnabled = enabled;
            case "noWaterFog" -> noWaterFogEnabled = enabled;
            case "noLavaFog" -> noLavaFogEnabled = enabled;
            case "noBlindnessFog" -> noBlindnessFogEnabled = enabled;
            case "noDarknessFog" -> noDarknessFogEnabled = enabled;
            case "suppressCritParticles" -> suppressCritParticlesEnabled = enabled;
            case "suppressEnchantedHitParticles" -> suppressEnchantedHitParticlesEnabled = enabled;
            case "suppressExplosionSmoke" -> suppressExplosionSmokeEnabled = enabled;
            case "consumableOptimizer" -> consumableOptimizerEnabled = enabled;
            case "potOptimizer" -> potOptimizerEnabled = enabled;
            case "shieldOptimizer" -> shieldOptimizerEnabled = enabled;
            case "crossbowOptimizer" -> crossbowOptimizerEnabled = enabled;
            case "entityCulling" -> entityCullingEnabled = enabled;
            case "xpClumps" -> xpClumpsEnabled = enabled;
            case "hideFallingBlocks" -> hideFallingBlocksEnabled = enabled;
            case "noHurtCam" -> noHurtCamEnabled = enabled;
            case "hideWeather" -> hideWeatherEnabled = enabled;
            case "fastXp" -> fastXpEnabled = enabled;
            case "elytraSwap" -> elytraSwapEnabled = enabled;
            case "obsidianQuickSelect" -> obsidianQuickSelectEnabled = enabled;
            case "sprintModeHotkey" -> sprintModeHotkeyEnabled = enabled;
            case "maceOptimizer" -> maceOptimizerEnabled = enabled;
            case "spearOptimizer" -> spearOptimizerEnabled = enabled;
            case "windChargeOptimizer" -> windChargeOptimizerEnabled = enabled;
            case "fireworkOptimizer" -> fireworkOptimizerEnabled = enabled;
            case "preventGroundBlockPlacementWhileGliding" -> preventGroundBlockPlacementWhileGlidingEnabled = enabled;
            case "resourcePackOptimizer" -> resourcePackOptimizerEnabled = enabled;
            case "inventoryOptimizer" -> inventoryOptimizerEnabled = enabled;
            case "cartOptimizer" -> cartOptimizerEnabled = enabled;
            default -> throw new IllegalArgumentException("Unknown option: " + option);
        }
    }

    public static boolean shouldReduceTotemParticles() {
        return reduceTotemParticles;
    }

    public static boolean shouldReduceTotemPopOverlay() {
        return reduceTotemPopOverlay;
    }

    public static boolean shouldHideCrystal(double x, double y, double z) {
        if (!crystalPredictionEnabled) return false;
        pruneExpiredCrystalPredictions(System.currentTimeMillis());
        for (CrystalPrediction prediction : predictedCrystals.values()) {
            double dx = x - prediction.position().x;
            double dy = y - prediction.position().y;
            double dz = z - prediction.position().z;
            if (dx * dx + dy * dy + dz * dz < 0.04) return true;
        }
        return false;
    }

    public static boolean isPredictedCrystal(Entity entity) {
        if (!crystalPredictionEnabled || !(entity instanceof EndCrystalEntity)) return false;
        pruneExpiredCrystalPredictions(System.currentTimeMillis());
        return predictedCrystals.containsKey(entity.getId());
    }

    private static void pruneExpiredCrystalPredictions(long now) {
        predictedCrystals.entrySet().removeIf(entry -> now >= entry.getValue().expiresAt());
    }

    private static void loadConfig() {
        ModConfig.load();
        Path configPath = MinecraftClient.getInstance().runDirectory.toPath()
                .resolve("config/allinonepvpoptimizer.json");
        try {
            Files.createDirectories(configPath.getParent());
            if (!Files.exists(configPath)) {
                JsonObject defaults = new JsonObject();
                defaults.addProperty("crystal_visual_prediction", true);
                defaults.addProperty("reduce_totem_particles", true);
                defaults.addProperty("reduce_totem_pop_overlay", true);
                defaults.addProperty("anchor_prediction", true);
                defaults.addProperty("elytra_swap_enabled", true);
                defaults.addProperty("obsidian_quick_select_enabled", true);
                defaults.addProperty("sprint_mode_hotkey_enabled", true);
                defaults.addProperty("fast_xp_enabled", true);
                defaults.addProperty("ender_pearl_optimizer_enabled", true);
                defaults.addProperty("consumable_optimizer_enabled", true);
                defaults.addProperty("entity_culling_enabled", true);
                defaults.addProperty("xp_clumps_enabled", true);
                defaults.addProperty("hide_falling_blocks", false);
                defaults.addProperty("hide_weather", false);
                defaults.addProperty("prediction_window_ms", 550);
                Files.writeString(configPath, defaults.toString() + System.lineSeparator());
            }
            JsonObject config = JsonParser.parseString(Files.readString(configPath)).getAsJsonObject();
            boolean configUpdated = false;
            if (!config.has("ender_pearl_optimizer_enabled")) {
                config.addProperty("ender_pearl_optimizer_enabled", true);
                configUpdated = true;
            }
            if (!config.has("consumable_optimizer_enabled")) {
                config.addProperty("consumable_optimizer_enabled", true);
                configUpdated = true;
            }
            if (!config.has("entity_culling_enabled")) {
                config.addProperty("entity_culling_enabled", true);
                configUpdated = true;
            }
            if (!config.has("xp_clumps_enabled")) {
                config.addProperty("xp_clumps_enabled", true);
                configUpdated = true;
            }
            if (!config.has("hide_falling_blocks")) {
                config.addProperty("hide_falling_blocks", false);
                configUpdated = true;
            }
            if (!config.has("hide_weather")) {
                config.addProperty("hide_weather", false);
                configUpdated = true;
            }
            if (!config.has("fast_xp_enabled")) {
                config.addProperty("fast_xp_enabled", true);
                configUpdated = true;
            }
            if (!config.has("obsidian_quick_select_enabled")) {
                config.addProperty("obsidian_quick_select_enabled", true);
                configUpdated = true;
            }
            if (!config.has("sprint_mode_hotkey_enabled")) {
                config.addProperty("sprint_mode_hotkey_enabled", true);
                configUpdated = true;
            }
            if (configUpdated) {
                Files.writeString(configPath, config.toString() + System.lineSeparator());
            }
            if (config.has("elytra_swap_enabled")) {
                elytraSwapEnabled = config.get("elytra_swap_enabled").getAsBoolean();
            }
            if (config.has("obsidian_quick_select_enabled")) {
                obsidianQuickSelectEnabled = config.get("obsidian_quick_select_enabled").getAsBoolean();
            }
            if (config.has("sprint_mode_hotkey_enabled")) {
                sprintModeHotkeyEnabled = config.get("sprint_mode_hotkey_enabled").getAsBoolean();
            }
            if (config.has("fast_xp_enabled")) {
                fastXpEnabled = config.get("fast_xp_enabled").getAsBoolean();
            }
            if (config.has("ender_pearl_optimizer_enabled")) {
                enderPearlOptimizerEnabled = config.get("ender_pearl_optimizer_enabled").getAsBoolean();
            }
            if (config.has("consumable_optimizer_enabled")) {
                consumableOptimizerEnabled = config.get("consumable_optimizer_enabled").getAsBoolean();
            }
            if (config.has("entity_culling_enabled")) {
                entityCullingEnabled = config.get("entity_culling_enabled").getAsBoolean();
            }
            if (config.has("xp_clumps_enabled")) {
                xpClumpsEnabled = config.get("xp_clumps_enabled").getAsBoolean();
            }
            if (config.has("hide_falling_blocks")) {
                hideFallingBlocksEnabled = config.get("hide_falling_blocks").getAsBoolean();
            }
            if (config.has("hide_weather")) {
                hideWeatherEnabled = config.get("hide_weather").getAsBoolean();
            }
            if (config.has("anchor_prediction")) {
                anchorPredictionEnabled = config.get("anchor_prediction").getAsBoolean();
            }
            if (config.has("reduce_totem_particles")) {
                reduceTotemParticles = config.get("reduce_totem_particles").getAsBoolean();
            }
            if (config.has("reduce_totem_pop_overlay")) {
                reduceTotemPopOverlay = config.get("reduce_totem_pop_overlay").getAsBoolean();
            }
            if (config.has("crystal_visual_prediction")) {
                crystalPredictionEnabled = config.get("crystal_visual_prediction").getAsBoolean();
            }
            if (config.has("prediction_window_ms")) {
                predictionWindowMs = Math.max(100, Math.min(1200, config.get("prediction_window_ms").getAsInt()));
            }
        } catch (IOException | RuntimeException exception) {
            System.err.println("[AllInOnePvPOptimizer] Could not read config; using safe defaults: " + exception.getMessage());
            crystalPredictionEnabled = true;
            reduceTotemParticles = true;
            reduceTotemPopOverlay = true;
            anchorPredictionEnabled = true;
            elytraSwapEnabled = true;
            obsidianQuickSelectEnabled = true;
            sprintModeHotkeyEnabled = true;
            fastXpEnabled = true;
            enderPearlOptimizerEnabled = true;
            consumableOptimizerEnabled = true;
            entityCullingEnabled = true;
            xpClumpsEnabled = true;
            hideFallingBlocksEnabled = false;
            hideWeatherEnabled = false;
            predictionWindowMs = 550;
        }
    }
}
