/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block.state;

import java.util.function.Function;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

final class BlockBehaviour$$Lambda
implements Function {
    private static transient /* synthetic */ String IlNULoZYhF = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private BlockBehaviour$$Lambda() {
    }

    public Object apply(Object object) {
        return ((BlockBehaviour)((Block)object)).properties();
    }
}

