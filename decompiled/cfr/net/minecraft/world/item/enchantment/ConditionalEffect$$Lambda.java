/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.enchantment;

import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.world.item.enchantment.ConditionalEffect;

final class ConditionalEffect$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String zzHPCUEqqB = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ConditionalEffect$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new ConditionalEffect<Object>(object, (Optional)object2);
    }
}

