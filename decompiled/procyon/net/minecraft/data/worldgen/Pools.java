// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.worldgen;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import java.util.function.Function;
import com.mojang.datafixers.util.Pair;
import java.util.List;
import com.google.common.collect.ImmutableList;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.resources.ResourceKey;

public class Pools
{
    public static final ResourceKey<StructureTemplatePool> EMPTY;
    
    public static ResourceKey<StructureTemplatePool> createKey(final Identifier location) {
        return ResourceKey.create((ResourceKey<? extends Registry<StructureTemplatePool>>)Registries.TEMPLATE_POOL, location);
    }
    
    public static ResourceKey<StructureTemplatePool> createKey(final String name) {
        return createKey(Identifier.withDefaultNamespace(name));
    }
    
    public static ResourceKey<StructureTemplatePool> parseKey(final String key) {
        return createKey(Identifier.parse(key));
    }
    
    public static void register(final BootstrapContext<StructureTemplatePool> context, final String name, final StructureTemplatePool pool) {
        context.register(createKey(name), pool);
    }
    
    public static void bootstrap(final BootstrapContext<StructureTemplatePool> context) {
        final HolderGetter<StructureTemplatePool> holderGetter = context.lookup((ResourceKey<? extends Registry<? extends StructureTemplatePool>>)Registries.TEMPLATE_POOL);
        final Holder<StructureTemplatePool> orThrow = holderGetter.getOrThrow(Pools.EMPTY);
        context.register(Pools.EMPTY, new StructureTemplatePool(orThrow, (List<Pair<Function<StructureTemplatePool.Projection, ? extends StructurePoolElement>, Integer>>)ImmutableList.of(), StructureTemplatePool.Projection.RIGID));
        BastionPieces.bootstrap(context);
        PillagerOutpostPools.bootstrap(context);
        VillagePools.bootstrap(context);
        AncientCityStructurePieces.bootstrap(context);
        TrailRuinsStructurePools.bootstrap(context);
        TrialChambersStructurePools.bootstrap(context);
    }
    
    static {
        EMPTY = createKey("empty");
    }
}
