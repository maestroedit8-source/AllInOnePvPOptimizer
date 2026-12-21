package com.allinonepvpoptimizer;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/** Vanilla-only category settings with staged options and selectable color themes. */
public final class OptimizerConfigScreen extends Screen {
    private record ThemePalette(int panel, int surface, int header, int active, int on, int highlight, int text) {}
    private static final List<Category> CATEGORIES = List.of(
            new Category("Combat", "Combat", "Manual combat feedback and input readiness.", List.of(
                    "crystalOptimizer", "anchorOptimizer", "crossbowOptimizer", "maceOptimizer", "spearOptimizer",
                    "swingDelayOptimizer", "shieldOptimizer")),
            new Category("Throwables", "Throwables and Use Items", "Manual item-use and local feedback options.", List.of(
                    "pearlOptimizer", "pearlCooldownCalculation", "potionNameCalculation", "blockFastPlace",
                    "xpBottleFastUse", "windChargeOptimizer", "fireworkOptimizer",
                    "preventGroundBlockPlacementWhileGliding", "fastXp", "consumableOptimizer", "potOptimizer", "cartOptimizer")),
            new Category("Visuals", "Visuals", "Reversible local visual and clarity settings.", List.of(
                    "totemOptimizer", "noHurtCam", "hideWeather", "noAtmosphericFog", "noWaterFog",
                    "noLavaFog", "noBlindnessFog", "noDarknessFog", "suppressCritParticles",
                    "suppressEnchantedHitParticles", "suppressExplosionSmoke")),
            new Category("Performance", "Performance", "Rendering and reload behavior; entities and required reload work are preserved.", List.of(
                    "entityCulling", "xpClumps", "hideFallingBlocks", "resourcePackOptimizer")),
            new Category("Inventory", "Inventory and Hotkeys", "Manual inventory handling and existing keybind toggles.", List.of(
                    "inventoryOptimizer", "elytraSwap", "obsidianQuickSelect", "sprintModeHotkey")),
            new Category("Packs", "Resource Packs", "Manage pack activation in Minecraft Options > Resource Packs.", List.of()),
            new Category("Advanced", "Advanced", "Configuration and advanced visual controls.", List.of())
    );

    private static final List<String> REQUIRED_TOGGLE_KEYS = List.of(
            "crystalOptimizer", "anchorOptimizer", "crossbowOptimizer", "totemOptimizer", "pearlOptimizer",
            "pearlCooldownCalculation", "potionNameCalculation", "blockFastPlace", "xpBottleFastUse",
            "swingDelayOptimizer", "noAtmosphericFog", "noWaterFog", "noLavaFog", "noBlindnessFog",
            "noDarknessFog", "suppressCritParticles", "suppressEnchantedHitParticles", "suppressExplosionSmoke",
            "consumableOptimizer", "potOptimizer", "shieldOptimizer", "entityCulling", "xpClumps",
            "hideFallingBlocks", "noHurtCam", "hideWeather", "fastXp", "elytraSwap", "obsidianQuickSelect",
            "sprintModeHotkey", "maceOptimizer", "spearOptimizer", "windChargeOptimizer", "fireworkOptimizer",
            "preventGroundBlockPlacementWhileGliding", "resourcePackOptimizer", "inventoryOptimizer", "cartOptimizer");

    private static final List<PackInfo> BUILT_IN_PACKS = List.of(
            new PackInfo("LowFire", "Always enabled"),
            new PackInfo("Small Totem Pack", "Default enabled; can be disabled in Minecraft's pack menu"),
            new PackInfo("No Explosion Particles", "Always enabled"),
            new PackInfo("No Explosion Sounds", "Always enabled")
    );

    static {
        Set<String> screenKeys = new LinkedHashSet<>();
        for (Category category : CATEGORIES) {
            screenKeys.addAll(category.keys());
        }
        if (!screenKeys.equals(new LinkedHashSet<>(REQUIRED_TOGGLE_KEYS))) {
            throw new IllegalStateException("Settings categories do not cover the expected toggle set");
        }
    }

    private final Screen parent;
    private final Map<String, Boolean> stagedOptions = new LinkedHashMap<>();
    private final Map<Integer, Integer> pageOffsets = new LinkedHashMap<>();
    private boolean stagedInitialized;
    private boolean compactLayout;
    private int stagedGlintPercent;
    private String stagedUiTheme;
    private int selectedCategory;
    private int sidebarWidth;
    private int contentX;
    private int contentWidth;
    private int visibleOptionCount;
    private int gridColumns;
    private int firstContentY;

    public OptimizerConfigScreen(Screen parent) {
        super(Text.literal("AllInOnePvPOptimizer Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        if (!stagedInitialized) {
            stagedOptions.putAll(ModConfig.snapshotToggles());
            stagedGlintPercent = AllInOnePvPOptimizerClient.getEnchantmentGlintPercent();
            stagedUiTheme = ModConfig.getUiTheme();
            stagedInitialized = true;
        }

        compactLayout = this.width < 650 || this.height < 340;
        sidebarWidth = compactLayout ? 0 : Math.min(190, Math.max(144, this.width / 5));
        contentX = compactLayout ? 12 : sidebarWidth + 30;
        contentWidth = Math.max(150, this.width - contentX - (compactLayout ? 12 : 22));
        firstContentY = compactLayout ? 78 : 108;
        Category active = CATEGORIES.get(selectedCategory);

        int themeButtonWidth = Math.min(112, Math.max(94, this.width / 4));
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Theme: " + stagedUiTheme), button -> {
            stagedUiTheme = ModConfig.nextUiTheme(stagedUiTheme);
            clearAndInit();
        }).dimensions(this.width - themeButtonWidth - 14, compactLayout ? 11 : 35, themeButtonWidth, 20)
                .tooltip(Tooltip.of(Text.literal("Cycle Holiday, Crimson, Emerald, and Clean Dark")))
                .build());

        if (compactLayout) {
            this.addDrawableChild(ButtonWidget.builder(Text.literal("‹"), button -> selectCategory(-1))
                    .dimensions(contentX, 39, 28, 20).tooltip(Tooltip.of(Text.literal("Previous category"))).build());
            this.addDrawableChild(ButtonWidget.builder(Text.literal("›"), button -> selectCategory(1))
                    .dimensions(this.width - contentX - 28, 39, 28, 20)
                    .tooltip(Tooltip.of(Text.literal("Next category"))).build());
        } else {
            int navArea = Math.max(CATEGORIES.size() * 18, this.height - 105);
            int navStep = Math.min(32, navArea / CATEGORIES.size());
            int navHeight = Math.min(25, Math.max(16, navStep - 4));
            for (int i = 0; i < CATEGORIES.size(); i++) {
                final int categoryIndex = i;
                Category category = CATEGORIES.get(i);
                int navColor = i == selectedCategory ? palette().active() : palette().text();
                Text navText = Text.literal(category.navLabel()).styled(style -> style.withColor(navColor));
                this.addDrawableChild(ButtonWidget.builder(navText, button -> {
                    selectedCategory = categoryIndex;
                    pageOffsets.put(categoryIndex, 0);
                    clearAndInit();
                }).dimensions(20, 58 + i * navStep, sidebarWidth - 26, navHeight)
                        .tooltip(Tooltip.of(Text.literal(category.title())))
                        .build());
            }
        }

        int footerWidth = Math.min(112, Math.max(72, (contentWidth - 8) / 2));
        int footerY = this.height - 28;
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Cancel"), button -> close())
                .dimensions(contentX, footerY, footerWidth, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Done").formatted(Formatting.AQUA), button -> {
            ModConfig.apply(stagedOptions, stagedGlintPercent, stagedUiTheme);
            if (this.client != null) {
                this.client.setScreen(this.parent);
            }
        }).dimensions(contentX + contentWidth - footerWidth, footerY, footerWidth, 20).build());

        if (!active.keys().isEmpty()) {
            addToggleWidgets(active);
        } else if (selectedCategory == 5) {
            addPackPageControls();
        } else if (selectedCategory == 6) {
            addAdvancedWidgets();
        }
    }

    private void selectCategory(int delta) {
        selectedCategory = Math.floorMod(selectedCategory + delta, CATEGORIES.size());
        clearAndInit();
    }

    private void addToggleWidgets(Category category) {
        gridColumns = contentWidth >= 1200 ? 3 : contentWidth >= 500 ? 2 : 1;
        int maxRows = Math.max(1, Math.min(7, (this.height - (compactLayout ? 164 : 185)) / 32));
        visibleOptionCount = gridColumns * maxRows;
        int maxOffset = Math.max(0, category.keys().size() - visibleOptionCount);
        int start = Math.min(pageOffsets.getOrDefault(selectedCategory, 0), maxOffset);
        pageOffsets.put(selectedCategory, start);
        int end = Math.min(category.keys().size(), start + visibleOptionCount);
        int gap = 10;
        int buttonWidth = (contentWidth - gap * (gridColumns - 1)) / gridColumns;
        int buttonHeight = 24;
        int rowStep = 32;

        for (int index = start; index < end; index++) {
            String key = category.keys().get(index);
            int localIndex = index - start;
            int column = localIndex % gridColumns;
            int row = localIndex / gridColumns;
            int x = contentX + column * (buttonWidth + gap);
            int y = firstContentY + row * rowStep;
            this.addDrawableChild(ButtonWidget.builder(toggleText(key, stagedOptions.getOrDefault(key, false)), button -> {
                boolean next = !stagedOptions.get(key);
                stagedOptions.put(key, next);
                button.setMessage(toggleText(key, next));
            }).dimensions(x, y, buttonWidth, buttonHeight)
                    .tooltip(Tooltip.of(Text.literal(description(key))))
                    .build());
        }
        addContentPageButtons(category.keys().size(), start, end);
    }

    private void addPackPageControls() {
        gridColumns = contentWidth >= 760 ? 2 : 1;
        int maxRows = Math.max(1, Math.min(7, (this.height - (compactLayout ? 164 : 185)) / 36));
        visibleOptionCount = gridColumns * maxRows;
        int maxOffset = Math.max(0, BUILT_IN_PACKS.size() - visibleOptionCount);
        int start = Math.min(pageOffsets.getOrDefault(selectedCategory, 0), maxOffset);
        pageOffsets.put(selectedCategory, start);
        int end = Math.min(BUILT_IN_PACKS.size(), start + visibleOptionCount);
        addContentPageButtons(BUILT_IN_PACKS.size(), start, end);
    }

    private void addContentPageButtons(int itemCount, int start, int end) {
        int pageButtonWidth = Math.max(64, (contentWidth - 8) / 2);
        int y = this.height - 58;
        if (start > 0) {
            this.addDrawableChild(ButtonWidget.builder(Text.literal("‹ Previous"), button -> {
                pageOffsets.put(selectedCategory, Math.max(0, start - visibleOptionCount));
                clearAndInit();
            }).dimensions(contentX, y, pageButtonWidth, 20).build());
        }
        if (end < itemCount) {
            int page = start / visibleOptionCount + 1;
            int pages = (itemCount + visibleOptionCount - 1) / visibleOptionCount;
            this.addDrawableChild(ButtonWidget.builder(Text.literal("More ›"), button -> {
                pageOffsets.put(selectedCategory, Math.min(itemCount - 1, start + visibleOptionCount));
                clearAndInit();
            }).dimensions(contentX + contentWidth - pageButtonWidth, y, pageButtonWidth, 20)
                    .tooltip(Tooltip.of(Text.literal("Page " + page + " of " + pages)))
                    .build());
        }
    }

    private void addAdvancedWidgets() {
        int sliderWidth = Math.min(420, contentWidth);
        int sliderY = compactLayout ? 112 : 136;
        this.addDrawableChild(new SliderWidget(
                contentX,
                sliderY,
                sliderWidth,
                22,
                Text.literal("Enchantment Glint: " + stagedGlintPercent + "%"),
                stagedGlintPercent / 300.0) {
            @Override
            protected void updateMessage() {
                this.setMessage(Text.literal("Enchantment Glint: " + stagedGlintPercent + "%"));
            }

            @Override
            protected void applyValue() {
                stagedGlintPercent = (int)Math.round(this.value * 300.0);
            }
        });
    }

    /** This screen paints its own backdrop, so vanilla blur is unnecessary. */
    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        // Screen.render() calls this before drawing widgets; intentionally do not blur.
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        ThemePalette colors = palette();
        context.fill(0, 0, this.width, this.height, 0xD80B111A);
        if (!compactLayout) {
            context.fill(12, 34, sidebarWidth + 10, this.height - 20, colors.panel());
            context.fill(12, 34, sidebarWidth + 10, 56, colors.header());
            context.fill(12, 34, 15, this.height - 20, colors.active());
            context.drawTextWithShadow(this.textRenderer, "ALL IN ONE", 22, 17, colors.highlight());
            context.drawTextWithShadow(this.textRenderer, "MODS & OPTIONS", 22, 42, colors.text());
        }
        context.fill(contentX - 8, 34, this.width - 12, this.height - 20, colors.panel());
        context.fill(contentX - 8, 34, this.width - 12, 56, colors.header());
        context.drawTextWithShadow(this.textRenderer, "AllInOnePvPOptimizer", contentX, compactLayout ? 14 : 42, colors.text());
        Category active = CATEGORIES.get(selectedCategory);
        if (compactLayout) {
            context.drawCenteredTextWithShadow(this.textRenderer, active.title(), this.width / 2, 42, colors.active());
        }
        context.drawTextWithShadow(this.textRenderer, active.description(), contentX, compactLayout ? 64 : 72, colors.text());

        if (selectedCategory == 5) {
            drawResourcePackInfo(context);
        } else if (selectedCategory == 6) {
            drawAdvancedInfo(context);
        }
        super.render(context, mouseX, mouseY, deltaTicks);
    }

    private void drawResourcePackInfo(DrawContext context) {
        int start = pageOffsets.getOrDefault(selectedCategory, 0);
        int end = Math.min(BUILT_IN_PACKS.size(), start + visibleOptionCount);
        int cardWidth = (contentWidth - 10 * (gridColumns - 1)) / gridColumns;
        int yStep = 36;
        for (int index = start; index < end; index++) {
            int localIndex = index - start;
            int x = contentX + (localIndex % gridColumns) * (cardWidth + 10);
            int y = firstContentY + (localIndex / gridColumns) * yStep;
            context.fill(x, y, x + cardWidth, y + 28, palette().surface());
            context.fill(x, y, x + 3, y + 28, palette().active());
            context.drawTextWithShadow(this.textRenderer, BUILT_IN_PACKS.get(index).name(), x + 10, y + 3, 0xFFFFFFFF);
            context.drawTextWithShadow(this.textRenderer, BUILT_IN_PACKS.get(index).status(), x + 10, y + 16, 0xFFB8C7D8);
        }
        if (!compactLayout) {
            context.drawTextWithShadow(this.textRenderer, "Pack selection and priority stay under Minecraft Options > Resource Packs.",
                    contentX, this.height - 84, 0xFF8EA2B9);
        }
    }

    private void drawAdvancedInfo(DrawContext context) {
        int y = compactLayout ? 88 : 105;
        int bottom = compactLayout ? Math.min(this.height - 68, 190) : 202;
        context.fill(contentX, y, contentX + Math.min(460, contentWidth), bottom, palette().surface());
        context.fill(contentX, y, contentX + 3, bottom, palette().active());
        context.drawTextWithShadow(this.textRenderer, "Visual glint strength", contentX + 12, y + 7, 0xFFFFFFFF);
        context.drawTextWithShadow(this.textRenderer, "0% disables glint · 100% is vanilla · maximum 300%",
                contentX + 12, compactLayout ? 139 : 164, 0xFFB8C7D8);
        context.drawTextWithShadow(this.textRenderer, "Config: config/allinonepvpoptimizer.json", contentX, compactLayout ? 162 : 184, 0xFFB8C7D8);
        if (!compactLayout) {
            context.drawTextWithShadow(this.textRenderer, "Commands: /pvpopt gui · /pvpopt toggle <option> · /pvpopt set <option> <true|false>",
                    contentX, 204, 0xFF8EA2B9);
        }
    }

    @Override
    public void close() {
        if (this.client != null) {
            this.client.setScreen(this.parent);
        }
    }

    private Text toggleText(String key, boolean enabled) {
        ThemePalette colors = palette();
        return Text.literal(label(key) + ": " + (enabled ? "ON" : "OFF"))
                .styled(style -> style.withColor(enabled ? colors.on() : 0xFF9A9AA3));
    }

    private static String label(String key) {
        return switch (key) {
            case "crystalOptimizer" -> "Crystal Optimizer";
            case "anchorOptimizer" -> "Anchor Optimizer";
            case "crossbowOptimizer" -> "Crossbow Optimizer";
            case "totemOptimizer" -> "Totem Optimizer";
            case "pearlOptimizer" -> "Ender Pearl Optimizer";
            case "pearlCooldownCalculation" -> "Ender Pearl Cooldown Calculation";
            case "potionNameCalculation" -> "Potion Name & Calculation";
            case "blockFastPlace" -> "Fast Place: Blocks";
            case "xpBottleFastUse" -> "Fast Use: XP Bottles";
            case "swingDelayOptimizer" -> "Swing Delay Optimizer";
            case "noAtmosphericFog" -> "No Atmospheric Fog";
            case "noWaterFog" -> "No Water Fog";
            case "noLavaFog" -> "No Lava Fog";
            case "noBlindnessFog" -> "No Blindness Fog";
            case "noDarknessFog" -> "No Darkness Fog";
            case "suppressCritParticles" -> "Hide Crit Particles";
            case "suppressEnchantedHitParticles" -> "Hide Enchanted Hits";
            case "suppressExplosionSmoke" -> "Hide Explosion Smoke";
            case "consumableOptimizer" -> "Consumable Optimizer";
            case "potOptimizer" -> "Pot Optimizer";
            case "shieldOptimizer" -> "Shield Optimizer";
            case "entityCulling" -> "Entity Culling";
            case "xpClumps" -> "XP Clumps";
            case "hideFallingBlocks" -> "Hide Falling Blocks";
            case "noHurtCam" -> "No Hurt Cam";
            case "hideWeather" -> "Hide Weather";
            case "fastXp" -> "Fast XP";
            case "elytraSwap" -> "Elytra Swap (G)";
            case "obsidianQuickSelect" -> "Obsidian Quick Select (V)";
            case "sprintModeHotkey" -> "Sprint Mode (B)";
            case "maceOptimizer" -> "Mace Optimizer";
            case "spearOptimizer" -> "Spear Optimizer";
            case "windChargeOptimizer" -> "Wind Charge Optimizer";
            case "fireworkOptimizer" -> "Firework Rocket Optimizer";
            case "preventGroundBlockPlacementWhileGliding" -> "Prevent Ground Block Placement While Gliding";
            case "resourcePackOptimizer" -> "Resource Pack Optimizer";
            case "inventoryOptimizer" -> "Inventory Optimizer";
            case "cartOptimizer" -> "TNT Minecart Optimizer";
            default -> key;
        };
    }

    private static String description(String key) {
        return switch (key) {
            case "crossbowOptimizer" -> "Manual loaded-crossbow use readiness only; vanilla server validation and charged-projectile state remain authoritative.";
            case "inventoryOptimizer" -> "Retains vanilla's immediate client prediction for manually clicked inventory slots; no synthetic clicks are added.";
            case "resourcePackOptimizer" -> "May reuse an in-flight reload future; changed pack contents still trigger the required vanilla reload.";
            case "cartOptimizer" -> "Manual TNT minecart use on a rail; server placement remains authoritative.";
            case "preventGroundBlockPlacementWhileGliding" -> "Routes a gliding rocket away from the block-use branch; vanilla may already provide this behavior.";
            default -> "Client-side option. No automatic action is performed.";
        };
    }

    private ThemePalette palette() {
        return switch (stagedInitialized ? stagedUiTheme : ModConfig.getUiTheme()) {
            case "Crimson" -> new ThemePalette(0xFF121216, 0xFF1C1C23, 0xFF29202A,
                    0xFFD9383A, 0xFF2ECC71, 0xFFF1C40F, 0xFFE6E6EB);
            case "Emerald" -> new ThemePalette(0xFF121216, 0xFF19211D, 0xFF1D2B23,
                    0xFF2ECC71, 0xFF2ECC71, 0xFFF1C40F, 0xFFE6F1E9);
            case "Clean Dark" -> new ThemePalette(0xFF121216, 0xFF1D1D22, 0xFF26262C,
                    0xFFB9C0CC, 0xFF2ECC71, 0xFFF1C40F, 0xFFE4E4E8);
            default -> new ThemePalette(0xFF121216, 0xFF1D1B20, 0xFF282126,
                    0xFFD9383A, 0xFF2ECC71, 0xFFF1C40F, 0xFFECE7E8);
        };
    }

    private record Category(String navLabel, String title, String description, List<String> keys) {
    }

    private record PackInfo(String name, String status) {
    }
}
