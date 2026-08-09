/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_4184
 *  org.joml.FrustumIntersection
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 */
package com.ultrafpscore.render.occlusion;

import com.ultrafpscore.render.region.RenderRegion;
import com.ultrafpscore.render.section.RenderSection;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Map;
import net.minecraft.class_4184;
import org.joml.FrustumIntersection;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

public class SectionOcclusionGraph {
    private final Map<Long, RenderRegion> regions;
    private final FrustumIntersection frustum = new FrustumIntersection();
    private double camX;
    private double camY;
    private double camZ;
    private final ArrayDeque<TraversalNode> queue = new ArrayDeque(2048);
    private final boolean[] visited = new boolean[65536];
    private int visibleSections = 0;
    private int totalSections = 0;
    private int culledByGraph = 0;
    private int frameCounter = 0;
    private static final int BFS_INTERVAL = 3;

    public SectionOcclusionGraph(Map<Long, RenderRegion> regions) {
        this.regions = regions;
    }

    public void update(Matrix4f proj, Matrix4f view, class_4184 camera, int renderDistChunks) {
        ++this.frameCounter;
        this.camX = camera.method_19326().field_1352;
        this.camY = camera.method_19326().field_1351;
        this.camZ = camera.method_19326().field_1350;
        this.frustum.set((Matrix4fc)new Matrix4f((Matrix4fc)proj).mul((Matrix4fc)view));
        if (this.frameCounter % 3 != 0) {
            return;
        }
        this.resetVisibility();
        int startSX = (int)this.camX >> 4;
        int startSY = (int)this.camY >> 4;
        int startSZ = (int)this.camZ >> 4;
        Arrays.fill(this.visited, false);
        this.queue.clear();
        this.visibleSections = 0;
        this.culledByGraph = 0;
        RenderSection startSection = this.findSection(startSX, startSY, startSZ);
        if (startSection == null) {
            this.markAllVisible();
            return;
        }
        int limit = Math.min(renderDistChunks * renderDistChunks * 16, 4096);
        int processed = 0;
        this.queue.add(new TraversalNode(startSection, -1));
        this.markVisited(startSection);
        while (!this.queue.isEmpty() && processed < limit) {
            TraversalNode node = this.queue.poll();
            RenderSection section = node.section;
            section.isVisible = true;
            ++this.visibleSections;
            ++processed;
            for (int face = 0; face < 6; ++face) {
                RenderSection neighbor;
                if (node.fromFace >= 0 && !section.canPassThrough(node.fromFace, face) || (neighbor = this.getNeighbor(section, face)) == null || this.isVisited(neighbor) || !this.isInFrustum(neighbor)) continue;
                this.markVisited(neighbor);
                this.queue.add(new TraversalNode(neighbor, RenderSection.OPPOSITE[face]));
            }
        }
        for (RenderRegion region : this.regions.values()) {
            for (RenderSection s : region.getSections()) {
                if (s.isVisible) continue;
                ++this.culledByGraph;
            }
        }
        this.totalSections = this.visibleSections + this.culledByGraph;
    }

    private boolean isInFrustum(RenderSection s) {
        float ox = (float)((double)s.originX - this.camX);
        float oy = (float)((double)s.originY - this.camY);
        float oz = (float)((double)s.originZ - this.camZ);
        return this.frustum.testAab(ox, oy, oz, ox + 16.0f, oy + 16.0f, oz + 16.0f);
    }

    private void resetVisibility() {
        for (RenderRegion r : this.regions.values()) {
            for (RenderSection s : r.getSections()) {
                s.isVisible = false;
            }
        }
    }

    private void markAllVisible() {
        for (RenderRegion r : this.regions.values()) {
            for (RenderSection s : r.getSections()) {
                s.isVisible = true;
            }
        }
        this.visibleSections = this.totalSections;
    }

    private RenderSection findSection(int sx, int sy, int sz) {
        int rz;
        int ry;
        int rx = Math.floorDiv(sx, 8);
        RenderRegion region = this.regions.get(this.packRegion(rx, ry = Math.floorDiv(sy, 4), rz = Math.floorDiv(sz, 8)));
        return region != null ? region.getSectionGlobal(sx, sy, sz) : null;
    }

    private RenderSection getNeighbor(RenderSection s, int face) {
        return this.findSection(s.sectionX + RenderSection.DX[face], s.sectionY + RenderSection.DY[face], s.sectionZ + RenderSection.DZ[face]);
    }

    private int hashSection(RenderSection s) {
        return (s.sectionX & 0xFF | (s.sectionY & 0xFF) << 8 | (s.sectionZ & 0xFF) << 16) & 0xFFFF;
    }

    private boolean isVisited(RenderSection s) {
        return this.visited[this.hashSection(s) & 0xFFFF];
    }

    private void markVisited(RenderSection s) {
        this.visited[this.hashSection((RenderSection)s) & 0xFFFF] = true;
    }

    private long packRegion(int rx, int ry, int rz) {
        return (long)(rx & 0xFFFFF) | (long)(ry & 0xFFF) << 20 | (long)(rz & 0xFFFFF) << 32;
    }

    public int getVisibleSections() {
        return this.visibleSections;
    }

    public int getCulledByGraph() {
        return this.culledByGraph;
    }

    public int getTotalSections() {
        return this.totalSections;
    }

    static class TraversalNode {
        final RenderSection section;
        final int fromFace;

        TraversalNode(RenderSection s, int f) {
            this.section = s;
            this.fromFace = f;
        }
    }
}

