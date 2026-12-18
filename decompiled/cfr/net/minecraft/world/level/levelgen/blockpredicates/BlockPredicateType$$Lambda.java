/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.blockpredicates;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicateType;

final class BlockPredicateType$$Lambda
implements BlockPredicateType {
    private final MapCodec arg$1;
    private static transient /* synthetic */ String SFwOyuYvsl = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private BlockPredicateType$$Lambda(MapCodec mapCodec) {
        this.arg$1 = mapCodec;
    }

    public MapCodec codec() {
        return BlockPredicateType.lambda$register$0(this.arg$1);
    }
}

