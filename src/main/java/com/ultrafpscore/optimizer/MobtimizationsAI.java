/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1308
 *  net.minecraft.class_243
 *  net.minecraft.class_310
 */
package com.ultrafpscore.optimizer;

import com.ultrafpscore.config.FPSSettings;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.class_1297;
import net.minecraft.class_1308;
import net.minecraft.class_243;
import net.minecraft.class_310;

public class MobtimizationsAI {
    private final FPSSettings settings;
    private final Map<Integer, Long> lastPathfind = new HashMap<Integer, Long>(128);
    private long lastClean = 0L;
    private long skippedHazard = 0L;
    private long skippedPathfind = 0L;
    private long skippedTarget = 0L;
    private long total = 0L;

    public MobtimizationsAI(FPSSettings settings) {
        this.settings = settings;
    }

    public boolean shouldHazardScan(class_1297 entity) {
        boolean moving;
        if (!this.settings.mobtimizations) {
            return true;
        }
        ++this.total;
        class_243 vel = entity.method_18798();
        boolean bl = moving = vel.field_1352 * vel.field_1352 + vel.field_1350 * vel.field_1350 > 0.001;
        if (moving) {
            return true;
        }
        ++this.skippedHazard;
        return false;
    }

    public boolean shouldRecalcPath(class_1297 entity, long tick) {
        long minInterval;
        if (!this.settings.mobtimizations) {
            return true;
        }
        int id = entity.method_5628();
        Long last = this.lastPathfind.get(id);
        if (last == null) {
            this.lastPathfind.put(id, tick);
            return true;
        }
        long elapsed = tick - last;
        class_310 mc = class_310.method_1551();
        double distSq = 999999.0;
        if (mc.field_1724 != null) {
            class_243 ep = entity.method_19538();
            class_243 pp = mc.field_1724.method_19538();
            double dx = ep.field_1352 - pp.field_1352;
            double dz = ep.field_1350 - pp.field_1350;
            distSq = dx * dx + dz * dz;
        }
        if (elapsed < (minInterval = distSq < 256.0 ? 5L : (distSq < 1024.0 ? 10L : 20L))) {
            ++this.skippedPathfind;
            return false;
        }
        this.lastPathfind.put(id, tick);
        return true;
    }

    public boolean shouldScanTargets(class_1297 entity, long tick) {
        boolean scan;
        if (!this.settings.mobtimizations) {
            return true;
        }
        if (!(entity instanceof class_1308)) {
            return true;
        }
        class_1308 mob = (class_1308)entity;
        if (mob.method_5968() != null) {
            return true;
        }
        class_310 mc = class_310.method_1551();
        if (mc.field_1724 == null) {
            return true;
        }
        class_243 ep = entity.method_19538();
        class_243 pp = mc.field_1724.method_19538();
        double dx = ep.field_1352 - pp.field_1352;
        double dz = ep.field_1350 - pp.field_1350;
        double distSq = dx * dx + dz * dz;
        if (distSq < 256.0) {
            return true;
        }
        if (distSq < 1024.0) {
            return tick % 3L == (long)(entity.method_5628() % 3);
        }
        boolean bl = scan = tick % 6L == (long)(entity.method_5628() % 6);
        if (!scan) {
            ++this.skippedTarget;
        }
        return scan;
    }

    public void onTick(long tick) {
        if (tick - this.lastClean > 400L) {
            if (this.lastPathfind.size() > 256) {
                this.lastPathfind.clear();
            }
            this.lastClean = tick;
        }
    }

    public long getSkippedHazard() {
        return this.skippedHazard;
    }

    public long getSkippedPathfind() {
        return this.skippedPathfind;
    }

    public long getSkippedTarget() {
        return this.skippedTarget;
    }

    public long getTotal() {
        return this.total;
    }
}

