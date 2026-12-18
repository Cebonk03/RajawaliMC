/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.predicates;

import java.util.List;
import java.util.function.Function;
import net.minecraft.world.level.storage.loot.predicates.AllOfCondition;

final class AllOfCondition$$Lambda
implements Function {
    private static transient /* synthetic */ String MARNJYjdMv = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private AllOfCondition$$Lambda() {
    }

    public Object apply(Object object) {
        return new AllOfCondition((List)object);
    }
}

