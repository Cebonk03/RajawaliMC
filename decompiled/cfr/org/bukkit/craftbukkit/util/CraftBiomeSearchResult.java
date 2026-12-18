/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.util;

import org.bukkit.Location;
import org.bukkit.block.Biome;
import org.bukkit.util.BiomeSearchResult;

public record CraftBiomeSearchResult(Biome biome, Location location) implements BiomeSearchResult
{
    private static transient /* synthetic */ String BIwLenNpxU = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public Biome getBiome() {
        return this.biome;
    }

    @Override
    public Location getLocation() {
        return this.location;
    }
}

