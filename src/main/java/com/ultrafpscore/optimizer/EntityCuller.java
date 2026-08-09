/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1308
 *  net.minecraft.class_1657
 *  net.minecraft.class_2338
 *  net.minecraft.class_238
 *  net.minecraft.class_243
 *  net.minecraft.class_2680
 *  net.minecraft.class_310
 *  org.joml.FrustumIntersection
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 */
package com.ultrafpscore.optimizer;

import com.ultrafpscore.config.FPSSettings;
import net.minecraft.class_1297;
import net.minecraft.class_1308;
import net.minecraft.class_1657;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import org.joml.FrustumIntersection;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

public class EntityCuller {
    private final FPSSettings settings;
    private final FrustumIntersection frustum = new FrustumIntersection();
    private double camX;
    private double camY;
    private double camZ;
    private double fogDistSq = 0.0;
    private long culledRender = 0L;
    private long culledTick = 0L;

    public EntityCuller(FPSSettings settings) {
        this.settings = settings;
    }

    public void updateCamera(Matrix4f proj, Matrix4f view, double cx, double cy, double cz, int rdChunks) {
        this.camX = cx;
        this.camY = cy;
        this.camZ = cz;
        this.frustum.set((Matrix4fc)new Matrix4f((Matrix4fc)proj).mul((Matrix4fc)view));
        double fog = (double)rdChunks * 16.0 * 0.8;
        this.fogDistSq = fog * fog;
    }

    public boolean shouldRender(class_1297 entity) {
        if (!this.settings.entityCulling) {
            return true;
        }
        if (entity instanceof class_1657) {
            return true;
        }
        class_243 pos = entity.method_19538();
        double dx = pos.field_1352 - this.camX;
        double dy = pos.field_1351 - this.camY;
        double dz = pos.field_1350 - this.camZ;
        double distSq = dx * dx + dy * dy + dz * dz;
        double rd = this.settings.entityRenderDist;
        if (distSq > rd * rd) {
            ++this.culledRender;
            return false;
        }
        if (this.settings.fogCulling && distSq > this.fogDistSq) {
            ++this.culledRender;
            return false;
        }
        if (this.settings.frustumCulling) {
            class_238 bb = entity.method_5829();
            boolean visible = this.frustum.testAab((float)(bb.field_1323 - this.camX), (float)(bb.field_1322 - this.camY), (float)(bb.field_1321 - this.camZ), (float)(bb.field_1320 - this.camX), (float)(bb.field_1325 - this.camY), (float)(bb.field_1324 - this.camZ));
            if (!visible) {
                ++this.culledRender;
                return false;
            }
        }
        if (distSq > 256.0 && this.isOccluded(pos)) {
            ++this.culledRender;
            return false;
        }
        return true;
    }

    private boolean isOccluded(class_243 target) {
        class_310 mc = class_310.method_1551();
        if (mc.field_1687 == null) {
            return false;
        }
        double dx = target.field_1352 - this.camX;
        double dy = target.field_1351 - this.camY;
        double dz = target.field_1350 - this.camZ;
        int blocked = 0;
        for (int i = 1; i <= 4; ++i) {
            double t = (double)i / 4.0;
            try {
                class_2680 state = mc.field_1687.method_8320(class_2338.method_49637((double)(this.camX + dx * t), (double)(this.camY + dy * t), (double)(this.camZ + dz * t)));
                if (!state.method_26225()) continue;
                ++blocked;
                continue;
            }
            catch (Exception e) {
                return false;
            }
        }
        return blocked >= 3;
    }

    public boolean shouldTick(class_1297 entity, long tick) {
        boolean shouldTick;
        class_1308 mob;
        if (!this.settings.entityCulling) {
            return true;
        }
        if (entity instanceof class_1657) {
            return true;
        }
        if (entity instanceof class_1308 && (mob = (class_1308)entity).method_5968() instanceof class_1657) {
            return true;
        }
        class_310 mc = class_310.method_1551();
        if (mc.field_1724 == null) {
            return true;
        }
        class_243 pp = mc.field_1724.method_19538();
        class_243 ep = entity.method_19538();
        double dx = ep.field_1352 - pp.field_1352;
        double dy = ep.field_1351 - pp.field_1351;
        double dz = ep.field_1350 - pp.field_1350;
        double d2 = dx * dx + dy * dy + dz * dz;
        if (d2 < 256.0) {
            return true;
        }
        int skip = d2 < 1024.0 ? 2 : (d2 < this.settings.entityCullDist * this.settings.entityCullDist ? this.settings.entitySkipFactor : this.settings.entitySkipFactor * 2);
        boolean bl = shouldTick = tick % (long)skip == (long)(Math.abs(entity.method_5628()) % skip);
        if (!shouldTick) {
            ++this.culledTick;
        }
        return shouldTick;
    }

    public double getCamX() {
        return this.camX;
    }

    public double getCamY() {
        return this.camY;
    }

    public double getCamZ() {
        return this.camZ;
    }

    public long getCulledRender() {
        return this.culledRender;
    }

    public long getCulledTick() {
        return this.culledTick;
    }
}

