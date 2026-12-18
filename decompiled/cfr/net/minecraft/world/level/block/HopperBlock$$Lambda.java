/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block;

import java.util.Map;
import java.util.function.Function;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

final class HopperBlock$$Lambda
implements Function {
    private final VoxelShape arg$1;
    private final Map arg$2;
    private static transient /* synthetic */ String nsEwlIWlTz = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private HopperBlock$$Lambda(VoxelShape voxelShape, Map map) {
        this.arg$1 = voxelShape;
        this.arg$2 = map;
    }

    public Object apply(Object object) {
        return HopperBlock.lambda$makeShapes$0(this.arg$1, this.arg$2, (BlockState)object);
    }
}

