/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.blockpredicates;

import java.util.function.BiFunction;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.levelgen.blockpredicates.MatchingFluidsPredicate;

final class MatchingFluidsPredicate$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String WcwUFmtVqZ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private MatchingFluidsPredicate$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new MatchingFluidsPredicate((Vec3i)object, (HolderSet)object2);
    }
}

