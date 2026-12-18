/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.blockpredicates;

import java.util.function.Function;
import net.minecraft.world.level.block.Block;

final class BlockPredicate$$Lambda
implements Function {
    private static transient /* synthetic */ String LvqRSWvNJu = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private BlockPredicate$$Lambda() {
    }

    public Object apply(Object object) {
        return ((Block)object).builtInRegistryHolder();
    }
}

