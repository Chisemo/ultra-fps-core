/*
 * Decompiled with CFR 0.152.
 */
package com.ultrafpscore.optimizer;

import com.ultrafpscore.config.FPSSettings;

public class NetworkThrottle {
    private final FPSSettings settings;
    private int chunkPacketsThisTick = 0;
    private int entityPacketsThisTick = 0;
    private int blockPacketsThisTick = 0;
    private long throttledChunks = 0L;
    private long throttledEntities = 0L;
    private long throttledBlocks = 0L;
    private static final int MAX_CHUNK_PACKETS = 4;
    private static final int MAX_ENTITY_PACKETS = 32;
    private static final int MAX_BLOCK_PACKETS = 64;

    public NetworkThrottle(FPSSettings settings) {
        this.settings = settings;
    }

    public void onTick() {
        this.chunkPacketsThisTick = 0;
        this.entityPacketsThisTick = 0;
        this.blockPacketsThisTick = 0;
    }

    public boolean canProcessChunkPacket() {
        if (!this.settings.networkThrottle) {
            return true;
        }
        if (this.chunkPacketsThisTick >= 4) {
            ++this.throttledChunks;
            return false;
        }
        ++this.chunkPacketsThisTick;
        return true;
    }

    public boolean canProcessEntityPacket() {
        if (!this.settings.networkThrottle) {
            return true;
        }
        if (this.entityPacketsThisTick >= 32) {
            ++this.throttledEntities;
            return false;
        }
        ++this.entityPacketsThisTick;
        return true;
    }

    public boolean canProcessBlockPacket() {
        if (!this.settings.networkThrottle) {
            return true;
        }
        if (this.blockPacketsThisTick >= 64) {
            ++this.throttledBlocks;
            return false;
        }
        ++this.blockPacketsThisTick;
        return true;
    }

    public long getThrottledChunks() {
        return this.throttledChunks;
    }

    public long getThrottledEntities() {
        return this.throttledEntities;
    }

    public long getThrottledBlocks() {
        return this.throttledBlocks;
    }
}

