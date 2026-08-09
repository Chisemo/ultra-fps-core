/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 *  net.minecraft.class_4184
 *  net.minecraft.class_4587
 *  net.minecraft.class_757
 *  net.minecraft.class_761
 *  net.minecraft.class_765
 *  org.joml.Matrix4f
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.ultrafpscore.mixin;

import com.ultrafpscore.UltraFPSCore;
import net.minecraft.class_310;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_757;
import net.minecraft.class_761;
import net.minecraft.class_765;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_761.class})
public class MixinWorldRenderer {
    @Inject(method={"render"}, at={@At(value="HEAD")})
    private void onRenderHead(class_4587 matrices, float tickDelta, long limitTime, boolean renderBlockOutline, class_4184 camera, class_757 gameRenderer, class_765 lightmap, Matrix4f projMatrix, CallbackInfo ci) {
        double cx = camera.method_19326().field_1352;
        double cy = camera.method_19326().field_1351;
        double cz = camera.method_19326().field_1350;
        UltraFPSCore.camX = cx;
        UltraFPSCore.camY = cy;
        UltraFPSCore.camZ = cz;
        class_310 mc = class_310.method_1551();
        int rd = mc != null && mc.field_1690 != null ? (Integer)mc.field_1690.method_42503().method_41753() : 8;
        Matrix4f view = matrices.method_23760().method_23761();
        if (UltraFPSCore.entityCuller != null) {
            UltraFPSCore.entityCuller.updateCamera(projMatrix, view, cx, cy, cz, rd);
        }
        if (UltraFPSCore.sectionManager != null && mc != null) {
            UltraFPSCore.sectionManager.initialize(mc);
            UltraFPSCore.sectionManager.update(projMatrix, view, camera, rd);
        }
        if (UltraFPSCore.graphCuller != null) {
            UltraFPSCore.graphCuller.update(projMatrix, view, cx, cy, cz, rd);
        }
        if (UltraFPSCore.faceCuller != null) {
            UltraFPSCore.faceCuller.updateCamera(cx, cy, cz);
            UltraFPSCore.faceCuller.resetFrameCounter();
            if (UltraFPSCore.getTick() % 200L == 0L) {
                UltraFPSCore.faceCuller.evictDistant();
            }
        }
    }
}

