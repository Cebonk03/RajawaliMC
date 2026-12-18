/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.structure;

import java.util.function.BiFunction;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.levelgen.structure.StructureSpawnOverride;

final class StructureSpawnOverride$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String ioCegyQSCc = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private StructureSpawnOverride$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new StructureSpawnOverride((StructureSpawnOverride.BoundingBoxType)object, (WeightedList)object2);
    }
}

