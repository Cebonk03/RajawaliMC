/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

final class StairBlock$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String AWeIlAhZqk = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private StairBlock$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new StairBlock((BlockState)object, (BlockBehaviour.Properties)object2);
    }
}

