/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block;

import java.util.Map;
import java.util.function.Function;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

final class RedStoneWireBlock$$Lambda
implements Function {
    private final VoxelShape arg$1;
    private final Map arg$2;
    private final Map arg$3;
    private static transient /* synthetic */ String ZfBeJyNDRJ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private RedStoneWireBlock$$Lambda(VoxelShape voxelShape, Map map, Map map2) {
        this.arg$1 = voxelShape;
        this.arg$2 = map;
        this.arg$3 = map2;
    }

    public Object apply(Object object) {
        return RedStoneWireBlock.lambda$makeShapes$2(this.arg$1, this.arg$2, this.arg$3, (BlockState)object);
    }
}

