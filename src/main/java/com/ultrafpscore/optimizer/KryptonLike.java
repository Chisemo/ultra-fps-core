/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 *  net.minecraft.class_640
 */
package com.ultrafpscore.optimizer;

import com.ultrafpscore.config.FPSSettings;
import net.minecraft.class_310;
import net.minecraft.class_640;

public class KryptonLike {
    private final FPSSettings settings;
    private long packetsThisTick = 0L;
    private long totalPackets = 0L;
    private long droppedPackets = 0L;
    private int currentPingMs = 0;
    private long lastPingUpdate = 0L;
    private static final int MAX_PACKETS_PER_TICK = 128;

    public KryptonLike(FPSSettings settings) {
        this.settings = settings;
    }

    public void onTick(class_310 mc, long tick) {
        if (!this.settings.kryptonLike) {
            return;
        }
        this.packetsThisTick = 0L;
        if (tick % 40L == 0L && mc.field_1724 != null && mc.method_1562() != null) {
            try {
                class_640 entry = mc.method_1562().method_2871(mc.field_1724.method_5667());
                if (entry != null) {
                    this.currentPingMs = entry.method_2959();
                }
            }
            catch (Exception exception) {
                // empty catch block
            }
        }
    }

    public boolean canProcessPacket() {
        if (!this.settings.kryptonLike) {
            return true;
        }
        ++this.totalPackets;
        if (this.packetsThisTick >= 128L) {
            ++this.droppedPackets;
            return false;
        }
        ++this.packetsThisTick;
        return true;
    }

    public int getPingMs() {
        return this.currentPingMs;
    }

    public long getTotalPackets() {
        return this.totalPackets;
    }

    public long getDroppedPackets() {
        return this.droppedPackets;
    }

    public String getPingColor() {
        if (this.currentPingMs < 50) {
            return "\u00a7a";
        }
        if (this.currentPingMs < 100) {
            return "\u00a7e";
        }
        if (this.currentPingMs < 200) {
            return "\u00a76";
        }
        return "\u00a7c";
    }
}

