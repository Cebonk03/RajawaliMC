// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.pools.alias;

import java.util.Map;
import java.util.Objects;
import com.google.common.collect.ImmutableMap;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import java.util.List;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.resources.ResourceKey;

@FunctionalInterface
public interface PoolAliasLookup
{
    public static final PoolAliasLookup EMPTY = poolKey -> poolKey;
    
    ResourceKey<StructureTemplatePool> lookup(final ResourceKey<StructureTemplatePool> p0);
    
    default PoolAliasLookup create(final List<PoolAliasBinding> aliases, final BlockPos pos, final long seed) {
        if (aliases.isEmpty()) {
            return PoolAliasLookup.EMPTY;
        }
        final RandomSource randomSource = RandomSource.create(seed).forkPositional().at(pos);
        final ImmutableMap.Builder<ResourceKey<StructureTemplatePool>, ResourceKey<StructureTemplatePool>> builder = ImmutableMap.builder();
        aliases.forEach(poolAliasBinding -> {
            Objects.requireNonNull(builder);
            poolAliasBinding.forEachResolved(randomSource, builder::put);
            return;
        });
        final Map<ResourceKey<StructureTemplatePool>, ResourceKey<StructureTemplatePool>> map = builder.build();
        return poolKey -> Objects.requireNonNull((ResourceKey<StructureTemplatePool>)map.getOrDefault(poolKey, poolKey), () -> "alias " + String.valueOf(poolKey.identifier()) + " was mapped to null value");
    }
}
