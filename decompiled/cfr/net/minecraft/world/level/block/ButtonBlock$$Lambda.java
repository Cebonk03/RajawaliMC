/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block;

import java.util.Map;
import java.util.function.Function;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

final class ButtonBlock$$Lambda
implements Function {
    private final Map arg$1;
    private final VoxelShape arg$2;
    private final VoxelShape arg$3;
    private static transient /* synthetic */ String kIcywctSbb = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ButtonBlock$$Lambda(Map map, VoxelShape voxelShape, VoxelShape voxelShape2) {
        this.arg$1 = map;
        this.arg$2 = voxelShape;
        this.arg$3 = voxelShape2;
    }

    public Object apply(Object object) {
        return ButtonBlock.lambda$makeShapes$3(this.arg$1, this.arg$2, this.arg$3, (BlockState)object);
    }
}

