/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_309
 *  net.minecraft.class_310
 *  net.minecraft.class_437
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.ultrafpscore.mixin;

import com.ultrafpscore.screen.UltraFPSScreen;
import net.minecraft.class_309;
import net.minecraft.class_310;
import net.minecraft.class_437;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_309.class})
public class MixinKeyboard {
    @Inject(method={"onKey"}, at={@At(value="HEAD")})
    private void onKey(long window, int key, int scancode, int action, int modifiers, CallbackInfo ci) {
        if (key == 76 && action == 1) {
            class_310 mc = class_310.method_1551();
            if (mc == null || mc.field_1724 == null) {
                return;
            }
            if (mc.field_1755 instanceof UltraFPSScreen) {
                mc.method_1507(null);
            } else if (mc.field_1755 == null) {
                mc.method_1507((class_437)new UltraFPSScreen(null));
            }
        }
    }
}

