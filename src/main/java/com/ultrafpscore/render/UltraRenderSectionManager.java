/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 *  net.minecraft.class_4184
 *  org.joml.Matrix4f
 */
package com.ultrafpscore.render;

import com.ultrafpscore.UltraFPSCore;
import com.ultrafpscore.config.FPSSettings;
import com.ultrafpscore.render.occlusion.SectionOcclusionGraph;
import com.ultrafpscore.render.region.RenderRegion;
import com.ultrafpscore.render.section.RenderSection;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.class_310;
import net.minecraft.class_4184;
import org.joml.Matrix4f;

public class UltraRenderSectionManager {
    private final FPSSettings settings;
    private final Map<Long, RenderRegion> regions = new HashMap<Long, RenderRegion>(64);
    private final SectionOcclusionGraph occlusionGraph;
    private final List<RenderRegion> visibleRegions = new ArrayList<RenderRegion>(32);
    private int visibleRegionCount = 0;
    private int visibleSectionCount = 0;
    private int totalSectionCount = 0;
    private boolean initialized = false;
    private int lastRD = -1;

    public UltraRenderSectionManager(FPSSettings settings) {
        this.settings = settings;
        this.occlusionGraph = new SectionOcclusionGraph(this.regions);
    }

    public void initialize(class_310 mc) {
        if (mc.field_1724 == null || mc.field_1690 == null) {
            return;
        }
        int rd = (Integer)mc.field_1690.method_42503().method_41753();
        if (rd == this.lastRD && this.initialized) {
            return;
        }
        this.lastRD = rd;
        this.initialized = true;
        this.regions.clear();
        int playerSX = (int)mc.field_1724.method_23317() >> 4;
        int playerSY = (int)mc.field_1724.method_23318() >> 4;
        int playerSZ = (int)mc.field_1724.method_23321() >> 4;
        int regionRD = rd / 8 + 2;
        for (int rx = -regionRD; rx <= regionRD; ++rx) {
            for (int ry = -2; ry <= 2; ++ry) {
                for (int rz = -regionRD; rz <= regionRD; ++rz) {
                    int arx = (playerSX >> 3) + rx;
                    int ary = (playerSY >> 2) + ry;
                    int arz = (playerSZ >> 3) + rz;
                    long key = this.packRegion(arx, ary, arz);
                    this.regions.put(key, new RenderRegion(arx, ary, arz));
                }
            }
        }
        this.totalSectionCount = this.regions.size() * 256;
        UltraFPSCore.LOGGER.info("[UltraFPSCore] SectionManager: {} regions ({} sections)", (Object)this.regions.size(), (Object)this.totalSectionCount);
    }

    public void update(Matrix4f proj, Matrix4f view, class_4184 camera, int rd) {
        if (!this.initialized || !this.settings.ultraRenderer) {
            return;
        }
        this.occlusionGraph.update(proj, view, camera, rd);
        this.visibleRegions.clear();
        this.visibleRegionCount = 0;
        this.visibleSectionCount = 0;
        for (RenderRegion region : this.regions.values()) {
            if (region.isDirty) {
                region.updateVisibleList();
            }
            if (!region.hasVisibleSections()) continue;
            this.visibleRegions.add(region);
            ++this.visibleRegionCount;
            this.visibleSectionCount += region.getVisibleCount();
        }
    }

    public boolean isSectionVisible(int originX, int originY, int originZ) {
        int rz;
        int ry;
        if (!this.settings.ultraRenderer || !this.initialized) {
            return true;
        }
        int sx = originX >> 4;
        int sy = originY >> 4;
        int sz = originZ >> 4;
        int rx = Math.floorDiv(sx, 8);
        RenderRegion region = this.regions.get(this.packRegion(rx, ry = Math.floorDiv(sy, 4), rz = Math.floorDiv(sz, 8)));
        if (region == null) {
            return true;
        }
        RenderSection section = region.getSectionGlobal(sx, sy, sz);
        if (section == null) {
            return true;
        }
        return section.isVisible;
    }

    public void markDirty(int originX, int originY, int originZ) {
        int rz;
        int ry;
        int sx = originX >> 4;
        int sy = originY >> 4;
        int sz = originZ >> 4;
        int rx = Math.floorDiv(sx, 8);
        RenderRegion region = this.regions.get(this.packRegion(rx, ry = Math.floorDiv(sy, 4), rz = Math.floorDiv(sz, 8)));
        if (region == null) {
            return;
        }
        RenderSection s = region.getSectionGlobal(sx, sy, sz);
        if (s != null) {
            s.isDirty = true;
        }
    }

    private long packRegion(int rx, int ry, int rz) {
        return (long)(rx & 0xFFFFF) | (long)(ry & 0xFFF) << 20 | (long)(rz & 0xFFFFF) << 32;
    }

    public List<RenderRegion> getVisibleRegions() {
        return this.visibleRegions;
    }

    public int getVisibleRegionCount() {
        return this.visibleRegionCount;
    }

    public int getVisibleSectionCount() {
        return this.visibleSectionCount;
    }

    public int getTotalSectionCount() {
        return this.totalSectionCount;
    }

    public int getRegionCount() {
        return this.regions.size();
    }

    public double getCullRate() {
        return this.totalSectionCount == 0 ? 0.0 : (1.0 - (double)this.visibleSectionCount / (double)this.totalSectionCount) * 100.0;
    }

    public SectionOcclusionGraph getOcclusionGraph() {
        return this.occlusionGraph;
    }
}

