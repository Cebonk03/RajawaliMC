// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.util;

import org.bukkit.Location;
import org.bukkit.block.Biome;
import org.bukkit.util.BiomeSearchResult;

record CraftBiomeSearchResult(Biome biome, Location location) implements BiomeSearchResult {
    @Override
    public Biome getBiome() {
        return this.biome;
    }
    
    @Override
    public Location getLocation() {
        return this.location;
    }
}
