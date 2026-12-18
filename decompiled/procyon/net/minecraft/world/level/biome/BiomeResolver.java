// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.biome;

import net.minecraft.core.Holder;

public interface BiomeResolver
{
    Holder<Biome> getNoiseBiome(final int p0, final int p1, final int p2, final Climate.Sampler p3);
}
