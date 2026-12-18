// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.pools;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import java.util.Optional;
import com.mojang.datafixers.util.Either;
import net.minecraft.resources.Identifier;
import java.util.function.Function;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import java.util.List;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import net.minecraft.core.Holder;
import com.mojang.serialization.Codec;

public abstract class StructurePoolElement
{
    public static final Codec<StructurePoolElement> CODEC;
    private static final Holder<StructureProcessorList> EMPTY;
    private volatile StructureTemplatePool.Projection projection;
    
    protected static <E extends StructurePoolElement> RecordCodecBuilder<E, StructureTemplatePool.Projection> projectionCodec() {
        return StructureTemplatePool.Projection.CODEC.fieldOf("projection").forGetter(StructurePoolElement::getProjection);
    }
    
    protected StructurePoolElement(final StructureTemplatePool.Projection projection) {
        this.projection = projection;
    }
    
    public abstract Vec3i getSize(final StructureTemplateManager p0, final Rotation p1);
    
    public abstract List<StructureTemplate.JigsawBlockInfo> getShuffledJigsawBlocks(final StructureTemplateManager p0, final BlockPos p1, final Rotation p2, final RandomSource p3);
    
    public abstract BoundingBox getBoundingBox(final StructureTemplateManager p0, final BlockPos p1, final Rotation p2);
    
    public abstract boolean place(final StructureTemplateManager p0, final WorldGenLevel p1, final StructureManager p2, final ChunkGenerator p3, final BlockPos p4, final BlockPos p5, final Rotation p6, final BoundingBox p7, final RandomSource p8, final LiquidSettings p9, final boolean p10);
    
    public abstract StructurePoolElementType<?> getType();
    
    public void handleDataMarker(final LevelAccessor level, final StructureTemplate.StructureBlockInfo blockInfo, final BlockPos pos, final Rotation rotation, final RandomSource random, final BoundingBox box) {
    }
    
    public StructurePoolElement setProjection(final StructureTemplatePool.Projection projection) {
        this.projection = projection;
        return this;
    }
    
    public StructureTemplatePool.Projection getProjection() {
        final StructureTemplatePool.Projection projection = this.projection;
        if (projection == null) {
            throw new IllegalStateException();
        }
        return projection;
    }
    
    public int getGroundLevelDelta() {
        return 1;
    }
    
    public static Function<StructureTemplatePool.Projection, EmptyPoolElement> empty() {
        return (Function<StructureTemplatePool.Projection, EmptyPoolElement>)(projection -> EmptyPoolElement.INSTANCE);
    }
    
    public static Function<StructureTemplatePool.Projection, LegacySinglePoolElement> legacy(final String id) {
        return (Function<StructureTemplatePool.Projection, LegacySinglePoolElement>)(projection -> new LegacySinglePoolElement(Either.left(Identifier.parse(id)), StructurePoolElement.EMPTY, projection, Optional.empty()));
    }
    
    public static Function<StructureTemplatePool.Projection, LegacySinglePoolElement> legacy(final String id, final Holder<StructureProcessorList> processors) {
        return (Function<StructureTemplatePool.Projection, LegacySinglePoolElement>)(projection -> new LegacySinglePoolElement(Either.left(Identifier.parse(id)), processors, projection, Optional.empty()));
    }
    
    public static Function<StructureTemplatePool.Projection, SinglePoolElement> single(final String id) {
        return (Function<StructureTemplatePool.Projection, SinglePoolElement>)(projection -> new SinglePoolElement(Either.left(Identifier.parse(id)), StructurePoolElement.EMPTY, projection, Optional.empty()));
    }
    
    public static Function<StructureTemplatePool.Projection, SinglePoolElement> single(final String id, final Holder<StructureProcessorList> processors) {
        return (Function<StructureTemplatePool.Projection, SinglePoolElement>)(projection -> new SinglePoolElement(Either.left(Identifier.parse(id)), processors, projection, Optional.empty()));
    }
    
    public static Function<StructureTemplatePool.Projection, SinglePoolElement> single(final String id, final LiquidSettings liquidSettings) {
        return (Function<StructureTemplatePool.Projection, SinglePoolElement>)(projection -> new SinglePoolElement(Either.left(Identifier.parse(id)), StructurePoolElement.EMPTY, projection, Optional.of(liquidSettings)));
    }
    
    public static Function<StructureTemplatePool.Projection, SinglePoolElement> single(final String id, final Holder<StructureProcessorList> processors, final LiquidSettings liquidSettings) {
        return (Function<StructureTemplatePool.Projection, SinglePoolElement>)(projection -> new SinglePoolElement(Either.left(Identifier.parse(id)), processors, projection, Optional.of(liquidSettings)));
    }
    
    public static Function<StructureTemplatePool.Projection, FeaturePoolElement> feature(final Holder<PlacedFeature> feature) {
        return (Function<StructureTemplatePool.Projection, FeaturePoolElement>)(projection -> new FeaturePoolElement(feature, projection));
    }
    
    public static Function<StructureTemplatePool.Projection, ListPoolElement> list(final List<Function<StructureTemplatePool.Projection, ? extends StructurePoolElement>> elements) {
        return (Function<StructureTemplatePool.Projection, ListPoolElement>)(projection -> new ListPoolElement((List<StructurePoolElement>)elements.stream().map(function -> function.apply(projection)).collect(Collectors.toList()), projection));
    }
    
    static {
        CODEC = BuiltInRegistries.STRUCTURE_POOL_ELEMENT.byNameCodec().dispatch("element_type", (Function<? super StructurePoolElement, ? extends StructurePoolElementType<?>>)StructurePoolElement::getType, (Function<? super StructurePoolElementType<?>, ? extends MapCodec<? extends StructurePoolElement>>)StructurePoolElementType::codec);
        EMPTY = Holder.direct(new StructureProcessorList(List.of()));
    }
}
