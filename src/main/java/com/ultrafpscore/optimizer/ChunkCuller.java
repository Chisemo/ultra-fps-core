/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_4184
 *  org.joml.FrustumIntersection
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 */
package com.ultrafpscore.optimizer;

import com.ultrafpscore.UltraFPSCore;
import com.ultrafpscore.config.FPSSettings;
import net.minecraft.class_4184;
import org.joml.FrustumIntersection;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

public class ChunkCuller {
    private final FPSSettings settings;
    private final FrustumIntersection frustum = new FrustumIntersection();
    private double camX;
    private double camY;
    private double camZ;
    private boolean ready = false;
    private long skipped = 0L;
    private long total = 0L;

    public ChunkCuller(FPSSettings settings) {
        this.settings = settings;
    }

    public void update(Matrix4f proj, Matrix4f view, class_4184 camera) {
        this.camX = camera.method_19326().field_1352;
        this.camY = camera.method_19326().field_1351;
        this.camZ = camera.method_19326().field_1350;
        this.frustum.set((Matrix4fc)new Matrix4f((Matrix4fc)proj).mul((Matrix4fc)view));
        this.ready = true;
    }

    public boolean isSectionVisible(int originX, int originY, int originZ) {
        int sz;
        int sy;
        int sx;
        if (!this.settings.chunkFrustumCull || !this.ready) {
            return true;
        }
        ++this.total;
        double dx = (double)(originX + 8) - this.camX;
        double dz = (double)(originZ + 8) - this.camZ;
        if (dx * dx + dz * dz < 1024.0) {
            return true;
        }
        if (UltraFPSCore.sectionManager != null && this.settings.ultraRenderer && !UltraFPSCore.sectionManager.isSectionVisible(originX, originY, originZ)) {
            ++this.skipped;
            return false;
        }
        if (UltraFPSCore.graphCuller != null && !UltraFPSCore.graphCuller.isSectionVisible(sx = originX >> 4, sy = originY >> 4, sz = originZ >> 4)) {
            ++this.skipped;
            return false;
        }
        float minX = (float)((double)originX - this.camX);
        float minY = (float)((double)originY - this.camY);
        float minZ = (float)((double)originZ - this.camZ);
        boolean visible = this.frustum.testAab(minX, minY, minZ, minX + 16.0f, minY + 16.0f, minZ + 16.0f);
        if (!visible) {
            ++this.skipped;
        }
        return visible;
    }

    public boolean isInFogRange(int originX, int originZ, int renderDistChunks) {
        if (!this.settings.fogCulling) {
            return true;
        }
        double dx = (double)(originX + 8) - this.camX;
        double dz = (double)(originZ + 8) - this.camZ;
        double fogDist = (double)renderDistChunks * 16.0 * 0.6;
        return dx * dx + dz * dz <= fogDist * fogDist;
    }

    public boolean shouldRenderInCave(int sectionY, boolean playerUnderground, double playerY) {
        if (!this.settings.caveCulling || !playerUnderground) {
            return true;
        }
        return (double)(sectionY * 16) <= playerY + 32.0;
    }

    public long getSkipped() {
        return this.skipped;
    }

    public long getTotal() {
        return this.total;
    }

    public double getSkipRate() {
        return this.total == 0L ? 0.0 : (double)this.skipped / (double)this.total * 100.0;
    }
}

