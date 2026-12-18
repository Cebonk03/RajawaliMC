/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.providers.number;

import java.util.function.BiFunction;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

final class UniformGenerator$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String CJZlQsDcyG = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private UniformGenerator$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new UniformGenerator((NumberProvider)object, (NumberProvider)object2);
    }
}

