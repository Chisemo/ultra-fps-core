/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1308
 *  net.minecraft.class_1657
 *  net.minecraft.class_243
 *  net.minecraft.class_310
 */
package com.ultrafpscore.optimizer;

import com.ultrafpscore.config.FPSSettings;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.class_1297;
import net.minecraft.class_1308;
import net.minecraft.class_1657;
import net.minecraft.class_243;
import net.minecraft.class_310;

public class LithiumMobAI {
    private final FPSSettings settings;
    private final Map<Integer, CachedTarget> targetCache = new HashMap<Integer, CachedTarget>(64);
    private long lastCacheClean = 0L;
    private long skippedAI = 0L;
    private long totalAI = 0L;

    public LithiumMobAI(FPSSettings settings) {
        this.settings = settings;
    }

    public boolean shouldTickAI(class_1297 entity, long tick) {
        boolean doTick;
        if (!this.settings.lithiumAI) {
            return true;
        }
        if (!(entity instanceof class_1308)) {
            return true;
        }
        class_1308 mob = (class_1308)entity;
        ++this.totalAI;
        class_310 mc = class_310.method_1551();
        if (mc.field_1724 == null) {
            return true;
        }
        if (mob.method_5968() instanceof class_1657) {
            return true;
        }
        class_243 ep = entity.method_19538();
        class_243 pp = mc.field_1724.method_19538();
        double dx = ep.field_1352 - pp.field_1352;
        double dy = ep.field_1351 - pp.field_1351;
        double dz = ep.field_1350 - pp.field_1350;
        double distSq = dx * dx + dy * dy + dz * dz;
        CachedTarget cached = this.targetCache.get(entity.method_5628());
        if (cached == null) {
            cached = new CachedTarget();
            this.targetCache.put(entity.method_5628(), cached);
        }
        cached.distSq = distSq;
        cached.lastUpdate = tick;
        int skipRate = distSq < 576.0 ? 1 : (distSq < 2304.0 ? 2 : 4);
        boolean bl = doTick = tick % (long)skipRate == (long)(entity.method_5628() % skipRate);
        if (!doTick) {
            ++this.skippedAI;
        }
        return doTick;
    }

    public boolean shouldPathfind(class_1297 entity, long tick) {
        if (!this.settings.lithiumAI) {
            return true;
        }
        CachedTarget cached = this.targetCache.get(entity.method_5628());
        if (cached == null) {
            return true;
        }
        if (cached.distSq < 256.0) {
            return true;
        }
        if (cached.distSq < 1024.0) {
            return tick % 3L == 0L;
        }
        return tick % 6L == 0L;
    }

    public void onTick(long tick) {
        if (tick - this.lastCacheClean > 200L) {
            this.targetCache.entrySet().removeIf(e -> tick - ((CachedTarget)e.getValue()).lastUpdate > 200L);
            this.lastCacheClean = tick;
        }
    }

    public long getSkippedAI() {
        return this.skippedAI;
    }

    public long getTotalAI() {
        return this.totalAI;
    }

    public double getSkipRate() {
        return this.totalAI == 0L ? 0.0 : (double)this.skippedAI / (double)this.totalAI * 100.0;
    }

    private static class CachedTarget {
        double distSq = 0.0;
        long lastUpdate = 0L;

        private CachedTarget() {
        }
    }
}

