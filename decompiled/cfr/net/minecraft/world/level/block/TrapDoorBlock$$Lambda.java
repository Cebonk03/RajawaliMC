/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;

final class TrapDoorBlock$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String JJJjHQpZck = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private TrapDoorBlock$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new TrapDoorBlock((BlockSetType)object, (BlockBehaviour.Properties)object2);
    }
}

