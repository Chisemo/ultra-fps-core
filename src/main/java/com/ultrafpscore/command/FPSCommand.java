/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.brigadier.CommandDispatcher
 *  com.mojang.brigadier.arguments.ArgumentType
 *  com.mojang.brigadier.arguments.StringArgumentType
 *  com.mojang.brigadier.builder.LiteralArgumentBuilder
 *  com.mojang.brigadier.context.CommandContext
 *  net.fabricmc.fabric.api.client.command.v2.ClientCommandManager
 *  net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource
 *  net.minecraft.class_2561
 *  net.minecraft.class_310
 */
package com.ultrafpscore.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.ultrafpscore.UltraFPSCore;
import com.ultrafpscore.config.FPSSettings;
import com.ultrafpscore.hardware.HardwareDetector;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.class_2561;
import net.minecraft.class_310;

public class FPSCommand {
    public static void register(CommandDispatcher<FabricClientCommandSource> d) {
        d.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)ClientCommandManager.literal((String)"fps").then(ClientCommandManager.literal((String)"info").executes(FPSCommand::info))).then(ClientCommandManager.literal((String)"overlay").executes(FPSCommand::overlay))).then(ClientCommandManager.literal((String)"reload").executes(FPSCommand::reload))).then(ClientCommandManager.literal((String)"profile").then(ClientCommandManager.argument((String)"name", (ArgumentType)StringArgumentType.word()).suggests((ctx, b) -> {
            b.suggest("ultra");
            b.suggest("low");
            b.suggest("medium");
            b.suggest("high");
            return b.buildFuture();
        }).executes(FPSCommand::setProfile))));
    }

    private static int info(CommandContext<FabricClientCommandSource> ctx) {
        FabricClientCommandSource s = (FabricClientCommandSource)ctx.getSource();
        s.sendFeedback((class_2561)class_2561.method_43470((String)"\u00a76=== UltraFPSCore v9.0.0 ==="));
        s.sendFeedback((class_2561)class_2561.method_43470((String)("\u00a77GPU: \u00a7f" + UltraFPSCore.hardware.getRenderer() + " \u00a78(" + UltraFPSCore.hardware.getVramMB() + "MB " + String.valueOf((Object)UltraFPSCore.hardware.getGpuTier()) + ")")));
        s.sendFeedback((class_2561)class_2561.method_43470((String)("\u00a77Profile: \u00a7a" + UltraFPSCore.settings.profile + "  \u00a77Q-Level: \u00a7f" + String.valueOf((Object)UltraFPSCore.adaptive.getLevel()) + "  \u00a77Avg FPS: \u00a7f" + UltraFPSCore.adaptive.getLastAvgFps())));
        s.sendFeedback((class_2561)class_2561.method_43470((String)String.format("\u00a77Chunk culling: \u00a7f%.1f%% skipped (%d/%d sections)", UltraFPSCore.chunkCuller.getSkipRate(), UltraFPSCore.chunkCuller.getSkipped(), UltraFPSCore.chunkCuller.getTotal())));
        s.sendFeedback((class_2561)class_2561.method_43470((String)String.format("\u00a77Entity culling: \u00a7frender=%d tick=%d", UltraFPSCore.entityCuller.getCulledRender(), UltraFPSCore.entityCuller.getCulledTick())));
        s.sendFeedback((class_2561)class_2561.method_43470((String)String.format("\u00a77Dynamic light: \u00a7f%s level=%d", UltraFPSCore.gpuOpt.isDynLightActive() ? "\u00a7aON" : "OFF", UltraFPSCore.gpuOpt.getDynLightLevel())));
        s.sendFeedback((class_2561)class_2561.method_43470((String)String.format("\u00a77AI skip: \u00a7f%.1f%% (%d/%d)  \u00a77Mem: \u00a7f%dMB/%dMB (%.0f%%)", UltraFPSCore.lithiumAI.getSkipRate(), UltraFPSCore.lithiumAI.getSkippedAI(), UltraFPSCore.lithiumAI.getTotalAI(), UltraFPSCore.memOpt.getUsedMB(), UltraFPSCore.memOpt.getMaxMB(), UltraFPSCore.memOpt.getUsage() * 100.0)));
        s.sendFeedback((class_2561)class_2561.method_43470((String)String.format("\u00a77Async chunks: \u00a7fprepared=%d hits=%d queue=%d", UltraFPSCore.asyncChunks.getPreparedCount(), UltraFPSCore.asyncChunks.getCacheHits(), UltraFPSCore.asyncChunks.getQueueSize())));
        s.sendFeedback((class_2561)class_2561.method_43470((String)String.format("\u00a77Graph occlusion: \u00a7fvisible=%d skip=%.1f%%", UltraFPSCore.graphCuller.getVisibleCount(), UltraFPSCore.graphCuller.getSkipRate())));
        return 1;
    }

    private static int setProfile(CommandContext<FabricClientCommandSource> ctx) {
        String name = StringArgumentType.getString(ctx, (String)"name").toLowerCase();
        HardwareDetector.Profile p = switch (name) {
            case "ultra", "ultra_low" -> HardwareDetector.Profile.ULTRA_LOW;
            case "low" -> HardwareDetector.Profile.LOW;
            case "medium" -> HardwareDetector.Profile.MEDIUM;
            case "high" -> HardwareDetector.Profile.HIGH;
            default -> null;
        };
        if (p == null) {
            ((FabricClientCommandSource)ctx.getSource()).sendError((class_2561)class_2561.method_43470((String)"ultra | low | medium | high"));
            return 0;
        }
        UltraFPSCore.hardware.forceProfile(p);
        UltraFPSCore.settings.applyProfile(p);
        UltraFPSCore.settings.save();
        UltraFPSCore.gpuOpt.applyOptions(class_310.method_1551());
        ((FabricClientCommandSource)ctx.getSource()).sendFeedback((class_2561)class_2561.method_43470((String)("\u00a7a[UltraFPSCore] Profile -> " + String.valueOf((Object)p))));
        return 1;
    }

    private static int overlay(CommandContext<FabricClientCommandSource> ctx) {
        UltraFPSCore.settings.showOverlay = !UltraFPSCore.settings.showOverlay;
        UltraFPSCore.settings.save();
        ((FabricClientCommandSource)ctx.getSource()).sendFeedback((class_2561)class_2561.method_43470((String)("\u00a7a[UltraFPSCore] Overlay: " + (UltraFPSCore.settings.showOverlay ? "ON" : "OFF"))));
        return 1;
    }

    private static int reload(CommandContext<FabricClientCommandSource> ctx) {
        UltraFPSCore.settings = FPSSettings.load(UltraFPSCore.hardware);
        ((FabricClientCommandSource)ctx.getSource()).sendFeedback((class_2561)class_2561.method_43470((String)"\u00a7a[UltraFPSCore] Reloaded"));
        return 1;
    }
}
