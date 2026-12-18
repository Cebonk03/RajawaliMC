/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.WoodType;

final class WallSignBlock$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String cvrPxqLloQ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private WallSignBlock$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new WallSignBlock((WoodType)object, (BlockBehaviour.Properties)object2);
    }
}

