/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.StainedGlassPaneBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

final class StainedGlassPaneBlock$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String DFgrsaQUdP = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private StainedGlassPaneBlock$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new StainedGlassPaneBlock((DyeColor)object, (BlockBehaviour.Properties)object2);
    }
}

