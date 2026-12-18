/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.enchantment;

import java.util.function.Function;
import net.minecraft.world.item.enchantment.LevelBasedValue;

final class LevelBasedValue$LevelsSquared$$Lambda
implements Function {
    private static transient /* synthetic */ String fnzVFpidJD = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private LevelBasedValue$LevelsSquared$$Lambda() {
    }

    public Object apply(Object object) {
        return new LevelBasedValue.LevelsSquared(((Float)object).floatValue());
    }
}

