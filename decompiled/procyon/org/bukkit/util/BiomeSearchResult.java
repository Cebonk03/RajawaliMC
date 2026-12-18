// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.util;

import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;
import org.bukkit.block.Biome;

public interface BiomeSearchResult
{
    @NotNull
    Biome getBiome();
    
    @NotNull
    Location getLocation();
}
