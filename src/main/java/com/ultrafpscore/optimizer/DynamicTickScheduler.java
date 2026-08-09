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
import net.minecraft.class_1297;
import net.minecraft.class_1308;
import net.minecraft.class_1657;
import net.minecraft.class_243;
import net.minecraft.class_310;

public class DynamicTickScheduler {
    private final FPSSettings settings;
    private long distributed = 0L;
    private long full = 0L;

    public DynamicTickScheduler(FPSSettings settings) {
        this.settings = settings;
    }

    public int getTickRate(class_1297 entity, long tick) {
        if (!this.settings.dynamicTick) {
            return 1;
        }
        if (!(entity instanceof class_1308)) {
            return 1;
        }
        class_1308 mob = (class_1308)entity;
        if (mob.method_5968() instanceof class_1657) {
            ++this.full;
            return 1;
        }
        class_310 mc = class_310.method_1551();
        if (mc.field_1724 == null) {
            return 1;
        }
        class_243 ep = entity.method_19538();
        class_243 pp = mc.field_1724.method_19538();
        double dx = ep.field_1352 - pp.field_1352;
        double dy = ep.field_1351 - pp.field_1351;
        double dz = ep.field_1350 - pp.field_1350;
        double distSq = dx * dx + dy * dy + dz * dz;
        int rate = distSq < 144.0 ? 1 : (distSq < 576.0 ? 2 : (distSq < 1600.0 ? 4 : 8));
        if (rate > 1) {
            boolean shouldTick;
            boolean bl = shouldTick = tick % (long)rate == (long)(Math.abs(entity.method_5628()) % rate);
            if (!shouldTick) {
                ++this.distributed;
                return -1;
            }
        }
        ++this.full;
        return rate;
    }

    public boolean shouldTick(class_1297 entity, long tick) {
        return this.getTickRate(entity, tick) != -1;
    }

    public long getDistributed() {
        return this.distributed;
    }

    public long getFull() {
        return this.full;
    }

    public double getSavingPct() {
        long total = this.distributed + this.full;
        return total == 0L ? 0.0 : (double)this.distributed / (double)total * 100.0;
    }
}

