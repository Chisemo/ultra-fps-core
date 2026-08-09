/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2394
 *  net.minecraft.class_702
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.ultrafpscore.mixin;

import com.ultrafpscore.UltraFPSCore;
import net.minecraft.class_2394;
import net.minecraft.class_702;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_702.class})
public class MixinParticleManager {
    @Inject(method={"addParticle"}, at={@At(value="HEAD")}, cancellable=true, require=0)
    private void onAddParticle(class_2394 effect, double x, double y, double z, double vx, double vy, double vz, CallbackInfoReturnable<?> ci) {
        double dx = x - UltraFPSCore.camX;
        double dy = y - UltraFPSCore.camY;
        double dz = z - UltraFPSCore.camZ;
        if (dx * dx + dy * dy + dz * dz > 4.0) {
            ci.setReturnValue(null);
        }
    }
}

