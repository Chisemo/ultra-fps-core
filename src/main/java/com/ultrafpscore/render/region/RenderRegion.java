/*
 * Decompiled with CFR 0.152.
 */
package com.ultrafpscore.render.region;

import com.ultrafpscore.render.section.RenderSection;

public class RenderRegion {
    public static final int REGION_SIZE_X = 8;
    public static final int REGION_SIZE_Y = 4;
    public static final int REGION_SIZE_Z = 8;
    public static final int REGION_SIZE = 256;
    public final int regionX;
    public final int regionY;
    public final int regionZ;
    private final RenderSection[] sections = new RenderSection[256];
    private int visibleCount = 0;
    public boolean isDirty = true;
    private final int[] visibleIndices = new int[256];
    private int visibleIndicesCount = 0;

    public RenderRegion(int rx, int ry, int rz) {
        this.regionX = rx;
        this.regionY = ry;
        this.regionZ = rz;
        for (int i = 0; i < 256; ++i) {
            int lx = i % 8;
            int ly = i / 8 % 4;
            int lz = i / 32;
            int sx = rx * 8 + lx;
            int sy = ry * 4 + ly;
            int sz = rz * 8 + lz;
            this.sections[i] = new RenderSection(sx, sy, sz);
            this.sections[i].regionIndex = i;
        }
    }

    public RenderSection getSection(int localX, int localY, int localZ) {
        int idx = localX + localY * 8 + localZ * 32;
        if (idx < 0 || idx >= 256) {
            return null;
        }
        return this.sections[idx];
    }

    public RenderSection getSectionGlobal(int sx, int sy, int sz) {
        int lx = sx - this.regionX * 8;
        int ly = sy - this.regionY * 4;
        int lz = sz - this.regionZ * 8;
        return this.getSection(lx, ly, lz);
    }

    public void updateVisibleList() {
        this.visibleIndicesCount = 0;
        this.visibleCount = 0;
        for (int i = 0; i < 256; ++i) {
            RenderSection s = this.sections[i];
            if (!s.isVisible || !s.hasGeometry) continue;
            this.visibleIndices[this.visibleIndicesCount++] = i;
            ++this.visibleCount;
        }
        this.isDirty = false;
    }

    public boolean hasVisibleSections() {
        return this.visibleCount > 0;
    }

    public void markSectionVisible(int index, boolean visible) {
        if (this.sections[index].isVisible != visible) {
            this.sections[index].isVisible = visible;
            this.isDirty = true;
        }
    }

    public RenderSection[] getSections() {
        return this.sections;
    }

    public int[] getVisibleIndices() {
        return this.visibleIndices;
    }

    public int getVisibleIndicesCount() {
        return this.visibleIndicesCount;
    }

    public int getVisibleCount() {
        return this.visibleCount;
    }

    public float getCenterX() {
        return this.regionX * 8 * 16 + 64;
    }

    public float getCenterY() {
        return this.regionY * 4 * 16 + 32;
    }

    public float getCenterZ() {
        return this.regionZ * 8 * 16 + 64;
    }

    public String toString() {
        return String.format("RenderRegion[%d,%d,%d visible=%d/%d]", this.regionX, this.regionY, this.regionZ, this.visibleCount, 256);
    }
}

