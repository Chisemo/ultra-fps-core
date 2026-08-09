/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 */
package com.ultrafpscore.optimizer;

import com.ultrafpscore.UltraFPSCore;
import com.ultrafpscore.config.FPSSettings;
import net.minecraft.class_310;

public class AdaptiveController {
    private final FPSSettings settings;
    private QLevel level = QLevel.FULL;
    private int badCount = 0;
    private int goodCount = 0;
    private int lastAvgFps = 60;
    private long fpsAccum = 0L;
    private int fpsSamples = 0;
    private int dynParticles = 2048;
    private double dynEntityDist = 64.0;
    private int dynRD = -1;

    public AdaptiveController(FPSSettings s) {
        this.settings = s;
        this.applyLevel(QLevel.FULL);
    }

    public void onTick(class_310 mc, long tick) {
        if (!this.settings.adaptiveEnabled || mc.field_1724 == null) {
            return;
        }
        this.fpsAccum += (long)mc.method_47599();
        ++this.fpsSamples;
        if (tick % 60L != 0L) {
            return;
        }
        this.lastAvgFps = this.fpsSamples > 0 ? (int)(this.fpsAccum / (long)this.fpsSamples) : 60;
        this.fpsAccum = 0L;
        this.fpsSamples = 0;
        int target = this.settings.adaptiveTargetFps;
        if (this.lastAvgFps < (int)((double)target * 0.75)) {
            ++this.badCount;
            this.goodCount = 0;
            if (this.badCount >= 2) {
                this.decrease();
                this.badCount = 0;
            }
        } else if (this.lastAvgFps > (int)((double)target * 1.3)) {
            ++this.goodCount;
            this.badCount = 0;
            if (this.goodCount >= 5) {
                this.increase();
                this.goodCount = 0;
            }
        } else {
            this.badCount = Math.max(0, this.badCount - 1);
            this.goodCount = Math.max(0, this.goodCount - 1);
        }
    }

    private void decrease() {
        QLevel next = switch (this.level) {
            case FULL -> QLevel.REDUCED;
            case REDUCED -> QLevel.LOW;
            case LOW -> QLevel.MINIMAL;
            case MINIMAL -> QLevel.MINIMAL;
        };
        if (next != this.level) {
            this.level = next;
            this.applyLevel(this.level);
        }
    }

    private void increase() {
        QLevel next = switch (this.level) {
            case MINIMAL -> QLevel.LOW;
            case LOW -> QLevel.REDUCED;
            case REDUCED -> QLevel.FULL;
            case FULL -> QLevel.FULL;
        };
        if (next != this.level) {
            this.level = next;
            this.applyLevel(this.level);
        }
    }

    private void applyLevel(QLevel l) {
        switch (l) {
            case MINIMAL: {
                this.dynParticles = Math.max(64, this.settings.maxParticles / 8);
                this.dynEntityDist = this.settings.entityRenderDist * 0.4;
                this.dynRD = this.settings.renderDistance > 0 ? Math.max(4, this.settings.renderDistance - 2) : -1;
                break;
            }
            case LOW: {
                this.dynParticles = Math.max(128, this.settings.maxParticles / 4);
                this.dynEntityDist = this.settings.entityRenderDist * 0.5;
                this.dynRD = this.settings.renderDistance > 0 ? Math.max(5, this.settings.renderDistance - 1) : -1;
                break;
            }
            case REDUCED: {
                this.dynParticles = Math.max(256, this.settings.maxParticles / 2);
                this.dynEntityDist = this.settings.entityRenderDist * 0.75;
                this.dynRD = this.settings.renderDistance;
                break;
            }
            case FULL: {
                this.dynParticles = this.settings.maxParticles;
                this.dynEntityDist = this.settings.entityRenderDist;
                this.dynRD = this.settings.renderDistance;
            }
        }
        UltraFPSCore.LOGGER.info("[UltraFPSCore] Adaptive: fps={} -> Q={}", (Object)this.lastAvgFps, (Object)l);
    }

    public int getParticles() {
        return this.settings.adaptiveEnabled ? this.dynParticles : this.settings.maxParticles;
    }

    public double getEntityDist() {
        return this.settings.adaptiveEnabled ? this.dynEntityDist : this.settings.entityRenderDist;
    }

    public int getRenderDist() {
        return this.settings.adaptiveEnabled ? this.dynRD : this.settings.renderDistance;
    }

    public QLevel getLevel() {
        return this.level;
    }

    public int getLastAvgFps() {
        return this.lastAvgFps;
    }

    public static enum QLevel {
        MINIMAL,
        LOW,
        REDUCED,
        FULL;

    }
}
