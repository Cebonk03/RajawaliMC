/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.structure.structures;

import java.util.function.ToIntFunction;
import net.minecraft.world.level.levelgen.structure.structures.MineshaftStructure;

final class MineshaftStructure$Type$$Lambda
implements ToIntFunction {
    private static transient /* synthetic */ String oACjunfUqr = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private MineshaftStructure$Type$$Lambda() {
    }

    public int applyAsInt(Object object) {
        return ((Enum)((MineshaftStructure.Type)object)).ordinal();
    }
}

