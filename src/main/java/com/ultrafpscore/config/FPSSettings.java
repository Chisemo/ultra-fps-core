/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.Gson
 *  com.google.gson.GsonBuilder
 *  net.fabricmc.loader.api.FabricLoader
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 */
package com.ultrafpscore.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.ultrafpscore.hardware.HardwareDetector;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.Reader;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FPSSettings {
    private static final Logger LOGGER = LoggerFactory.getLogger((String)"ultrafpscore");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String FILE = "ultrafpscore.json";
    public String profile = "AUTO";
    public boolean showOverlay = true;
    public boolean debugLog = false;
    public int renderDistance = -1;
    public int simulationDistance = -1;
    public boolean fastClouds = false;
    public boolean fastLeaves = false;
    public boolean noAO = false;
    public int mipmapLevel = 4;
    public int maxChunkBuilds = 3;
    public boolean frustumCulling = true;
    public boolean blockEntityCull = true;
    public double blockEntityDist = 48.0;
    public boolean entityCulling = true;
    public double entityCullDist = 48.0;
    public int entitySkipFactor = 4;
    public double entityRenderDist = 64.0;
    public boolean chunkFrustumCull = true;
    public boolean fogCulling = true;
    public boolean caveCulling = true;
    public boolean particleThrottle = true;
    public int maxParticles = 2048;
    public boolean aggressivePrune = false;
    public boolean dynamicLights = true;
    public boolean adaptiveEnabled = true;
    public int adaptiveTargetFps = 45;
    public boolean memoryOptimizer = true;
    public boolean weatherOptimization = true;
    public double weatherRadius = 16.0;
    public int foliageRenderDist = 10;
    public double mobRenderDist = 20.0;
    public boolean graphOcclusion = true;
    public boolean lithiumAI = true;
    public boolean asyncChunkPrep = true;
    public boolean mobtimizations = true;
    public boolean immediateOpt = true;
    public boolean dynamicTick = true;
    public boolean lazyDFU = true;
    public boolean cullLessLeaves = true;
    public boolean networkThrottle = true;
    public boolean c2meLike = true;
    public boolean kryptonLike = true;
    public boolean moreCulling = true;
    public boolean ultraRenderer = true;

    public static FPSSettings load(HardwareDetector hw) {
        Path path = FabricLoader.getInstance().getConfigDir().resolve(FILE);
        FPSSettings cfg = null;
        if (path.toFile().exists()) {
            try (FileReader r = new FileReader(path.toFile());){
                cfg = (FPSSettings)GSON.fromJson((Reader)r, FPSSettings.class);
            }
            catch (Exception e) {
                LOGGER.warn("[UltraFPSCore] Config error: {}", (Object)e.getMessage());
            }
        }
        if (cfg == null) {
            cfg = new FPSSettings();
        }
        if ("AUTO".equalsIgnoreCase(cfg.profile) && hw != null) {
            cfg.applyProfile(hw.getProfile());
        }
        cfg.save();
        return cfg;
    }

    public void applyProfile(HardwareDetector.Profile p) {
        this.profile = p.name();
        switch (p) {
            case PHONE: {
                this.renderDistance = 4;
                this.simulationDistance = 4;
                this.fastClouds = true;
                this.fastLeaves = true;
                this.noAO = true;
                this.mipmapLevel = 0;
                this.maxChunkBuilds = 1;
                this.entityCullDist = 16.0;
                this.entitySkipFactor = 8;
                this.entityRenderDist = 20.0;
                this.blockEntityDist = 16.0;
                this.maxParticles = 64;
                this.aggressivePrune = true;
                this.dynamicLights = false;
                this.adaptiveEnabled = true;
                this.adaptiveTargetFps = 30;
                this.weatherOptimization = true;
                this.weatherRadius = 8.0;
                this.graphOcclusion = true;
                this.ultraRenderer = false;
                this.c2meLike = true;
                this.kryptonLike = true;
                this.moreCulling = true;
                this.lazyDFU = true;
                this.cullLessLeaves = true;
                this.networkThrottle = true;
                this.memoryOptimizer = true;
                this.lithiumAI = true;
                this.mobtimizations = true;
                this.dynamicTick = true;
                this.asyncChunkPrep = true;
                break;
            }
            case ULTRA_LOW: {
                this.renderDistance = 5;
                this.simulationDistance = 5;
                this.fastClouds = true;
                this.fastLeaves = true;
                this.noAO = true;
                this.mipmapLevel = 1;
                this.maxChunkBuilds = 1;
                this.entityCullDist = 20.0;
                this.entitySkipFactor = 8;
                this.entityRenderDist = 28.0;
                this.blockEntityDist = 28.0;
                this.maxParticles = 128;
                this.aggressivePrune = true;
                this.dynamicLights = false;
                this.adaptiveEnabled = true;
                this.adaptiveTargetFps = 30;
                this.graphOcclusion = true;
                this.lithiumAI = true;
                this.asyncChunkPrep = true;
                this.mobtimizations = true;
                this.immediateOpt = true;
                this.dynamicTick = true;
                this.lazyDFU = true;
                this.cullLessLeaves = true;
                this.networkThrottle = true;
                this.c2meLike = true;
                this.kryptonLike = true;
                this.moreCulling = true;
                this.ultraRenderer = true;
                this.weatherOptimization = true;
                this.weatherRadius = 12.0;
                break;
            }
            case LOW: {
                this.renderDistance = 8;
                this.simulationDistance = 7;
                this.fastClouds = true;
                this.fastLeaves = true;
                this.noAO = false;
                this.mipmapLevel = 2;
                this.maxChunkBuilds = 2;
                this.entityCullDist = 32.0;
                this.entitySkipFactor = 4;
                this.entityRenderDist = 48.0;
                this.blockEntityDist = 40.0;
                this.maxParticles = 512;
                this.aggressivePrune = false;
                this.dynamicLights = true;
                this.adaptiveEnabled = true;
                this.adaptiveTargetFps = 45;
                this.graphOcclusion = true;
                this.lithiumAI = true;
                this.asyncChunkPrep = true;
                this.mobtimizations = true;
                this.immediateOpt = true;
                this.dynamicTick = true;
                this.lazyDFU = true;
                this.cullLessLeaves = true;
                this.networkThrottle = true;
                this.c2meLike = true;
                this.kryptonLike = true;
                this.moreCulling = true;
                this.ultraRenderer = true;
                this.weatherOptimization = true;
                this.weatherRadius = 16.0;
                break;
            }
            case MEDIUM: {
                this.renderDistance = -1;
                this.simulationDistance = -1;
                this.mipmapLevel = 4;
                this.maxChunkBuilds = 3;
                this.entityCullDist = 48.0;
                this.entitySkipFactor = 3;
                this.entityRenderDist = 64.0;
                this.blockEntityDist = 56.0;
                this.maxParticles = 2048;
                this.dynamicLights = true;
                this.adaptiveEnabled = true;
                this.adaptiveTargetFps = 60;
                this.graphOcclusion = true;
                this.lithiumAI = true;
                this.asyncChunkPrep = true;
                this.mobtimizations = true;
                this.immediateOpt = true;
                this.dynamicTick = true;
                this.lazyDFU = true;
                this.cullLessLeaves = true;
                this.networkThrottle = true;
                this.c2meLike = true;
                this.kryptonLike = true;
                this.moreCulling = true;
                this.ultraRenderer = true;
                this.weatherOptimization = true;
                this.weatherRadius = 20.0;
                break;
            }
            case HIGH: {
                this.renderDistance = -1;
                this.simulationDistance = -1;
                this.maxChunkBuilds = 5;
                this.entityCullDist = 64.0;
                this.entitySkipFactor = 2;
                this.entityRenderDist = 96.0;
                this.blockEntityDist = 80.0;
                this.maxParticles = 4096;
                this.dynamicLights = true;
                this.adaptiveEnabled = false;
                this.adaptiveTargetFps = 60;
                this.graphOcclusion = true;
                this.lithiumAI = true;
                this.asyncChunkPrep = true;
                this.mobtimizations = true;
                this.immediateOpt = true;
                this.dynamicTick = true;
                this.lazyDFU = true;
                this.cullLessLeaves = true;
                this.networkThrottle = true;
                this.c2meLike = true;
                this.kryptonLike = true;
                this.moreCulling = true;
                this.ultraRenderer = true;
                this.weatherOptimization = false;
            }
        }
    }

    public void save() {
        Path path = FabricLoader.getInstance().getConfigDir().resolve(FILE);
        try (FileWriter w = new FileWriter(path.toFile());){
            GSON.toJson((Object)this, (Appendable)w);
        }
        catch (Exception e) {
            LOGGER.error("[UltraFPSCore] Save failed: {}", (Object)e.getMessage());
        }
    }

    public String summary() {
        return String.format("profile=%s rd=%d sim=%d cull=frustum+fog+cave+chunk particles=%d adaptive=%b@%d", this.profile, this.renderDistance, this.simulationDistance, this.maxParticles, this.adaptiveEnabled, this.adaptiveTargetFps);
    }
}

