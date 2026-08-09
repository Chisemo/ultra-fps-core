/*
 * Decompiled with CFR 0.152.
 */
package com.ultrafpscore.render.section;

public class RenderSection {
    public final int sectionX;
    public final int sectionY;
    public final int sectionZ;
    public final int originX;
    public final int originY;
    public final int originZ;
    public int regionIndex = -1;
    public boolean isDirty = true;
    public boolean hasGeometry = false;
    public boolean isVisible = false;
    public boolean wasBuilt = false;
    public long visibilityData = -1L;
    public int rebuildPriority = Integer.MAX_VALUE;
    public int vertexCount = 0;
    public static final int DOWN = 0;
    public static final int UP = 1;
    public static final int NORTH = 2;
    public static final int SOUTH = 3;
    public static final int WEST = 4;
    public static final int EAST = 5;
    public static final int[] OPPOSITE = new int[]{1, 0, 3, 2, 5, 4};
    public static final int[] DX = new int[]{0, 0, 0, 0, -1, 1};
    public static final int[] DY = new int[]{-1, 1, 0, 0, 0, 0};
    public static final int[] DZ = new int[]{0, 0, -1, 1, 0, 0};

    public RenderSection(int sx, int sy, int sz) {
        this.sectionX = sx;
        this.sectionY = sy;
        this.sectionZ = sz;
        this.originX = sx * 16;
        this.originY = sy * 16;
        this.originZ = sz * 16;
    }

    public boolean canPassThrough(int inFace, int outFace) {
        int bit = inFace * 6 + outFace;
        return (this.visibilityData & 1L << bit) != 0L;
    }

    public void setFaceVisible(int inFace, int outFace, boolean visible) {
        int bit = inFace * 6 + outFace;
        this.visibilityData = visible ? (this.visibilityData |= 1L << bit) : (this.visibilityData &= 1L << bit ^ 0xFFFFFFFFFFFFFFFFL);
    }

    public void setAllTransparent() {
        this.visibilityData = -1L;
    }

    public void setAllOpaque() {
        this.visibilityData = 0L;
    }

    public double getDistanceSq(double camX, double camY, double camZ) {
        double dx = (double)(this.originX + 8) - camX;
        double dy = (double)(this.originY + 8) - camY;
        double dz = (double)(this.originZ + 8) - camZ;
        return dx * dx + dy * dy + dz * dz;
    }

    public String toString() {
        return String.format("RenderSection[%d,%d,%d dirty=%b visible=%b geom=%b]", this.sectionX, this.sectionY, this.sectionZ, this.isDirty, this.isVisible, this.hasGeometry);
    }
}

