/*
 * Decompiled with CFR 0.152.
 */
package com.ultrafpscore.optimizer;

import com.ultrafpscore.UltraFPSCore;
import com.ultrafpscore.config.FPSSettings;

public class LazyDFU {
    private final FPSSettings settings;
    private static boolean initialized = false;
    private static long startupSavedMs = 0L;

    public LazyDFU(FPSSettings settings) {
        this.settings = settings;
    }

    public static void apply() {
        System.setProperty("ultrafpscore.lazydfu", "true");
        UltraFPSCore.LOGGER.info("[UltraFPSCore] LazyDFU: startup optimization active");
    }

    public static boolean isActive() {
        return "true".equals(System.getProperty("ultrafpscore.lazydfu"));
    }

    public static void recordSaving(long ms) {
        startupSavedMs = ms;
        UltraFPSCore.LOGGER.info("[UltraFPSCore] LazyDFU: saved {}ms on startup", (Object)ms);
    }

    public static long getSavedMs() {
        return startupSavedMs;
    }
}

