/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.structure;

import com.google.common.collect.ImmutableSet;
import com.mojang.logging.LogUtils;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePieceAccessor;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.loot.LootTable;
import org.bukkit.craftbukkit.CraftLootTable;
import org.bukkit.craftbukkit.block.CraftBlockEntityState;
import org.bukkit.craftbukkit.block.CraftBlockState;
import org.bukkit.craftbukkit.block.CraftBlockStates;
import org.bukkit.craftbukkit.block.CraftChest;
import org.bukkit.craftbukkit.block.CraftCreatureSpawner;
import org.bukkit.craftbukkit.block.CraftDispenser;
import org.bukkit.craftbukkit.util.TransformerGeneratorAccess;
import org.bukkit.entity.EntityType;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

public abstract class StructurePiece {
    protected static final BlockState CAVE_AIR = Blocks.CAVE_AIR.defaultBlockState();
    protected BoundingBox boundingBox;
    private @Nullable Direction orientation;
    private Mirror mirror;
    private Rotation rotation;
    protected int genDepth;
    private final StructurePieceType type;
    public static final Set<Block> SHAPE_CHECK_BLOCKS = ((ImmutableSet.Builder)((ImmutableSet.Builder)((ImmutableSet.Builder)((ImmutableSet.Builder)((ImmutableSet.Builder)((ImmutableSet.Builder)((ImmutableSet.Builder)((ImmutableSet.Builder)((ImmutableSet.Builder)((ImmutableSet.Builder)((ImmutableSet.Builder)((ImmutableSet.Builder)ImmutableSet.builder().add(Blocks.NETHER_BRICK_FENCE)).add(Blocks.TORCH)).add(Blocks.WALL_TORCH)).add(Blocks.OAK_FENCE)).add(Blocks.SPRUCE_FENCE)).add(Blocks.DARK_OAK_FENCE)).add(Blocks.PALE_OAK_FENCE)).add(Blocks.ACACIA_FENCE)).add(Blocks.BIRCH_FENCE)).add(Blocks.JUNGLE_FENCE)).add(Blocks.LADDER)).add(Blocks.IRON_BARS)).build();
    private static final Logger LOGGER = LogUtils.getLogger();

    protected StructurePiece(StructurePieceType type, int genDepth, BoundingBox boundingBox) {
        this.type = type;
        this.genDepth = genDepth;
        this.boundingBox = boundingBox;
    }

    public StructurePiece(StructurePieceType type, CompoundTag tag) {
        this(type, tag.getIntOr("GD", 0), tag.read("BB", BoundingBox.CODEC).orElseThrow());
        int intOr = tag.getIntOr("O", 0);
        this.setOrientation(intOr == -1 ? null : Direction.from2DDataValue(intOr));
    }

    protected static BoundingBox makeBoundingBox(int x, int y, int z, Direction direction, int offsetX, int offsetY, int offsetZ) {
        return direction.getAxis() == Direction.Axis.Z ? new BoundingBox(x, y, z, x + offsetX - 1, y + offsetY - 1, z + offsetZ - 1) : new BoundingBox(x, y, z, x + offsetZ - 1, y + offsetY - 1, z + offsetX - 1);
    }

    protected static Direction getRandomHorizontalDirection(RandomSource random) {
        return Direction.Plane.HORIZONTAL.getRandomDirection(random);
    }

    public final CompoundTag createTag(StructurePieceSerializationContext context) {
        CompoundTag compoundTag = new CompoundTag();
        compoundTag.putString("id", BuiltInRegistries.STRUCTURE_PIECE.getKey(this.getType()).toString());
        compoundTag.store("BB", BoundingBox.CODEC, this.boundingBox);
        Direction orientation = this.getOrientation();
        compoundTag.putInt("O", orientation == null ? -1 : orientation.get2DDataValue());
        compoundTag.putInt("GD", this.genDepth);
        this.addAdditionalSaveData(context, compoundTag);
        return compoundTag;
    }

    protected abstract void addAdditionalSaveData(StructurePieceSerializationContext var1, CompoundTag var2);

    public void addChildren(StructurePiece piece, StructurePieceAccessor pieces, RandomSource random) {
    }

    public abstract void postProcess(WorldGenLevel var1, StructureManager var2, ChunkGenerator var3, RandomSource var4, BoundingBox var5, ChunkPos var6, BlockPos var7);

    public BoundingBox getBoundingBox() {
        return this.boundingBox;
    }

    public int getGenDepth() {
        return this.genDepth;
    }

    public void setGenDepth(int genDepth) {
        this.genDepth = genDepth;
    }

    public boolean isCloseToChunk(ChunkPos chunkPos, int distance) {
        int minBlockX = chunkPos.getMinBlockX();
        int minBlockZ = chunkPos.getMinBlockZ();
        return this.boundingBox.intersects(minBlockX - distance, minBlockZ - distance, minBlockX + 15 + distance, minBlockZ + 15 + distance);
    }

    public BlockPos getLocatorPosition() {
        return new BlockPos(this.boundingBox.getCenter());
    }

    protected BlockPos.MutableBlockPos getWorldPos(int x, int y, int z) {
        return new BlockPos.MutableBlockPos(this.getWorldX(x, z), this.getWorldY(y), this.getWorldZ(x, z));
    }

    protected int getWorldX(int x, int z) {
        Direction orientation = this.getOrientation();
        if (orientation == null) {
            return x;
        }
        switch (orientation) {
            case NORTH: 
            case SOUTH: {
                return this.boundingBox.minX() + x;
            }
            case WEST: {
                return this.boundingBox.maxX() - z;
            }
            case EAST: {
                return this.boundingBox.minX() + z;
            }
        }
        return x;
    }

    protected int getWorldY(int y) {
        return this.getOrientation() == null ? y : y + this.boundingBox.minY();
    }

    protected int getWorldZ(int x, int z) {
        Direction orientation = this.getOrientation();
        if (orientation == null) {
            return z;
        }
        switch (orientation) {
            case NORTH: {
                return this.boundingBox.maxZ() - z;
            }
            case SOUTH: {
                return this.boundingBox.minZ() + z;
            }
            case WEST: 
            case EAST: {
                return this.boundingBox.minZ() + x;
            }
        }
        return z;
    }

    protected void placeBlock(WorldGenLevel level, BlockState state, int x, int y, int z, BoundingBox boundingBox) {
        BlockPos.MutableBlockPos worldPos = this.getWorldPos(x, y, z);
        if (boundingBox.isInside(worldPos) && this.canBeReplaced(level, x, y, z, boundingBox)) {
            TransformerGeneratorAccess transformerAccess;
            if (this.mirror != Mirror.NONE) {
                state = state.mirror(this.mirror);
            }
            if (this.rotation != Rotation.NONE) {
                state = state.rotate(this.rotation);
            }
            level.setBlock(worldPos, state, 2);
            if (level instanceof TransformerGeneratorAccess && (transformerAccess = (TransformerGeneratorAccess)level).canTransformBlocks()) {
                return;
            }
            FluidState fluidState = level.getFluidState(worldPos);
            if (!fluidState.isEmpty()) {
                level.scheduleTick((BlockPos)worldPos, fluidState.getType(), 0);
            }
            if (SHAPE_CHECK_BLOCKS.contains(state.getBlock())) {
                level.getChunk(worldPos).markPosForPostprocessing(worldPos);
            }
        }
    }

    protected boolean placeCraftBlockEntity(ServerLevelAccessor levelAccessor, BlockPos pos, CraftBlockEntityState<?> craftBlockEntityState, @Block.UpdateFlags int flags) {
        TransformerGeneratorAccess transformerAccess;
        if (levelAccessor instanceof TransformerGeneratorAccess && (transformerAccess = (TransformerGeneratorAccess)levelAccessor).canTransformBlocks()) {
            return transformerAccess.setCraftBlock(pos, craftBlockEntityState, flags);
        }
        boolean result = levelAccessor.setBlock(pos, craftBlockEntityState.getHandle(), flags);
        BlockEntity blockEntity = levelAccessor.getBlockEntity(pos);
        if (blockEntity != null) {
            try (ProblemReporter.ScopedCollector problemReporter = new ProblemReporter.ScopedCollector(() -> "StructurePieceTranformers@" + pos.toShortString(), LOGGER);){
                blockEntity.loadWithComponents(TagValueInput.create((ProblemReporter)problemReporter, (HolderLookup.Provider)levelAccessor.registryAccess(), craftBlockEntityState.getSnapshotNBT()));
            }
        }
        return result;
    }

    protected void placeCraftSpawner(ServerLevelAccessor levelAccessor, BlockPos pos, EntityType entityType, @Block.UpdateFlags int flags) {
        CraftCreatureSpawner spawner = (CraftCreatureSpawner)CraftBlockStates.getBlockState((LevelReader)levelAccessor, pos, Blocks.SPAWNER.defaultBlockState(), null);
        spawner.setSpawnedType(entityType);
        this.placeCraftBlockEntity(levelAccessor, pos, spawner, flags);
    }

    protected void setCraftLootTable(ServerLevelAccessor levelAccessor, BlockPos pos, RandomSource randomSource, ResourceKey<LootTable> lootTable) {
        BlockEntity blockEntity = levelAccessor.getBlockEntity(pos);
        if (blockEntity instanceof RandomizableContainerBlockEntity) {
            TransformerGeneratorAccess transformerAccess;
            RandomizableContainerBlockEntity lootContainerBlockEntity = (RandomizableContainerBlockEntity)blockEntity;
            lootContainerBlockEntity.setLootTable(lootTable, randomSource.nextLong());
            if (levelAccessor instanceof TransformerGeneratorAccess && (transformerAccess = (TransformerGeneratorAccess)levelAccessor).canTransformBlocks()) {
                transformerAccess.setCraftBlock(pos, (CraftBlockState)CraftBlockStates.getBlockState((LevelReader)levelAccessor, pos, blockEntity.getBlockState(), lootContainerBlockEntity.saveWithFullMetadata(levelAccessor.registryAccess())), 3);
            }
        }
    }

    protected boolean canBeReplaced(LevelReader level, int x, int y, int z, BoundingBox box) {
        return true;
    }

    protected BlockState getBlock(BlockGetter level, int x, int y, int z, BoundingBox box) {
        BlockPos.MutableBlockPos worldPos = this.getWorldPos(x, y, z);
        return !box.isInside(worldPos) ? Blocks.AIR.defaultBlockState() : level.getBlockState(worldPos);
    }

    protected boolean isInterior(LevelReader level, int x, int y, int z, BoundingBox box) {
        BlockPos.MutableBlockPos worldPos = this.getWorldPos(x, y + 1, z);
        return box.isInside(worldPos) && worldPos.getY() < level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, worldPos.getX(), worldPos.getZ());
    }

    protected void generateAirBox(WorldGenLevel level, BoundingBox box, int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
        for (int i = minY; i <= maxY; ++i) {
            for (int i1 = minX; i1 <= maxX; ++i1) {
                for (int i2 = minZ; i2 <= maxZ; ++i2) {
                    this.placeBlock(level, Blocks.AIR.defaultBlockState(), i1, i, i2, box);
                }
            }
        }
    }

    protected void generateBox(WorldGenLevel level, BoundingBox box, int xMin, int yMin, int zMin, int xMax, int yMax, int zMax, BlockState boundaryBlockState, BlockState insideBlockState, boolean existingOnly) {
        for (int i = yMin; i <= yMax; ++i) {
            for (int i1 = xMin; i1 <= xMax; ++i1) {
                for (int i2 = zMin; i2 <= zMax; ++i2) {
                    if (existingOnly && this.getBlock(level, i1, i, i2, box).isAir()) continue;
                    if (i != yMin && i != yMax && i1 != xMin && i1 != xMax && i2 != zMin && i2 != zMax) {
                        this.placeBlock(level, insideBlockState, i1, i, i2, box);
                        continue;
                    }
                    this.placeBlock(level, boundaryBlockState, i1, i, i2, box);
                }
            }
        }
    }

    protected void generateBox(WorldGenLevel level, BoundingBox boundingBox, BoundingBox box, BlockState boundaryBlockState, BlockState insideBlockState, boolean existingOnly) {
        this.generateBox(level, boundingBox, box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ(), boundaryBlockState, insideBlockState, existingOnly);
    }

    protected void generateBox(WorldGenLevel level, BoundingBox box, int minX, int minY, int minZ, int maxX, int maxY, int maxZ, boolean alwaysReplace, RandomSource random, BlockSelector blockSelector) {
        for (int i = minY; i <= maxY; ++i) {
            for (int i1 = minX; i1 <= maxX; ++i1) {
                for (int i2 = minZ; i2 <= maxZ; ++i2) {
                    if (alwaysReplace && this.getBlock(level, i1, i, i2, box).isAir()) continue;
                    blockSelector.next(random, i1, i, i2, i == minY || i == maxY || i1 == minX || i1 == maxX || i2 == minZ || i2 == maxZ);
                    this.placeBlock(level, blockSelector.getNext(), i1, i, i2, box);
                }
            }
        }
    }

    protected void generateBox(WorldGenLevel level, BoundingBox boundingBox, BoundingBox box, boolean alwaysReplace, RandomSource random, BlockSelector blockSelector) {
        this.generateBox(level, boundingBox, box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ(), alwaysReplace, random, blockSelector);
    }

    protected void generateMaybeBox(WorldGenLevel level, BoundingBox box, RandomSource random, float chance, int x1, int y1, int z1, int x2, int y2, int z2, BlockState edgeState, BlockState state, boolean requireNonAir, boolean requireSkylight) {
        for (int i = y1; i <= y2; ++i) {
            for (int i1 = x1; i1 <= x2; ++i1) {
                for (int i2 = z1; i2 <= z2; ++i2) {
                    if (random.nextFloat() > chance || requireNonAir && this.getBlock(level, i1, i, i2, box).isAir() || requireSkylight && !this.isInterior(level, i1, i, i2, box)) continue;
                    if (i != y1 && i != y2 && i1 != x1 && i1 != x2 && i2 != z1 && i2 != z2) {
                        this.placeBlock(level, state, i1, i, i2, box);
                        continue;
                    }
                    this.placeBlock(level, edgeState, i1, i, i2, box);
                }
            }
        }
    }

    protected void maybeGenerateBlock(WorldGenLevel level, BoundingBox box, RandomSource random, float chance, int x, int y, int z, BlockState state) {
        if (random.nextFloat() < chance) {
            this.placeBlock(level, state, x, y, z, box);
        }
    }

    protected void generateUpperHalfSphere(WorldGenLevel level, BoundingBox box, int minX, int minY, int minZ, int maxX, int maxY, int maxZ, BlockState state, boolean excludeAir) {
        float f = maxX - minX + 1;
        float f1 = maxY - minY + 1;
        float f2 = maxZ - minZ + 1;
        float f3 = (float)minX + f / 2.0f;
        float f4 = (float)minZ + f2 / 2.0f;
        for (int i = minY; i <= maxY; ++i) {
            float f5 = (float)(i - minY) / f1;
            for (int i1 = minX; i1 <= maxX; ++i1) {
                float f6 = ((float)i1 - f3) / (f * 0.5f);
                for (int i2 = minZ; i2 <= maxZ; ++i2) {
                    float f8;
                    float f7 = ((float)i2 - f4) / (f2 * 0.5f);
                    if (excludeAir && this.getBlock(level, i1, i, i2, box).isAir() || !((f8 = f6 * f6 + f5 * f5 + f7 * f7) <= 1.05f)) continue;
                    this.placeBlock(level, state, i1, i, i2, box);
                }
            }
        }
    }

    protected void fillColumnDown(WorldGenLevel level, BlockState state, int x, int y, int z, BoundingBox box) {
        BlockPos.MutableBlockPos worldPos = this.getWorldPos(x, y, z);
        if (box.isInside(worldPos)) {
            while (this.isReplaceableByStructures(level.getBlockState(worldPos)) && worldPos.getY() > level.getMinY() + 1) {
                level.setBlock(worldPos, state, 2);
                worldPos.move(Direction.DOWN);
            }
        }
    }

    protected boolean isReplaceableByStructures(BlockState state) {
        return state.isAir() || state.liquid() || state.is(Blocks.GLOW_LICHEN) || state.is(Blocks.SEAGRASS) || state.is(Blocks.TALL_SEAGRASS);
    }

    protected boolean createChest(WorldGenLevel level, BoundingBox box, RandomSource random, int x, int y, int z, ResourceKey<LootTable> lootTable) {
        return this.createChest(level, box, random, this.getWorldPos(x, y, z), lootTable, null);
    }

    public static BlockState reorient(BlockGetter level, BlockPos pos, BlockState state) {
        Direction direction = null;
        for (Direction direction1 : Direction.Plane.HORIZONTAL) {
            BlockPos blockPos = pos.relative(direction1);
            BlockState blockState = level.getBlockState(blockPos);
            if (blockState.is(Blocks.CHEST)) {
                return state;
            }
            if (!blockState.isSolidRender()) continue;
            if (direction != null) {
                direction = null;
                break;
            }
            direction = direction1;
        }
        if (direction != null) {
            return (BlockState)state.setValue(HorizontalDirectionalBlock.FACING, direction.getOpposite());
        }
        Direction direction2 = state.getValue(HorizontalDirectionalBlock.FACING);
        BlockPos blockPos1 = pos.relative(direction2);
        if (level.getBlockState(blockPos1).isSolidRender()) {
            direction2 = direction2.getOpposite();
            blockPos1 = pos.relative(direction2);
        }
        if (level.getBlockState(blockPos1).isSolidRender()) {
            direction2 = direction2.getClockWise();
            blockPos1 = pos.relative(direction2);
        }
        if (level.getBlockState(blockPos1).isSolidRender()) {
            direction2 = direction2.getOpposite();
            blockPos1 = pos.relative(direction2);
        }
        return (BlockState)state.setValue(HorizontalDirectionalBlock.FACING, direction2);
    }

    protected boolean createChest(ServerLevelAccessor level, BoundingBox box, RandomSource random, BlockPos pos, ResourceKey<LootTable> lootTable, @Nullable BlockState state) {
        if (box.isInside(pos) && !level.getBlockState(pos).is(Blocks.CHEST)) {
            if (state == null) {
                state = StructurePiece.reorient(level, pos, Blocks.CHEST.defaultBlockState());
            }
            CraftChest chestState = (CraftChest)CraftBlockStates.getBlockState((LevelReader)level, pos, state, null);
            chestState.setLootTable(CraftLootTable.minecraftToBukkit(lootTable));
            chestState.setSeed(random.nextLong());
            this.placeCraftBlockEntity(level, pos, chestState, 2);
            return true;
        }
        return false;
    }

    protected boolean createDispenser(WorldGenLevel level, BoundingBox box, RandomSource random, int x, int y, int z, Direction facing, ResourceKey<LootTable> lootTable) {
        BlockPos.MutableBlockPos worldPos = this.getWorldPos(x, y, z);
        if (box.isInside(worldPos) && !level.getBlockState(worldPos).is(Blocks.DISPENSER)) {
            if (!this.canBeReplaced(level, x, y, z, this.boundingBox)) {
                return true;
            }
            BlockState dispenserBlockState = (BlockState)Blocks.DISPENSER.defaultBlockState().setValue(DispenserBlock.FACING, facing);
            if (this.mirror != Mirror.NONE) {
                dispenserBlockState = dispenserBlockState.mirror(this.mirror);
            }
            if (this.rotation != Rotation.NONE) {
                dispenserBlockState = dispenserBlockState.rotate(this.rotation);
            }
            CraftDispenser dispenserState = (CraftDispenser)CraftBlockStates.getBlockState((LevelReader)level, (BlockPos)worldPos, dispenserBlockState, null);
            dispenserState.setLootTable(CraftLootTable.minecraftToBukkit(lootTable));
            dispenserState.setSeed(random.nextLong());
            this.placeCraftBlockEntity(level, worldPos, dispenserState, 2);
            return true;
        }
        return false;
    }

    public void move(int x, int y, int z) {
        this.boundingBox.move(x, y, z);
    }

    public static BoundingBox createBoundingBox(Stream<StructurePiece> pieces) {
        return BoundingBox.encapsulatingBoxes(pieces.map(StructurePiece::getBoundingBox)::iterator).orElseThrow(() -> new IllegalStateException("Unable to calculate boundingbox without pieces"));
    }

    public static @Nullable StructurePiece findCollisionPiece(List<StructurePiece> pieces, BoundingBox boundingBox) {
        for (StructurePiece structurePiece : pieces) {
            if (!structurePiece.getBoundingBox().intersects(boundingBox)) continue;
            return structurePiece;
        }
        return null;
    }

    public @Nullable Direction getOrientation() {
        return this.orientation;
    }

    public void setOrientation(@Nullable Direction orientation) {
        this.orientation = orientation;
        if (orientation == null) {
            this.rotation = Rotation.NONE;
            this.mirror = Mirror.NONE;
        } else {
            switch (orientation) {
                case SOUTH: {
                    this.mirror = Mirror.LEFT_RIGHT;
                    this.rotation = Rotation.NONE;
                    break;
                }
                case WEST: {
                    this.mirror = Mirror.LEFT_RIGHT;
                    this.rotation = Rotation.CLOCKWISE_90;
                    break;
                }
                case EAST: {
                    this.mirror = Mirror.NONE;
                    this.rotation = Rotation.CLOCKWISE_90;
                    break;
                }
                default: {
                    this.mirror = Mirror.NONE;
                    this.rotation = Rotation.NONE;
                }
            }
        }
    }

    public Rotation getRotation() {
        return this.rotation;
    }

    public Mirror getMirror() {
        return this.mirror;
    }

    public StructurePieceType getType() {
        return this.type;
    }

    public static abstract class BlockSelector {
        protected BlockState next = Blocks.AIR.defaultBlockState();

        public abstract void next(RandomSource var1, int var2, int var3, int var4, boolean var5);

        public BlockState getNext() {
            return this.next;
        }
    }
}

