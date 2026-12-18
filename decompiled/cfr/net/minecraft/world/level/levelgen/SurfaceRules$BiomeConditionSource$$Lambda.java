/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen;

import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.resources.ResourceKey;

final class SurfaceRules$BiomeConditionSource$$Lambda
implements Predicate {
    private final Set arg$1;
    private static transient /* synthetic */ String ddBVNBKcAv = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SurfaceRules$BiomeConditionSource$$Lambda(Set set) {
        this.arg$1 = set;
    }

    public boolean test(Object object) {
        return this.arg$1.contains((ResourceKey)object);
    }
}

