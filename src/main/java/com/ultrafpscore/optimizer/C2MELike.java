/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2818
 *  net.minecraft.class_310
 */
package com.ultrafpscore.optimizer;

import com.ultrafpscore.UltraFPSCore;
import com.ultrafpscore.config.FPSSettings;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.PriorityBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.class_2818;
import net.minecraft.class_310;

public class C2MELike {
    private final FPSSettings settings;
    private final ExecutorService pool;
    private final int threadCount;
    private final PriorityBlockingQueue<ChunkTask> taskQueue = new PriorityBlockingQueue<ChunkTask>(64, (a, b) -> Integer.compare(a.priority, b.priority));
    private final ConcurrentHashMap<Long, ChunkData> readyChunks = new ConcurrentHashMap(256);
    private final AtomicInteger processed = new AtomicInteger(0);
    private final AtomicInteger cacheHits = new AtomicInteger(0);
    private double lastX = 0.0;
    private double lastZ = 0.0;
    private double velX = 0.0;
    private double velZ = 0.0;

    public C2MELike(FPSSettings settings) {
        this.settings = settings;
        this.threadCount = Math.max(1, Runtime.getRuntime().availableProcessors() / 2 - 1);
        this.pool = Executors.newFixedThreadPool(this.threadCount, r -> {
            Thread t = new Thread(r, "UltraFPS-C2ME-" + this.processed.get());
            t.setDaemon(true);
            t.setPriority(4);
            return t;
        });
        for (int i = 0; i < this.threadCount; ++i) {
            this.pool.submit(this::worker);
        }
        UltraFPSCore.LOGGER.info("[UltraFPSCore] C2ME-like: {} worker threads", (Object)this.threadCount);
    }

    public void onTick(class_310 mc, long tick) {
        if (!this.settings.c2meLike || mc.field_1724 == null) {
            return;
        }
        if (tick % 3L != 0L) {
            return;
        }
        double px = mc.field_1724.method_23317();
        double pz = mc.field_1724.method_23321();
        this.velX = (px - this.lastX) * 1.5;
        this.velZ = (pz - this.lastZ) * 1.5;
        this.lastX = px;
        this.lastZ = pz;
        if (this.readyChunks.size() > 128) {
            this.readyChunks.clear();
        }
        int playerCX = (int)px >> 4;
        int playerCZ = (int)pz >> 4;
        for (int d = 1; d <= 6; ++d) {
            int cx = playerCX + (int)(this.velX * (double)d);
            int cz = playerCZ + (int)(this.velZ * (double)d);
            for (int dx = -1; dx <= 1; ++dx) {
                for (int dz = -1; dz <= 1; ++dz) {
                    long key = this.packChunk(cx + dx, cz + dz);
                    if (this.readyChunks.containsKey(key) || this.taskQueue.size() >= 32) continue;
                    this.taskQueue.offer(new ChunkTask(mc, cx + dx, cz + dz, d));
                }
            }
        }
    }

    private void worker() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                class_2818 chunk;
                ChunkTask task = this.taskQueue.poll(50L, TimeUnit.MILLISECONDS);
                if (task == null || task.mc.field_1687 == null || (chunk = task.mc.field_1687.method_8497(task.cx, task.cz)) == null) continue;
                long key = this.packChunk(task.cx, task.cz);
                this.readyChunks.put(key, new ChunkData(task.cx, task.cz));
                this.processed.incrementAndGet();
            }
            catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
            catch (Exception exception) {
            }
        }
    }

    public boolean isChunkReady(int cx, int cz) {
        boolean ready = this.readyChunks.containsKey(this.packChunk(cx, cz));
        if (ready) {
            this.cacheHits.incrementAndGet();
        }
        return ready;
    }

    public void shutdown() {
        this.pool.shutdownNow();
    }

    private long packChunk(int x, int z) {
        return (long)x & 0xFFFFFFFFL | ((long)z & 0xFFFFFFFFL) << 32;
    }

    public int getThreadCount() {
        return this.threadCount;
    }

    public int getProcessed() {
        return this.processed.get();
    }

    public int getCacheHits() {
        return this.cacheHits.get();
    }

    public int getQueueSize() {
        return this.taskQueue.size();
    }

    private static class ChunkTask {
        final class_310 mc;
        final int cx;
        final int cz;
        final int priority;

        ChunkTask(class_310 mc, int cx, int cz, int p) {
            this.mc = mc;
            this.cx = cx;
            this.cz = cz;
            this.priority = p;
        }
    }

    private static class ChunkData {
        final int cx;
        final int cz;

        ChunkData(int cx, int cz) {
            this.cx = cx;
            this.cz = cz;
        }
    }
}
