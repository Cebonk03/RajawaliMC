/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.variant;

import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.world.entity.variant.PriorityProvider;

final class PriorityProvider$Selector$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String AgnheZvywW = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PriorityProvider$Selector$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new PriorityProvider.Selector((Optional)object, (int)((Integer)object2));
    }
}

