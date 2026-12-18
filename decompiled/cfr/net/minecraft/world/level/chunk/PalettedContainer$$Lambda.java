/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.chunk;

import com.mojang.serialization.DataResult;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.PalettedContainerRO;
import net.minecraft.world.level.chunk.Strategy;

final class PalettedContainer$$Lambda
implements PalettedContainerRO.Unpacker {
    private final Object arg$1;
    private static transient /* synthetic */ String CpsMUyrJFL = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PalettedContainer$$Lambda(Object object) {
        this.arg$1 = object;
    }

    public DataResult read(Strategy strategy, PalettedContainerRO.PackedData packedData) {
        return PalettedContainer.lambda$codecRO$2(this.arg$1, strategy, packedData);
    }
}

