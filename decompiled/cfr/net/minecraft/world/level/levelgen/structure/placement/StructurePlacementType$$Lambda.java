/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.structure.placement;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType;

final class StructurePlacementType$$Lambda
implements StructurePlacementType {
    private final MapCodec arg$1;
    private static transient /* synthetic */ String LvjQOnBFPR = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private StructurePlacementType$$Lambda(MapCodec mapCodec) {
        this.arg$1 = mapCodec;
    }

    public MapCodec codec() {
        return StructurePlacementType.lambda$register$0(this.arg$1);
    }
}

