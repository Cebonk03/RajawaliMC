// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.pools.alias;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.random.Weighted;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.resources.ResourceKey;
import java.util.function.BiConsumer;
import net.minecraft.util.RandomSource;
import com.mojang.serialization.MapCodec;
import java.util.List;
import net.minecraft.util.random.WeightedList;

record RandomGroupPoolAlias(WeightedList<List<PoolAliasBinding>> groups) implements PoolAliasBinding {
    static MapCodec<RandomGroupPoolAlias> CODEC;
    
    @Override
    public void forEachResolved(final RandomSource random, final BiConsumer<ResourceKey<StructureTemplatePool>, ResourceKey<StructureTemplatePool>> structurePoolKey) {
        this.groups.getRandom(random).ifPresent(list -> list.forEach(poolAliasBinding -> poolAliasBinding.forEachResolved(random, structurePoolKey)));
    }
    
    @Override
    public Stream<ResourceKey<StructureTemplatePool>> allTargets() {
        return this.groups.unwrap().stream().flatMap(weighted -> weighted.value().stream()).flatMap((Function<? super Object, ? extends Stream<? extends ResourceKey<StructureTemplatePool>>>)PoolAliasBinding::allTargets);
    }
    
    @Override
    public MapCodec<RandomGroupPoolAlias> codec() {
        return RandomGroupPoolAlias.CODEC;
    }
    
    static {
        RandomGroupPoolAlias.CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(WeightedList.nonEmptyCodec(Codec.list(PoolAliasBinding.CODEC)).fieldOf("groups").forGetter(RandomGroupPoolAlias::groups)).apply(instance, RandomGroupPoolAlias::new));
    }
}
