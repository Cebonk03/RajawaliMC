// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.templatesystem;

import java.util.AbstractList;
import net.minecraft.core.IdMapper;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.function.Function;
import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Locale;
import net.minecraft.data.worldgen.Pools;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import com.mojang.logging.LogUtils;
import net.minecraft.world.level.block.JigsawBlock;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import net.minecraft.nbt.IntTag;
import net.minecraft.core.HolderGetter;
import net.minecraft.nbt.NbtUtils;
import com.google.common.annotations.VisibleForTesting;
import net.minecraft.world.entity.EntityType;
import java.util.Optional;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.phys.shapes.DiscreteVoxelShape;
import net.minecraft.world.level.material.FluidState;
import org.bukkit.craftbukkit.util.CraftStructureTransformer;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.phys.shapes.BitSetDiscreteVoxelShape;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.SharedConstants;
import com.mojang.datafixers.util.Pair;
import org.bukkit.craftbukkit.block.CraftLootable;
import org.bukkit.craftbukkit.block.CraftBlockEntityState;
import net.minecraft.world.level.LevelReader;
import org.bukkit.craftbukkit.block.CraftBlockStates;
import org.bukkit.craftbukkit.block.CraftBlockState;
import net.minecraft.world.level.block.Blocks;
import org.bukkit.craftbukkit.util.TransformerGeneratorAccess;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.ArrayList;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.core.Position;
import net.minecraft.world.entity.decoration.painting.Painting;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.Entity;
import java.util.Collection;
import java.util.Comparator;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.entity.BlockEntity;
import java.util.stream.Stream;
import net.minecraft.world.level.block.state.BlockState;
import java.util.Iterator;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.storage.TagValueOutput;
import java.util.function.Predicate;
import java.util.Objects;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import com.google.common.collect.Lists;
import org.bukkit.craftbukkit.persistence.CraftPersistentDataContainer;
import org.bukkit.craftbukkit.persistence.CraftPersistentDataTypeRegistry;
import net.minecraft.core.Vec3i;
import java.util.List;
import org.slf4j.Logger;

public class StructureTemplate
{
    private static final Logger LOGGER;
    public static final String PALETTE_TAG = "palette";
    public static final String PALETTE_LIST_TAG = "palettes";
    public static final String ENTITIES_TAG = "entities";
    public static final String BLOCKS_TAG = "blocks";
    public static final String BLOCK_TAG_POS = "pos";
    public static final String BLOCK_TAG_STATE = "state";
    public static final String BLOCK_TAG_NBT = "nbt";
    public static final String ENTITY_TAG_POS = "pos";
    public static final String ENTITY_TAG_BLOCKPOS = "blockPos";
    public static final String ENTITY_TAG_NBT = "nbt";
    public static final String SIZE_TAG = "size";
    public final List<Palette> palettes;
    public final List<StructureEntityInfo> entityInfoList;
    private Vec3i size;
    private String author;
    private static final CraftPersistentDataTypeRegistry DATA_TYPE_REGISTRY;
    public CraftPersistentDataContainer persistentDataContainer;
    
    public StructureTemplate() {
        this.palettes = (List<Palette>)Lists.newArrayList();
        this.entityInfoList = (List<StructureEntityInfo>)Lists.newArrayList();
        this.size = Vec3i.ZERO;
        this.author = "?";
        this.persistentDataContainer = new CraftPersistentDataContainer(StructureTemplate.DATA_TYPE_REGISTRY);
    }
    
    public Vec3i getSize() {
        return this.size;
    }
    
    public void setAuthor(final String author) {
        this.author = author;
    }
    
    public String getAuthor() {
        return this.author;
    }
    
    public void fillFromWorld(final Level level, final BlockPos pos, final Vec3i size, final boolean includeEntities, final List<Block> ignoredBlocks) {
        if (size.getX() >= 1 && size.getY() >= 1 && size.getZ() >= 1) {
            final BlockPos blockPos = pos.offset(size).offset(-1, -1, -1);
            final List<StructureBlockInfo> list = (List<StructureBlockInfo>)Lists.newArrayList();
            final List<StructureBlockInfo> list2 = (List<StructureBlockInfo>)Lists.newArrayList();
            final List<StructureBlockInfo> list3 = (List<StructureBlockInfo>)Lists.newArrayList();
            final BlockPos blockPos2 = new BlockPos(Math.min(pos.getX(), blockPos.getX()), Math.min(pos.getY(), blockPos.getY()), Math.min(pos.getZ(), blockPos.getZ()));
            final BlockPos blockPos3 = new BlockPos(Math.max(pos.getX(), blockPos.getX()), Math.max(pos.getY(), blockPos.getY()), Math.max(pos.getZ(), blockPos.getZ()));
            this.size = size;
            try (final ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(StructureTemplate.LOGGER)) {
                for (final BlockPos blockPos4 : BlockPos.betweenClosed(blockPos2, blockPos3)) {
                    final BlockPos blockPos5 = blockPos4.subtract(blockPos2);
                    final BlockState blockState = level.getBlockState(blockPos4);
                    final Stream<Object> stream = ignoredBlocks.stream();
                    final BlockState obj = blockState;
                    Objects.requireNonNull(obj);
                    if (!stream.anyMatch((Predicate<? super Object>)obj::is)) {
                        final BlockEntity blockEntity = level.getBlockEntity(blockPos4);
                        StructureBlockInfo structureBlockInfo;
                        if (blockEntity != null) {
                            final TagValueOutput tagValueOutput = TagValueOutput.createWithContext(scopedCollector, level.registryAccess());
                            blockEntity.saveWithId(tagValueOutput);
                            structureBlockInfo = new StructureBlockInfo(blockPos5, blockState, tagValueOutput.buildResult());
                        }
                        else {
                            structureBlockInfo = new StructureBlockInfo(blockPos5, blockState, null);
                        }
                        addToLists(structureBlockInfo, list, list2, list3);
                    }
                }
                final List<StructureBlockInfo> list4 = buildInfoList(list, list2, list3);
                this.palettes.clear();
                this.palettes.add(new Palette(list4));
                if (includeEntities) {
                    this.fillEntityList(level, blockPos2, blockPos3, scopedCollector);
                }
                else {
                    this.entityInfoList.clear();
                }
            }
        }
    }
    
    private static void addToLists(final StructureBlockInfo blockInfo, final List<StructureBlockInfo> normalBlocks, final List<StructureBlockInfo> blocksWithNbt, final List<StructureBlockInfo> blocksWithSpecialShape) {
        if (blockInfo.nbt != null) {
            blocksWithNbt.add(blockInfo);
        }
        else if (!blockInfo.state.getBlock().hasDynamicShape() && blockInfo.state.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO)) {
            normalBlocks.add(blockInfo);
        }
        else {
            blocksWithSpecialShape.add(blockInfo);
        }
    }
    
    private static List<StructureBlockInfo> buildInfoList(final List<StructureBlockInfo> normalBlocks, final List<StructureBlockInfo> blocksWithNbt, final List<StructureBlockInfo> blocksWithSpecialShape) {
        final Comparator<StructureBlockInfo> comparator = Comparator.comparingInt(structureBlockInfo -> structureBlockInfo.pos.getY()).thenComparingInt(structureBlockInfo -> structureBlockInfo.pos.getX()).thenComparingInt(structureBlockInfo -> structureBlockInfo.pos.getZ());
        normalBlocks.sort(comparator);
        blocksWithSpecialShape.sort(comparator);
        blocksWithNbt.sort(comparator);
        final List<StructureBlockInfo> list = (List<StructureBlockInfo>)Lists.newArrayList();
        list.addAll(normalBlocks);
        list.addAll(blocksWithSpecialShape);
        list.addAll(blocksWithNbt);
        return list;
    }
    
    private void fillEntityList(final Level level, final BlockPos pos1, final BlockPos pos2, final ProblemReporter problemReporter) {
        final List<Entity> entitiesOfClass = level.getEntitiesOfClass(Entity.class, AABB.encapsulatingFullBlocks(pos1, pos2), entity1 -> !(entity1 instanceof Player));
        this.entityInfoList.clear();
        for (final Entity entity : entitiesOfClass) {
            final Vec3 vec3 = new Vec3(entity.getX() - pos1.getX(), entity.getY() - pos1.getY(), entity.getZ() - pos1.getZ());
            final TagValueOutput tagValueOutput = TagValueOutput.createWithContext(problemReporter.forChild(entity.problemPath()), entity.registryAccess());
            entity.save(tagValueOutput);
            BlockPos blockPos;
            if (entity instanceof final Painting painting) {
                blockPos = painting.getPos().subtract(pos1);
            }
            else {
                blockPos = BlockPos.containing(vec3);
            }
            this.entityInfoList.add(new StructureEntityInfo(vec3, blockPos, tagValueOutput.buildResult().copy()));
        }
    }
    
    public List<StructureBlockInfo> filterBlocks(final BlockPos pos, final StructurePlaceSettings settings, final Block block) {
        return this.filterBlocks(pos, settings, block, true);
    }
    
    public List<JigsawBlockInfo> getJigsaws(final BlockPos pos, final Rotation rotation) {
        if (this.palettes.isEmpty()) {
            return new ArrayList<JigsawBlockInfo>();
        }
        final StructurePlaceSettings structurePlaceSettings = new StructurePlaceSettings().setRotation(rotation);
        final List<JigsawBlockInfo> list = structurePlaceSettings.getRandomPalette(this.palettes, pos).jigsaws();
        final List<JigsawBlockInfo> list2 = new ArrayList<JigsawBlockInfo>(list.size());
        for (final JigsawBlockInfo jigsawBlockInfo : list) {
            final StructureBlockInfo structureBlockInfo = jigsawBlockInfo.info;
            list2.add(jigsawBlockInfo.withInfo(new StructureBlockInfo(calculateRelativePosition(structurePlaceSettings, structureBlockInfo.pos()).offset(pos), structureBlockInfo.state.rotate(structurePlaceSettings.getRotation()), structureBlockInfo.nbt)));
        }
        return list2;
    }
    
    public ObjectArrayList<StructureBlockInfo> filterBlocks(final BlockPos pos, final StructurePlaceSettings settings, final Block block, final boolean relativePosition) {
        final ObjectArrayList<StructureBlockInfo> list = new ObjectArrayList<StructureBlockInfo>();
        final BoundingBox boundingBox = settings.getBoundingBox();
        if (this.palettes.isEmpty()) {
            return list;
        }
        for (final StructureBlockInfo structureBlockInfo : settings.getRandomPalette(this.palettes, pos).blocks(block)) {
            final BlockPos blockPos = relativePosition ? calculateRelativePosition(settings, structureBlockInfo.pos).offset(pos) : structureBlockInfo.pos;
            if (boundingBox == null || boundingBox.isInside(blockPos)) {
                list.add(new StructureBlockInfo(blockPos, structureBlockInfo.state.rotate(settings.getRotation()), structureBlockInfo.nbt));
            }
        }
        return list;
    }
    
    public BlockPos calculateConnectedPosition(final StructurePlaceSettings decorator, final BlockPos start, final StructurePlaceSettings settings, final BlockPos end) {
        final BlockPos blockPos = calculateRelativePosition(decorator, start);
        final BlockPos blockPos2 = calculateRelativePosition(settings, end);
        return blockPos.subtract(blockPos2);
    }
    
    public static BlockPos calculateRelativePosition(final StructurePlaceSettings decorator, final BlockPos pos) {
        return transform(pos, decorator.getMirror(), decorator.getRotation(), decorator.getRotationPivot());
    }
    
    public boolean placeInWorld(ServerLevelAccessor level, final BlockPos offset, final BlockPos pos, final StructurePlaceSettings settings, final RandomSource random, @Block.UpdateFlags final int flags) {
        if (this.palettes.isEmpty()) {
            return false;
        }
        final ServerLevelAccessor wrappedAccess = level;
        CraftStructureTransformer structureTransformer = null;
        if (wrappedAccess instanceof final TransformerGeneratorAccess transformerAccess) {
            level = transformerAccess.getDelegate();
            structureTransformer = transformerAccess.getStructureTransformer();
            if (structureTransformer != null && !structureTransformer.canTransformBlocks()) {
                structureTransformer = null;
            }
        }
        final List<StructureBlockInfo> list = settings.getRandomPalette(this.palettes, offset).blocks();
        if ((!list.isEmpty() || (!settings.isIgnoreEntities() && !this.entityInfoList.isEmpty())) && this.size.getX() >= 1 && this.size.getY() >= 1 && this.size.getZ() >= 1) {
            final BoundingBox boundingBox = settings.getBoundingBox();
            final List<BlockPos> list2 = (List<BlockPos>)Lists.newArrayListWithCapacity(settings.shouldApplyWaterlogging() ? list.size() : 0);
            final List<BlockPos> list3 = (List<BlockPos>)Lists.newArrayListWithCapacity(settings.shouldApplyWaterlogging() ? list.size() : 0);
            final List<Pair<BlockPos, CompoundTag>> list4 = (List<Pair<BlockPos, CompoundTag>>)Lists.newArrayListWithCapacity(list.size());
            int i = Integer.MAX_VALUE;
            int i2 = Integer.MAX_VALUE;
            int i3 = Integer.MAX_VALUE;
            int i4 = Integer.MIN_VALUE;
            int i5 = Integer.MIN_VALUE;
            int i6 = Integer.MIN_VALUE;
            final List<StructureBlockInfo> list5 = processBlockInfos(level, offset, pos, settings, list);
            try (final ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(StructureTemplate.LOGGER)) {
                for (StructureBlockInfo structureBlockInfo : list5) {
                    final BlockPos blockPos = structureBlockInfo.pos;
                    if (boundingBox == null || boundingBox.isInside(blockPos)) {
                        final FluidState fluidState = settings.shouldApplyWaterlogging() ? level.getFluidState(blockPos) : null;
                        BlockState blockState = structureBlockInfo.state.mirror(settings.getMirror()).rotate(settings.getRotation());
                        if (structureBlockInfo.nbt != null) {
                            level.setBlock(blockPos, Blocks.BARRIER.defaultBlockState(), 820);
                        }
                        if (structureTransformer != null) {
                            CraftBlockState craftBlockState = (CraftBlockState)CraftBlockStates.getBlockState(level, blockPos, blockState, null);
                            if (structureBlockInfo.nbt != null && craftBlockState instanceof CraftBlockEntityState) {
                                final CraftBlockEntityState<?> entityState = (CraftBlockEntityState<?>)craftBlockState;
                                entityState.loadData(structureBlockInfo.nbt);
                                if (craftBlockState instanceof CraftLootable) {
                                    final CraftLootable<?> craftLootable = (CraftLootable<?>)craftBlockState;
                                    craftLootable.setSeed(random.nextLong());
                                }
                            }
                            craftBlockState = structureTransformer.transformCraftState(craftBlockState);
                            blockState = craftBlockState.getHandle();
                            final BlockPos pos2 = blockPos;
                            final BlockState state = blockState;
                            CompoundTag snapshotNBT;
                            if (craftBlockState instanceof CraftBlockEntityState) {
                                final CraftBlockEntityState<?> craftBlockEntityState = (CraftBlockEntityState<?>)craftBlockState;
                                snapshotNBT = craftBlockEntityState.getSnapshotNBT();
                            }
                            else {
                                snapshotNBT = null;
                            }
                            structureBlockInfo = new StructureBlockInfo(pos2, state, snapshotNBT);
                        }
                        if (!level.setBlock(blockPos, blockState, flags)) {
                            continue;
                        }
                        i = Math.min(i, blockPos.getX());
                        i2 = Math.min(i2, blockPos.getY());
                        i3 = Math.min(i3, blockPos.getZ());
                        i4 = Math.max(i4, blockPos.getX());
                        i5 = Math.max(i5, blockPos.getY());
                        i6 = Math.max(i6, blockPos.getZ());
                        list4.add(Pair.of(blockPos, structureBlockInfo.nbt));
                        if (structureBlockInfo.nbt != null) {
                            final BlockEntity blockEntity = level.getBlockEntity(blockPos);
                            if (blockEntity != null) {
                                if (structureTransformer == null && !SharedConstants.DEBUG_STRUCTURE_EDIT_MODE && blockEntity instanceof RandomizableContainer) {
                                    structureBlockInfo.nbt.putLong("LootTableSeed", random.nextLong());
                                }
                                blockEntity.loadWithComponents(TagValueInput.create(scopedCollector.forChild(blockEntity.problemPath()), level.registryAccess(), structureBlockInfo.nbt));
                            }
                        }
                        if (fluidState == null) {
                            continue;
                        }
                        if (blockState.getFluidState().isSource()) {
                            list3.add(blockPos);
                        }
                        else {
                            if (!(blockState.getBlock() instanceof LiquidBlockContainer)) {
                                continue;
                            }
                            ((LiquidBlockContainer)blockState.getBlock()).placeLiquid(level, blockPos, blockState, fluidState);
                            if (fluidState.isSource()) {
                                continue;
                            }
                            list2.add(blockPos);
                        }
                    }
                }
                boolean flag = true;
                final Direction[] directions = { Direction.UP, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST };
                while (flag && !list2.isEmpty()) {
                    flag = false;
                    final Iterator<BlockPos> iterator = list2.iterator();
                    while (iterator.hasNext()) {
                        final BlockPos blockPos2 = iterator.next();
                        FluidState fluidState2 = level.getFluidState(blockPos2);
                        for (int i7 = 0; i7 < directions.length && !fluidState2.isSource(); ++i7) {
                            final BlockPos blockPos3 = blockPos2.relative(directions[i7]);
                            final FluidState fluidState3 = level.getFluidState(blockPos3);
                            if (fluidState3.isSource() && !list3.contains(blockPos3)) {
                                fluidState2 = fluidState3;
                            }
                        }
                        if (fluidState2.isSource()) {
                            final BlockState blockState2 = level.getBlockState(blockPos2);
                            final Block block = blockState2.getBlock();
                            if (!(block instanceof LiquidBlockContainer)) {
                                continue;
                            }
                            ((LiquidBlockContainer)block).placeLiquid(level, blockPos2, blockState2, fluidState2);
                            flag = true;
                            iterator.remove();
                        }
                    }
                }
                if (i <= i4) {
                    if (!settings.getKnownShape()) {
                        final DiscreteVoxelShape discreteVoxelShape = new BitSetDiscreteVoxelShape(i4 - i + 1, i5 - i2 + 1, i6 - i3 + 1);
                        final int i8 = i;
                        final int i9 = i2;
                        final int i6x = i3;
                        for (final Pair<BlockPos, CompoundTag> pair : list4) {
                            final BlockPos blockPos4 = pair.getFirst();
                            discreteVoxelShape.fill(blockPos4.getX() - i8, blockPos4.getY() - i9, blockPos4.getZ() - i6x);
                        }
                        updateShapeAtEdge(level, flags, discreteVoxelShape, i8, i9, i6x);
                    }
                    for (final Pair<BlockPos, CompoundTag> pair2 : list4) {
                        final BlockPos blockPos5 = pair2.getFirst();
                        if (!settings.getKnownShape()) {
                            final BlockState blockState2 = level.getBlockState(blockPos5);
                            final BlockState blockState3 = Block.updateFromNeighbourShapes(blockState2, level, blockPos5);
                            if (blockState2 != blockState3) {
                                level.setBlock(blockPos5, blockState3, (flags & 0xFFFFFFFE) | 0x10);
                            }
                            level.updateNeighborsAt(blockPos5, blockState3.getBlock());
                        }
                        if (pair2.getSecond() != null) {
                            final BlockEntity blockEntity = level.getBlockEntity(blockPos5);
                            if (blockEntity == null || level instanceof WorldGenLevel) {
                                continue;
                            }
                            blockEntity.setChanged();
                        }
                    }
                }
                if (!settings.isIgnoreEntities()) {
                    this.placeEntities(wrappedAccess, offset, settings.getMirror(), settings.getRotation(), settings.getRotationPivot(), boundingBox, settings.shouldFinalizeEntities(), scopedCollector);
                }
            }
            return true;
        }
        return false;
    }
    
    public static void updateShapeAtEdge(final LevelAccessor level, @Block.UpdateFlags final int flags, final DiscreteVoxelShape shape, final BlockPos pos) {
        updateShapeAtEdge(level, flags, shape, pos.getX(), pos.getY(), pos.getZ());
    }
    
    public static void updateShapeAtEdge(final LevelAccessor level, @Block.UpdateFlags final int flags, final DiscreteVoxelShape shape, final int x, final int y, final int z) {
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        final BlockPos.MutableBlockPos mutableBlockPos2 = new BlockPos.MutableBlockPos();
        shape.forAllFaces((direction, faceX, faceY, faceZ) -> {
            mutableBlockPos.set(x + faceX, y + faceY, z + faceZ);
            mutableBlockPos1.setWithOffset(mutableBlockPos, direction);
            final BlockState blockState = level.getBlockState(mutableBlockPos);
            final BlockState blockState2 = level.getBlockState(mutableBlockPos1);
            final BlockState blockState3 = blockState.updateShape(level, level, mutableBlockPos, direction, mutableBlockPos1, blockState2, level.getRandom());
            if (blockState != blockState3) {
                level.setBlock(mutableBlockPos, blockState3, flags & 0xFFFFFFFE);
            }
            final BlockState blockState4 = blockState2.updateShape(level, level, mutableBlockPos1, direction.getOpposite(), mutableBlockPos, blockState3, level.getRandom());
            if (blockState2 != blockState4) {
                level.setBlock(mutableBlockPos1, blockState4, flags & 0xFFFFFFFE);
            }
        });
    }
    
    public static List<StructureBlockInfo> processBlockInfos(final ServerLevelAccessor level, final BlockPos offset, final BlockPos pos, final StructurePlaceSettings settings, final List<StructureBlockInfo> blockInfos) {
        final List<StructureBlockInfo> list = new ArrayList<StructureBlockInfo>();
        List<StructureBlockInfo> list2 = new ArrayList<StructureBlockInfo>();
        for (final StructureBlockInfo structureBlockInfo : blockInfos) {
            final BlockPos blockPos = calculateRelativePosition(settings, structureBlockInfo.pos).offset(offset);
            StructureBlockInfo structureBlockInfo2 = new StructureBlockInfo(blockPos, structureBlockInfo.state, (structureBlockInfo.nbt != null) ? structureBlockInfo.nbt.copy() : null);
            for (Iterator<StructureProcessor> iterator = settings.getProcessors().iterator(); structureBlockInfo2 != null && iterator.hasNext(); structureBlockInfo2 = iterator.next().processBlock(level, offset, pos, structureBlockInfo, structureBlockInfo2, settings)) {}
            if (structureBlockInfo2 != null) {
                list2.add(structureBlockInfo2);
                list.add(structureBlockInfo);
            }
        }
        for (final StructureProcessor structureProcessor : settings.getProcessors()) {
            list2 = structureProcessor.finalizeProcessing(level, offset, pos, list, list2, settings);
        }
        return list2;
    }
    
    private void placeEntities(final ServerLevelAccessor level, final BlockPos pos, final Mirror mirror, final Rotation rotation, final BlockPos offset, final BoundingBox boundingBox, final boolean finalize, final ProblemReporter problemReporter) {
        for (final StructureEntityInfo structureEntityInfo : this.entityInfoList) {
            final BlockPos blockPos = transform(structureEntityInfo.blockPos, mirror, rotation, offset).offset(pos);
            if (boundingBox == null || boundingBox.isInside(blockPos)) {
                final CompoundTag compoundTag = structureEntityInfo.nbt.copy();
                final Vec3 vec3 = transform(structureEntityInfo.pos, mirror, rotation, offset);
                final Vec3 vec4 = vec3.add(pos.getX(), pos.getY(), pos.getZ());
                final ListTag listTag = new ListTag();
                ((AbstractList<DoubleTag>)listTag).add(DoubleTag.valueOf(vec4.x));
                ((AbstractList<DoubleTag>)listTag).add(DoubleTag.valueOf(vec4.y));
                ((AbstractList<DoubleTag>)listTag).add(DoubleTag.valueOf(vec4.z));
                compoundTag.put("Pos", listTag);
                compoundTag.remove("UUID");
                createEntityIgnoreException(problemReporter, level, compoundTag).ifPresent(entity -> {
                    final float f = entity.rotate(rotation);
                    final float f2 = f + (entity.mirror(mirror) - entity.getYRot());
                    entity.snapTo(vec31.x, vec31.y, vec31.z, f2, entity.getXRot());
                    entity.setYBodyRot(f2);
                    entity.setYHeadRot(f2);
                    if (finalize && entity instanceof Mob) {
                        final Mob mob = (Mob)entity;
                        mob.finalizeSpawn(level, level.getCurrentDifficultyAt(BlockPos.containing(vec31)), EntitySpawnReason.STRUCTURE, null);
                    }
                    level.addFreshEntityWithPassengers(entity);
                });
            }
        }
    }
    
    private static Optional<Entity> createEntityIgnoreException(final ProblemReporter problemReporter, final ServerLevelAccessor level, final CompoundTag tag) {
        return EntityType.create(TagValueInput.create(problemReporter, level.registryAccess(), tag), level.getLevel(), EntitySpawnReason.STRUCTURE, true);
    }
    
    public Vec3i getSize(final Rotation rotation) {
        switch (rotation) {
            case COUNTERCLOCKWISE_90:
            case CLOCKWISE_90: {
                return new Vec3i(this.size.getZ(), this.size.getY(), this.size.getX());
            }
            default: {
                return this.size;
            }
        }
    }
    
    public static BlockPos transform(final BlockPos targetPos, final Mirror mirror, final Rotation rotation, final BlockPos offset) {
        int x = targetPos.getX();
        final int y = targetPos.getY();
        int z = targetPos.getZ();
        boolean flag = true;
        switch (mirror) {
            case LEFT_RIGHT: {
                z = -z;
                break;
            }
            case FRONT_BACK: {
                x = -x;
                break;
            }
            default: {
                flag = false;
                break;
            }
        }
        final int x2 = offset.getX();
        final int z2 = offset.getZ();
        switch (rotation) {
            case COUNTERCLOCKWISE_90: {
                return new BlockPos(x2 - z2 + z, y, x2 + z2 - x);
            }
            case CLOCKWISE_90: {
                return new BlockPos(x2 + z2 - z, y, z2 - x2 + x);
            }
            case CLOCKWISE_180: {
                return new BlockPos(x2 + x2 - x, y, z2 + z2 - z);
            }
            default: {
                return flag ? new BlockPos(x, y, z) : targetPos;
            }
        }
    }
    
    public static Vec3 transform(final Vec3 target, final Mirror mirror, final Rotation rotation, final BlockPos centerOffset) {
        double d = target.x;
        final double d2 = target.y;
        double d3 = target.z;
        boolean flag = true;
        switch (mirror) {
            case LEFT_RIGHT: {
                d3 = 1.0 - d3;
                break;
            }
            case FRONT_BACK: {
                d = 1.0 - d;
                break;
            }
            default: {
                flag = false;
                break;
            }
        }
        final int x = centerOffset.getX();
        final int z = centerOffset.getZ();
        switch (rotation) {
            case COUNTERCLOCKWISE_90: {
                return new Vec3(x - z + d3, d2, x + z + 1 - d);
            }
            case CLOCKWISE_90: {
                return new Vec3(x + z + 1 - d3, d2, z - x + d);
            }
            case CLOCKWISE_180: {
                return new Vec3(x + x + 1 - d, d2, z + z + 1 - d3);
            }
            default: {
                return flag ? new Vec3(d, d2, d3) : target;
            }
        }
    }
    
    public BlockPos getZeroPositionWithTransform(final BlockPos targetPos, final Mirror mirror, final Rotation rotation) {
        return getZeroPositionWithTransform(targetPos, mirror, rotation, this.getSize().getX(), this.getSize().getZ());
    }
    
    public static BlockPos getZeroPositionWithTransform(final BlockPos pos, final Mirror mirror, final Rotation rotation, int sizeX, int sizeZ) {
        --sizeX;
        --sizeZ;
        final int i = (mirror == Mirror.FRONT_BACK) ? sizeX : 0;
        final int i2 = (mirror == Mirror.LEFT_RIGHT) ? sizeZ : 0;
        BlockPos blockPos = pos;
        switch (rotation) {
            case COUNTERCLOCKWISE_90: {
                blockPos = pos.offset(i2, 0, sizeX - i);
                break;
            }
            case CLOCKWISE_90: {
                blockPos = pos.offset(sizeZ - i2, 0, i);
                break;
            }
            case CLOCKWISE_180: {
                blockPos = pos.offset(sizeX - i, 0, sizeZ - i2);
                break;
            }
            case NONE: {
                blockPos = pos.offset(i, 0, i2);
                break;
            }
        }
        return blockPos;
    }
    
    public BoundingBox getBoundingBox(final StructurePlaceSettings settings, final BlockPos startPos) {
        return this.getBoundingBox(startPos, settings.getRotation(), settings.getRotationPivot(), settings.getMirror());
    }
    
    public BoundingBox getBoundingBox(final BlockPos startPos, final Rotation rotation, final BlockPos pivotPos, final Mirror mirror) {
        return getBoundingBox(startPos, rotation, pivotPos, mirror, this.size);
    }
    
    @VisibleForTesting
    protected static BoundingBox getBoundingBox(final BlockPos startPos, final Rotation rotation, final BlockPos pivotPos, final Mirror mirror, final Vec3i size) {
        final Vec3i vec3i = size.offset(-1, -1, -1);
        final BlockPos blockPos = transform(BlockPos.ZERO, mirror, rotation, pivotPos);
        final BlockPos blockPos2 = transform(BlockPos.ZERO.offset(vec3i), mirror, rotation, pivotPos);
        return BoundingBox.fromCorners(blockPos, blockPos2).move(startPos);
    }
    
    public CompoundTag save(final CompoundTag tag) {
        if (this.palettes.isEmpty()) {
            tag.put("blocks", new ListTag());
            tag.put("palette", new ListTag());
        }
        else {
            final List<SimplePalette> list = (List<SimplePalette>)Lists.newArrayList();
            final SimplePalette simplePalette = new SimplePalette();
            list.add(simplePalette);
            for (int i = 1; i < this.palettes.size(); ++i) {
                list.add(new SimplePalette());
            }
            final ListTag listTag = new ListTag();
            final List<StructureBlockInfo> list2 = this.palettes.get(0).blocks();
            for (int i2 = 0; i2 < list2.size(); ++i2) {
                final StructureBlockInfo structureBlockInfo = list2.get(i2);
                final CompoundTag compoundTag = new CompoundTag();
                compoundTag.put("pos", this.newIntegerList(structureBlockInfo.pos.getX(), structureBlockInfo.pos.getY(), structureBlockInfo.pos.getZ()));
                final int i3 = simplePalette.idFor(structureBlockInfo.state);
                compoundTag.putInt("state", i3);
                if (structureBlockInfo.nbt != null) {
                    compoundTag.put("nbt", structureBlockInfo.nbt);
                }
                ((AbstractList<CompoundTag>)listTag).add(compoundTag);
                for (int i4 = 1; i4 < this.palettes.size(); ++i4) {
                    final SimplePalette simplePalette2 = list.get(i4);
                    simplePalette2.addMapping(this.palettes.get(i4).blocks().get(i2).state, i3);
                }
            }
            tag.put("blocks", listTag);
            if (list.size() == 1) {
                final ListTag listTag2 = new ListTag();
                for (final BlockState blockState : simplePalette) {
                    ((AbstractList<CompoundTag>)listTag2).add(NbtUtils.writeBlockState(blockState));
                }
                tag.put("palette", listTag2);
            }
            else {
                final ListTag listTag2 = new ListTag();
                for (final SimplePalette simplePalette3 : list) {
                    final ListTag listTag3 = new ListTag();
                    for (final BlockState blockState2 : simplePalette3) {
                        ((AbstractList<CompoundTag>)listTag3).add(NbtUtils.writeBlockState(blockState2));
                    }
                    ((AbstractList<ListTag>)listTag2).add(listTag3);
                }
                tag.put("palettes", listTag2);
            }
        }
        final ListTag listTag4 = new ListTag();
        for (final StructureEntityInfo structureEntityInfo : this.entityInfoList) {
            final CompoundTag compoundTag2 = new CompoundTag();
            compoundTag2.put("pos", this.newDoubleList(structureEntityInfo.pos.x, structureEntityInfo.pos.y, structureEntityInfo.pos.z));
            compoundTag2.put("blockPos", this.newIntegerList(structureEntityInfo.blockPos.getX(), structureEntityInfo.blockPos.getY(), structureEntityInfo.blockPos.getZ()));
            if (structureEntityInfo.nbt != null) {
                compoundTag2.put("nbt", structureEntityInfo.nbt);
            }
            ((AbstractList<CompoundTag>)listTag4).add(compoundTag2);
        }
        tag.put("entities", listTag4);
        tag.put("size", this.newIntegerList(this.size.getX(), this.size.getY(), this.size.getZ()));
        if (!this.persistentDataContainer.isEmpty()) {
            tag.put("BukkitValues", this.persistentDataContainer.toTagCompound());
        }
        return NbtUtils.addCurrentDataVersion(tag);
    }
    
    public void load(final HolderGetter<Block> blockGetter, final CompoundTag tag) {
        this.palettes.clear();
        this.entityInfoList.clear();
        final ListTag listOrEmpty = tag.getListOrEmpty("size");
        this.size = new Vec3i(listOrEmpty.getIntOr(0, 0), listOrEmpty.getIntOr(1, 0), listOrEmpty.getIntOr(2, 0));
        final ListTag listOrEmpty2 = tag.getListOrEmpty("blocks");
        final Optional<ListTag> list = tag.getList("palettes");
        if (list.isPresent()) {
            for (int i = 0; i < list.get().size(); ++i) {
                this.loadPalette(blockGetter, list.get().getListOrEmpty(i), listOrEmpty2);
            }
        }
        else {
            this.loadPalette(blockGetter, tag.getListOrEmpty("palette"), listOrEmpty2);
        }
        CompoundTag compoundTag = null;
        tag.getListOrEmpty("entities").compoundStream().forEach(compoundTag -> {
            final ListTag listOrEmpty3 = compoundTag.getListOrEmpty("pos");
            final Vec3 vec3 = new Vec3(listOrEmpty3.getDoubleOr(0, 0.0), listOrEmpty3.getDoubleOr(1, 0.0), listOrEmpty3.getDoubleOr(2, 0.0));
            final ListTag listOrEmpty4 = compoundTag.getListOrEmpty("blockPos");
            final BlockPos blockPos = new BlockPos(listOrEmpty4.getIntOr(0, 0), listOrEmpty4.getIntOr(1, 0), listOrEmpty4.getIntOr(2, 0));
            compoundTag.getCompound("nbt").ifPresent(compoundTag1 -> this.entityInfoList.add(new StructureEntityInfo(vec3, blockPos, compoundTag1)));
            return;
        });
        final Tag value = tag.get("BukkitValues");
        if (value instanceof final CompoundTag compoundTag2) {
            compoundTag = compoundTag2;
            this.persistentDataContainer.putAll(compoundTag);
        }
    }
    
    private void loadPalette(final HolderGetter<Block> blockGetter, final ListTag paletteTag, final ListTag blocksTag) {
        final SimplePalette simplePalette = new SimplePalette();
        for (int i = 0; i < paletteTag.size(); ++i) {
            simplePalette.addMapping(NbtUtils.readBlockState(blockGetter, paletteTag.getCompoundOrEmpty(i)), i);
        }
        final List<StructureBlockInfo> list = (List<StructureBlockInfo>)Lists.newArrayList();
        final List<StructureBlockInfo> list2 = (List<StructureBlockInfo>)Lists.newArrayList();
        final List<StructureBlockInfo> list3 = (List<StructureBlockInfo>)Lists.newArrayList();
        blocksTag.compoundStream().forEach(compoundTag -> {
            final ListTag listOrEmpty = compoundTag.getListOrEmpty("pos");
            final BlockPos blockPos = new BlockPos(listOrEmpty.getIntOr(0, 0), listOrEmpty.getIntOr(1, 0), listOrEmpty.getIntOr(2, 0));
            final BlockState blockState = simplePalette.stateFor(compoundTag.getIntOr("state", 0));
            final CompoundTag compoundTag2 = compoundTag.getCompound("nbt").orElse(null);
            final StructureBlockInfo structureBlockInfo = new StructureBlockInfo(blockPos, blockState, compoundTag2);
            addToLists(structureBlockInfo, list, list1, list2);
            return;
        });
        final List<StructureBlockInfo> list4 = buildInfoList(list, list2, list3);
        this.palettes.add(new Palette(list4));
    }
    
    private ListTag newIntegerList(final int... values) {
        final ListTag listTag = new ListTag();
        for (final int i : values) {
            ((AbstractList<IntTag>)listTag).add(IntTag.valueOf(i));
        }
        return listTag;
    }
    
    private ListTag newDoubleList(final double... values) {
        final ListTag listTag = new ListTag();
        for (final double d : values) {
            ((AbstractList<DoubleTag>)listTag).add(DoubleTag.valueOf(d));
        }
        return listTag;
    }
    
    public static JigsawBlockEntity.JointType getJointType(final CompoundTag tag, final BlockState state) {
        return tag.read("joint", JigsawBlockEntity.JointType.CODEC).orElseGet(() -> getDefaultJointType(state));
    }
    
    public static JigsawBlockEntity.JointType getDefaultJointType(final BlockState state) {
        return JigsawBlock.getFrontFacing(state).getAxis().isHorizontal() ? JigsawBlockEntity.JointType.ALIGNED : JigsawBlockEntity.JointType.ROLLABLE;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        DATA_TYPE_REGISTRY = new CraftPersistentDataTypeRegistry();
    }
    
    record JigsawBlockInfo(StructureBlockInfo info, JigsawBlockEntity.JointType jointType, Identifier name, ResourceKey<StructureTemplatePool> pool, Identifier target, int placementPriority, int selectionPriority) {
        public static JigsawBlockInfo of(final StructureBlockInfo structureBlockInfo) {
            final CompoundTag compoundTag = Objects.requireNonNull(structureBlockInfo.nbt(), () -> String.valueOf(structureBlockInfo) + " nbt was null");
            return new JigsawBlockInfo(structureBlockInfo, StructureTemplate.getJointType(compoundTag, structureBlockInfo.state()), compoundTag.read("name", Identifier.CODEC).orElse(JigsawBlockEntity.EMPTY_ID), compoundTag.read("pool", JigsawBlockEntity.POOL_CODEC).orElse(Pools.EMPTY), compoundTag.read("target", Identifier.CODEC).orElse(JigsawBlockEntity.EMPTY_ID), compoundTag.getIntOr("placement_priority", 0), compoundTag.getIntOr("selection_priority", 0));
        }
        
        @Override
        public String toString() {
            return String.format(Locale.ROOT, "<JigsawBlockInfo | %s | %s | name: %s | pool: %s | target: %s | placement: %d | selection: %d | %s>", this.info.pos, this.info.state, this.name, this.pool.identifier(), this.target, this.placementPriority, this.selectionPriority, this.info.nbt);
        }
        
        public JigsawBlockInfo withInfo(final StructureBlockInfo info) {
            return new JigsawBlockInfo(info, this.jointType, this.name, this.pool, this.target, this.placementPriority, this.selectionPriority);
        }
    }
    
    public static final class Palette
    {
        private final List<StructureBlockInfo> blocks;
        private final Map<Block, List<StructureBlockInfo>> cache;
        private List<JigsawBlockInfo> cachedJigsaws;
        
        Palette(final List<StructureBlockInfo> blocks) {
            this.cache = (Map<Block, List<StructureBlockInfo>>)Maps.newConcurrentMap();
            this.blocks = blocks;
        }
        
        public List<JigsawBlockInfo> jigsaws() {
            if (this.cachedJigsaws == null) {
                this.cachedJigsaws = this.blocks(Blocks.JIGSAW).stream().map((Function<? super Object, ? extends JigsawBlockInfo>)JigsawBlockInfo::of).toList();
            }
            return this.cachedJigsaws;
        }
        
        public List<StructureBlockInfo> blocks() {
            return this.blocks;
        }
        
        public List<StructureBlockInfo> blocks(final Block block) {
            return this.cache.computeIfAbsent(block, block1 -> this.blocks.stream().filter(structureBlockInfo -> structureBlockInfo.state.is(block1)).collect((Collector<? super Object, ?, List<? super Object>>)Collectors.toList()));
        }
    }
    
    static class SimplePalette implements Iterable<BlockState>
    {
        public static final BlockState DEFAULT_BLOCK_STATE;
        private final IdMapper<BlockState> ids;
        private int lastId;
        
        SimplePalette() {
            this.ids = new IdMapper<BlockState>(16);
        }
        
        public int idFor(final BlockState state) {
            int id = this.ids.getId(state);
            if (id == -1) {
                id = this.lastId++;
                this.ids.addMapping(state, id);
            }
            return id;
        }
        
        public BlockState stateFor(final int id) {
            final BlockState blockState = this.ids.byId(id);
            return (blockState == null) ? SimplePalette.DEFAULT_BLOCK_STATE : blockState;
        }
        
        @Override
        public Iterator<BlockState> iterator() {
            return this.ids.iterator();
        }
        
        public void addMapping(final BlockState state, final int id) {
            this.ids.addMapping(state, id);
        }
        
        static {
            DEFAULT_BLOCK_STATE = Blocks.AIR.defaultBlockState();
        }
    }
    
    record StructureBlockInfo(BlockPos pos, BlockState state, CompoundTag nbt) {
        @Override
        public String toString() {
            return String.format(Locale.ROOT, "<StructureBlockInfo | %s | %s | %s>", this.pos, this.state, this.nbt);
        }
    }
    
    public static class StructureEntityInfo
    {
        public final Vec3 pos;
        public final BlockPos blockPos;
        public final CompoundTag nbt;
        
        public StructureEntityInfo(final Vec3 pos, final BlockPos blockPos, final CompoundTag nbt) {
            this.pos = pos;
            this.blockPos = blockPos;
            this.nbt = nbt;
        }
    }
}
