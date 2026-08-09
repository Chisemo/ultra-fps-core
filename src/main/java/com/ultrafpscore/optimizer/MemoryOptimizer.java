/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 */
package com.ultrafpscore.optimizer;

import com.ultrafpscore.UltraFPSCore;
import com.ultrafpscore.config.FPSSettings;
import net.minecraft.class_310;

public class MemoryOptimizer {
    private final FPSSettings settings;
    private long lastGC = 0L;
    private long lastCheck = 0L;
    private double memUsage = 0.0;
    private long usedMB = 0L;
    private long maxMB = 0L;
    private boolean highPressure = false;
    private long gcCount = 0L;
    private static final long GC_COOLDOWN_MS = 30000L;
    private static final long GC_COOLDOWN_ACTIVE_MS = 60000L;

    public MemoryOptimizer(FPSSettings settings) {
        this.settings = settings;
        this.maxMB = Runtime.getRuntime().maxMemory() / 1024L / 1024L;
    }

    public void onTick(class_310 mc, long tick) {
        if (!this.settings.memoryOptimizer || tick % 40L != 0L) {
            return;
        }
        Runtime rt = Runtime.getRuntime();
        long used = rt.totalMemory() - rt.freeMemory();
        this.usedMB = used / 1024L / 1024L;
        this.memUsage = (double)used / (double)rt.maxMemory();
        this.highPressure = this.memUsage > 0.85;
        long now = System.currentTimeMillis();
        if (this.highPressure) {
            if (now - this.lastGC > 30000L) {
                this.triggerGC(now, "high pressure");
            }
        } else if (this.memUsage > 0.7 && mc.field_1724 != null) {
            boolean hasFpsHeadroom;
            boolean playerIdle = mc.field_1724.method_18798().method_1027() < 0.01;
            int fps = mc.method_47599();
            boolean bl = hasFpsHeadroom = (double)fps > (double)this.settings.adaptiveTargetFps * 1.2;
            if (playerIdle && hasFpsHeadroom && now - this.lastGC > 60000L) {
                this.triggerGC(now, "idle window");
            }
        }
    }

    private void triggerGC(long now, String reason) {
        System.gc();
        this.lastGC = now;
        ++this.gcCount;
        UltraFPSCore.LOGGER.info("[UltraFPSCore] GC triggered: {} mem={}MB/{}MB ({:.0f}%)", new Object[]{reason, this.usedMB, this.maxMB, this.memUsage * 100.0});
    }

    public boolean isHighPressure() {
        return this.highPressure;
    }

    public double getUsage() {
        return this.memUsage;
    }

    public long getUsedMB() {
        return this.usedMB;
    }

    public long getMaxMB() {
        return this.maxMB;
    }

    public long getGcCount() {
        return this.gcCount;
    }
}

