/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen;

import java.util.function.Predicate;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

final class Heightmap$$Lambda
implements Predicate {
    private static transient /* synthetic */ String qquxgGeKAZ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Heightmap$$Lambda() {
    }

    public boolean test(Object object) {
        return ((BlockBehaviour.BlockStateBase)((BlockState)object)).blocksMotion();
    }
}

