/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.util;

import org.bukkit.Location;
import org.bukkit.block.Biome;
import org.jetbrains.annotations.NotNull;

public interface BiomeSearchResult {
    @NotNull
    public Biome getBiome();

    @NotNull
    public Location getLocation();
}

