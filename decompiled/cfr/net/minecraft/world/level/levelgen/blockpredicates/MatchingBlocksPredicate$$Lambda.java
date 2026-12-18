/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.blockpredicates;

import java.util.function.BiFunction;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.levelgen.blockpredicates.MatchingBlocksPredicate;

final class MatchingBlocksPredicate$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String PvogqbTHRh = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private MatchingBlocksPredicate$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new MatchingBlocksPredicate((Vec3i)object, (HolderSet)object2);
    }
}

