// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.pools.alias;

import net.minecraft.resources.ResourceKey;
import net.minecraft.data.worldgen.Pools;
import com.mojang.datafixers.util.Pair;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import java.util.stream.Stream;
import java.util.function.Function;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.data.worldgen.BootstrapContext;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;

public class PoolAliasBindings
{
    public static MapCodec<? extends PoolAliasBinding> bootstrap(final Registry<MapCodec<? extends PoolAliasBinding>> registry) {
        Registry.register(registry, "random", RandomPoolAlias.CODEC);
        Registry.register(registry, "random_group", RandomGroupPoolAlias.CODEC);
        return Registry.register(registry, "direct", DirectPoolAlias.CODEC);
    }
    
    public static void registerTargetsAsPools(final BootstrapContext<StructureTemplatePool> context, final Holder<StructureTemplatePool> pool, final List<PoolAliasBinding> poolAliasBindings) {
        poolAliasBindings.stream().flatMap((Function<? super Object, ? extends Stream<?>>)PoolAliasBinding::allTargets).map(resourceKey -> resourceKey.identifier().getPath()).forEach(string -> Pools.register(context, string, new StructureTemplatePool(pool, (List<Pair<Function<StructureTemplatePool.Projection, ? extends StructurePoolElement>, Integer>>)List.of(Pair.of(StructurePoolElement.single(string), 1)), StructureTemplatePool.Projection.RIGID)));
    }
}
