/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.InfestedBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

final class InfestedBlock$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String vAmzIGWIil = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private InfestedBlock$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new InfestedBlock((Block)object, (BlockBehaviour.Properties)object2);
    }
}

