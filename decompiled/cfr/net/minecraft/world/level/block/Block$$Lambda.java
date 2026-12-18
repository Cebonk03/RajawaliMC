/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block;

import com.google.common.collect.ImmutableMap;
import java.util.function.Function;
import net.minecraft.world.level.block.state.BlockState;

final class Block$$Lambda
implements Function {
    private final ImmutableMap arg$1;
    private static transient /* synthetic */ String FpDUwPXyJh = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Block$$Lambda(ImmutableMap immutableMap) {
        this.arg$1 = immutableMap;
    }

    public Object apply(Object object) {
        return this.arg$1.get((BlockState)object);
    }
}

