/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2246
 *  net.minecraft.class_2248
 *  net.minecraft.class_2464
 *  net.minecraft.class_4970$class_4971
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.ultrafpscore.mixin;

import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2464;
import net.minecraft.class_4970;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_4970.class_4971.class})
public abstract class MixinAbstractBlockState {
    @Shadow
    public abstract class_2248 method_26204();

    @Inject(method={"getRenderType"}, at={@At(value="HEAD")}, cancellable=true, require=0)
    private void onGetRenderType(CallbackInfoReturnable<class_2464> ci) {
        class_2248 b = this.method_26204();
        if (this.isGrassOrFlower(b)) {
            ci.setReturnValue(class_2464.field_11455);
            return;
        }
    }

    private boolean isGrassOrFlower(class_2248 b) {
        return b == class_2246.field_10479 || b == class_2246.field_10214 || b == class_2246.field_10112 || b == class_2246.field_10313 || b == class_2246.field_10428 || b == class_2246.field_10182 || b == class_2246.field_10449 || b == class_2246.field_10086 || b == class_2246.field_10226 || b == class_2246.field_10573 || b == class_2246.field_10270 || b == class_2246.field_10048 || b == class_2246.field_10156 || b == class_2246.field_10315 || b == class_2246.field_10554 || b == class_2246.field_9995 || b == class_2246.field_10548 || b == class_2246.field_10583 || b == class_2246.field_10378 || b == class_2246.field_10430 || b == class_2246.field_10003 || b == class_2246.field_10424 || b == class_2246.field_10597 || b == class_2246.field_28680 || b == class_2246.field_28686;
    }

    private boolean isLeaves(class_2248 b) {
        return b == class_2246.field_10503 || b == class_2246.field_10539 || b == class_2246.field_9988 || b == class_2246.field_10335 || b == class_2246.field_10098 || b == class_2246.field_10035 || b == class_2246.field_28673 || b == class_2246.field_28674 || b == class_2246.field_37551;
    }
}
