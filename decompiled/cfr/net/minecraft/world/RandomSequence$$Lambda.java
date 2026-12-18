/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world;

import java.util.function.Function;
import net.minecraft.world.RandomSequence;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;

final class RandomSequence$$Lambda
implements Function {
    private static transient /* synthetic */ String RkqrgjYoLr = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private RandomSequence$$Lambda() {
    }

    public Object apply(Object object) {
        return new RandomSequence((XoroshiroRandomSource)object);
    }
}

