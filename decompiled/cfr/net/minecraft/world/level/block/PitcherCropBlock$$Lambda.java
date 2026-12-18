/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block;

import java.util.function.Function;
import net.minecraft.world.level.block.PitcherCropBlock;
import net.minecraft.world.level.block.state.BlockState;

final class PitcherCropBlock$$Lambda
implements Function {
    private final int[] arg$1;
    private static transient /* synthetic */ String GnWtsnVySZ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PitcherCropBlock$$Lambda(int[] nArray) {
        this.arg$1 = nArray;
    }

    public Object apply(Object object) {
        return PitcherCropBlock.lambda$makeShapes$0(this.arg$1, (BlockState)object);
    }
}

