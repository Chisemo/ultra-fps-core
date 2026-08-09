/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 *  org.joml.FrustumIntersection
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 */
package com.ultrafpscore.optimizer;

import com.ultrafpscore.config.FPSSettings;
import java.util.ArrayDeque;
import java.util.BitSet;
import net.minecraft.class_310;
import org.joml.FrustumIntersection;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

public class GraphOcclusionCuller {
    private final FPSSettings settings;
    private final BitSet visibleSet = new BitSet(65536);
    private final ArrayDeque<Long> queue = new ArrayDeque(1024);
    private final FrustumIntersection frustum = new FrustumIntersection();
    private double camX;
    private double camY;
    private double camZ;
    private int camSX;
    private int camSY;
    private int camSZ;
    private boolean ready = false;
    private int visibleCount = 0;
    private int totalSections = 0;
    private static final int[] DX = new int[]{0, 0, 0, 0, -1, 1};
    private static final int[] DY = new int[]{-1, 1, 0, 0, 0, 0};
    private static final int[] DZ = new int[]{0, 0, -1, 1, 0, 0};

    public GraphOcclusionCuller(FPSSettings settings) {
        this.settings = settings;
    }

    public void update(Matrix4f proj, Matrix4f view, double cx, double cy, double cz, int renderDistChunks) {
        if (!this.settings.graphOcclusion) {
            return;
        }
        this.camX = cx;
        this.camY = cy;
        this.camZ = cz;
        this.camSX = (int)cx >> 4;
        this.camSY = (int)cy >> 4;
        this.camSZ = (int)cz >> 4;
        this.frustum.set((Matrix4fc)new Matrix4f((Matrix4fc)proj).mul((Matrix4fc)view));
        this.ready = true;
        this.runBFS(renderDistChunks);
    }

    private void runBFS(int renderDist) {
        this.visibleSet.clear();
        this.queue.clear();
        this.visibleCount = 0;
        this.totalSections = 0;
        class_310 mc = class_310.method_1551();
        if (mc.field_1687 == null) {
            return;
        }
        long startKey = this.packSection(this.camSX, this.camSY, this.camSZ);
        this.queue.add(startKey);
        this.visibleSet.set(Math.abs((int)(startKey % 65536L)));
        int maxSections = renderDist * renderDist * 16 * 4;
        int processed = 0;
        while (!this.queue.isEmpty() && processed < maxSections) {
            long key = this.queue.poll();
            ++processed;
            int sx = this.unpackX(key);
            int sy = this.unpackY(key);
            int sz = this.unpackZ(key);
            for (int dir = 0; dir < 6; ++dir) {
                float minZ;
                float minY;
                float minX;
                long nkey;
                int slot;
                int nx = sx + DX[dir];
                int ny = sy + DY[dir];
                int ddx = nx - this.camSX;
                int nz = sz + DZ[dir];
                int ddz = nz - this.camSZ;
                if (ddx * ddx + ddz * ddz > renderDist * renderDist || this.visibleSet.get(slot = Math.abs((int)((nkey = this.packSection(nx, ny, nz)) % 65536L))) || !this.frustum.testAab(minX = (float)((double)(nx * 16) - this.camX), minY = (float)((double)(ny * 16) - this.camY), minZ = (float)((double)(nz * 16) - this.camZ), minX + 16.0f, minY + 16.0f, minZ + 16.0f)) continue;
                this.visibleSet.set(slot);
                ++this.visibleCount;
                this.queue.add(nkey);
            }
            ++this.totalSections;
        }
    }

    public boolean isSectionVisible(int sectionX, int sectionY, int sectionZ) {
        if (!this.settings.graphOcclusion || !this.ready) {
            return true;
        }
        long key = this.packSection(sectionX, sectionY, sectionZ);
        int slot = Math.abs((int)(key % 65536L));
        return this.visibleSet.get(slot);
    }

    private long packSection(int x, int y, int z) {
        return (long)(x & 0xFFFFF) | (long)(y & 0xFFF) << 20 | (long)(z & 0xFFFFF) << 32;
    }

    private int unpackX(long k) {
        return (int)(k & 0xFFFFFL);
    }

    private int unpackY(long k) {
        return (int)(k >> 20 & 0xFFFL);
    }

    private int unpackZ(long k) {
        return (int)(k >> 32 & 0xFFFFFL);
    }

    public int getVisibleCount() {
        return this.visibleCount;
    }

    public int getTotalSections() {
        return this.totalSections;
    }

    public double getSkipRate() {
        return this.totalSections == 0 ? 0.0 : (1.0 - (double)this.visibleCount / (double)this.totalSections) * 100.0;
    }
}

