// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.pools.alias;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Function;
import net.minecraft.util.random.Weighted;
import java.util.stream.Stream;
import java.util.function.BiConsumer;
import net.minecraft.util.RandomSource;
import com.mojang.serialization.MapCodec;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.resources.ResourceKey;

record RandomPoolAlias(ResourceKey<StructureTemplatePool> alias, WeightedList<ResourceKey<StructureTemplatePool>> targets) implements PoolAliasBinding {
    static MapCodec<RandomPoolAlias> CODEC;
    
    @Override
    public void forEachResolved(final RandomSource random, final BiConsumer<ResourceKey<StructureTemplatePool>, ResourceKey<StructureTemplatePool>> structurePoolKey) {
        this.targets.getRandom(random).ifPresent(resourceKey -> structurePoolKey.accept(this.alias, resourceKey));
    }
    
    @Override
    public Stream<ResourceKey<StructureTemplatePool>> allTargets() {
        return this.targets.unwrap().stream().map((Function<? super Object, ? extends ResourceKey<StructureTemplatePool>>)Weighted::value);
    }
    
    @Override
    public MapCodec<RandomPoolAlias> codec() {
        return RandomPoolAlias.CODEC;
    }
    
    static {
        RandomPoolAlias.CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(ResourceKey.codec((ResourceKey<? extends Registry<Object>>)Registries.TEMPLATE_POOL).fieldOf("alias").forGetter(RandomPoolAlias::alias), WeightedList.nonEmptyCodec(ResourceKey.codec((ResourceKey<? extends Registry<Object>>)Registries.TEMPLATE_POOL)).fieldOf("targets").forGetter(RandomPoolAlias::targets)).apply(instance, RandomPoolAlias::new));
    }
}
