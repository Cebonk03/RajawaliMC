// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.variant;

import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.Holder;
import net.minecraft.world.attribute.EnvironmentAttributeReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.core.BlockPos;

record SpawnContext(BlockPos pos, ServerLevelAccessor level, EnvironmentAttributeReader environmentAttributes, Holder<Biome> biome) {
    public static SpawnContext create(final ServerLevelAccessor level, final BlockPos pos) {
        final Holder<Biome> biome = level.getBiome(pos);
        return new SpawnContext(pos, level, level.environmentAttributes(), biome);
    }
}
