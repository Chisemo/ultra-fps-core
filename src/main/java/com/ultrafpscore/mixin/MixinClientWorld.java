/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_638
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.ultrafpscore.mixin;

import com.ultrafpscore.UltraFPSCore;
import net.minecraft.class_1297;
import net.minecraft.class_638;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_638.class})
public class MixinClientWorld {
    @Inject(method={"tickEntity"}, at={@At(value="HEAD")}, cancellable=true)
    private void onTickEntity(class_1297 entity, CallbackInfo ci) {
        long tick = UltraFPSCore.getTick();
        if (UltraFPSCore.entityCuller != null && !UltraFPSCore.entityCuller.shouldTick(entity, tick)) {
            ci.cancel();
            return;
        }
        if (UltraFPSCore.tickScheduler != null && !UltraFPSCore.tickScheduler.shouldTick(entity, tick)) {
            ci.cancel();
            return;
        }
        if (UltraFPSCore.lithiumAI != null && !UltraFPSCore.lithiumAI.shouldTickAI(entity, tick)) {
            ci.cancel();
        }
    }
}

