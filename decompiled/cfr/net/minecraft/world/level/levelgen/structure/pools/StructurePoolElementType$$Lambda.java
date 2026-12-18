/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.structure.pools;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElementType;

final class StructurePoolElementType$$Lambda
implements StructurePoolElementType {
    private final MapCodec arg$1;
    private static transient /* synthetic */ String zsproyZEuP = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private StructurePoolElementType$$Lambda(MapCodec mapCodec) {
        this.arg$1 = mapCodec;
    }

    public MapCodec codec() {
        return StructurePoolElementType.lambda$register$0(this.arg$1);
    }
}

