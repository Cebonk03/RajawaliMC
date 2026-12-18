/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.providers.number;

import java.util.function.Function;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

final class ConstantValue$$Lambda
implements Function {
    private static transient /* synthetic */ String GxgaOqjnKm = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ConstantValue$$Lambda() {
    }

    public Object apply(Object object) {
        return Float.valueOf(((ConstantValue)object).value());
    }
}

