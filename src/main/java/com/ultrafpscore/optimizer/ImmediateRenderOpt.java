/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_243
 */
package com.ultrafpscore.optimizer;

import com.ultrafpscore.config.FPSSettings;
import net.minecraft.class_1297;
import net.minecraft.class_243;

public class ImmediateRenderOpt {
    private final FPSSettings settings;
    private double camX;
    private double camY;
    private double camZ;
    private long skippedShadows = 0L;
    private long skippedLabels = 0L;
    private long skippedEquip = 0L;

    public ImmediateRenderOpt(FPSSettings settings) {
        this.settings = settings;
    }

    public void updateCamera(double cx, double cy, double cz) {
        this.camX = cx;
        this.camY = cy;
        this.camZ = cz;
    }

    public boolean shouldRenderShadow(class_1297 entity) {
        boolean render;
        if (!this.settings.immediateOpt) {
            return true;
        }
        class_243 p = entity.method_19538();
        double dx = p.field_1352 - this.camX;
        double dy = p.field_1351 - this.camY;
        double dz = p.field_1350 - this.camZ;
        double distSq = dx * dx + dy * dy + dz * dz;
        boolean bl = render = distSq < 144.0;
        if (!render) {
            ++this.skippedShadows;
        }
        return render;
    }

    public boolean shouldRenderLabel(class_1297 entity) {
        boolean render;
        if (!this.settings.immediateOpt) {
            return true;
        }
        class_243 p = entity.method_19538();
        double dx = p.field_1352 - this.camX;
        double dy = p.field_1351 - this.camY;
        double dz = p.field_1350 - this.camZ;
        double distSq = dx * dx + dy * dy + dz * dz;
        boolean bl = render = distSq < 1024.0;
        if (!render) {
            ++this.skippedLabels;
        }
        return render;
    }

    public int getEquipmentLOD(class_1297 entity) {
        if (!this.settings.immediateOpt) {
            return 0;
        }
        class_243 p = entity.method_19538();
        double dx = p.field_1352 - this.camX;
        double dy = p.field_1351 - this.camY;
        double dz = p.field_1350 - this.camZ;
        double distSq = dx * dx + dy * dy + dz * dz;
        if (distSq > 2304.0) {
            ++this.skippedEquip;
            return 2;
        }
        if (distSq > 576.0) {
            return 1;
        }
        return 0;
    }

    public boolean shouldRenderFire(class_1297 entity) {
        if (!this.settings.immediateOpt) {
            return true;
        }
        class_243 p = entity.method_19538();
        double dx = p.field_1352 - this.camX;
        double dy = p.field_1351 - this.camY;
        double dz = p.field_1350 - this.camZ;
        return dx * dx + dy * dy + dz * dz < 1024.0;
    }

    public long getSkippedShadows() {
        return this.skippedShadows;
    }

    public long getSkippedLabels() {
        return this.skippedLabels;
    }

    public long getSkippedEquip() {
        return this.skippedEquip;
    }
}

