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
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;

public class BastionBridgePools
{
    public static void bootstrap(final BootstrapContext<StructureTemplatePool> context) {
        final HolderGetter<StructureProcessorList> holderGetter = context.lookup((ResourceKey<? extends Registry<? extends StructureProcessorList>>)Registries.PROCESSOR_LIST);
        final Holder<StructureProcessorList> orThrow = holderGetter.getOrThrow(ProcessorLists.ENTRANCE_REPLACEMENT);
        final Holder<StructureProcessorList> orThrow2 = holderGetter.getOrThrow(ProcessorLists.BASTION_GENERIC_DEGRADATION);
        final Holder<StructureProcessorList> orThrow3 = holderGetter.getOrThrow(ProcessorLists.BRIDGE);
        final Holder<StructureProcessorList> orThrow4 = holderGetter.getOrThrow(ProcessorLists.RAMPART_DEGRADATION);
        final HolderGetter<StructureTemplatePool> holderGetter2 = context.lookup((ResourceKey<? extends Registry<? extends StructureTemplatePool>>)Registries.TEMPLATE_POOL);
        final Holder<StructureTemplatePool> orThrow5 = holderGetter2.getOrThrow(Pools.EMPTY);
        Pools.register(context, "bastion/bridge/starting_pieces", new StructureTemplatePool(orThrow5, (List<Pair<Function<StructureTemplatePool.Projection, ? extends StructurePoolElement>, Integer>>)ImmutableList.of(Pair.of(StructurePoolElement.single("bastion/bridge/starting_pieces/entrance", orThrow), 1), Pair.of(StructurePoolElement.single("bastion/bridge/starting_pieces/entrance_face", orThrow2), 1)), StructureTemplatePool.Projection.RIGID));
        Pools.register(context, "bastion/bridge/bridge_pieces", new StructureTemplatePool(orThrow5, (List<Pair<Function<StructureTemplatePool.Projection, ? extends StructurePoolElement>, Integer>>)ImmutableList.of(Pair.of(StructurePoolElement.single("bastion/bridge/bridge_pieces/bridge", orThrow3), 1)), StructureTemplatePool.Projection.RIGID));
        Pools.register(context, "bastion/bridge/legs", new StructureTemplatePool(orThrow5, (List<Pair<Function<StructureTemplatePool.Projection, ? extends StructurePoolElement>, Integer>>)ImmutableList.of(Pair.of(StructurePoolElement.single("bastion/bridge/legs/leg_0", orThrow2), 1), Pair.of(StructurePoolElement.single("bastion/bridge/legs/leg_1", orThrow2), 1)), StructureTemplatePool.Projection.RIGID));
        Pools.register(context, "bastion/bridge/walls", new StructureTemplatePool(orThrow5, (List<Pair<Function<StructureTemplatePool.Projection, ? extends StructurePoolElement>, Integer>>)ImmutableList.of(Pair.of(StructurePoolElement.single("bastion/bridge/walls/wall_base_0", orThrow4), 1), Pair.of(StructurePoolElement.single("bastion/bridge/walls/wall_base_1", orThrow4), 1)), StructureTemplatePool.Projection.RIGID));
        Pools.register(context, "bastion/bridge/ramparts", new StructureTemplatePool(orThrow5, (List<Pair<Function<StructureTemplatePool.Projection, ? extends StructurePoolElement>, Integer>>)ImmutableList.of(Pair.of(StructurePoolElement.single("bastion/bridge/ramparts/rampart_0", orThrow4), 1), Pair.of(StructurePoolElement.single("bastion/bridge/ramparts/rampart_1", orThrow4), 1)), StructureTemplatePool.Projection.RIGID));
        Pools.register(context, "bastion/bridge/rampart_plates", new StructureTemplatePool(orThrow5, (List<Pair<Function<StructureTemplatePool.Projection, ? extends StructurePoolElement>, Integer>>)ImmutableList.of(Pair.of(StructurePoolElement.single("bastion/bridge/rampart_plates/plate_0", orThrow4), 1)), StructureTemplatePool.Projection.RIGID));
        Pools.register(context, "bastion/bridge/connectors", new StructureTemplatePool(orThrow5, (List<Pair<Function<StructureTemplatePool.Projection, ? extends StructurePoolElement>, Integer>>)ImmutableList.of(Pair.of(StructurePoolElement.single("bastion/bridge/connectors/back_bridge_top", orThrow2), 1), Pair.of(StructurePoolElement.single("bastion/bridge/connectors/back_bridge_bottom", orThrow2), 1)), StructureTemplatePool.Projection.RIGID));
    }
}
