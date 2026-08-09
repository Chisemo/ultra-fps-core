/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2246
 *  net.minecraft.class_2248
 *  net.minecraft.class_2338
 *  net.minecraft.class_2338$class_2339
 *  net.minecraft.class_2680
 *  net.minecraft.class_310
 *  net.minecraft.class_638
 */
package com.ultrafpscore.render.culling;

import com.ultrafpscore.render.culling.FaceCullData;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_638;

public class FaceCuller {
    private final Map<Long, FaceCullData> sectionCache = new HashMap<Long, FaceCullData>(256);
    private double camX;
    private double camY;
    private double camZ;
    private int camSX;
    private int camSY;
    private int camSZ;
    private static final int LOD_DISTANCE_CHUNKS = 12;
    private static final int MAX_COMPUTE_PER_FRAME = 2;
    private int computedThisFrame = 0;

    public void updateCamera(double cx, double cy, double cz) {
        this.camX = cx;
        this.camY = cy;
        this.camZ = cz;
        this.camSX = (int)cx >> 4;
        this.camSY = (int)cy >> 4;
        this.camSZ = (int)cz >> 4;
    }

    public void resetFrameCounter() {
        this.computedThisFrame = 0;
    }

    public FaceCullData computeSection(int sectionX, int sectionY, int sectionZ) {
        long key = this.packSection(sectionX, sectionY, sectionZ);
        FaceCullData data = this.sectionCache.computeIfAbsent(key, k -> new FaceCullData(sectionX, sectionY, sectionZ));
        if (!data.dirty) {
            return data;
        }
        if (this.computedThisFrame >= 2) {
            return data;
        }
        ++this.computedThisFrame;
        class_310 mc = class_310.method_1551();
        if (mc.field_1687 == null) {
            data.dirty = false;
            return data;
        }
        class_638 world = mc.field_1687;
        data.reset();
        int originX = sectionX * 16;
        int originY = sectionY * 16;
        int originZ = sectionZ * 16;
        boolean isLOD = this.isLODSection(sectionX, sectionZ);
        class_2338.class_2339 pos = new class_2338.class_2339();
        class_2338.class_2339 neighPos = new class_2338.class_2339();
        for (int lx = 0; lx < 16; ++lx) {
            for (int ly = 0; ly < 16; ++ly) {
                for (int lz = 0; lz < 16; ++lz) {
                    int wx = originX + lx;
                    int wy = originY + ly;
                    int wz = originZ + lz;
                    pos.method_10103(wx, wy, wz);
                    class_2680 state = world.method_8320((class_2338)pos);
                    if (state.method_26215()) continue;
                    if (isLOD && this.isDecorativeBlock(state)) {
                        for (int f = 0; f < 6; ++f) {
                            data.hideFace(lx, ly, lz, f);
                        }
                        continue;
                    }
                    for (int face = 0; face < 6; ++face) {
                        int nx = wx + FaceCullData.NEIGHBOR_DX[face];
                        int ny = wy + FaceCullData.NEIGHBOR_DY[face];
                        int nz = wz + FaceCullData.NEIGHBOR_DZ[face];
                        neighPos.method_10103(nx, ny, nz);
                        class_2680 neighbor = world.method_8320((class_2338)neighPos);
                        if (!this.shouldHideFace(state, neighbor, face)) continue;
                        data.hideFace(lx, ly, lz, face);
                    }
                }
            }
        }
        data.dirty = false;
        return data;
    }

    private boolean shouldHideFace(class_2680 state, class_2680 neighbor, int face) {
        if (neighbor.method_26215()) {
            return false;
        }
        if (this.isFullOpaque(neighbor)) {
            return true;
        }
        if (state.method_26204() == neighbor.method_26204() && this.isGlass(state)) {
            return true;
        }
        if (state.method_26204() == neighbor.method_26204() && this.isLeaves(state)) {
            return true;
        }
        return this.isWater(state) && this.isWater(neighbor);
    }

    private boolean isFullOpaque(class_2680 s) {
        return s.method_26225() && s.method_26204() != class_2246.field_10033 && s.method_26204() != class_2246.field_10285 && !this.isLeaves(s);
    }

    private boolean isGlass(class_2680 s) {
        class_2248 b = s.method_26204();
        return b == class_2246.field_10033 || b == class_2246.field_10285 || b == class_2246.field_10087 || b == class_2246.field_10227 || b == class_2246.field_10574 || b == class_2246.field_10271 || b == class_2246.field_10049 || b == class_2246.field_10157 || b == class_2246.field_10317 || b == class_2246.field_10555 || b == class_2246.field_9996 || b == class_2246.field_10248 || b == class_2246.field_10399 || b == class_2246.field_10060 || b == class_2246.field_10073 || b == class_2246.field_10357 || b == class_2246.field_10272 || b == class_2246.field_9997;
    }

    private boolean isLeaves(class_2680 s) {
        class_2248 b = s.method_26204();
        return b == class_2246.field_10503 || b == class_2246.field_10539 || b == class_2246.field_9988 || b == class_2246.field_10335 || b == class_2246.field_10098 || b == class_2246.field_10035 || b == class_2246.field_28673 || b == class_2246.field_28674 || b == class_2246.field_37551;
    }

    private boolean isWater(class_2680 s) {
        return s.method_26204() == class_2246.field_10382;
    }

    private boolean isDecorativeBlock(class_2680 s) {
        class_2248 b = s.method_26204();
        return b == class_2246.field_10479 || b == class_2246.field_10214 || b == class_2246.field_10112 || b == class_2246.field_10313 || b == class_2246.field_10428 || b == class_2246.field_10182 || b == class_2246.field_10449 || b == class_2246.field_10086 || b == class_2246.field_10226 || b == class_2246.field_10573 || b == class_2246.field_9995 || b == class_2246.field_10554 || b == class_2246.field_28680 || b == class_2246.field_10597 || b == class_2246.field_28686 || b == class_2246.field_28411 || b == class_2246.field_10424 || b == class_2246.field_10211;
    }

    private boolean isLODSection(int sx, int sz) {
        int dx = sx - this.camSX;
        int dz = sz - this.camSZ;
        return dx * dx + dz * dz > 144;
    }

    public FaceCullData getSection(int sx, int sy, int sz) {
        return this.sectionCache.get(this.packSection(sx, sy, sz));
    }

    public void markDirty(int wx, int wy, int wz) {
        int sx = wx >> 4;
        int sy = wy >> 4;
        int sz = wz >> 4;
        FaceCullData d = this.sectionCache.get(this.packSection(sx, sy, sz));
        if (d != null) {
            d.dirty = true;
        }
        for (int f = 0; f < 6; ++f) {
            int nsx = sx + FaceCullData.NEIGHBOR_DX[f];
            int nsy = sy + FaceCullData.NEIGHBOR_DY[f];
            int nsz = sz + FaceCullData.NEIGHBOR_DZ[f];
            FaceCullData nd = this.sectionCache.get(this.packSection(nsx, nsy, nsz));
            if (nd == null) continue;
            nd.dirty = true;
        }
    }

    public void evictDistant() {
        this.sectionCache.entrySet().removeIf(e -> {
            FaceCullData d = (FaceCullData)e.getValue();
            int dx = d.sectionX - this.camSX;
            int dz = d.sectionZ - this.camSZ;
            return dx * dx + dz * dz > 1600;
        });
    }

    private long packSection(int sx, int sy, int sz) {
        return (long)(sx & 0xFFFFF) | (long)(sy & 0xFFF) << 20 | (long)(sz & 0xFFFFF) << 32;
    }

    public int getCacheSize() {
        return this.sectionCache.size();
    }
}

