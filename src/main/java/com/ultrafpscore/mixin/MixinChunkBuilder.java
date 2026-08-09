/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2338
 *  net.minecraft.class_846$class_851
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.ultrafpscore.mixin;

import com.ultrafpscore.UltraFPSCore;
import net.minecraft.class_2338;
import net.minecraft.class_846;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_846.class_851.class})
public class MixinChunkBuilder {
    @Inject(method={"scheduleRebuild"}, at={@At(value="HEAD")}, require=0)
    private void onScheduleRebuild(boolean important, CallbackInfo ci) {
        if (UltraFPSCore.faceCuller == null) {
            return;
        }
        try {
            class_846.class_851 self = (class_846.class_851)(Object)this;
            class_2338 origin = self.method_3670();
            UltraFPSCore.faceCuller.markDirty(origin.method_10263(), origin.method_10264(), origin.method_10260());
        }
        catch (Exception exception) {
            // empty catch block
        }
    }
}
