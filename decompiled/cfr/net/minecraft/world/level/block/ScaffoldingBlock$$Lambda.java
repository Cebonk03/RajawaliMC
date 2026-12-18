/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block;

import java.util.function.BinaryOperator;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

final class ScaffoldingBlock$$Lambda
implements BinaryOperator {
    private static transient /* synthetic */ String BGEMHpRQiT = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ScaffoldingBlock$$Lambda() {
    }

    @Override
    public Object apply(Object object, Object object2) {
        return Shapes.or((VoxelShape)object, (VoxelShape)object2);
    }
}

