/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.TripWireBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

final class TripWireBlock$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String mESnZCjLbc = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private TripWireBlock$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new TripWireBlock((Block)object, (BlockBehaviour.Properties)object2);
    }
}

