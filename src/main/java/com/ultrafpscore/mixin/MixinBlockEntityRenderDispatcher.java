/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2338
 *  net.minecraft.class_2580
 *  net.minecraft.class_2586
 *  net.minecraft.class_4587
 *  net.minecraft.class_4597
 *  net.minecraft.class_824
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.ultrafpscore.mixin;

import com.ultrafpscore.UltraFPSCore;
import net.minecraft.class_2338;
import net.minecraft.class_2580;
import net.minecraft.class_2586;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_824;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_824.class})
public class MixinBlockEntityRenderDispatcher {
    @Inject(method={"render(Lnet/minecraft/block/entity/BlockEntity;FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;)V"}, at={@At(value="HEAD")}, cancellable=true)
    private <T extends class_2586> void onRender(T be, float tickDelta, class_4587 matrices, class_4597 consumers, CallbackInfo ci) {
        double dz;
        double dy;
        if (be instanceof class_2580) {
            return;
        }
        class_2338 pos = be.method_11016();
        double dx = (double)pos.method_10263() + 0.5 - UltraFPSCore.camX;
        if (dx * dx + (dy = (double)pos.method_10264() + 0.5 - UltraFPSCore.camY) * dy + (dz = (double)pos.method_10260() + 0.5 - UltraFPSCore.camZ) * dz > 25.0) {
            ci.cancel();
        }
    }
}

