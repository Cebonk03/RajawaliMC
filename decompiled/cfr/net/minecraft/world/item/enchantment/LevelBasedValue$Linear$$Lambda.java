/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.enchantment;

import java.util.function.BiFunction;
import net.minecraft.world.item.enchantment.LevelBasedValue;

final class LevelBasedValue$Linear$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String MfzKTLKhCb = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private LevelBasedValue$Linear$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new LevelBasedValue.Linear(((Float)object).floatValue(), ((Float)object2).floatValue());
    }
}

