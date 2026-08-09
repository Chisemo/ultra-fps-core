/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.lwjgl.opengl.GL11
 */
package com.ultrafpscore.hardware;

import com.ultrafpscore.UltraFPSCore;
import org.lwjgl.opengl.GL11;

public class HardwareDetector {
    private GpuTier gpuTier = GpuTier.DGPU_MID;
    private Profile profile = Profile.MEDIUM;
    private String renderer = "Unknown";
    private String vendor = "Unknown";
    private int vramMB = -1;
    private int cpuCores = 4;
    private long heapMB = 1024L;
    private boolean gpuDetected = false;
    private boolean isPhone = false;
    private boolean isPojav = false;
    private String osName = "";

    public void detect() {
        this.osName = System.getProperty("os.name", "").toLowerCase();
        this.isPojav = System.getProperty("pojav.environ") != null || System.getProperty("user.home", "").contains("pojav") || System.getProperty("java.library.path", "").contains("pojav");
        this.isPhone = this.isPojav || this.osName.contains("android") || System.getProperty("user.home", "").contains("Android");
        this.cpuCores = Runtime.getRuntime().availableProcessors();
        this.heapMB = Runtime.getRuntime().maxMemory() / 1024L / 1024L;
        this.gpuTier = this.heapMB <= 512L || this.cpuCores <= 2 ? GpuTier.IGPU_WEAK : (this.heapMB <= 1024L || this.cpuCores <= 4 ? GpuTier.IGPU_MID : GpuTier.DGPU_MID);
        if (this.isPhone) {
            this.profile = Profile.PHONE;
            return;
        }
        this.profile = this.toProfile(this.gpuTier);
        UltraFPSCore.LOGGER.info("[UltraFPSCore] Pre-detect: CPU={} Heap={}MB tier={}", new Object[]{this.cpuCores, this.heapMB, this.gpuTier});
    }

    public void detectGpuWhenReady() {
        if (this.gpuDetected) {
            return;
        }
        this.gpuDetected = true;
        try {
            this.renderer = this.getString(7937);
            this.vendor = this.getString(7936);
            if (this.renderer == null) {
                this.renderer = "Unknown";
            }
            if (this.vendor == null) {
                this.vendor = "Unknown";
            }
            this.vramMB = this.tryGetVram();
            if (this.vramMB <= 0) {
                this.vramMB = this.guessVram(this.renderer.toLowerCase());
            }
            this.refine();
            UltraFPSCore.LOGGER.info("[UltraFPSCore] GPU='{}' VRAM={}MB tier={} profile={}", new Object[]{this.renderer, this.vramMB, this.gpuTier, this.profile});
        }
        catch (Exception e) {
            UltraFPSCore.LOGGER.warn("[UltraFPSCore] GL detect failed: {}", (Object)e.getMessage());
        }
    }

    private String getString(int c) {
        try {
            return GL11.glGetString((int)c);
        }
        catch (Exception e) {
            return null;
        }
    }

    private int tryGetVram() {
        try {
            int[] b = new int[4];
            GL11.glGetIntegerv((int)34812, (int[])b);
            if (GL11.glGetError() == 0 && b[0] > 0) {
                return b[0] / 1024;
            }
            GL11.glGetIntegerv((int)36936, (int[])b);
            if (GL11.glGetError() == 0 && b[0] > 0) {
                return b[0] / 1024;
            }
        }
        catch (Exception exception) {
            // empty catch block
        }
        return -1;
    }

    private int guessVram(String r) {
        if (r.contains("intel")) {
            return 512;
        }
        if (r.contains("vega")) {
            return 1024;
        }
        if (r.contains("r7") || r.contains("r5")) {
            return 2048;
        }
        if (r.contains("1050")) {
            return 4096;
        }
        if (r.contains("1060")) {
            return 6144;
        }
        if (r.contains("rx 580")) {
            return 8192;
        }
        return 2048;
    }

    private void refine() {
        boolean igpu;
        String r = this.renderer.toLowerCase();
        String v = this.vendor.toLowerCase();
        boolean bl = igpu = v.contains("intel") || r.contains("intel") || r.contains("vega") && !r.contains("rx vega") || r.contains("radeon") && r.contains("graphics") && !r.contains("rx ") || r.contains("llvmpipe");
        this.gpuTier = igpu ? (this.vramMB <= 1024 ? GpuTier.IGPU_WEAK : GpuTier.IGPU_MID) : (this.vramMB <= 2048 ? GpuTier.DGPU_WEAK : (this.vramMB <= 6144 ? GpuTier.DGPU_MID : GpuTier.DGPU_HIGH));
        if (this.cpuCores <= 2 || this.heapMB <= 512L) {
            this.gpuTier = this.downgrade(this.gpuTier);
        }
        if (this.isPhone) {
            this.profile = Profile.PHONE;
            return;
        }
        this.profile = this.toProfile(this.gpuTier);
    }

    public boolean isPhone() {
        return this.isPhone;
    }

    public boolean isPojav() {
        return this.isPojav;
    }

    private Profile toProfile(GpuTier t) {
        return switch (t) {
            default -> throw new IncompatibleClassChangeError();
            case IGPU_WEAK -> Profile.ULTRA_LOW;
            case IGPU_MID -> Profile.LOW;
            case DGPU_WEAK -> Profile.LOW;
            case DGPU_MID -> Profile.MEDIUM;
            case DGPU_HIGH -> Profile.HIGH;
        };
    }

    private GpuTier downgrade(GpuTier t) {
        return switch (t) {
            case DGPU_HIGH -> GpuTier.DGPU_MID;
            case DGPU_MID -> GpuTier.DGPU_WEAK;
            case DGPU_WEAK -> GpuTier.IGPU_MID;
            default -> GpuTier.IGPU_WEAK;
        };
    }

    public void forceProfile(Profile p) {
        this.profile = p;
        this.gpuTier = switch (p) {
            case ULTRA_LOW -> GpuTier.IGPU_WEAK;
            case LOW -> GpuTier.IGPU_MID;
            case MEDIUM -> GpuTier.DGPU_MID;
            case HIGH -> GpuTier.DGPU_HIGH;
            default -> GpuTier.IGPU_MID;
        };
    }

    public boolean isGpuDetected() {
        return this.gpuDetected;
    }

    public GpuTier getGpuTier() {
        return this.gpuTier;
    }

    public Profile getProfile() {
        return this.profile;
    }

    public String getRenderer() {
        return this.renderer;
    }

    public int getVramMB() {
        return this.vramMB;
    }

    public static enum GpuTier {
        IGPU_WEAK,
        IGPU_MID,
        DGPU_WEAK,
        DGPU_MID,
        DGPU_HIGH;

    }

    public static enum Profile {
        PHONE,
        ULTRA_LOW,
        LOW,
        MEDIUM,
        HIGH;

    }
}
