/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.FlowingFluid;

final class LiquidBlock$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String EldksKTZNu = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private LiquidBlock$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new LiquidBlock((FlowingFluid)object, (BlockBehaviour.Properties)object2);
    }
}

