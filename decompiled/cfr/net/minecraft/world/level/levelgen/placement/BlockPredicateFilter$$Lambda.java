/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.placement;

import java.util.function.Function;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.placement.BlockPredicateFilter;

final class BlockPredicateFilter$$Lambda
implements Function {
    private static transient /* synthetic */ String lSaQhLinKM = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private BlockPredicateFilter$$Lambda() {
    }

    public Object apply(Object object) {
        return new BlockPredicateFilter((BlockPredicate)object);
    }
}

