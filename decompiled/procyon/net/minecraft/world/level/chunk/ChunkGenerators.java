// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.chunk;

import net.minecraft.world.level.levelgen.DebugLevelSource;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;

public class ChunkGenerators
{
    public static MapCodec<? extends ChunkGenerator> bootstrap(final Registry<MapCodec<? extends ChunkGenerator>> registry) {
        Registry.register(registry, "noise", NoiseBasedChunkGenerator.CODEC);
        Registry.register(registry, "flat", FlatLevelSource.CODEC);
        return Registry.register(registry, "debug", DebugLevelSource.CODEC);
    }
}
