/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block.state;

import java.util.function.Function;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

final class BlockBehaviour$Properties$$Lambda
implements Function {
    private final DyeColor arg$1;
    private static transient /* synthetic */ String UtYzCImwWL = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private BlockBehaviour$Properties$$Lambda(DyeColor dyeColor) {
        this.arg$1 = dyeColor;
    }

    public Object apply(Object object) {
        return BlockBehaviour.Properties.lambda$mapColor$10(this.arg$1, (BlockState)object);
    }
}

