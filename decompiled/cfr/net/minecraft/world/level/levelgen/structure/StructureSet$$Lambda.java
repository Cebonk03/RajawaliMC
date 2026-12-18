/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.structure;

import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;

final class StructureSet$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String MBxDxcFOXi = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private StructureSet$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new StructureSet((List)object, (StructurePlacement)object2);
    }
}

