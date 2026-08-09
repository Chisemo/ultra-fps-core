/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2561
 *  net.minecraft.class_332
 *  net.minecraft.class_357
 *  net.minecraft.class_364
 *  net.minecraft.class_4185
 *  net.minecraft.class_437
 */
package com.ultrafpscore.screen;

import com.ultrafpscore.UltraFPSCore;
import com.ultrafpscore.config.FPSSettings;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_357;
import net.minecraft.class_4185;
import net.minecraft.class_437;

public class UltraFPSScreen
extends class_437 {
    private final class_437 parent;
    private final FPSSettings settings;
    private FoliageSlider foliageSlider;
    private MobSlider mobSlider;
    private RenderSlider renderSlider;

    public UltraFPSScreen(class_437 parent) {
        super((class_2561)class_2561.method_43470((String)"\u00a76UltraFPSCore Settings"));
        this.parent = parent;
        this.settings = UltraFPSCore.settings;
    }

    protected void method_25426() {
        int cx = this.field_22789 / 2;
        int y = 50;
        this.foliageSlider = new FoliageSlider(cx - 150, y, 300, 20, this.settings.foliageRenderDist);
        this.method_37063(this.foliageSlider);
        this.mobSlider = new MobSlider(cx - 150, y += 30, 300, 20, (int)this.settings.mobRenderDist);
        this.method_37063(this.mobSlider);
        this.renderSlider = new RenderSlider(cx - 150, y += 30, 300, 20, this.settings.renderDistance > 0 ? this.settings.renderDistance : 12);
        this.method_37063(this.renderSlider);
        this.method_37063(class_4185.method_46430((class_2561)class_2561.method_43470((String)("Entity Culling: " + (this.settings.entityCulling ? "\u00a7aON" : "\u00a7cOFF"))), btn -> {
            this.settings.entityCulling = !this.settings.entityCulling;
            btn.method_25355((class_2561)class_2561.method_43470((String)("Entity Culling: " + (this.settings.entityCulling ? "\u00a7aON" : "\u00a7cOFF"))));
        }).method_46434(cx - 150, y += 40, 140, 20).method_46431());
        this.method_37063(class_4185.method_46430((class_2561)class_2561.method_43470((String)("Chunk Culling: " + (this.settings.chunkFrustumCull ? "\u00a7aON" : "\u00a7cOFF"))), btn -> {
            this.settings.chunkFrustumCull = !this.settings.chunkFrustumCull;
            btn.method_25355((class_2561)class_2561.method_43470((String)("Chunk Culling: " + (this.settings.chunkFrustumCull ? "\u00a7aON" : "\u00a7cOFF"))));
        }).method_46434(cx + 10, y, 140, 20).method_46431());
        this.method_37063(class_4185.method_46430((class_2561)class_2561.method_43470((String)("BFS Occlusion: " + (this.settings.graphOcclusion ? "\u00a7aON" : "\u00a7cOFF"))), btn -> {
            this.settings.graphOcclusion = !this.settings.graphOcclusion;
            btn.method_25355((class_2561)class_2561.method_43470((String)("BFS Occlusion: " + (this.settings.graphOcclusion ? "\u00a7aON" : "\u00a7cOFF"))));
        }).method_46434(cx - 150, y += 30, 140, 20).method_46431());
        this.method_37063(class_4185.method_46430((class_2561)class_2561.method_43470((String)("Particle Limit: " + (this.settings.particleThrottle ? "\u00a7aON" : "\u00a7cOFF"))), btn -> {
            this.settings.particleThrottle = !this.settings.particleThrottle;
            btn.method_25355((class_2561)class_2561.method_43470((String)("Particle Limit: " + (this.settings.particleThrottle ? "\u00a7aON" : "\u00a7cOFF"))));
        }).method_46434(cx + 10, y, 140, 20).method_46431());
        this.method_37063(class_4185.method_46430((class_2561)class_2561.method_43470((String)"\u00a7aSave & Close"), btn -> {
            this.applyAndSave();
            this.method_25419();
        }).method_46434(cx - 75, y += 40, 150, 20).method_46431());
    }

    private void applyAndSave() {
        this.settings.foliageRenderDist = this.foliageSlider.getIntValue();
        this.settings.mobRenderDist = this.mobSlider.getIntValue();
        this.settings.renderDistance = this.renderSlider.getIntValue();
        this.settings.save();
        if (this.field_22787 != null && this.field_22787.field_1690 != null && this.settings.renderDistance > 0) {
            this.field_22787.field_1690.method_42503().method_41748(this.settings.renderDistance);
            this.field_22787.field_1690.method_1640();
            if (this.field_22787.field_1769 != null) {
                this.field_22787.field_1769.method_3292();
            }
        }
    }

    public void method_25394(class_332 ctx, int mouseX, int mouseY, float delta) {
        this.method_25420(ctx);
        ctx.method_27534(this.field_22793, this.field_22785, this.field_22789 / 2, 20, 0xFFFFAA);
        ctx.method_27534(this.field_22793, (class_2561)class_2561.method_43470((String)"\u00a77Press \u00a7fL \u00a77to toggle this screen"), this.field_22789 / 2, this.field_22790 - 15, 0xAAAAAA);
        super.method_25394(ctx, mouseX, mouseY, delta);
    }

    public void method_25419() {
        this.field_22787.method_1507(this.parent);
    }

    static class FoliageSlider
    extends class_357 {
        FoliageSlider(int x, int y, int w, int h, int initial) {
            super(x, y, w, h, (class_2561)class_2561.method_43473(), (double)(initial - 5) / 55.0);
            this.method_25346();
        }

        int getIntValue() {
            return 5 + (int)(this.field_22753 * 55.0);
        }

        protected void method_25346() {
            this.method_25355((class_2561)class_2561.method_43470((String)("\u00a77Grass/Leaves dist: \u00a7f" + this.getIntValue() + " blocks")));
        }

        protected void method_25344() {
        }
    }

    static class MobSlider
    extends class_357 {
        MobSlider(int x, int y, int w, int h, int initial) {
            super(x, y, w, h, (class_2561)class_2561.method_43473(), (double)(initial - 10) / 90.0);
            this.method_25346();
        }

        int getIntValue() {
            return 10 + (int)(this.field_22753 * 90.0);
        }

        protected void method_25346() {
            this.method_25355((class_2561)class_2561.method_43470((String)("\u00a77Mob render dist: \u00a7f" + this.getIntValue() + " blocks")));
        }

        protected void method_25344() {
        }
    }

    static class RenderSlider
    extends class_357 {
        RenderSlider(int x, int y, int w, int h, int initial) {
            super(x, y, w, h, (class_2561)class_2561.method_43473(), (double)(initial - 4) / 28.0);
            this.method_25346();
        }

        int getIntValue() {
            return 4 + (int)(this.field_22753 * 28.0);
        }

        protected void method_25346() {
            this.method_25355((class_2561)class_2561.method_43470((String)("\u00a77Render distance: \u00a7f" + this.getIntValue() + " chunks")));
        }

        protected void method_25344() {
        }
    }
}
