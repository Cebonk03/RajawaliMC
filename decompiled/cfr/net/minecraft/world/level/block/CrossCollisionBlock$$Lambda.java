/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block;

import java.util.Map;
import java.util.function.Function;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

final class CrossCollisionBlock$$Lambda
implements Function {
    private final VoxelShape arg$1;
    private final Map arg$2;
    private static transient /* synthetic */ String KmwAyqovro = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private CrossCollisionBlock$$Lambda(VoxelShape voxelShape, Map map) {
        this.arg$1 = voxelShape;
        this.arg$2 = map;
    }

    public Object apply(Object object) {
        return CrossCollisionBlock.lambda$makeShapes$1(this.arg$1, this.arg$2, (BlockState)object);
    }
}

