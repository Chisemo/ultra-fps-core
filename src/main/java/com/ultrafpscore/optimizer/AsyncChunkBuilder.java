/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2818
 *  net.minecraft.class_310
 */
package com.ultrafpscore.optimizer;

import com.ultrafpscore.config.FPSSettings;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.class_2818;
import net.minecraft.class_310;

public class AsyncChunkBuilder {
    private final FPSSettings settings;
    private final ExecutorService executor;
    private final BlockingQueue<PrepTask> taskQueue = new LinkedBlockingQueue<PrepTask>(64);
    private final ConcurrentHashMap<Long, Boolean> preparedChunks = new ConcurrentHashMap(128);
    private final AtomicInteger preparedCount = new AtomicInteger(0);
    private final AtomicInteger cacheHits = new AtomicInteger(0);
    private double lastX = 0.0;
    private double lastZ = 0.0;
    private double velX = 0.0;
    private double velZ = 0.0;

    public AsyncChunkBuilder(FPSSettings settings) {
        this.settings = settings;
        this.executor = Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "UltraFPS-AsyncChunk");
            t.setDaemon(true);
            t.setPriority(1);
            return t;
        });
        this.executor.submit(this::processQueue);
    }

    public void onTick(class_310 mc, long tick) {
        if (!this.settings.asyncChunkPrep || mc.field_1724 == null) {
            return;
        }
        if (tick % 5L != 0L) {
            return;
        }
        double px = mc.field_1724.method_23317();
        double pz = mc.field_1724.method_23321();
        this.velX = px - this.lastX;
        this.velZ = pz - this.lastZ;
        this.lastX = px;
        this.lastZ = pz;
        if (Math.abs(this.velX) < 0.1 && Math.abs(this.velZ) < 0.1) {
            return;
        }
        for (int i = 1; i <= 4; ++i) {
            int cx = (int)(px + this.velX * (double)i * 8.0) >> 4;
            int cz = (int)(pz + this.velZ * (double)i * 8.0) >> 4;
            this.schedulePrep(mc, cx, cz, i);
        }
    }

    private void schedulePrep(class_310 mc, int cx, int cz, int priority) {
        long key = this.packChunk(cx, cz);
        if (this.preparedChunks.containsKey(key)) {
            return;
        }
        if (this.taskQueue.size() >= 32) {
            return;
        }
        PrepTask task = new PrepTask(mc, cx, cz, priority);
        this.taskQueue.offer(task);
    }

    private void processQueue() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                PrepTask task = this.taskQueue.poll(100L, TimeUnit.MILLISECONDS);
                if (task == null || task.mc.field_1687 == null) continue;
                try {
                    class_2818 chunk = task.mc.field_1687.method_8497(task.cx, task.cz);
                    if (chunk == null) continue;
                    this.preparedChunks.put(this.packChunk(task.cx, task.cz), true);
                    this.preparedCount.incrementAndGet();
                }
                catch (Exception exception) {}
            }
            catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    public boolean isPrepared(int cx, int cz) {
        boolean prepared = this.preparedChunks.containsKey(this.packChunk(cx, cz));
        if (prepared) {
            this.cacheHits.incrementAndGet();
        }
        return prepared;
    }

    public void shutdown() {
        this.executor.shutdownNow();
    }

    private long packChunk(int x, int z) {
        return (long)x & 0xFFFFFFFFL | ((long)z & 0xFFFFFFFFL) << 32;
    }

    public int getPreparedCount() {
        return this.preparedCount.get();
    }

    public int getCacheHits() {
        return this.cacheHits.get();
    }

    public int getQueueSize() {
        return this.taskQueue.size();
    }

    private static class PrepTask {
        final class_310 mc;
        final int cx;
        final int cz;
        final int priority;

        PrepTask(class_310 mc, int cx, int cz, int p) {
            this.mc = mc;
            this.cx = cx;
            this.cz = cz;
            this.priority = p;
        }
    }
}

