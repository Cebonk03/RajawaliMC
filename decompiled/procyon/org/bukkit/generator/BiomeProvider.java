// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.generator;

import java.util.List;
import org.bukkit.block.Biome;
import org.jetbrains.annotations.NotNull;

public abstract class BiomeProvider
{
    @NotNull
    public abstract Biome getBiome(@NotNull final WorldInfo p0, final int p1, final int p2, final int p3);
    
    @NotNull
    public Biome getBiome(@NotNull final WorldInfo worldInfo, final int x, final int y, final int z, @NotNull final BiomeParameterPoint biomeParameterPoint) {
        return this.getBiome(worldInfo, x, y, z);
    }
    
    @NotNull
    public abstract List<Biome> getBiomes(@NotNull final WorldInfo p0);
}
