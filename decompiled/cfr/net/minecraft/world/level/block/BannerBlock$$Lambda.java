/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.BannerBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

final class BannerBlock$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String amlljdtWij = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private BannerBlock$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new BannerBlock((DyeColor)object, (BlockBehaviour.Properties)object2);
    }
}

