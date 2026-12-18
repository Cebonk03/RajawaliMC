/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.enchantment;

import java.util.function.Function;
import net.minecraft.world.item.enchantment.LevelBasedValue;

final class LevelBasedValue$Constant$$Lambda
implements Function {
    private static transient /* synthetic */ String SzEQWKTvdC = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private LevelBasedValue$Constant$$Lambda() {
    }

    public Object apply(Object object) {
        return new LevelBasedValue.Constant(((Float)object).floatValue());
    }
}

