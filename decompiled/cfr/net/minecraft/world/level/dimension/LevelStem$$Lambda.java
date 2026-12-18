/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.dimension;

import java.util.function.BiFunction;
import net.minecraft.core.Holder;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.dimension.LevelStem;

final class LevelStem$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String jxqKUorGwJ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private LevelStem$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new LevelStem((Holder)object, (ChunkGenerator)object2);
    }
}

