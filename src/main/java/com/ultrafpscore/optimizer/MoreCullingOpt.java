/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2680
 *  net.minecraft.class_310
 */
package com.ultrafpscore.optimizer;

import com.ultrafpscore.config.FPSSettings;
import net.minecraft.class_2680;
import net.minecraft.class_310;

public class MoreCullingOpt {
    private final FPSSettings settings;
    private double camX;
    private double camY;
    private double camZ;
    private boolean skyBlocked = false;
    private long skippedPart = 0L;
    private long skippedSigns = 0L;
    private long skippedSky = 0L;

    public MoreCullingOpt(FPSSettings settings) {
        this.settings = settings;
    }

    public void onTick(class_310 mc, long tick) {
        if (mc.field_1724 == null) {
            return;
        }
        this.camX = mc.field_1724.method_23317();
        this.camY = mc.field_1724.method_23318();
        this.camZ = mc.field_1724.method_23321();
        if (tick % 5L == 0L && mc.field_1687 != null) {
            class_2680 above = mc.field_1687.method_8320(mc.field_1724.method_24515().method_10084());
            this.skyBlocked = above.method_26225();
        }
    }

    public boolean shouldSpawnParticle(double x, double y, double z) {
        if (!this.settings.moreCulling) {
            return true;
        }
        double dx = x - this.camX;
        double dy = y - this.camY;
        double dz = z - this.camZ;
        double distSq = dx * dx + dy * dy + dz * dz;
        if (distSq > 1024.0) {
            ++this.skippedPart;
            return false;
        }
        return true;
    }

    public boolean shouldRenderSignText(double x, double y, double z) {
        boolean render;
        if (!this.settings.moreCulling) {
            return true;
        }
        double dx = x - this.camX;
        double dy = y - this.camY;
        double dz = z - this.camZ;
        boolean bl = render = dx * dx + dy * dy + dz * dz <= 64.0;
        if (!render) {
            ++this.skippedSigns;
        }
        return render;
    }

    public boolean shouldRenderSky() {
        if (!this.settings.moreCulling) {
            return true;
        }
        if (this.skyBlocked) {
            ++this.skippedSky;
            return false;
        }
        return true;
    }

    public boolean shouldRenderVoid() {
        if (!this.settings.moreCulling) {
            return true;
        }
        return this.camY < 16.0;
    }

    public boolean isSkyBlocked() {
        return this.skyBlocked;
    }

    public long getSkippedParticles() {
        return this.skippedPart;
    }

    public long getSkippedSigns() {
        return this.skippedSigns;
    }

    public long getSkippedSky() {
        return this.skippedSky;
    }
}

