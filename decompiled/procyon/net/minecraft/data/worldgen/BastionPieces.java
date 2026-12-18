// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.worldgen;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import java.util.function.Function;
import java.util.List;
import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.util.Pair;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.resources.ResourceKey;

public class BastionPieces
{
    public static final ResourceKey<StructureTemplatePool> START;
    
    public static void bootstrap(final BootstrapContext<StructureTemplatePool> context) {
        final HolderGetter<StructureProcessorList> holderGetter = context.lookup((ResourceKey<? extends Registry<? extends StructureProcessorList>>)Registries.PROCESSOR_LIST);
        final Holder<StructureProcessorList> orThrow = holderGetter.getOrThrow(ProcessorLists.BASTION_GENERIC_DEGRADATION);
        final HolderGetter<StructureTemplatePool> holderGetter2 = context.lookup((ResourceKey<? extends Registry<? extends StructureTemplatePool>>)Registries.TEMPLATE_POOL);
        final Holder<StructureTemplatePool> orThrow2 = holderGetter2.getOrThrow(Pools.EMPTY);
        context.register(BastionPieces.START, new StructureTemplatePool(orThrow2, (List<Pair<Function<StructureTemplatePool.Projection, ? extends StructurePoolElement>, Integer>>)ImmutableList.of(Pair.of(StructurePoolElement.single("bastion/units/air_base", orThrow), 1), Pair.of(StructurePoolElement.single("bastion/hoglin_stable/air_base", orThrow), 1), Pair.of(StructurePoolElement.single("bastion/treasure/big_air_full", orThrow), 1), Pair.of(StructurePoolElement.single("bastion/bridge/starting_pieces/entrance_base", orThrow), 1)), StructureTemplatePool.Projection.RIGID));
        BastionHousingUnitsPools.bootstrap(context);
        BastionHoglinStablePools.bootstrap(context);
        BastionTreasureRoomPools.bootstrap(context);
        BastionBridgePools.bootstrap(context);
        BastionSharedPools.bootstrap(context);
    }
    
    static {
        START = Pools.createKey("bastion/starts");
    }
}
