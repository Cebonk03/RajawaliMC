/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block.state.pattern;

import java.util.function.Predicate;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;

final class BlockInWorld$$Lambda
implements Predicate {
    private final Predicate arg$1;
    private static transient /* synthetic */ String zfwGyMyloT = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private BlockInWorld$$Lambda(Predicate predicate) {
        this.arg$1 = predicate;
    }

    public boolean test(Object object) {
        return BlockInWorld.lambda$hasState$0(this.arg$1, (BlockInWorld)object);
    }
}

