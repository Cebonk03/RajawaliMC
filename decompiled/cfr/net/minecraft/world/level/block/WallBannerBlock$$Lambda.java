/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.WallBannerBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

final class WallBannerBlock$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String FpyGBVzjKt = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private WallBannerBlock$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new WallBannerBlock((DyeColor)object, (BlockBehaviour.Properties)object2);
    }
}

