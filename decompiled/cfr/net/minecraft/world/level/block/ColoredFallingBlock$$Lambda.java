/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import net.minecraft.util.ColorRGBA;
import net.minecraft.world.level.block.ColoredFallingBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

final class ColoredFallingBlock$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String caXkcWNxOr = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ColoredFallingBlock$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new ColoredFallingBlock((ColorRGBA)object, (BlockBehaviour.Properties)object2);
    }
}

