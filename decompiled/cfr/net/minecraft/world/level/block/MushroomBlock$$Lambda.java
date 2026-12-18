/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.MushroomBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

final class MushroomBlock$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String UVeuEgeuUx = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private MushroomBlock$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new MushroomBlock((ResourceKey)object, (BlockBehaviour.Properties)object2);
    }
}

