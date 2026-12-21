package com.allinonepvpoptimizer;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

public final class OptimizerCommand {
    private OptimizerCommand() {
    }

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> dispatcher.register(
                ClientCommandManager.literal("pvpopt")
                        .executes(context -> {
                            MinecraftClient client = MinecraftClient.getInstance();
                            client.setScreen(new OptimizerConfigScreen(client.currentScreen));
                            context.getSource().sendFeedback(Text.literal("Opened All In One PvP Optimizer settings."));
                            return 1;
                        })
                        .then(ClientCommandManager.literal("gui").executes(context -> {
                            MinecraftClient client = MinecraftClient.getInstance();
                            client.setScreen(new OptimizerConfigScreen(client.currentScreen));
                            context.getSource().sendFeedback(Text.literal("Opened All In One PvP Optimizer settings."));
                            return 1;
                        }))
                        .then(ClientCommandManager.literal("glint")
                                .then(ClientCommandManager.argument("percent", IntegerArgumentType.integer(0, 300))
                                        .executes(context -> {
                                            int value = IntegerArgumentType.getInteger(context, "percent");
                                            AllInOnePvPOptimizerClient.setEnchantmentGlintPercent(value);
                                            ModConfig.save();
                                            context.getSource().sendFeedback(Text.literal("Enchantment glint set to " + value + "%."));
                                            return 1;
                                        })))
                        .then(ClientCommandManager.literal("toggle")
                                .then(ClientCommandManager.argument("option", StringArgumentType.word())
                                        .suggests((context, builder) -> net.minecraft.command.CommandSource.suggestMatching(
                                                ModConfig.commandToggleKeys(), builder))
                                        .executes(context -> {
                                            String option = StringArgumentType.getString(context, "option");
                                            if (!ModConfig.isKnownToggle(option)) {
                                                context.getSource().sendError(Text.literal("Unknown option: " + option));
                                                return 0;
                                            }
                                            ModConfig.toggle(option);
                                            context.getSource().sendFeedback(Text.literal(option + " is now "
                                                    + (ModConfig.getToggle(option) ? "ON" : "OFF") + "."));
                                            return 1;
                                        })))
                        .then(ClientCommandManager.literal("set")
                                .then(ClientCommandManager.argument("option", StringArgumentType.word())
                                        .suggests((context, builder) -> net.minecraft.command.CommandSource.suggestMatching(
                                                ModConfig.commandToggleKeys(), builder))
                                        .then(ClientCommandManager.argument("enabled", BoolArgumentType.bool())
                                                .executes(context -> {
                                                    String option = StringArgumentType.getString(context, "option");
                                                    if (!ModConfig.isKnownToggle(option)) {
                                                        context.getSource().sendError(Text.literal("Unknown option: " + option));
                                                        return 0;
                                                    }
                                                    boolean enabled = BoolArgumentType.getBool(context, "enabled");
                                                    ModConfig.setToggle(option, enabled);
                                                    context.getSource().sendFeedback(Text.literal(option + " set to "
                                                            + (enabled ? "ON" : "OFF") + "."));
                                                    return 1;
                                                }))))));
    }
}
