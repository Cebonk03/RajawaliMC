/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.structure.templatesystem;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;

final class StructureProcessorType$$Lambda
implements StructureProcessorType {
    private final MapCodec arg$1;
    private static transient /* synthetic */ String fJybZbsEXG = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private StructureProcessorType$$Lambda(MapCodec mapCodec) {
        this.arg$1 = mapCodec;
    }

    public MapCodec codec() {
        return StructureProcessorType.lambda$register$0(this.arg$1);
    }
}

