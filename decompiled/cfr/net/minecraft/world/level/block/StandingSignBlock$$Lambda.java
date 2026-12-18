/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.WoodType;

final class StandingSignBlock$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String skoXUDSYKo = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private StandingSignBlock$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new StandingSignBlock((WoodType)object, (BlockBehaviour.Properties)object2);
    }
}

