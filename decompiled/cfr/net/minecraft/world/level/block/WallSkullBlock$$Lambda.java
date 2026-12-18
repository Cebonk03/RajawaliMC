/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.WallSkullBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

final class WallSkullBlock$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String xWKuyhHwYD = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private WallSkullBlock$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new WallSkullBlock((SkullBlock.Type)object, (BlockBehaviour.Properties)object2);
    }
}

