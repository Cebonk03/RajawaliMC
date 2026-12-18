/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.predicates;

import java.util.List;
import java.util.function.Function;
import net.minecraft.world.level.storage.loot.predicates.AnyOfCondition;

final class AnyOfCondition$$Lambda
implements Function {
    private static transient /* synthetic */ String TBaymBFbiO = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private AnyOfCondition$$Lambda() {
    }

    public Object apply(Object object) {
        return new AnyOfCondition((List)object);
    }
}

