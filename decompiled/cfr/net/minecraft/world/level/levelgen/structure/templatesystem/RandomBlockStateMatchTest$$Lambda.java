/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.structure.templatesystem;

import java.util.function.BiFunction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.RandomBlockStateMatchTest;

final class RandomBlockStateMatchTest$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String OTwtALrlnK = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private RandomBlockStateMatchTest$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new RandomBlockStateMatchTest((BlockState)object, ((Float)object2).floatValue());
    }
}

