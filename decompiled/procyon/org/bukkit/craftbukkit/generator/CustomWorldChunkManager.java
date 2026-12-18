// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.generator;

import java.util.stream.Stream;
import net.minecraft.world.level.biome.Climate;
import com.mojang.serialization.MapCodec;
import java.util.Iterator;
import org.bukkit.craftbukkit.block.CraftBiome;
import com.google.common.base.Preconditions;
import java.util.ArrayList;
import net.minecraft.core.Holder;
import java.util.List;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.Registry;
import org.bukkit.generator.BiomeProvider;
import org.bukkit.generator.WorldInfo;
import net.minecraft.world.level.biome.BiomeSource;

public class CustomWorldChunkManager extends BiomeSource
{
    private final WorldInfo worldInfo;
    private final BiomeProvider biomeProvider;
    private final Registry<Biome> registry;
    public final BiomeSource vanillaBiomeSource;
    
    private static List<Holder<Biome>> biomeListToBiomeBaseList(final List<org.bukkit.block.Biome> biomes, final Registry<Biome> registry) {
        final List<Holder<Biome>> biomeBases = new ArrayList<Holder<Biome>>();
        for (final org.bukkit.block.Biome biome : biomes) {
            Preconditions.checkArgument(biome != org.bukkit.block.Biome.CUSTOM, "Cannot use the biome %s", biome);
            biomeBases.add(CraftBiome.bukkitToMinecraftHolder(biome));
        }
        return biomeBases;
    }
    
    public CustomWorldChunkManager(final WorldInfo worldInfo, final BiomeProvider biomeProvider, final Registry<Biome> registry, final BiomeSource vanillaBiomeSource) {
        this.vanillaBiomeSource = vanillaBiomeSource;
        this.worldInfo = worldInfo;
        this.biomeProvider = biomeProvider;
        this.registry = registry;
    }
    
    @Override
    protected MapCodec<? extends BiomeSource> codec() {
        throw new UnsupportedOperationException("Cannot serialize CustomWorldChunkManager");
    }
    
    @Override
    public Holder<Biome> getNoiseBiome(final int x, final int y, final int z, final Climate.Sampler noise) {
        final org.bukkit.block.Biome biome = this.biomeProvider.getBiome(this.worldInfo, x << 2, y << 2, z << 2, CraftBiomeParameterPoint.createBiomeParameterPoint(noise, noise.sample(x, y, z)));
        Preconditions.checkArgument(biome != org.bukkit.block.Biome.CUSTOM, "Cannot set the biome to %s", biome);
        return CraftBiome.bukkitToMinecraftHolder(biome);
    }
    
    @Override
    protected Stream<Holder<Biome>> collectPossibleBiomes() {
        return biomeListToBiomeBaseList(this.biomeProvider.getBiomes(this.worldInfo), this.registry).stream();
    }
}
