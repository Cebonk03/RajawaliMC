/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import net.minecraft.world.level.block.WallHangingSignBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.WoodType;

final class WallHangingSignBlock$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String dTkOlydqVg = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private WallHangingSignBlock$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new WallHangingSignBlock((WoodType)object, (BlockBehaviour.Properties)object2);
    }
}

