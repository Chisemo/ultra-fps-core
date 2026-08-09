/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1087
 *  net.minecraft.class_1920
 *  net.minecraft.class_2246
 *  net.minecraft.class_2248
 *  net.minecraft.class_2338
 *  net.minecraft.class_2680
 *  net.minecraft.class_4587
 *  net.minecraft.class_4588
 *  net.minecraft.class_5819
 *  net.minecraft.class_778
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.ultrafpscore.mixin;

import com.ultrafpscore.UltraFPSCore;
import net.minecraft.class_1087;
import net.minecraft.class_1920;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_5819;
import net.minecraft.class_778;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_778.class})
public class MixinBlockModelRendererFaces {
    @Inject(method={"renderSmooth"}, at={@At(value="HEAD")}, cancellable=true, require=0)
    private void onRenderSmooth(class_1920 world, class_1087 model, class_2680 state, class_2338 pos, class_4587 matrices, class_4588 consumer, boolean cull, class_5819 random, long seed, int overlay, CallbackInfoReturnable<Boolean> ci) {
        if (this.skipBlock(state, pos)) {
            ci.setReturnValue(false);
        }
    }

    @Inject(method={"renderFlat"}, at={@At(value="HEAD")}, cancellable=true, require=0)
    private void onRenderFlat(class_1920 world, class_1087 model, class_2680 state, class_2338 pos, class_4587 matrices, class_4588 consumer, boolean cull, class_5819 random, long seed, int overlay, CallbackInfoReturnable<Boolean> ci) {
        if (this.skipBlock(state, pos)) {
            ci.setReturnValue(false);
        }
    }

    private boolean skipBlock(class_2680 state, class_2338 pos) {
        double dz;
        double dy;
        if (!this.isGrassOrFlower(state)) {
            return false;
        }
        double dx = (double)pos.method_10263() + 0.5 - UltraFPSCore.camX;
        return dx * dx + (dy = (double)pos.method_10264() + 0.5 - UltraFPSCore.camY) * dy + (dz = (double)pos.method_10260() + 0.5 - UltraFPSCore.camZ) * dz > 25.0;
    }

    private boolean isGrassOrFlower(class_2680 s) {
        class_2248 b = s.method_26204();
        return b == class_2246.field_10479 || b == class_2246.field_10214 || b == class_2246.field_10112 || b == class_2246.field_10313 || b == class_2246.field_10428 || b == class_2246.field_10182 || b == class_2246.field_10449 || b == class_2246.field_10086 || b == class_2246.field_10226 || b == class_2246.field_10573 || b == class_2246.field_10270 || b == class_2246.field_10048 || b == class_2246.field_10156 || b == class_2246.field_10315 || b == class_2246.field_10554 || b == class_2246.field_9995 || b == class_2246.field_10548 || b == class_2246.field_10583 || b == class_2246.field_10378 || b == class_2246.field_10430 || b == class_2246.field_10003 || b == class_2246.field_10424 || b == class_2246.field_10211 || b == class_2246.field_10597 || b == class_2246.field_28680;
    }
}
