/*
 * Decompiled with CFR 0.152.
 */
package gg.hoplite;

import com.mojang.datafixers.util.Function5;
import gg.hoplite.HopliteWorldGenerationFunctions;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.levelgen.DensityFunction;

final class HopliteWorldGenerationFunctions$ClearSpawnChunkGenerator$$Lambda
implements Function5 {
    private static transient /* synthetic */ String sygRdekxWV = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private HopliteWorldGenerationFunctions$ClearSpawnChunkGenerator$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4, Object object5) {
        return new HopliteWorldGenerationFunctions.ClearSpawnChunkGenerator((BiomeSource)object, (Holder)object2, (DensityFunction)object3, (DensityFunction)object4, (Integer)object5);
    }
}

