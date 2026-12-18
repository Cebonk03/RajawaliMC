/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.blockpredicates;

import java.util.function.BiFunction;
import net.minecraft.core.Vec3i;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.levelgen.blockpredicates.MatchingBlockTagPredicate;

final class MatchingBlockTagPredicate$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String PaQezjmvBl = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private MatchingBlockTagPredicate$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new MatchingBlockTagPredicate((Vec3i)object, (TagKey)object2);
    }
}

