// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.generator;

import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.Holder;
import java.util.function.Function;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.chunk.ChunkGenerator;

public abstract class InternalChunkGenerator extends ChunkGenerator
{
    public InternalChunkGenerator(final BiomeSource biomeSource, final Function<Holder<Biome>, BiomeGenerationSettings> generationSettingsGetter) {
        super(biomeSource, generationSettingsGetter);
    }
}
