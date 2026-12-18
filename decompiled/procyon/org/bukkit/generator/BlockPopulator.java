// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.generator;

import org.bukkit.Chunk;
import java.util.Random;
import org.jetbrains.annotations.NotNull;
import org.bukkit.World;

public abstract class BlockPopulator
{
    @Deprecated(since = "1.17.1")
    public void populate(@NotNull final World world, @NotNull final Random random, @NotNull final Chunk source) {
    }
    
    public void populate(@NotNull final WorldInfo worldInfo, @NotNull final Random random, final int chunkX, final int chunkZ, @NotNull final LimitedRegion limitedRegion) {
    }
}
