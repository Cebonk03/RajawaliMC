// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.pools.alias;

import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.random.Weighted;
import com.mojang.serialization.MapCodec;
import java.util.List;
import net.minecraft.util.random.WeightedList;
import net.minecraft.data.worldgen.Pools;
import java.util.stream.Stream;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.resources.ResourceKey;
import java.util.function.BiConsumer;
import net.minecraft.util.RandomSource;
import com.mojang.serialization.Codec;

public interface PoolAliasBinding
{
    public static final Codec<PoolAliasBinding> CODEC = BuiltInRegistries.POOL_ALIAS_BINDING_TYPE.byNameCodec().dispatch((Function<? super PoolAliasBinding, ? extends MapCodec<? extends PoolAliasBinding>>)PoolAliasBinding::codec, (Function<? super MapCodec<? extends PoolAliasBinding>, ? extends MapCodec<? extends PoolAliasBinding>>)Function.identity());
    
    void forEachResolved(final RandomSource p0, final BiConsumer<ResourceKey<StructureTemplatePool>, ResourceKey<StructureTemplatePool>> p1);
    
    Stream<ResourceKey<StructureTemplatePool>> allTargets();
    
    default DirectPoolAlias direct(final String alias, final String target) {
        return direct(Pools.createKey(alias), Pools.createKey(target));
    }
    
    default DirectPoolAlias direct(final ResourceKey<StructureTemplatePool> alias, final ResourceKey<StructureTemplatePool> target) {
        return new DirectPoolAlias(alias, target);
    }
    
    default RandomPoolAlias random(final String alias, final WeightedList<String> targets) {
        final WeightedList.Builder<ResourceKey<StructureTemplatePool>> builder = WeightedList.builder();
        targets.unwrap().forEach(weighted -> builder.add(Pools.createKey(weighted.value()), weighted.weight()));
        return random(Pools.createKey(alias), builder.build());
    }
    
    default RandomPoolAlias random(final ResourceKey<StructureTemplatePool> alias, final WeightedList<ResourceKey<StructureTemplatePool>> targets) {
        return new RandomPoolAlias(alias, targets);
    }
    
    default RandomGroupPoolAlias randomGroup(final WeightedList<List<PoolAliasBinding>> groups) {
        return new RandomGroupPoolAlias(groups);
    }
    
    MapCodec<? extends PoolAliasBinding> codec();
}
