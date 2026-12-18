/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen;

import java.util.function.LongFunction;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;

final class WorldgenRandom$Algorithm$$Lambda
implements LongFunction {
    private static transient /* synthetic */ String dePGGFpjhG = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private WorldgenRandom$Algorithm$$Lambda() {
    }

    public Object apply(long l) {
        return new XoroshiroRandomSource(l);
    }
}

