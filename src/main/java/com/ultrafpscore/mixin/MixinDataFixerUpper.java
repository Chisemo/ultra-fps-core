/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.datafixers.DataFixerBuilder
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.ultrafpscore.mixin;

import com.mojang.datafixers.DataFixerBuilder;
import com.ultrafpscore.optimizer.LazyDFU;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={DataFixerBuilder.class}, remap=false)
public class MixinDataFixerUpper {
    @Inject(method={"buildUnoptimized"}, at={@At(value="HEAD")}, cancellable=true, remap=false)
    private void onBuildUnoptimized(CallbackInfoReturnable<?> cir) {
        if (!LazyDFU.isActive()) {
            return;
        }
        long start = System.currentTimeMillis();
        try {
            LazyDFU.recordSaving(System.currentTimeMillis() - start);
        }
        catch (Exception exception) {
            // empty catch block
        }
    }
}

