/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 */
package com.ultrafpscore.optimizer;

import com.ultrafpscore.UltraFPSCore;
import com.ultrafpscore.config.FPSSettings;
import com.ultrafpscore.hardware.HardwareDetector;
import net.minecraft.class_310;

public class PhoneOptimizer {
    private final FPSSettings settings;
    private final HardwareDetector hw;
    private boolean thermalThrottle = false;
    private long lastThermalCheck = 0L;
    private int throttleLevel = 0;
    private static final String RECOMMENDED_JVM_ARGS = "-XX:+UnlockExperimentalVMOptions -XX:+UseG1GC -XX:G1NewSizePercent=20 -XX:G1ReservePercent=20 -XX:MaxGCPauseMillis=50 -XX:G1HeapRegionSize=32M -Dsun.rmi.dgc.server.gcInterval=3600000";

    public PhoneOptimizer(FPSSettings settings, HardwareDetector hw) {
        this.settings = settings;
        this.hw = hw;
        if (hw.isPhone()) {
            UltraFPSCore.LOGGER.info("[UltraFPSCore] Phone mode active! Pojav={}", (Object)hw.isPojav());
            UltraFPSCore.LOGGER.info("[UltraFPSCore] Recommended JVM args: {}", (Object)RECOMMENDED_JVM_ARGS);
        }
    }

    public void onTick(class_310 mc, long tick) {
        if (!this.hw.isPhone()) {
            return;
        }
        if (tick % 100L != 0L) {
            return;
        }
        this.checkThermalThrottle(mc);
        this.checkMemoryPressure();
    }

    private void checkThermalThrottle(class_310 mc) {
        int target;
        int fps = mc.method_47599();
        if ((double)fps < (double)(target = this.settings.adaptiveTargetFps) * 0.5) {
            this.throttleLevel = 2;
            this.thermalThrottle = true;
            UltraFPSCore.LOGGER.warn("[UltraFPSCore] Thermal throttle detected! FPS={}", (Object)fps);
        } else if ((double)fps < (double)target * 0.7) {
            this.throttleLevel = 1;
            this.thermalThrottle = true;
        } else {
            this.throttleLevel = 0;
            this.thermalThrottle = false;
        }
    }

    private void checkMemoryPressure() {
        Runtime rt = Runtime.getRuntime();
        long freeMB = rt.freeMemory() / 1024L / 1024L;
        if (freeMB < 200L) {
            System.gc();
            UltraFPSCore.LOGGER.warn("[UltraFPSCore] Critical memory on phone: {}MB free", (Object)freeMB);
        }
    }

    public boolean isGLCallSafe(String feature) {
        if (!this.hw.isPojav()) {
            return true;
        }
        return switch (feature) {
            case "geometry_shader" -> false;
            case "compute_shader" -> false;
            case "multidraw" -> false;
            case "vao" -> true;
            case "vbo" -> true;
            case "texture2d" -> true;
            default -> true;
        };
    }

    public boolean isThermalThrottling() {
        return this.thermalThrottle;
    }

    public int getThrottleLevel() {
        return this.throttleLevel;
    }

    public String getRecommendedArgs() {
        return RECOMMENDED_JVM_ARGS;
    }
}

