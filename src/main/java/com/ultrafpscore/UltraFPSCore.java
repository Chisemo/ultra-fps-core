/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.brigadier.CommandDispatcher
 *  net.fabricmc.api.ClientModInitializer
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback
 *  net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
 *  net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback
 *  net.minecraft.class_310
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 */
package com.ultrafpscore;

import com.mojang.brigadier.CommandDispatcher;
import com.ultrafpscore.command.FPSCommand;
import com.ultrafpscore.config.FPSSettings;
import com.ultrafpscore.hardware.HardwareDetector;
import com.ultrafpscore.optimizer.AdaptiveController;
import com.ultrafpscore.optimizer.AsyncChunkBuilder;
import com.ultrafpscore.optimizer.C2MELike;
import com.ultrafpscore.optimizer.ChunkCuller;
import com.ultrafpscore.optimizer.CullLessLeaves;
import com.ultrafpscore.optimizer.DynamicTickScheduler;
import com.ultrafpscore.optimizer.EntityCuller;
import com.ultrafpscore.optimizer.GpuOptimizer;
import com.ultrafpscore.optimizer.GraphOcclusionCuller;
import com.ultrafpscore.optimizer.ImmediateRenderOpt;
import com.ultrafpscore.optimizer.KryptonLike;
import com.ultrafpscore.optimizer.LazyDFU;
import com.ultrafpscore.optimizer.LithiumMobAI;
import com.ultrafpscore.optimizer.MemoryOptimizer;
import com.ultrafpscore.optimizer.MobtimizationsAI;
import com.ultrafpscore.optimizer.MoreCullingOpt;
import com.ultrafpscore.optimizer.NetworkThrottle;
import com.ultrafpscore.optimizer.PhoneOptimizer;
import com.ultrafpscore.render.UltraRenderSectionManager;
import com.ultrafpscore.render.culling.FaceCuller;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.class_310;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Environment(value=EnvType.CLIENT)
public class UltraFPSCore
implements ClientModInitializer {
    public static final String MOD_ID = "ultrafpscore";
    public static final String MOD_VERSION = "9.0.0";
    public static double camX;
    public static double camY;
    public static double camZ;
    public static FaceCuller faceCuller;
    public static final Logger LOGGER;
    public static FPSSettings settings;
    public static HardwareDetector hardware;
    public static ChunkCuller chunkCuller;
    public static EntityCuller entityCuller;
    public static AdaptiveController adaptive;
    public static GpuOptimizer gpuOpt;
    public static GraphOcclusionCuller graphCuller;
    public static LithiumMobAI lithiumAI;
    public static MemoryOptimizer memOpt;
    public static AsyncChunkBuilder asyncChunks;
    public static MobtimizationsAI mobtimAI;
    public static ImmediateRenderOpt immediateOpt;
    public static DynamicTickScheduler tickScheduler;
    public static CullLessLeaves cullLeaves;
    public static NetworkThrottle netThrottle;
    public static C2MELike c2me;
    public static KryptonLike krypton;
    public static MoreCullingOpt moreCulling;
    public static UltraRenderSectionManager sectionManager;
    public static PhoneOptimizer phoneOpt;
    private static long tick;

    public void onInitializeClient() {
        LOGGER.info("[UltraFPSCore] Starting v{}", (Object)MOD_VERSION);
        hardware = new HardwareDetector();
        hardware.detect();
        settings = FPSSettings.load(hardware);
        LOGGER.info("[UltraFPSCore] Config: {}", (Object)settings.summary());
        chunkCuller = new ChunkCuller(settings);
        entityCuller = new EntityCuller(settings);
        adaptive = new AdaptiveController(settings);
        gpuOpt = new GpuOptimizer(settings, hardware);
        graphCuller = new GraphOcclusionCuller(settings);
        lithiumAI = new LithiumMobAI(settings);
        memOpt = new MemoryOptimizer(settings);
        asyncChunks = new AsyncChunkBuilder(settings);
        mobtimAI = new MobtimizationsAI(settings);
        immediateOpt = new ImmediateRenderOpt(settings);
        tickScheduler = new DynamicTickScheduler(settings);
        cullLeaves = new CullLessLeaves(settings);
        netThrottle = new NetworkThrottle(settings);
        c2me = new C2MELike(settings);
        krypton = new KryptonLike(settings);
        moreCulling = new MoreCullingOpt(settings);
        sectionManager = new UltraRenderSectionManager(settings);
        phoneOpt = new PhoneOptimizer(settings, hardware);
        faceCuller = new FaceCuller();
        LazyDFU.apply();
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            adaptive.onTick(client, ++tick);
            gpuOpt.onTick(client, tick);
            memOpt.onTick(client, tick);
            netThrottle.onTick();
            c2me.onTick(client, tick);
            krypton.onTick(client, tick);
            moreCulling.onTick(client, tick);
            phoneOpt.onTick(client, tick);
            lithiumAI.onTick(tick);
            mobtimAI.onTick(tick);
            asyncChunks.onTick(client, tick);
            if (client.field_1724 != null) {
                immediateOpt.updateCamera(client.field_1724.method_23317(), client.field_1724.method_23318(), client.field_1724.method_23321());
            }
        });
        ClientCommandRegistrationCallback.EVENT.register((d, r) -> FPSCommand.register((CommandDispatcher<FabricClientCommandSource>)d));
        HudRenderCallback.EVENT.register((ctx, delta) -> {
            if (!UltraFPSCore.settings.showOverlay) {
                return;
            }
            class_310 mc = class_310.method_1551();
            if (mc == null || mc.field_1690.field_1866) {
                return;
            }
            int fps = mc.method_47599();
            int col = fps >= UltraFPSCore.settings.adaptiveTargetFps ? 0x55FF55 : (fps >= (int)((double)UltraFPSCore.settings.adaptiveTargetFps * 0.75) ? 0xFFFF55 : 0xFF5555);
            ctx.method_25303(mc.field_1772, String.format("FPS:%d [%s] Q:%s", new Object[]{fps, UltraFPSCore.settings.profile, adaptive.getLevel()}), 2, 2, col);
            ctx.method_25303(mc.field_1772, String.format("Cull: graph=%.0f%% sect=%d ent=%d", graphCuller.getSkipRate(), graphCuller.getVisibleCount(), entityCuller.getCulledRender()), 2, 12, 0x888888);
            if (gpuOpt.isDynLightActive()) {
                ctx.method_25303(mc.field_1772, "Light:" + gpuOpt.getDynLightLevel(), 2, 22, 0xFFFF55);
            }
        });
        LOGGER.info("[UltraFPSCore] Ready v{}. Profile={}", (Object)MOD_VERSION, (Object)UltraFPSCore.settings.profile);
    }

    public static long getTick() {
        return tick;
    }

    static {
        LOGGER = LoggerFactory.getLogger((String)MOD_ID);
        tick = 0L;
    }
}

