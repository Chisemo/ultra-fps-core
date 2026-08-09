/*
 * Decompiled with CFR 0.152.
 */
package com.ultrafpscore.render.culling;

import java.util.Arrays;

public class FaceCullData {
    private final byte[] faceMask;
    public final int sectionX;
    public final int sectionY;
    public final int sectionZ;
    public volatile boolean dirty = true;
    public static final int FACE_DOWN = 0;
    public static final int FACE_UP = 1;
    public static final int FACE_NORTH = 2;
    public static final int FACE_SOUTH = 3;
    public static final int FACE_WEST = 4;
    public static final int FACE_EAST = 5;
    public static final int[] NEIGHBOR_DX = new int[]{0, 0, 0, 0, -1, 1};
    public static final int[] NEIGHBOR_DY = new int[]{-1, 1, 0, 0, 0, 0};
    public static final int[] NEIGHBOR_DZ = new int[]{0, 0, -1, 1, 0, 0};

    public FaceCullData(int sx, int sy, int sz) {
        this.sectionX = sx;
        this.sectionY = sy;
        this.sectionZ = sz;
        this.faceMask = new byte[4096];
        Arrays.fill(this.faceMask, (byte)0);
    }

    public static int blockIndex(int lx, int ly, int lz) {
        return ly << 8 | lz << 4 | lx;
    }

    public void hideFace(int lx, int ly, int lz, int face) {
        int n = FaceCullData.blockIndex(lx, ly, lz);
        this.faceMask[n] = (byte)(this.faceMask[n] | (byte)(1 << face));
    }

    public void showFace(int lx, int ly, int lz, int face) {
        int n = FaceCullData.blockIndex(lx, ly, lz);
        this.faceMask[n] = (byte)(this.faceMask[n] & (byte)(~(1 << face)));
    }

    public boolean isFaceVisible(int lx, int ly, int lz, int face) {
        return (this.faceMask[FaceCullData.blockIndex(lx, ly, lz)] & 1 << face) == 0;
    }

    public boolean hasAnyVisible(int lx, int ly, int lz) {
        return this.faceMask[FaceCullData.blockIndex(lx, ly, lz)] != 63;
    }

    public void reset() {
        Arrays.fill(this.faceMask, (byte)0);
        this.dirty = true;
    }
}

