// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure;

import net.minecraft.world.level.block.state.StateHolder;
import com.mojang.logging.LogUtils;
import com.google.common.collect.ImmutableSet;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Stream;
import org.bukkit.craftbukkit.block.CraftDispenser;
import net.minecraft.world.level.block.DispenserBlock;
import org.bukkit.craftbukkit.CraftLootTable;
import org.bukkit.craftbukkit.block.CraftChest;
import java.util.Iterator;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.resources.ResourceKey;
import org.bukkit.craftbukkit.block.CraftBlockStates;
import net.minecraft.world.level.block.Blocks;
import org.bukkit.craftbukkit.block.CraftCreatureSpawner;
import org.bukkit.entity.EntityType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.util.ProblemReporter;
import org.bukkit.craftbukkit.block.CraftBlockState;
import org.bukkit.craftbukkit.block.CraftBlockEntityState;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.material.FluidState;
import org.bukkit.craftbukkit.util.TransformerGeneratorAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.core.Vec3i;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.util.RandomSource;
import net.minecraft.nbt.CompoundTag;
import org.slf4j.Logger;
import net.minecraft.world.level.block.Block;
import java.util.Set;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

public abstract class StructurePiece
{
    protected static final BlockState CAVE_AIR;
    protected BoundingBox boundingBox;
    private Direction orientation;
    private Mirror mirror;
    private Rotation rotation;
    protected int genDepth;
    private final StructurePieceType type;
    public static final Set<Block> SHAPE_CHECK_BLOCKS;
    private static final Logger LOGGER;
    
    protected StructurePiece(final StructurePieceType type, final int genDepth, final BoundingBox boundingBox) {
        this.type = type;
        this.genDepth = genDepth;
        this.boundingBox = boundingBox;
    }
    
    public StructurePiece(final StructurePieceType type, final CompoundTag tag) {
        this(type, tag.getIntOr("GD", 0), tag.read("BB", BoundingBox.CODEC).orElseThrow());
        final int intOr = tag.getIntOr("O", 0);
        this.setOrientation((intOr == -1) ? null : Direction.from2DDataValue(intOr));
    }
    
    protected static BoundingBox makeBoundingBox(final int x, final int y, final int z, final Direction direction, final int offsetX, final int offsetY, final int offsetZ) {
        return (direction.getAxis() == Direction.Axis.Z) ? new BoundingBox(x, y, z, x + offsetX - 1, y + offsetY - 1, z + offsetZ - 1) : new BoundingBox(x, y, z, x + offsetZ - 1, y + offsetY - 1, z + offsetX - 1);
    }
    
    protected static Direction getRandomHorizontalDirection(final RandomSource random) {
        return Direction.Plane.HORIZONTAL.getRandomDirection(random);
    }
    
    public final CompoundTag createTag(final StructurePieceSerializationContext context) {
        final CompoundTag compoundTag = new CompoundTag();
        compoundTag.putString("id", BuiltInRegistries.STRUCTURE_PIECE.getKey(this.getType()).toString());
        compoundTag.store("BB", BoundingBox.CODEC, this.boundingBox);
        final Direction orientation = this.getOrientation();
        compoundTag.putInt("O", (orientation == null) ? -1 : orientation.get2DDataValue());
        compoundTag.putInt("GD", this.genDepth);
        this.addAdditionalSaveData(context, compoundTag);
        return compoundTag;
    }
    
    protected abstract void addAdditionalSaveData(final StructurePieceSerializationContext p0, final CompoundTag p1);
    
    public void addChildren(final StructurePiece piece, final StructurePieceAccessor pieces, final RandomSource random) {
    }
    
    public abstract void postProcess(final WorldGenLevel p0, final StructureManager p1, final ChunkGenerator p2, final RandomSource p3, final BoundingBox p4, final ChunkPos p5, final BlockPos p6);
    
    public BoundingBox getBoundingBox() {
        return this.boundingBox;
    }
    
    public int getGenDepth() {
        return this.genDepth;
    }
    
    public void setGenDepth(final int genDepth) {
        this.genDepth = genDepth;
    }
    
    public boolean isCloseToChunk(final ChunkPos chunkPos, final int distance) {
        final int minBlockX = chunkPos.getMinBlockX();
        final int minBlockZ = chunkPos.getMinBlockZ();
        return this.boundingBox.intersects(minBlockX - distance, minBlockZ - distance, minBlockX + 15 + distance, minBlockZ + 15 + distance);
    }
    
    public BlockPos getLocatorPosition() {
        return new BlockPos(this.boundingBox.getCenter());
    }
    
    protected BlockPos.MutableBlockPos getWorldPos(final int x, final int y, final int z) {
        return new BlockPos.MutableBlockPos(this.getWorldX(x, z), this.getWorldY(y), this.getWorldZ(x, z));
    }
    
    protected int getWorldX(final int x, final int z) {
        final Direction orientation = this.getOrientation();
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
            default: {
                return x;
            }
        }
    }
    
    protected int getWorldY(final int y) {
        return (this.getOrientation() == null) ? y : (y + this.boundingBox.minY());
    }
    
    protected int getWorldZ(final int x, final int z) {
        final Direction orientation = this.getOrientation();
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
            default: {
                return z;
            }
        }
    }
    
    protected void placeBlock(final WorldGenLevel level, BlockState state, final int x, final int y, final int z, final BoundingBox boundingBox) {
        final BlockPos worldPos = this.getWorldPos(x, y, z);
        if (boundingBox.isInside(worldPos) && this.canBeReplaced(level, x, y, z, boundingBox)) {
            if (this.mirror != Mirror.NONE) {
                state = state.mirror(this.mirror);
            }
            if (this.rotation != Rotation.NONE) {
                state = state.rotate(this.rotation);
            }
            level.setBlock(worldPos, state, 2);
            if (level instanceof final TransformerGeneratorAccess transformerAccess) {
                if (transformerAccess.canTransformBlocks()) {
                    return;
                }
            }
            final FluidState fluidState = level.getFluidState(worldPos);
            if (!fluidState.isEmpty()) {
                level.scheduleTick(worldPos, fluidState.getType(), 0);
            }
            if (StructurePiece.SHAPE_CHECK_BLOCKS.contains(state.getBlock())) {
                level.getChunk(worldPos).markPosForPostprocessing(worldPos);
            }
        }
    }
    
    protected boolean placeCraftBlockEntity(final ServerLevelAccessor levelAccessor, final BlockPos pos, final CraftBlockEntityState<?> craftBlockEntityState, @Block.UpdateFlags final int flags) {
        if (levelAccessor instanceof final TransformerGeneratorAccess transformerAccess) {
            if (transformerAccess.canTransformBlocks()) {
                return transformerAccess.setCraftBlock(pos, craftBlockEntityState, flags);
            }
        }
        final boolean result = levelAccessor.setBlock(pos, craftBlockEntityState.getHandle(), flags);
        final BlockEntity blockEntity = levelAccessor.getBlockEntity(pos);
        if (blockEntity != null) {
            try (final ProblemReporter.ScopedCollector problemReporter = new ProblemReporter.ScopedCollector(() -> "StructurePieceTranformers@" + pos.toShortString(), StructurePiece.LOGGER)) {
                blockEntity.loadWithComponents(TagValueInput.create(problemReporter, levelAccessor.registryAccess(), craftBlockEntityState.getSnapshotNBT()));
            }
        }
        return result;
    }
    
    protected void placeCraftSpawner(final ServerLevelAccessor levelAccessor, final BlockPos pos, final EntityType entityType, @Block.UpdateFlags final int flags) {
        final CraftCreatureSpawner spawner = (CraftCreatureSpawner)CraftBlockStates.getBlockState(levelAccessor, pos, Blocks.SPAWNER.defaultBlockState(), null);
        spawner.setSpawnedType(entityType);
        this.placeCraftBlockEntity(levelAccessor, pos, spawner, flags);
    }
    
    protected void setCraftLootTable(final ServerLevelAccessor levelAccessor, final BlockPos pos, final RandomSource randomSource, final ResourceKey<LootTable> lootTable) {
        final BlockEntity blockEntity = levelAccessor.getBlockEntity(pos);
        if (blockEntity instanceof final RandomizableContainerBlockEntity lootContainerBlockEntity) {
            lootContainerBlockEntity.setLootTable(lootTable, randomSource.nextLong());
            if (levelAccessor instanceof final TransformerGeneratorAccess transformerAccess) {
                if (transformerAccess.canTransformBlocks()) {
                    transformerAccess.setCraftBlock(pos, (CraftBlockState)CraftBlockStates.getBlockState(levelAccessor, pos, blockEntity.getBlockState(), lootContainerBlockEntity.saveWithFullMetadata(levelAccessor.registryAccess())), 3);
                }
            }
        }
    }
    
    protected boolean canBeReplaced(final LevelReader level, final int x, final int y, final int z, final BoundingBox box) {
        return true;
    }
    
    protected BlockState getBlock(final BlockGetter level, final int x, final int y, final int z, final BoundingBox box) {
        final BlockPos worldPos = this.getWorldPos(x, y, z);
        return box.isInside(worldPos) ? level.getBlockState(worldPos) : Blocks.AIR.defaultBlockState();
    }
    
    protected boolean isInterior(final LevelReader level, final int x, final int y, final int z, final BoundingBox box) {
        final BlockPos worldPos = this.getWorldPos(x, y + 1, z);
        return box.isInside(worldPos) && worldPos.getY() < level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, worldPos.getX(), worldPos.getZ());
    }
    
    protected void generateAirBox(final WorldGenLevel level, final BoundingBox box, final int minX, final int minY, final int minZ, final int maxX, final int maxY, final int maxZ) {
        for (int i = minY; i <= maxY; ++i) {
            for (int i2 = minX; i2 <= maxX; ++i2) {
                for (int i3 = minZ; i3 <= maxZ; ++i3) {
                    this.placeBlock(level, Blocks.AIR.defaultBlockState(), i2, i, i3, box);
                }
            }
        }
    }
    
    protected void generateBox(final WorldGenLevel level, final BoundingBox box, final int xMin, final int yMin, final int zMin, final int xMax, final int yMax, final int zMax, final BlockState boundaryBlockState, final BlockState insideBlockState, final boolean existingOnly) {
        for (int i = yMin; i <= yMax; ++i) {
            for (int i2 = xMin; i2 <= xMax; ++i2) {
                for (int i3 = zMin; i3 <= zMax; ++i3) {
                    if (!existingOnly || !this.getBlock(level, i2, i, i3, box).isAir()) {
                        if (i != yMin && i != yMax && i2 != xMin && i2 != xMax && i3 != zMin && i3 != zMax) {
                            this.placeBlock(level, insideBlockState, i2, i, i3, box);
                        }
                        else {
                            this.placeBlock(level, boundaryBlockState, i2, i, i3, box);
                        }
                    }
                }
            }
        }
    }
    
    protected void generateBox(final WorldGenLevel level, final BoundingBox boundingBox, final BoundingBox box, final BlockState boundaryBlockState, final BlockState insideBlockState, final boolean existingOnly) {
        this.generateBox(level, boundingBox, box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ(), boundaryBlockState, insideBlockState, existingOnly);
    }
    
    protected void generateBox(final WorldGenLevel level, final BoundingBox box, final int minX, final int minY, final int minZ, final int maxX, final int maxY, final int maxZ, final boolean alwaysReplace, final RandomSource random, final BlockSelector blockSelector) {
        for (int i = minY; i <= maxY; ++i) {
            for (int i2 = minX; i2 <= maxX; ++i2) {
                for (int i3 = minZ; i3 <= maxZ; ++i3) {
                    if (!alwaysReplace || !this.getBlock(level, i2, i, i3, box).isAir()) {
                        blockSelector.next(random, i2, i, i3, i == minY || i == maxY || i2 == minX || i2 == maxX || i3 == minZ || i3 == maxZ);
                        this.placeBlock(level, blockSelector.getNext(), i2, i, i3, box);
                    }
                }
            }
        }
    }
    
    protected void generateBox(final WorldGenLevel level, final BoundingBox boundingBox, final BoundingBox box, final boolean alwaysReplace, final RandomSource random, final BlockSelector blockSelector) {
        this.generateBox(level, boundingBox, box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ(), alwaysReplace, random, blockSelector);
    }
    
    protected void generateMaybeBox(final WorldGenLevel level, final BoundingBox box, final RandomSource random, final float chance, final int x1, final int y1, final int z1, final int x2, final int y2, final int z2, final BlockState edgeState, final BlockState state, final boolean requireNonAir, final boolean requireSkylight) {
        for (int i = y1; i <= y2; ++i) {
            for (int i2 = x1; i2 <= x2; ++i2) {
                for (int i3 = z1; i3 <= z2; ++i3) {
                    if (random.nextFloat() <= chance && (!requireNonAir || !this.getBlock(level, i2, i, i3, box).isAir()) && (!requireSkylight || this.isInterior(level, i2, i, i3, box))) {
                        if (i != y1 && i != y2 && i2 != x1 && i2 != x2 && i3 != z1 && i3 != z2) {
                            this.placeBlock(level, state, i2, i, i3, box);
                        }
                        else {
                            this.placeBlock(level, edgeState, i2, i, i3, box);
                        }
                    }
                }
            }
        }
    }
    
    protected void maybeGenerateBlock(final WorldGenLevel level, final BoundingBox box, final RandomSource random, final float chance, final int x, final int y, final int z, final BlockState state) {
        if (random.nextFloat() < chance) {
            this.placeBlock(level, state, x, y, z, box);
        }
    }
    
    protected void generateUpperHalfSphere(final WorldGenLevel level, final BoundingBox box, final int minX, final int minY, final int minZ, final int maxX, final int maxY, final int maxZ, final BlockState state, final boolean excludeAir) {
        final float f = (float)(maxX - minX + 1);
        final float f2 = (float)(maxY - minY + 1);
        final float f3 = (float)(maxZ - minZ + 1);
        final float f4 = minX + f / 2.0f;
        final float f5 = minZ + f3 / 2.0f;
        for (int i = minY; i <= maxY; ++i) {
            final float f6 = (i - minY) / f2;
            for (int i2 = minX; i2 <= maxX; ++i2) {
                final float f7 = (i2 - f4) / (f * 0.5f);
                for (int i3 = minZ; i3 <= maxZ; ++i3) {
                    final float f8 = (i3 - f5) / (f3 * 0.5f);
                    if (!excludeAir || !this.getBlock(level, i2, i, i3, box).isAir()) {
                        final float f9 = f7 * f7 + f6 * f6 + f8 * f8;
                        if (f9 <= 1.05f) {
                            this.placeBlock(level, state, i2, i, i3, box);
                        }
                    }
                }
            }
        }
    }
    
    protected void fillColumnDown(final WorldGenLevel level, final BlockState state, final int x, final int y, final int z, final BoundingBox box) {
        final BlockPos.MutableBlockPos worldPos = this.getWorldPos(x, y, z);
        if (box.isInside(worldPos)) {
            while (this.isReplaceableByStructures(level.getBlockState(worldPos)) && worldPos.getY() > level.getMinY() + 1) {
                level.setBlock(worldPos, state, 2);
                worldPos.move(Direction.DOWN);
            }
        }
    }
    
    protected boolean isReplaceableByStructures(final BlockState state) {
        return state.isAir() || state.liquid() || state.is(Blocks.GLOW_LICHEN) || state.is(Blocks.SEAGRASS) || state.is(Blocks.TALL_SEAGRASS);
    }
    
    protected boolean createChest(final WorldGenLevel level, final BoundingBox box, final RandomSource random, final int x, final int y, final int z, final ResourceKey<LootTable> lootTable) {
        return this.createChest(level, box, random, this.getWorldPos(x, y, z), lootTable, null);
    }
    
    public static BlockState reorient(final BlockGetter level, final BlockPos pos, final BlockState state) {
        Direction direction = null;
        for (final Direction direction2 : Direction.Plane.HORIZONTAL) {
            final BlockPos blockPos = pos.relative(direction2);
            final BlockState blockState = level.getBlockState(blockPos);
            if (blockState.is(Blocks.CHEST)) {
                return state;
            }
            if (!blockState.isSolidRender()) {
                continue;
            }
            if (direction != null) {
                direction = null;
                break;
            }
            direction = direction2;
        }
        if (direction != null) {
            return ((StateHolder<O, BlockState>)state).setValue(HorizontalDirectionalBlock.FACING, direction.getOpposite());
        }
        Direction direction3 = state.getValue(HorizontalDirectionalBlock.FACING);
        BlockPos blockPos2 = pos.relative(direction3);
        if (level.getBlockState(blockPos2).isSolidRender()) {
            direction3 = direction3.getOpposite();
            blockPos2 = pos.relative(direction3);
        }
        if (level.getBlockState(blockPos2).isSolidRender()) {
            direction3 = direction3.getClockWise();
            blockPos2 = pos.relative(direction3);
        }
        if (level.getBlockState(blockPos2).isSolidRender()) {
            direction3 = direction3.getOpposite();
            blockPos2 = pos.relative(direction3);
        }
        return ((StateHolder<O, BlockState>)state).setValue(HorizontalDirectionalBlock.FACING, direction3);
    }
    
    protected boolean createChest(final ServerLevelAccessor level, final BoundingBox box, final RandomSource random, final BlockPos pos, final ResourceKey<LootTable> lootTable, BlockState state) {
        if (box.isInside(pos) && !level.getBlockState(pos).is(Blocks.CHEST)) {
            if (state == null) {
                state = reorient(level, pos, Blocks.CHEST.defaultBlockState());
            }
            final CraftChest chestState = (CraftChest)CraftBlockStates.getBlockState(level, pos, state, null);
            chestState.setLootTable(CraftLootTable.minecraftToBukkit(lootTable));
            chestState.setSeed(random.nextLong());
            this.placeCraftBlockEntity(level, pos, chestState, 2);
            return true;
        }
        return false;
    }
    
    protected boolean createDispenser(final WorldGenLevel level, final BoundingBox box, final RandomSource random, final int x, final int y, final int z, final Direction facing, final ResourceKey<LootTable> lootTable) {
        final BlockPos worldPos = this.getWorldPos(x, y, z);
        if (!box.isInside(worldPos) || level.getBlockState(worldPos).is(Blocks.DISPENSER)) {
            return false;
        }
        if (!this.canBeReplaced(level, x, y, z, this.boundingBox)) {
            return true;
        }
        BlockState dispenserBlockState = ((StateHolder<O, BlockState>)Blocks.DISPENSER.defaultBlockState()).setValue(DispenserBlock.FACING, facing);
        if (this.mirror != Mirror.NONE) {
            dispenserBlockState = dispenserBlockState.mirror(this.mirror);
        }
        if (this.rotation != Rotation.NONE) {
            dispenserBlockState = dispenserBlockState.rotate(this.rotation);
        }
        final CraftDispenser dispenserState = (CraftDispenser)CraftBlockStates.getBlockState(level, worldPos, dispenserBlockState, null);
        dispenserState.setLootTable(CraftLootTable.minecraftToBukkit(lootTable));
        dispenserState.setSeed(random.nextLong());
        this.placeCraftBlockEntity(level, worldPos, dispenserState, 2);
        return true;
    }
    
    public void move(final int x, final int y, final int z) {
        this.boundingBox.move(x, y, z);
    }
    
    public static BoundingBox createBoundingBox(final Stream<StructurePiece> pieces) {
        final Stream<Object> map = pieces.map((Function<? super StructurePiece, ?>)StructurePiece::getBoundingBox);
        Objects.requireNonNull(map);
        return BoundingBox.encapsulatingBoxes((Iterable<BoundingBox>)map::iterator).orElseThrow(() -> new IllegalStateException("Unable to calculate boundingbox without pieces"));
    }
    
    public static StructurePiece findCollisionPiece(final List<StructurePiece> pieces, final BoundingBox boundingBox) {
        for (final StructurePiece structurePiece : pieces) {
            if (structurePiece.getBoundingBox().intersects(boundingBox)) {
                return structurePiece;
            }
        }
        return null;
    }
    
    public Direction getOrientation() {
        return this.orientation;
    }
    
    public void setOrientation(final Direction orientation) {
        this.orientation = orientation;
        if (orientation == null) {
            this.rotation = Rotation.NONE;
            this.mirror = Mirror.NONE;
        }
        else {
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
                    break;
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
    
    static {
        CAVE_AIR = Blocks.CAVE_AIR.defaultBlockState();
        SHAPE_CHECK_BLOCKS = ImmutableSet.builder().add(Blocks.NETHER_BRICK_FENCE).add(Blocks.TORCH).add(Blocks.WALL_TORCH).add(Blocks.OAK_FENCE).add(Blocks.SPRUCE_FENCE).add(Blocks.DARK_OAK_FENCE).add(Blocks.PALE_OAK_FENCE).add(Blocks.ACACIA_FENCE).add(Blocks.BIRCH_FENCE).add(Blocks.JUNGLE_FENCE).add(Blocks.LADDER).add(Blocks.IRON_BARS).build();
        LOGGER = LogUtils.getLogger();
    }
    
    public abstract static class BlockSelector
    {
        protected BlockState next;
        
        public BlockSelector() {
            this.next = Blocks.AIR.defaultBlockState();
        }
        
        public abstract void next(final RandomSource p0, final int p1, final int p2, final int p3, final boolean p4);
        
        public BlockState getNext() {
            return this.next;
        }
    }
}
