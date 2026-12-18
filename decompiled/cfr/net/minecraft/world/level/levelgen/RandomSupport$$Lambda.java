/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen;

import java.util.function.LongUnaryOperator;
import net.minecraft.world.level.levelgen.RandomSupport;

final class RandomSupport$$Lambda
implements LongUnaryOperator {
    private static transient /* synthetic */ String gknypHNXwq = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private RandomSupport$$Lambda() {
    }

    @Override
    public long applyAsLong(long l) {
        return RandomSupport.lambda$generateUniqueSeed$0(l);
    }
}

