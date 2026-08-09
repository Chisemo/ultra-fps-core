/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 *  net.minecraft.class_5365
 */
package com.ultrafpscore.optimizer;

import com.ultrafpscore.config.FPSSettings;
import net.minecraft.class_310;
import net.minecraft.class_5365;

public class CullLessLeaves {
    private final FPSSettings settings;
    private boolean applied = false;

    public CullLessLeaves(FPSSettings settings) {
        this.settings = settings;
    }

    public void apply(class_310 mc) {
        if (!this.settings.cullLessLeaves || this.applied || mc.field_1690 == null) {
            return;
        }
        if (mc.field_1690.method_42534().method_41753() != class_5365.field_25429) {
            mc.field_1690.method_42534().method_41748(class_5365.field_25427);
            this.applied = true;
        }
    }

    public boolean shouldRenderLeafFace(double distSq, int faceIndex) {
        if (!this.settings.cullLessLeaves) {
            return true;
        }
        if (distSq < 64.0) {
            return true;
        }
        if (distSq < 256.0) {
            return faceIndex != 0;
        }
        if (distSq < 1024.0) {
            return faceIndex != 0 && faceIndex != 1;
        }
        return faceIndex == 2 || faceIndex == 3;
    }

    public boolean isApplied() {
        return this.applied;
    }
}
