// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.pools;

import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.google.common.collect.ImmutableList;
import java.util.function.Consumer;
import net.minecraft.world.level.levelgen.structure.templatesystem.JigsawReplacementProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import com.google.common.annotations.VisibleForTesting;
import net.minecraft.util.Util;
import net.minecraft.util.RandomSource;
import net.minecraft.nbt.CompoundTag;
import java.util.Iterator;
import net.minecraft.world.level.block.state.properties.StructureMode;
import com.google.common.collect.Lists;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import java.util.List;
import net.minecraft.core.BlockPos;
import java.util.function.Function;
import java.util.Objects;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import java.util.Optional;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import net.minecraft.core.Holder;
import com.mojang.serialization.MapCodec;
import net.minecraft.resources.Identifier;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import java.util.Comparator;

public class SinglePoolElement extends StructurePoolElement
{
    private static final Comparator<StructureTemplate.JigsawBlockInfo> HIGHEST_SELECTION_PRIORITY_FIRST;
    private static final Codec<Either<Identifier, StructureTemplate>> TEMPLATE_CODEC;
    public static final MapCodec<SinglePoolElement> CODEC;
    protected final Either<Identifier, StructureTemplate> template;
    protected final Holder<StructureProcessorList> processors;
    protected final Optional<LiquidSettings> overrideLiquidSettings;
    
    private static <T> DataResult<T> encodeTemplate(final Either<Identifier, StructureTemplate> template, final DynamicOps<T> ops, final T values) {
        final Optional<Identifier> optional = template.left();
        return optional.isEmpty() ? DataResult.error(() -> "Can not serialize a runtime pool element") : Identifier.CODEC.encode(optional.get(), ops, values);
    }
    
    protected static <E extends SinglePoolElement> RecordCodecBuilder<E, Holder<StructureProcessorList>> processorsCodec() {
        return StructureProcessorType.LIST_CODEC.fieldOf("processors").forGetter(singlePoolElement -> singlePoolElement.processors);
    }
    
    protected static <E extends SinglePoolElement> RecordCodecBuilder<E, Optional<LiquidSettings>> overrideLiquidSettingsCodec() {
        return LiquidSettings.CODEC.optionalFieldOf("override_liquid_settings").forGetter(singlePoolElement -> singlePoolElement.overrideLiquidSettings);
    }
    
    protected static <E extends SinglePoolElement> RecordCodecBuilder<E, Either<Identifier, StructureTemplate>> templateCodec() {
        return SinglePoolElement.TEMPLATE_CODEC.fieldOf("location").forGetter(singlePoolElement -> singlePoolElement.template);
    }
    
    protected SinglePoolElement(final Either<Identifier, StructureTemplate> template, final Holder<StructureProcessorList> processors, final StructureTemplatePool.Projection projection, final Optional<LiquidSettings> overrideLiquidSettings) {
        super(projection);
        this.template = template;
        this.processors = processors;
        this.overrideLiquidSettings = overrideLiquidSettings;
    }
    
    @Override
    public Vec3i getSize(final StructureTemplateManager structureTemplateManager, final Rotation rotation) {
        final StructureTemplate template = this.getTemplate(structureTemplateManager);
        return template.getSize(rotation);
    }
    
    private StructureTemplate getTemplate(final StructureTemplateManager structureTemplateManager) {
        final Either<Identifier, StructureTemplate> template = this.template;
        Objects.requireNonNull(structureTemplateManager);
        return (StructureTemplate)template.map((Function<? super Identifier, ?>)structureTemplateManager::getOrCreate, (Function<? super StructureTemplate, ?>)Function.identity());
    }
    
    public List<StructureTemplate.StructureBlockInfo> getDataMarkers(final StructureTemplateManager structureTemplateManager, final BlockPos pos, final Rotation rotation, final boolean relativePosition) {
        final StructureTemplate template = this.getTemplate(structureTemplateManager);
        final List<StructureTemplate.StructureBlockInfo> list = template.filterBlocks(pos, new StructurePlaceSettings().setRotation(rotation), Blocks.STRUCTURE_BLOCK, relativePosition);
        final List<StructureTemplate.StructureBlockInfo> list2 = (List<StructureTemplate.StructureBlockInfo>)Lists.newArrayList();
        for (final StructureTemplate.StructureBlockInfo structureBlockInfo : list) {
            final CompoundTag compoundTag = structureBlockInfo.nbt();
            if (compoundTag != null) {
                final StructureMode structureMode = compoundTag.read("mode", StructureMode.LEGACY_CODEC).orElseThrow();
                if (structureMode != StructureMode.DATA) {
                    continue;
                }
                list2.add(structureBlockInfo);
            }
        }
        return list2;
    }
    
    @Override
    public List<StructureTemplate.JigsawBlockInfo> getShuffledJigsawBlocks(final StructureTemplateManager structureTemplateManager, final BlockPos pos, final Rotation rotation, final RandomSource random) {
        final List<StructureTemplate.JigsawBlockInfo> jigsaws = this.getTemplate(structureTemplateManager).getJigsaws(pos, rotation);
        Util.shuffle(jigsaws, random);
        sortBySelectionPriority(jigsaws);
        return jigsaws;
    }
    
    @VisibleForTesting
    static void sortBySelectionPriority(final List<StructureTemplate.JigsawBlockInfo> structureBlockInfos) {
        structureBlockInfos.sort(SinglePoolElement.HIGHEST_SELECTION_PRIORITY_FIRST);
    }
    
    @Override
    public BoundingBox getBoundingBox(final StructureTemplateManager structureTemplateManager, final BlockPos pos, final Rotation rotation) {
        final StructureTemplate template = this.getTemplate(structureTemplateManager);
        return template.getBoundingBox(new StructurePlaceSettings().setRotation(rotation), pos);
    }
    
    @Override
    public boolean place(final StructureTemplateManager structureTemplateManager, final WorldGenLevel level, final StructureManager structureManager, final ChunkGenerator generator, final BlockPos offset, final BlockPos pos, final Rotation rotation, final BoundingBox box, final RandomSource random, final LiquidSettings liquidSettings, final boolean keepJigsaws) {
        final StructureTemplate template = this.getTemplate(structureTemplateManager);
        final StructurePlaceSettings settings = this.getSettings(rotation, box, liquidSettings, keepJigsaws);
        if (!template.placeInWorld(level, offset, pos, settings, random, 18)) {
            return false;
        }
        for (final StructureTemplate.StructureBlockInfo structureBlockInfo : StructureTemplate.processBlockInfos(level, offset, pos, settings, this.getDataMarkers(structureTemplateManager, offset, rotation, false))) {
            this.handleDataMarker(level, structureBlockInfo, offset, rotation, random, box);
        }
        return true;
    }
    
    protected StructurePlaceSettings getSettings(final Rotation rotation, final BoundingBox boundingBox, final LiquidSettings liquidSettings, final boolean offset) {
        final StructurePlaceSettings structurePlaceSettings = new StructurePlaceSettings();
        structurePlaceSettings.setBoundingBox(boundingBox);
        structurePlaceSettings.setRotation(rotation);
        structurePlaceSettings.setKnownShape(true);
        structurePlaceSettings.setIgnoreEntities(false);
        structurePlaceSettings.addProcessor(BlockIgnoreProcessor.STRUCTURE_BLOCK);
        structurePlaceSettings.setFinalizeEntities(true);
        structurePlaceSettings.setLiquidSettings(this.overrideLiquidSettings.orElse(liquidSettings));
        if (!offset) {
            structurePlaceSettings.addProcessor(JigsawReplacementProcessor.INSTANCE);
        }
        final List<StructureProcessor> list = this.processors.value().list();
        final StructurePlaceSettings obj = structurePlaceSettings;
        Objects.requireNonNull(obj);
        list.forEach(obj::addProcessor);
        final ImmutableList<StructureProcessor> processors = this.getProjection().getProcessors();
        final StructurePlaceSettings obj2 = structurePlaceSettings;
        Objects.requireNonNull(obj2);
        processors.forEach(obj2::addProcessor);
        return structurePlaceSettings;
    }
    
    @Override
    public StructurePoolElementType<?> getType() {
        return StructurePoolElementType.SINGLE;
    }
    
    public Holder<StructureProcessorList> getProcessors() {
        return this.processors;
    }
    
    @Override
    public String toString() {
        return "Single[" + String.valueOf(this.template);
    }
    
    @VisibleForTesting
    public Identifier getTemplateLocation() {
        return this.template.orThrow();
    }
    
    static {
        HIGHEST_SELECTION_PRIORITY_FIRST = Comparator.comparingInt(StructureTemplate.JigsawBlockInfo::selectionPriority).reversed();
        TEMPLATE_CODEC = Codec.of(SinglePoolElement::encodeTemplate, Identifier.CODEC.map((Function<? super Object, ? extends Either>)Either::left));
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(templateCodec(), processorsCodec(), StructurePoolElement.projectionCodec(), overrideLiquidSettingsCodec()).apply(instance, SinglePoolElement::new));
    }
}
