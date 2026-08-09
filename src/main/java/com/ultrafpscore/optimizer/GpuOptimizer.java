/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.loader.api.FabricLoader
 *  net.minecraft.class_1657
 *  net.minecraft.class_2338
 *  net.minecraft.class_310
 *  net.minecraft.class_315
 *  net.minecraft.class_4063
 *  net.minecraft.class_4066
 *  net.minecraft.class_5365
 */
package com.ultrafpscore.optimizer;

import com.ultrafpscore.UltraFPSCore;
import com.ultrafpscore.config.FPSSettings;
import com.ultrafpscore.hardware.HardwareDetector;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_1657;
import net.minecraft.class_2338;
import net.minecraft.class_310;
import net.minecraft.class_315;
import net.minecraft.class_4063;
import net.minecraft.class_4066;
import net.minecraft.class_5365;

public class GpuOptimizer {
    private final FPSSettings settings;
    private final HardwareDetector hw;
    private final boolean hasSodium;
    private static final Map<String, Integer> LIGHT_ITEMS = Map.of("torch", 14, "lantern", 15, "sea_lantern", 15, "glowstone", 15, "lava_bucket", 15, "blaze_rod", 10, "soul_torch", 10, "end_rod", 14, "shroomlight", 15);
    private int dynLightLevel = 0;
    private class_2338 dynLightPos = null;

    public GpuOptimizer(FPSSettings settings, HardwareDetector hw) {
        this.settings = settings;
        this.hw = hw;
        this.hasSodium = this.isLoaded("sodium");
    }

    private boolean isLoaded(String id) {
        try {
            return FabricLoader.getInstance().isModLoaded(id);
        }
        catch (Exception e) {
            return false;
        }
    }

    public void onTick(class_310 mc, long tick) {
        if (tick == 10L) {
            this.hw.detectGpuWhenReady();
            if ("AUTO".equalsIgnoreCase(this.settings.profile)) {
                this.settings.applyProfile(this.hw.getProfile());
                this.settings.save();
            }
            this.applyOptions(mc);
        }
        if (this.settings.dynamicLights && tick % 2L == 0L && mc.field_1724 != null) {
            this.updateDynamicLights((class_1657)mc.field_1724);
        }
    }

    public void applyOptions(class_310 mc) {
        class_4066 pm;
        int targetPar;
        if (mc == null || mc.field_1690 == null) {
            return;
        }
        class_315 opts = mc.field_1690;
        int targetRD = 16;
        if ((Integer)opts.method_42503().method_41753() > targetRD) {
            opts.method_42503().method_41748(targetRD);
        }
        if (this.settings.simulationDistance > 0 && (Integer)opts.method_42510().method_41753() > this.settings.simulationDistance) {
            opts.method_42510().method_41748(this.settings.simulationDistance);
        }
        if (this.settings.fastClouds) {
            opts.method_42528().method_41748(class_4063.field_18163);
        }
        if (!this.hasSodium && this.settings.fastLeaves) {
            opts.method_42534().method_41748(class_5365.field_25427);
        }
        int n = targetPar = UltraFPSCore.adaptive != null ? UltraFPSCore.adaptive.getParticles() : this.settings.maxParticles;
        pm = targetPar <= 128 ? class_4066.field_18199 : targetPar <= 512 ? class_4066.field_18198 : null;
        if (pm != null) {
            opts.method_42475().method_41748(pm);
        }
        opts.method_42563().method_41748(0);
        mc.method_24041(0);
        if (this.settings.noAO && !this.hasSodium) {
            opts.method_41792().method_41748(false);
        }
        try {
            opts.method_42510().method_41748(5);
        }
        catch (Exception exception) {
            // empty catch block
        }
        try {
            if ((Integer)opts.method_41805().method_41753() > 0) {
                opts.method_41805().method_41748(0);
            }
        }
        catch (Exception exception) {
            // empty catch block
        }
        try {
            opts.method_42517().method_41748(0.1);
        }
        catch (Exception exception) {
            // empty catch block
        }
        if (!this.hasSodium) {
            opts.method_42534().method_41748(class_5365.field_25427);
        }
        try {
            opts.method_42435().method_41748(false);
        }
        catch (Exception exception) {
            // empty catch block
        }
        opts.method_42528().method_41748(class_4063.field_18162);
        opts.method_42475().method_41748(class_4066.field_18199);
        opts.method_1640();
        if (mc.field_1769 != null) {
            mc.field_1769.method_3292();
        }
        if (UltraFPSCore.cullLeaves != null) {
            UltraFPSCore.cullLeaves.apply(mc);
        }
        UltraFPSCore.LOGGER.info("[UltraFPSCore] Options applied: profile={} GPU={}", (Object)this.settings.profile, (Object)this.hw.getRenderer());
    }

    private void updateDynamicLights(class_1657 player) {
    }

    public int getDynLightLevel() {
        return this.dynLightLevel;
    }

    public class_2338 getDynLightPos() {
        return this.dynLightPos;
    }

    public boolean isDynLightActive() {
        return this.settings.dynamicLights && this.dynLightLevel > 0;
    }
}
