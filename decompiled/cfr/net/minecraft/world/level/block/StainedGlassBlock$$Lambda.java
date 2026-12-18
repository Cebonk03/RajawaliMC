/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.StainedGlassBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

final class StainedGlassBlock$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String uKQhfvrlTW = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private StainedGlassBlock$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new StainedGlassBlock((DyeColor)object, (BlockBehaviour.Properties)object2);
    }
}

