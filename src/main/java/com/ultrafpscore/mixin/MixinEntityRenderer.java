/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1296
 *  net.minecraft.class_1297
 *  net.minecraft.class_1542
 *  net.minecraft.class_1588
 *  net.minecraft.class_1657
 *  net.minecraft.class_1676
 *  net.minecraft.class_4587
 *  net.minecraft.class_4597
 *  net.minecraft.class_897
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.ultrafpscore.mixin;

import com.ultrafpscore.UltraFPSCore;
import net.minecraft.class_1296;
import net.minecraft.class_1297;
import net.minecraft.class_1542;
import net.minecraft.class_1588;
import net.minecraft.class_1657;
import net.minecraft.class_1676;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_897;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_897.class})
public class MixinEntityRenderer<T extends class_1297> {
    @Inject(method={"render"}, at={@At(value="HEAD")}, cancellable=true)
    private void onRender(T entity, float yaw, float delta, class_4587 matrices, class_4597 consumers, int light, CallbackInfo ci) {
        if (entity instanceof class_1657) {
            return;
        }
        double dx = entity.method_23317() - UltraFPSCore.camX;
        double dy = entity.method_23318() - UltraFPSCore.camY;
        double dz = entity.method_23321() - UltraFPSCore.camZ;
        double distSq = dx * dx + dy * dy + dz * dz;
        if (entity instanceof class_1588) {
            if (distSq > 64.0) {
                ci.cancel();
                return;
            }
        } else if (entity instanceof class_1296) {
            if (distSq > 144.0) {
                ci.cancel();
                return;
            }
        } else if (entity instanceof class_1542) {
            if (distSq > 225.0) {
                ci.cancel();
                return;
            }
        } else if (entity instanceof class_1676) {
            if (distSq > 225.0) {
                ci.cancel();
                return;
            }
        } else if (distSq > 144.0) {
            ci.cancel();
            return;
        }
    }
}

