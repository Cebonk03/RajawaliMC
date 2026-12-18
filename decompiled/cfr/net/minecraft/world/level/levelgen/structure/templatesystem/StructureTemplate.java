/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.structure.templatesystem;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.IdMapper;
import net.minecraft.core.Vec3i;
import net.minecraft.data.worldgen.Pools;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.decoration.painting.Painting;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BitSetDiscreteVoxelShape;
import net.minecraft.world.phys.shapes.DiscreteVoxelShape;
import org.bukkit.craftbukkit.block.CraftBlockEntityState;
import org.bukkit.craftbukkit.block.CraftBlockState;
import org.bukkit.craftbukkit.block.CraftBlockStates;
import org.bukkit.craftbukkit.block.CraftLootable;
import org.bukkit.craftbukkit.persistence.CraftPersistentDataContainer;
import org.bukkit.craftbukkit.persistence.CraftPersistentDataTypeRegistry;
import org.bukkit.craftbukkit.util.CraftStructureTransformer;
import org.bukkit.craftbukkit.util.TransformerGeneratorAccess;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

public class StructureTemplate {
    private static final Logger LOGGER = LogUtils.getLogger();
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
    public final List<Palette> palettes = Lists.newArrayList();
    public final List<StructureEntityInfo> entityInfoList = Lists.newArrayList();
    private Vec3i size = Vec3i.ZERO;
    private String author = "?";
    private static final CraftPersistentDataTypeRegistry DATA_TYPE_REGISTRY = new CraftPersistentDataTypeRegistry();
    public CraftPersistentDataContainer persistentDataContainer = new CraftPersistentDataContainer(DATA_TYPE_REGISTRY);
    private static transient /* synthetic */ String kQjKbFiTKm = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public Vec3i getSize() {
        return this.size;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getAuthor() {
        return this.author;
    }

    public void fillFromWorld(Level level, BlockPos pos, Vec3i size, boolean includeEntities, List<Block> ignoredBlocks) {
        if (size.getX() >= 1 && size.getY() >= 1 && size.getZ() >= 1) {
            BlockPos blockPos = pos.offset(size).offset(-1, -1, -1);
            ArrayList<StructureBlockInfo> list = Lists.newArrayList();
            ArrayList<StructureBlockInfo> list1 = Lists.newArrayList();
            ArrayList<StructureBlockInfo> list2 = Lists.newArrayList();
            BlockPos blockPos1 = new BlockPos(Math.min(pos.getX(), blockPos.getX()), Math.min(pos.getY(), blockPos.getY()), Math.min(pos.getZ(), blockPos.getZ()));
            BlockPos blockPos2 = new BlockPos(Math.max(pos.getX(), blockPos.getX()), Math.max(pos.getY(), blockPos.getY()), Math.max(pos.getZ(), blockPos.getZ()));
            this.size = size;
            try (ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(LOGGER);){
                for (BlockPos blockPos3 : BlockPos.betweenClosed(blockPos1, blockPos2)) {
                    StructureBlockInfo structureBlockInfo;
                    BlockPos blockPos4 = blockPos3.subtract(blockPos1);
                    BlockState blockState = level.getBlockState(blockPos3);
                    if (ignoredBlocks.stream().anyMatch(blockState::is)) continue;
                    BlockEntity blockEntity = level.getBlockEntity(blockPos3);
                    if (blockEntity != null) {
                        TagValueOutput tagValueOutput = TagValueOutput.createWithContext(scopedCollector, level.registryAccess());
                        blockEntity.saveWithId(tagValueOutput);
                        structureBlockInfo = new StructureBlockInfo(blockPos4, blockState, tagValueOutput.buildResult());
                    } else {
                        structureBlockInfo = new StructureBlockInfo(blockPos4, blockState, null);
                    }
                    StructureTemplate.addToLists(structureBlockInfo, list, list1, list2);
                }
                List<StructureBlockInfo> list3 = StructureTemplate.buildInfoList(list, list1, list2);
                this.palettes.clear();
                this.palettes.add(new Palette(list3));
                if (includeEntities) {
                    this.fillEntityList(level, blockPos1, blockPos2, scopedCollector);
                } else {
                    this.entityInfoList.clear();
                }
            }
        }
    }

    private static void addToLists(StructureBlockInfo blockInfo, List<StructureBlockInfo> normalBlocks, List<StructureBlockInfo> blocksWithNbt, List<StructureBlockInfo> blocksWithSpecialShape) {
        if (blockInfo.nbt != null) {
            blocksWithNbt.add(blockInfo);
        } else if (!blockInfo.state.getBlock().hasDynamicShape() && blockInfo.state.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO)) {
            normalBlocks.add(blockInfo);
        } else {
            blocksWithSpecialShape.add(blockInfo);
        }
    }

    private static List<StructureBlockInfo> buildInfoList(List<StructureBlockInfo> normalBlocks, List<StructureBlockInfo> blocksWithNbt, List<StructureBlockInfo> blocksWithSpecialShape) {
        Comparator<StructureBlockInfo> comparator = Comparator.comparingInt(structureBlockInfo -> structureBlockInfo.pos.getY()).thenComparingInt(structureBlockInfo -> structureBlockInfo.pos.getX()).thenComparingInt(structureBlockInfo -> structureBlockInfo.pos.getZ());
        normalBlocks.sort(comparator);
        blocksWithSpecialShape.sort(comparator);
        blocksWithNbt.sort(comparator);
        ArrayList<StructureBlockInfo> list = Lists.newArrayList();
        list.addAll(normalBlocks);
        list.addAll(blocksWithSpecialShape);
        list.addAll(blocksWithNbt);
        return list;
    }

    private void fillEntityList(Level level, BlockPos pos1, BlockPos pos2, ProblemReporter problemReporter) {
        List entitiesOfClass = level.getEntitiesOfClass(Entity.class, AABB.encapsulatingFullBlocks(pos1, pos2), entity1 -> !(entity1 instanceof Player));
        this.entityInfoList.clear();
        for (Entity entity : entitiesOfClass) {
            BlockPos blockPos;
            Vec3 vec3 = new Vec3(entity.getX() - (double)pos1.getX(), entity.getY() - (double)pos1.getY(), entity.getZ() - (double)pos1.getZ());
            TagValueOutput tagValueOutput = TagValueOutput.createWithContext(problemReporter.forChild(entity.problemPath()), entity.registryAccess());
            entity.save(tagValueOutput);
            if (entity instanceof Painting) {
                Painting painting = (Painting)entity;
                blockPos = painting.getPos().subtract(pos1);
            } else {
                blockPos = BlockPos.containing(vec3);
            }
            this.entityInfoList.add(new StructureEntityInfo(vec3, blockPos, tagValueOutput.buildResult().copy()));
        }
    }

    public List<StructureBlockInfo> filterBlocks(BlockPos pos, StructurePlaceSettings settings, Block block) {
        return this.filterBlocks(pos, settings, block, true);
    }

    public List<JigsawBlockInfo> getJigsaws(BlockPos pos, Rotation rotation) {
        if (this.palettes.isEmpty()) {
            return new ArrayList<JigsawBlockInfo>();
        }
        StructurePlaceSettings structurePlaceSettings = new StructurePlaceSettings().setRotation(rotation);
        List<JigsawBlockInfo> list = structurePlaceSettings.getRandomPalette(this.palettes, pos).jigsaws();
        ArrayList<JigsawBlockInfo> list1 = new ArrayList<JigsawBlockInfo>(list.size());
        for (JigsawBlockInfo jigsawBlockInfo : list) {
            StructureBlockInfo structureBlockInfo = jigsawBlockInfo.info;
            list1.add(jigsawBlockInfo.withInfo(new StructureBlockInfo(StructureTemplate.calculateRelativePosition(structurePlaceSettings, structureBlockInfo.pos()).offset(pos), structureBlockInfo.state.rotate(structurePlaceSettings.getRotation()), structureBlockInfo.nbt)));
        }
        return list1;
    }

    public ObjectArrayList<StructureBlockInfo> filterBlocks(BlockPos pos, StructurePlaceSettings settings, Block block, boolean relativePosition) {
        ObjectArrayList<StructureBlockInfo> list = new ObjectArrayList<StructureBlockInfo>();
        BoundingBox boundingBox = settings.getBoundingBox();
        if (this.palettes.isEmpty()) {
            return list;
        }
        for (StructureBlockInfo structureBlockInfo : settings.getRandomPalette(this.palettes, pos).blocks(block)) {
            BlockPos blockPos;
            BlockPos blockPos2 = blockPos = relativePosition ? StructureTemplate.calculateRelativePosition(settings, structureBlockInfo.pos).offset(pos) : structureBlockInfo.pos;
            if (boundingBox != null && !boundingBox.isInside(blockPos)) continue;
            list.add(new StructureBlockInfo(blockPos, structureBlockInfo.state.rotate(settings.getRotation()), structureBlockInfo.nbt));
        }
        return list;
    }

    public BlockPos calculateConnectedPosition(StructurePlaceSettings decorator, BlockPos start, StructurePlaceSettings settings, BlockPos end) {
        BlockPos blockPos = StructureTemplate.calculateRelativePosition(decorator, start);
        BlockPos blockPos1 = StructureTemplate.calculateRelativePosition(settings, end);
        return blockPos.subtract(blockPos1);
    }

    public static BlockPos calculateRelativePosition(StructurePlaceSettings decorator, BlockPos pos) {
        return StructureTemplate.transform(pos, decorator.getMirror(), decorator.getRotation(), decorator.getRotationPivot());
    }

    public boolean placeInWorld(ServerLevelAccessor level, BlockPos offset, BlockPos pos, StructurePlaceSettings settings, RandomSource random, @Block.UpdateFlags int flags) {
        List<StructureBlockInfo> list;
        if (this.palettes.isEmpty()) {
            return false;
        }
        ServerLevelAccessor wrappedAccess = level;
        CraftStructureTransformer structureTransformer = null;
        if (wrappedAccess instanceof TransformerGeneratorAccess) {
            TransformerGeneratorAccess transformerAccess = (TransformerGeneratorAccess)wrappedAccess;
            level = transformerAccess.getDelegate();
            structureTransformer = transformerAccess.getStructureTransformer();
            if (structureTransformer != null && !structureTransformer.canTransformBlocks()) {
                structureTransformer = null;
            }
        }
        if (!((list = settings.getRandomPalette(this.palettes, offset).blocks()).isEmpty() && (settings.isIgnoreEntities() || this.entityInfoList.isEmpty()) || this.size.getX() < 1 || this.size.getY() < 1 || this.size.getZ() < 1)) {
            BoundingBox boundingBox = settings.getBoundingBox();
            ArrayList<BlockPos> list1 = Lists.newArrayListWithCapacity(settings.shouldApplyWaterlogging() ? list.size() : 0);
            ArrayList<BlockPos> list2 = Lists.newArrayListWithCapacity(settings.shouldApplyWaterlogging() ? list.size() : 0);
            ArrayList<Pair<BlockPos, CompoundTag>> list3 = Lists.newArrayListWithCapacity(list.size());
            int i = Integer.MAX_VALUE;
            int i1 = Integer.MAX_VALUE;
            int i2 = Integer.MAX_VALUE;
            int i3 = Integer.MIN_VALUE;
            int i4 = Integer.MIN_VALUE;
            int i5 = Integer.MIN_VALUE;
            List<StructureBlockInfo> list4 = StructureTemplate.processBlockInfos(level, offset, pos, settings, list);
            try (ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(LOGGER);){
                for (StructureBlockInfo structureBlockInfo : list4) {
                    BlockEntity blockEntity;
                    BlockPos blockPos = structureBlockInfo.pos;
                    if (boundingBox != null && !boundingBox.isInside(blockPos)) continue;
                    FluidState fluidState = settings.shouldApplyWaterlogging() ? level.getFluidState(blockPos) : null;
                    BlockState blockState = structureBlockInfo.state.mirror(settings.getMirror()).rotate(settings.getRotation());
                    if (structureBlockInfo.nbt != null) {
                        level.setBlock(blockPos, Blocks.BARRIER.defaultBlockState(), 820);
                    }
                    if (structureTransformer != null) {
                        CompoundTag compoundTag;
                        CraftBlockState craftBlockState = (CraftBlockState)CraftBlockStates.getBlockState((LevelReader)level, blockPos, blockState, null);
                        if (structureBlockInfo.nbt != null && craftBlockState instanceof CraftBlockEntityState) {
                            CraftBlockEntityState entityState = (CraftBlockEntityState)craftBlockState;
                            entityState.loadData(structureBlockInfo.nbt);
                            if (craftBlockState instanceof CraftLootable) {
                                CraftLootable craftLootable = (CraftLootable)craftBlockState;
                                craftLootable.setSeed(random.nextLong());
                            }
                        }
                        craftBlockState = structureTransformer.transformCraftState(craftBlockState);
                        blockState = craftBlockState.getHandle();
                        if (craftBlockState instanceof CraftBlockEntityState) {
                            CraftBlockEntityState craftBlockEntityState = (CraftBlockEntityState)craftBlockState;
                            compoundTag = craftBlockEntityState.getSnapshotNBT();
                        } else {
                            compoundTag = null;
                        }
                        structureBlockInfo = new StructureBlockInfo(blockPos, blockState, compoundTag);
                    }
                    if (!level.setBlock(blockPos, blockState, flags)) continue;
                    i = Math.min(i, blockPos.getX());
                    i1 = Math.min(i1, blockPos.getY());
                    i2 = Math.min(i2, blockPos.getZ());
                    i3 = Math.max(i3, blockPos.getX());
                    i4 = Math.max(i4, blockPos.getY());
                    i5 = Math.max(i5, blockPos.getZ());
                    list3.add(Pair.of(blockPos, structureBlockInfo.nbt));
                    if (structureBlockInfo.nbt != null && (blockEntity = level.getBlockEntity(blockPos)) != null) {
                        if (structureTransformer == null && !SharedConstants.DEBUG_STRUCTURE_EDIT_MODE && blockEntity instanceof RandomizableContainer) {
                            structureBlockInfo.nbt.putLong("LootTableSeed", random.nextLong());
                        }
                        blockEntity.loadWithComponents(TagValueInput.create(scopedCollector.forChild(blockEntity.problemPath()), (HolderLookup.Provider)level.registryAccess(), structureBlockInfo.nbt));
                    }
                    if (fluidState == null) continue;
                    if (blockState.getFluidState().isSource()) {
                        list2.add(blockPos);
                        continue;
                    }
                    if (!(blockState.getBlock() instanceof LiquidBlockContainer)) continue;
                    ((LiquidBlockContainer)((Object)blockState.getBlock())).placeLiquid(level, blockPos, blockState, fluidState);
                    if (fluidState.isSource()) continue;
                    list1.add(blockPos);
                }
                boolean flag = true;
                Direction[] directions = new Direction[]{Direction.UP, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
                while (flag && !list1.isEmpty()) {
                    flag = false;
                    Iterator iterator = list1.iterator();
                    while (iterator.hasNext()) {
                        BlockState blockState1;
                        Object block;
                        BlockPos blockPos = (BlockPos)iterator.next();
                        FluidState fluidState1 = level.getFluidState(blockPos);
                        for (int i6 = 0; i6 < directions.length && !fluidState1.isSource(); ++i6) {
                            BlockPos blockPos2 = blockPos.relative(directions[i6]);
                            FluidState fluidState = level.getFluidState(blockPos2);
                            if (!fluidState.isSource() || list2.contains(blockPos2)) continue;
                            fluidState1 = fluidState;
                        }
                        if (!fluidState1.isSource() || !((block = (blockState1 = level.getBlockState(blockPos)).getBlock()) instanceof LiquidBlockContainer)) continue;
                        ((LiquidBlockContainer)block).placeLiquid(level, blockPos, blockState1, fluidState1);
                        flag = true;
                        iterator.remove();
                    }
                }
                if (i <= i3) {
                    if (!settings.getKnownShape()) {
                        BitSetDiscreteVoxelShape discreteVoxelShape = new BitSetDiscreteVoxelShape(i3 - i + 1, i4 - i1 + 1, i5 - i2 + 1);
                        int n = i;
                        int i8 = i1;
                        int i6x = i2;
                        for (Pair pair : list3) {
                            BlockPos blockPos3 = (BlockPos)pair.getFirst();
                            ((DiscreteVoxelShape)discreteVoxelShape).fill(blockPos3.getX() - n, blockPos3.getY() - i8, blockPos3.getZ() - i6x);
                        }
                        StructureTemplate.updateShapeAtEdge(level, flags, discreteVoxelShape, n, i8, i6x);
                    }
                    for (Pair pair : list3) {
                        BlockEntity blockEntity;
                        BlockPos blockPos4 = (BlockPos)pair.getFirst();
                        if (!settings.getKnownShape()) {
                            BlockState blockState2;
                            BlockState blockState1 = level.getBlockState(blockPos4);
                            if (blockState1 != (blockState2 = Block.updateFromNeighbourShapes(blockState1, level, blockPos4))) {
                                level.setBlock(blockPos4, blockState2, flags & 0xFFFFFFFE | 0x10);
                            }
                            level.updateNeighborsAt(blockPos4, blockState2.getBlock());
                        }
                        if (pair.getSecond() == null || (blockEntity = level.getBlockEntity(blockPos4)) == null || level instanceof WorldGenLevel) continue;
                        blockEntity.setChanged();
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

    public static void updateShapeAtEdge(LevelAccessor level, @Block.UpdateFlags int flags, DiscreteVoxelShape shape, BlockPos pos) {
        StructureTemplate.updateShapeAtEdge(level, flags, shape, pos.getX(), pos.getY(), pos.getZ());
    }

    public static void updateShapeAtEdge(LevelAccessor level, @Block.UpdateFlags int flags, DiscreteVoxelShape shape, int x, int y, int z) {
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        BlockPos.MutableBlockPos mutableBlockPos1 = new BlockPos.MutableBlockPos();
        shape.forAllFaces((direction, faceX, faceY, faceZ) -> {
            BlockState blockState3;
            mutableBlockPos.set(x + faceX, y + faceY, z + faceZ);
            mutableBlockPos1.setWithOffset((Vec3i)mutableBlockPos, direction);
            BlockState blockState = level.getBlockState(mutableBlockPos);
            BlockState blockState1 = level.getBlockState(mutableBlockPos1);
            BlockState blockState2 = blockState.updateShape(level, level, mutableBlockPos, direction, mutableBlockPos1, blockState1, level.getRandom());
            if (blockState != blockState2) {
                level.setBlock(mutableBlockPos, blockState2, flags & 0xFFFFFFFE);
            }
            if (blockState1 != (blockState3 = blockState1.updateShape(level, level, mutableBlockPos1, direction.getOpposite(), mutableBlockPos, blockState2, level.getRandom()))) {
                level.setBlock(mutableBlockPos1, blockState3, flags & 0xFFFFFFFE);
            }
        });
    }

    public static List<StructureBlockInfo> processBlockInfos(ServerLevelAccessor level, BlockPos offset, BlockPos pos, StructurePlaceSettings settings, List<StructureBlockInfo> blockInfos) {
        ArrayList<StructureBlockInfo> list = new ArrayList<StructureBlockInfo>();
        List<StructureBlockInfo> list1 = new ArrayList<StructureBlockInfo>();
        for (StructureBlockInfo structureBlockInfo : blockInfos) {
            BlockPos blockPos = StructureTemplate.calculateRelativePosition(settings, structureBlockInfo.pos).offset(offset);
            StructureBlockInfo structureBlockInfo1 = new StructureBlockInfo(blockPos, structureBlockInfo.state, structureBlockInfo.nbt != null ? structureBlockInfo.nbt.copy() : null);
            Iterator<StructureProcessor> iterator = settings.getProcessors().iterator();
            while (structureBlockInfo1 != null && iterator.hasNext()) {
                structureBlockInfo1 = iterator.next().processBlock(level, offset, pos, structureBlockInfo, structureBlockInfo1, settings);
            }
            if (structureBlockInfo1 == null) continue;
            list1.add(structureBlockInfo1);
            list.add(structureBlockInfo);
        }
        for (StructureProcessor structureProcessor : settings.getProcessors()) {
            list1 = structureProcessor.finalizeProcessing(level, offset, pos, list, list1, settings);
        }
        return list1;
    }

    private void placeEntities(ServerLevelAccessor level, BlockPos pos, Mirror mirror, Rotation rotation, BlockPos offset, @Nullable BoundingBox boundingBox, boolean finalize, ProblemReporter problemReporter) {
        for (StructureEntityInfo structureEntityInfo : this.entityInfoList) {
            BlockPos blockPos = StructureTemplate.transform(structureEntityInfo.blockPos, mirror, rotation, offset).offset(pos);
            if (boundingBox != null && !boundingBox.isInside(blockPos)) continue;
            CompoundTag compoundTag = structureEntityInfo.nbt.copy();
            Vec3 vec3 = StructureTemplate.transform(structureEntityInfo.pos, mirror, rotation, offset);
            Vec3 vec31 = vec3.add(pos.getX(), pos.getY(), pos.getZ());
            ListTag listTag = new ListTag();
            listTag.add(DoubleTag.valueOf(vec31.x));
            listTag.add(DoubleTag.valueOf(vec31.y));
            listTag.add(DoubleTag.valueOf(vec31.z));
            compoundTag.put("Pos", listTag);
            compoundTag.remove("UUID");
            StructureTemplate.createEntityIgnoreException(problemReporter, level, compoundTag).ifPresent(entity -> {
                float f = entity.rotate(rotation);
                entity.snapTo(vec31.x, vec31.y, vec31.z, f += entity.mirror(mirror) - entity.getYRot(), entity.getXRot());
                entity.setYBodyRot(f);
                entity.setYHeadRot(f);
                if (finalize && entity instanceof Mob) {
                    Mob mob = (Mob)entity;
                    mob.finalizeSpawn(level, level.getCurrentDifficultyAt(BlockPos.containing(vec31)), EntitySpawnReason.STRUCTURE, null);
                }
                level.addFreshEntityWithPassengers((Entity)entity);
            });
        }
    }

    private static Optional<Entity> createEntityIgnoreException(ProblemReporter problemReporter, ServerLevelAccessor level, CompoundTag tag) {
        return EntityType.create(TagValueInput.create(problemReporter, (HolderLookup.Provider)level.registryAccess(), tag), level.getLevel(), EntitySpawnReason.STRUCTURE, true);
    }

    public Vec3i getSize(Rotation rotation) {
        switch (rotation) {
            case COUNTERCLOCKWISE_90: 
            case CLOCKWISE_90: {
                return new Vec3i(this.size.getZ(), this.size.getY(), this.size.getX());
            }
        }
        return this.size;
    }

    public static BlockPos transform(BlockPos targetPos, Mirror mirror, Rotation rotation, BlockPos offset) {
        int x = targetPos.getX();
        int y = targetPos.getY();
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
            }
        }
        int x1 = offset.getX();
        int z1 = offset.getZ();
        switch (rotation) {
            case COUNTERCLOCKWISE_90: {
                return new BlockPos(x1 - z1 + z, y, x1 + z1 - x);
            }
            case CLOCKWISE_90: {
                return new BlockPos(x1 + z1 - z, y, z1 - x1 + x);
            }
            case CLOCKWISE_180: {
                return new BlockPos(x1 + x1 - x, y, z1 + z1 - z);
            }
        }
        return flag ? new BlockPos(x, y, z) : targetPos;
    }

    public static Vec3 transform(Vec3 target, Mirror mirror, Rotation rotation, BlockPos centerOffset) {
        double d = target.x;
        double d1 = target.y;
        double d2 = target.z;
        boolean flag = true;
        switch (mirror) {
            case LEFT_RIGHT: {
                d2 = 1.0 - d2;
                break;
            }
            case FRONT_BACK: {
                d = 1.0 - d;
                break;
            }
            default: {
                flag = false;
            }
        }
        int x = centerOffset.getX();
        int z = centerOffset.getZ();
        switch (rotation) {
            case COUNTERCLOCKWISE_90: {
                return new Vec3((double)(x - z) + d2, d1, (double)(x + z + 1) - d);
            }
            case CLOCKWISE_90: {
                return new Vec3((double)(x + z + 1) - d2, d1, (double)(z - x) + d);
            }
            case CLOCKWISE_180: {
                return new Vec3((double)(x + x + 1) - d, d1, (double)(z + z + 1) - d2);
            }
        }
        return flag ? new Vec3(d, d1, d2) : target;
    }

    public BlockPos getZeroPositionWithTransform(BlockPos targetPos, Mirror mirror, Rotation rotation) {
        return StructureTemplate.getZeroPositionWithTransform(targetPos, mirror, rotation, this.getSize().getX(), this.getSize().getZ());
    }

    public static BlockPos getZeroPositionWithTransform(BlockPos pos, Mirror mirror, Rotation rotation, int sizeX, int sizeZ) {
        int i = mirror == Mirror.FRONT_BACK ? --sizeX : 0;
        int i1 = mirror == Mirror.LEFT_RIGHT ? --sizeZ : 0;
        BlockPos blockPos = pos;
        switch (rotation) {
            case COUNTERCLOCKWISE_90: {
                blockPos = pos.offset(i1, 0, sizeX - i);
                break;
            }
            case CLOCKWISE_90: {
                blockPos = pos.offset(sizeZ - i1, 0, i);
                break;
            }
            case CLOCKWISE_180: {
                blockPos = pos.offset(sizeX - i, 0, sizeZ - i1);
                break;
            }
            case NONE: {
                blockPos = pos.offset(i, 0, i1);
            }
        }
        return blockPos;
    }

    public BoundingBox getBoundingBox(StructurePlaceSettings settings, BlockPos startPos) {
        return this.getBoundingBox(startPos, settings.getRotation(), settings.getRotationPivot(), settings.getMirror());
    }

    public BoundingBox getBoundingBox(BlockPos startPos, Rotation rotation, BlockPos pivotPos, Mirror mirror) {
        return StructureTemplate.getBoundingBox(startPos, rotation, pivotPos, mirror, this.size);
    }

    @VisibleForTesting
    protected static BoundingBox getBoundingBox(BlockPos startPos, Rotation rotation, BlockPos pivotPos, Mirror mirror, Vec3i size) {
        Vec3i vec3i = size.offset(-1, -1, -1);
        BlockPos blockPos = StructureTemplate.transform(BlockPos.ZERO, mirror, rotation, pivotPos);
        BlockPos blockPos1 = StructureTemplate.transform(BlockPos.ZERO.offset(vec3i), mirror, rotation, pivotPos);
        return BoundingBox.fromCorners(blockPos, blockPos1).move(startPos);
    }

    public CompoundTag save(CompoundTag tag) {
        if (this.palettes.isEmpty()) {
            tag.put(BLOCKS_TAG, new ListTag());
            tag.put(PALETTE_TAG, new ListTag());
        } else {
            ArrayList<SimplePalette> list = Lists.newArrayList();
            SimplePalette simplePalette = new SimplePalette();
            list.add(simplePalette);
            for (int i = 1; i < this.palettes.size(); ++i) {
                list.add(new SimplePalette());
            }
            ListTag listTag = new ListTag();
            List<StructureBlockInfo> list1 = this.palettes.get(0).blocks();
            for (int i1 = 0; i1 < list1.size(); ++i1) {
                StructureBlockInfo structureBlockInfo = list1.get(i1);
                CompoundTag compoundTag = new CompoundTag();
                compoundTag.put("pos", this.newIntegerList(structureBlockInfo.pos.getX(), structureBlockInfo.pos.getY(), structureBlockInfo.pos.getZ()));
                int i2 = simplePalette.idFor(structureBlockInfo.state);
                compoundTag.putInt(BLOCK_TAG_STATE, i2);
                if (structureBlockInfo.nbt != null) {
                    compoundTag.put("nbt", structureBlockInfo.nbt);
                }
                listTag.add(compoundTag);
                for (int i3 = 1; i3 < this.palettes.size(); ++i3) {
                    SimplePalette simplePalette1 = (SimplePalette)list.get(i3);
                    simplePalette1.addMapping(this.palettes.get((int)i3).blocks().get((int)i1).state, i2);
                }
            }
            tag.put(BLOCKS_TAG, listTag);
            if (list.size() == 1) {
                listTag1 = new ListTag();
                for (BlockState blockState : simplePalette) {
                    listTag1.add(NbtUtils.writeBlockState(blockState));
                }
                tag.put(PALETTE_TAG, listTag1);
            } else {
                listTag1 = new ListTag();
                for (SimplePalette simplePalette2 : list) {
                    ListTag listTag2 = new ListTag();
                    for (BlockState blockState1 : simplePalette2) {
                        listTag2.add(NbtUtils.writeBlockState(blockState1));
                    }
                    listTag1.add(listTag2);
                }
                tag.put(PALETTE_LIST_TAG, listTag1);
            }
        }
        ListTag listTag3 = new ListTag();
        for (StructureEntityInfo structureEntityInfo : this.entityInfoList) {
            CompoundTag compoundTag1 = new CompoundTag();
            compoundTag1.put("pos", this.newDoubleList(structureEntityInfo.pos.x, structureEntityInfo.pos.y, structureEntityInfo.pos.z));
            compoundTag1.put(ENTITY_TAG_BLOCKPOS, this.newIntegerList(structureEntityInfo.blockPos.getX(), structureEntityInfo.blockPos.getY(), structureEntityInfo.blockPos.getZ()));
            if (structureEntityInfo.nbt != null) {
                compoundTag1.put("nbt", structureEntityInfo.nbt);
            }
            listTag3.add(compoundTag1);
        }
        tag.put(ENTITIES_TAG, listTag3);
        tag.put(SIZE_TAG, this.newIntegerList(this.size.getX(), this.size.getY(), this.size.getZ()));
        if (!this.persistentDataContainer.isEmpty()) {
            tag.put("BukkitValues", this.persistentDataContainer.toTagCompound());
        }
        return NbtUtils.addCurrentDataVersion(tag);
    }

    public void load(HolderGetter<Block> blockGetter, CompoundTag tag) {
        this.palettes.clear();
        this.entityInfoList.clear();
        ListTag listOrEmpty = tag.getListOrEmpty(SIZE_TAG);
        this.size = new Vec3i(listOrEmpty.getIntOr(0, 0), listOrEmpty.getIntOr(1, 0), listOrEmpty.getIntOr(2, 0));
        ListTag listOrEmpty1 = tag.getListOrEmpty(BLOCKS_TAG);
        Optional<ListTag> list = tag.getList(PALETTE_LIST_TAG);
        if (list.isPresent()) {
            for (int i = 0; i < list.get().size(); ++i) {
                this.loadPalette(blockGetter, list.get().getListOrEmpty(i), listOrEmpty1);
            }
        } else {
            this.loadPalette(blockGetter, tag.getListOrEmpty(PALETTE_TAG), listOrEmpty1);
        }
        tag.getListOrEmpty(ENTITIES_TAG).compoundStream().forEach(compoundTag -> {
            ListTag listOrEmpty2 = compoundTag.getListOrEmpty("pos");
            Vec3 vec3 = new Vec3(listOrEmpty2.getDoubleOr(0, 0.0), listOrEmpty2.getDoubleOr(1, 0.0), listOrEmpty2.getDoubleOr(2, 0.0));
            ListTag listOrEmpty3 = compoundTag.getListOrEmpty(ENTITY_TAG_BLOCKPOS);
            BlockPos blockPos = new BlockPos(listOrEmpty3.getIntOr(0, 0), listOrEmpty3.getIntOr(1, 0), listOrEmpty3.getIntOr(2, 0));
            compoundTag.getCompound("nbt").ifPresent(compoundTag1 -> this.entityInfoList.add(new StructureEntityInfo(vec3, blockPos, (CompoundTag)compoundTag1)));
        });
        Tag tag2 = tag.get("BukkitValues");
        if (tag2 instanceof CompoundTag) {
            CompoundTag compoundTag2 = (CompoundTag)tag2;
            this.persistentDataContainer.putAll(compoundTag2);
        }
    }

    private void loadPalette(HolderGetter<Block> blockGetter, ListTag paletteTag, ListTag blocksTag) {
        SimplePalette simplePalette = new SimplePalette();
        for (int i = 0; i < paletteTag.size(); ++i) {
            simplePalette.addMapping(NbtUtils.readBlockState(blockGetter, paletteTag.getCompoundOrEmpty(i)), i);
        }
        ArrayList<StructureBlockInfo> list = Lists.newArrayList();
        ArrayList<StructureBlockInfo> list1 = Lists.newArrayList();
        ArrayList<StructureBlockInfo> list2 = Lists.newArrayList();
        blocksTag.compoundStream().forEach(compoundTag -> {
            ListTag listOrEmpty = compoundTag.getListOrEmpty("pos");
            BlockPos blockPos = new BlockPos(listOrEmpty.getIntOr(0, 0), listOrEmpty.getIntOr(1, 0), listOrEmpty.getIntOr(2, 0));
            BlockState blockState = simplePalette.stateFor(compoundTag.getIntOr(BLOCK_TAG_STATE, 0));
            CompoundTag compoundTag1 = compoundTag.getCompound("nbt").orElse(null);
            StructureBlockInfo structureBlockInfo = new StructureBlockInfo(blockPos, blockState, compoundTag1);
            StructureTemplate.addToLists(structureBlockInfo, list, list1, list2);
        });
        List<StructureBlockInfo> list3 = StructureTemplate.buildInfoList(list, list1, list2);
        this.palettes.add(new Palette(list3));
    }

    private ListTag newIntegerList(int ... values) {
        ListTag listTag = new ListTag();
        for (int i : values) {
            listTag.add(IntTag.valueOf(i));
        }
        return listTag;
    }

    private ListTag newDoubleList(double ... values) {
        ListTag listTag = new ListTag();
        for (double d : values) {
            listTag.add(DoubleTag.valueOf(d));
        }
        return listTag;
    }

    public static JigsawBlockEntity.JointType getJointType(CompoundTag tag, BlockState state) {
        return tag.read("joint", JigsawBlockEntity.JointType.CODEC).orElseGet(() -> StructureTemplate.getDefaultJointType(state));
    }

    public static JigsawBlockEntity.JointType getDefaultJointType(BlockState state) {
        return JigsawBlock.getFrontFacing(state).getAxis().isHorizontal() ? JigsawBlockEntity.JointType.ALIGNED : JigsawBlockEntity.JointType.ROLLABLE;
    }

    public record StructureBlockInfo(BlockPos pos, BlockState state, @Nullable CompoundTag nbt) {
        private static transient /* synthetic */ String ITEHLUFtey = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        public String toString() {
            return String.format(Locale.ROOT, "<StructureBlockInfo | %s | %s | %s>", this.pos, this.state, this.nbt);
        }
    }

    public static final class Palette {
        private final List<StructureBlockInfo> blocks;
        private final Map<Block, List<StructureBlockInfo>> cache = Maps.newConcurrentMap();
        private @Nullable List<JigsawBlockInfo> cachedJigsaws;
        private static transient /* synthetic */ String pvTiJZlobs = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        Palette(List<StructureBlockInfo> blocks) {
            this.blocks = blocks;
        }

        public List<JigsawBlockInfo> jigsaws() {
            if (this.cachedJigsaws == null) {
                this.cachedJigsaws = this.blocks(Blocks.JIGSAW).stream().map(JigsawBlockInfo::of).toList();
            }
            return this.cachedJigsaws;
        }

        public List<StructureBlockInfo> blocks() {
            return this.blocks;
        }

        public List<StructureBlockInfo> blocks(Block block) {
            return this.cache.computeIfAbsent(block, block1 -> this.blocks.stream().filter(structureBlockInfo -> structureBlockInfo.state.is((Block)block1)).collect(Collectors.toList()));
        }
    }

    public static class StructureEntityInfo {
        public final Vec3 pos;
        public final BlockPos blockPos;
        public final CompoundTag nbt;
        private static transient /* synthetic */ String vhtCptduFZ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public StructureEntityInfo(Vec3 pos, BlockPos blockPos, CompoundTag nbt) {
            this.pos = pos;
            this.blockPos = blockPos;
            this.nbt = nbt;
        }
    }

    public record JigsawBlockInfo(StructureBlockInfo info, JigsawBlockEntity.JointType jointType, Identifier name, ResourceKey<StructureTemplatePool> pool, Identifier target, int placementPriority, int selectionPriority) {
        private static transient /* synthetic */ String BwJxsiELiZ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public static JigsawBlockInfo of(StructureBlockInfo structureBlockInfo) {
            CompoundTag compoundTag = Objects.requireNonNull(structureBlockInfo.nbt(), () -> String.valueOf(structureBlockInfo) + " nbt was null");
            return new JigsawBlockInfo(structureBlockInfo, StructureTemplate.getJointType(compoundTag, structureBlockInfo.state()), compoundTag.read("name", Identifier.CODEC).orElse(JigsawBlockEntity.EMPTY_ID), compoundTag.read("pool", JigsawBlockEntity.POOL_CODEC).orElse(Pools.EMPTY), compoundTag.read("target", Identifier.CODEC).orElse(JigsawBlockEntity.EMPTY_ID), compoundTag.getIntOr("placement_priority", 0), compoundTag.getIntOr("selection_priority", 0));
        }

        @Override
        public String toString() {
            return String.format(Locale.ROOT, "<JigsawBlockInfo | %s | %s | name: %s | pool: %s | target: %s | placement: %d | selection: %d | %s>", this.info.pos, this.info.state, this.name, this.pool.identifier(), this.target, this.placementPriority, this.selectionPriority, this.info.nbt);
        }

        public JigsawBlockInfo withInfo(StructureBlockInfo info) {
            return new JigsawBlockInfo(info, this.jointType, this.name, this.pool, this.target, this.placementPriority, this.selectionPriority);
        }
    }

    static class SimplePalette
    implements Iterable<BlockState> {
        public static final BlockState DEFAULT_BLOCK_STATE = Blocks.AIR.defaultBlockState();
        private final IdMapper<BlockState> ids = new IdMapper(16);
        private int lastId;
        private static transient /* synthetic */ String ZlYuaNUQUS = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        SimplePalette() {
        }

        public int idFor(BlockState state) {
            int id = this.ids.getId(state);
            if (id == -1) {
                id = this.lastId++;
                this.ids.addMapping(state, id);
            }
            return id;
        }

        public @Nullable BlockState stateFor(int id) {
            BlockState blockState = this.ids.byId(id);
            return blockState == null ? DEFAULT_BLOCK_STATE : blockState;
        }

        @Override
        public Iterator<BlockState> iterator() {
            return this.ids.iterator();
        }

        public void addMapping(BlockState state, int id) {
            this.ids.addMapping(state, id);
        }
    }
}

