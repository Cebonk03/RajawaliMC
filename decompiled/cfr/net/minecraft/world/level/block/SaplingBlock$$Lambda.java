/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour;

final class SaplingBlock$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String uIcXmbWRKa = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SaplingBlock$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new SaplingBlock((TreeGrower)object, (BlockBehaviour.Properties)object2);
    }
}

