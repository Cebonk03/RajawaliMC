/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.functions;

import java.util.function.BiFunction;
import net.minecraft.core.Holder;
import net.minecraft.world.level.storage.loot.functions.SetStewEffectFunction;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;

final class SetStewEffectFunction$EffectEntry$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String nmYZKkkVQc = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SetStewEffectFunction$EffectEntry$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new SetStewEffectFunction.EffectEntry((Holder)object, (NumberProvider)object2);
    }
}

