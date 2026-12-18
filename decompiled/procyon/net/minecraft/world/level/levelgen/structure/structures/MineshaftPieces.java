// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.structures;

import net.minecraft.world.level.block.state.StateHolder;
import java.util.Iterator;
import java.util.Collection;
import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.StructureManager;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.minecart.MinecartChest;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.block.RailBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.structure.StructurePieceAccessor;

public class MineshaftPieces
{
    private static final int DEFAULT_SHAFT_WIDTH = 3;
    private static final int DEFAULT_SHAFT_HEIGHT = 3;
    private static final int DEFAULT_SHAFT_LENGTH = 5;
    private static final int MAX_PILLAR_HEIGHT = 20;
    private static final int MAX_CHAIN_HEIGHT = 50;
    private static final int MAX_DEPTH = 8;
    public static final int MAGIC_START_Y = 50;
    
    private static MineShaftPiece createRandomShaftPiece(final StructurePieceAccessor pieces, final RandomSource random, final int x, final int y, final int z, final Direction orientation, final int genDepth, final MineshaftStructure.Type type) {
        final int randomInt = random.nextInt(100);
        if (randomInt >= 80) {
            final BoundingBox boundingBox = MineShaftCrossing.findCrossing(pieces, random, x, y, z, orientation);
            if (boundingBox != null) {
                return new MineShaftCrossing(genDepth, boundingBox, orientation, type);
            }
        }
        else if (randomInt >= 70) {
            final BoundingBox boundingBox = MineShaftStairs.findStairs(pieces, random, x, y, z, orientation);
            if (boundingBox != null) {
                return new MineShaftStairs(genDepth, boundingBox, orientation, type);
            }
        }
        else {
            final BoundingBox boundingBox = MineShaftCorridor.findCorridorSize(pieces, random, x, y, z, orientation);
            if (boundingBox != null) {
                return new MineShaftCorridor(genDepth, random, boundingBox, orientation, type);
            }
        }
        return null;
    }
    
    static MineShaftPiece generateAndAddPiece(final StructurePiece piece, final StructurePieceAccessor pieces, final RandomSource random, final int x, final int y, final int z, final Direction direction, final int genDepth) {
        if (genDepth > 8) {
            return null;
        }
        if (Math.abs(x - piece.getBoundingBox().minX()) <= 80 && Math.abs(z - piece.getBoundingBox().minZ()) <= 80) {
            final MineshaftStructure.Type type = ((MineShaftPiece)piece).type;
            final MineShaftPiece mineShaftPiece = createRandomShaftPiece(pieces, random, x, y, z, direction, genDepth + 1, type);
            if (mineShaftPiece != null) {
                pieces.addPiece(mineShaftPiece);
                mineShaftPiece.addChildren(piece, pieces, random);
            }
            return mineShaftPiece;
        }
        return null;
    }
    
    public static class MineShaftCorridor extends MineShaftPiece
    {
        private final boolean hasRails;
        private final boolean spiderCorridor;
        private boolean hasPlacedSpider;
        private final int numSections;
        
        public MineShaftCorridor(final CompoundTag tag) {
            super(StructurePieceType.MINE_SHAFT_CORRIDOR, tag);
            this.hasRails = tag.getBooleanOr("hr", false);
            this.spiderCorridor = tag.getBooleanOr("sc", false);
            this.hasPlacedSpider = tag.getBooleanOr("hps", false);
            this.numSections = tag.getIntOr("Num", 0);
        }
        
        @Override
        protected void addAdditionalSaveData(final StructurePieceSerializationContext context, final CompoundTag tag) {
            super.addAdditionalSaveData(context, tag);
            tag.putBoolean("hr", this.hasRails);
            tag.putBoolean("sc", this.spiderCorridor);
            tag.putBoolean("hps", this.hasPlacedSpider);
            tag.putInt("Num", this.numSections);
        }
        
        public MineShaftCorridor(final int genDepth, final RandomSource random, final BoundingBox boundingBox, final Direction orientation, final MineshaftStructure.Type type) {
            super(StructurePieceType.MINE_SHAFT_CORRIDOR, genDepth, type, boundingBox);
            this.setOrientation(orientation);
            this.hasRails = (random.nextInt(3) == 0);
            this.spiderCorridor = (!this.hasRails && random.nextInt(23) == 0);
            if (this.getOrientation().getAxis() == Direction.Axis.Z) {
                this.numSections = boundingBox.getZSpan() / 5;
            }
            else {
                this.numSections = boundingBox.getXSpan() / 5;
            }
        }
        
        public static BoundingBox findCorridorSize(final StructurePieceAccessor pieces, final RandomSource random, final int x, final int y, final int z, final Direction direction) {
            for (int i = random.nextInt(3) + 2; i > 0; --i) {
                final int i2 = i * 5;
                final BoundingBox boundingBox = switch (direction) {
                    default -> new BoundingBox(0, 0, -(i2 - 1), 2, 2, 0);
                    case SOUTH -> new BoundingBox(0, 0, 0, 2, 2, i2 - 1);
                    case WEST -> new BoundingBox(-(i2 - 1), 0, 0, 0, 2, 2);
                    case EAST -> new BoundingBox(0, 0, 0, i2 - 1, 2, 2);
                };
                boundingBox.move(x, y, z);
                if (pieces.findCollisionPiece(boundingBox) == null) {
                    return boundingBox;
                }
            }
            return null;
        }
        
        @Override
        public void addChildren(final StructurePiece piece, final StructurePieceAccessor pieces, final RandomSource random) {
            final int genDepth = this.getGenDepth();
            final int randomInt = random.nextInt(4);
            final Direction orientation = this.getOrientation();
            if (orientation != null) {
                switch (orientation) {
                    default: {
                        if (randomInt <= 1) {
                            MineshaftPieces.generateAndAddPiece(piece, pieces, random, super.boundingBox.minX(), super.boundingBox.minY() - 1 + random.nextInt(3), super.boundingBox.minZ() - 1, orientation, genDepth);
                            break;
                        }
                        if (randomInt == 2) {
                            MineshaftPieces.generateAndAddPiece(piece, pieces, random, super.boundingBox.minX() - 1, super.boundingBox.minY() - 1 + random.nextInt(3), super.boundingBox.minZ(), Direction.WEST, genDepth);
                            break;
                        }
                        MineshaftPieces.generateAndAddPiece(piece, pieces, random, super.boundingBox.maxX() + 1, super.boundingBox.minY() - 1 + random.nextInt(3), super.boundingBox.minZ(), Direction.EAST, genDepth);
                        break;
                    }
                    case SOUTH: {
                        if (randomInt <= 1) {
                            MineshaftPieces.generateAndAddPiece(piece, pieces, random, super.boundingBox.minX(), super.boundingBox.minY() - 1 + random.nextInt(3), super.boundingBox.maxZ() + 1, orientation, genDepth);
                            break;
                        }
                        if (randomInt == 2) {
                            MineshaftPieces.generateAndAddPiece(piece, pieces, random, super.boundingBox.minX() - 1, super.boundingBox.minY() - 1 + random.nextInt(3), super.boundingBox.maxZ() - 3, Direction.WEST, genDepth);
                            break;
                        }
                        MineshaftPieces.generateAndAddPiece(piece, pieces, random, super.boundingBox.maxX() + 1, super.boundingBox.minY() - 1 + random.nextInt(3), super.boundingBox.maxZ() - 3, Direction.EAST, genDepth);
                        break;
                    }
                    case WEST: {
                        if (randomInt <= 1) {
                            MineshaftPieces.generateAndAddPiece(piece, pieces, random, super.boundingBox.minX() - 1, super.boundingBox.minY() - 1 + random.nextInt(3), super.boundingBox.minZ(), orientation, genDepth);
                            break;
                        }
                        if (randomInt == 2) {
                            MineshaftPieces.generateAndAddPiece(piece, pieces, random, super.boundingBox.minX(), super.boundingBox.minY() - 1 + random.nextInt(3), super.boundingBox.minZ() - 1, Direction.NORTH, genDepth);
                            break;
                        }
                        MineshaftPieces.generateAndAddPiece(piece, pieces, random, super.boundingBox.minX(), super.boundingBox.minY() - 1 + random.nextInt(3), super.boundingBox.maxZ() + 1, Direction.SOUTH, genDepth);
                        break;
                    }
                    case EAST: {
                        if (randomInt <= 1) {
                            MineshaftPieces.generateAndAddPiece(piece, pieces, random, super.boundingBox.maxX() + 1, super.boundingBox.minY() - 1 + random.nextInt(3), super.boundingBox.minZ(), orientation, genDepth);
                            break;
                        }
                        if (randomInt == 2) {
                            MineshaftPieces.generateAndAddPiece(piece, pieces, random, super.boundingBox.maxX() - 3, super.boundingBox.minY() - 1 + random.nextInt(3), super.boundingBox.minZ() - 1, Direction.NORTH, genDepth);
                            break;
                        }
                        MineshaftPieces.generateAndAddPiece(piece, pieces, random, super.boundingBox.maxX() - 3, super.boundingBox.minY() - 1 + random.nextInt(3), super.boundingBox.maxZ() + 1, Direction.SOUTH, genDepth);
                        break;
                    }
                }
            }
            if (genDepth < 8) {
                if (orientation != Direction.NORTH && orientation != Direction.SOUTH) {
                    for (int i = super.boundingBox.minX() + 3; i + 3 <= super.boundingBox.maxX(); i += 5) {
                        final int randomInt2 = random.nextInt(5);
                        if (randomInt2 == 0) {
                            MineshaftPieces.generateAndAddPiece(piece, pieces, random, i, super.boundingBox.minY(), super.boundingBox.minZ() - 1, Direction.NORTH, genDepth + 1);
                        }
                        else if (randomInt2 == 1) {
                            MineshaftPieces.generateAndAddPiece(piece, pieces, random, i, super.boundingBox.minY(), super.boundingBox.maxZ() + 1, Direction.SOUTH, genDepth + 1);
                        }
                    }
                }
                else {
                    for (int ix = super.boundingBox.minZ() + 3; ix + 3 <= super.boundingBox.maxZ(); ix += 5) {
                        final int randomInt2 = random.nextInt(5);
                        if (randomInt2 == 0) {
                            MineshaftPieces.generateAndAddPiece(piece, pieces, random, super.boundingBox.minX() - 1, super.boundingBox.minY(), ix, Direction.WEST, genDepth + 1);
                        }
                        else if (randomInt2 == 1) {
                            MineshaftPieces.generateAndAddPiece(piece, pieces, random, super.boundingBox.maxX() + 1, super.boundingBox.minY(), ix, Direction.EAST, genDepth + 1);
                        }
                    }
                }
            }
        }
        
        @Override
        protected boolean createChest(final WorldGenLevel level, final BoundingBox box, final RandomSource random, final int x, final int y, final int z, final ResourceKey<LootTable> lootTable) {
            final BlockPos worldPos = this.getWorldPos(x, y, z);
            if (box.isInside(worldPos) && level.getBlockState(worldPos).isAir() && !level.getBlockState(worldPos.below()).isAir()) {
                final BlockState blockState = ((StateHolder<O, BlockState>)Blocks.RAIL.defaultBlockState()).setValue(RailBlock.SHAPE, random.nextBoolean() ? RailShape.NORTH_SOUTH : RailShape.EAST_WEST);
                this.placeBlock(level, blockState, x, y, z, box);
                final MinecartChest minecartChest = EntityType.CHEST_MINECART.create(level.getLevel(), EntitySpawnReason.CHUNK_GENERATION);
                if (minecartChest != null) {
                    minecartChest.setInitialPos(worldPos.getX() + 0.5, worldPos.getY() + 0.5, worldPos.getZ() + 0.5);
                    minecartChest.setLootTable(lootTable, random.nextLong());
                    level.addFreshEntity(minecartChest);
                }
                return true;
            }
            return false;
        }
        
        @Override
        public void postProcess(final WorldGenLevel level, final StructureManager structureManager, final ChunkGenerator generator, final RandomSource random, final BoundingBox box, final ChunkPos chunkPos, final BlockPos pos) {
            if (!this.isInInvalidLocation(level, box)) {
                final int i = 0;
                final int i2 = 2;
                final int i3 = 0;
                final int i4 = 2;
                final int i5 = this.numSections * 5 - 1;
                final BlockState planksState = super.type.getPlanksState();
                this.generateBox(level, box, 0, 0, 0, 2, 1, i5, StructurePiece.CAVE_AIR, StructurePiece.CAVE_AIR, false);
                this.generateMaybeBox(level, box, random, 0.8f, 0, 2, 0, 2, 2, i5, StructurePiece.CAVE_AIR, StructurePiece.CAVE_AIR, false, false);
                if (this.spiderCorridor) {
                    this.generateMaybeBox(level, box, random, 0.6f, 0, 0, 0, 2, 1, i5, Blocks.COBWEB.defaultBlockState(), StructurePiece.CAVE_AIR, false, true);
                }
                for (int i6 = 0; i6 < this.numSections; ++i6) {
                    final int i7 = 2 + i6 * 5;
                    this.placeSupport(level, box, 0, 0, i7, 2, 2, random);
                    this.maybePlaceCobWeb(level, box, random, 0.1f, 0, 2, i7 - 1);
                    this.maybePlaceCobWeb(level, box, random, 0.1f, 2, 2, i7 - 1);
                    this.maybePlaceCobWeb(level, box, random, 0.1f, 0, 2, i7 + 1);
                    this.maybePlaceCobWeb(level, box, random, 0.1f, 2, 2, i7 + 1);
                    this.maybePlaceCobWeb(level, box, random, 0.05f, 0, 2, i7 - 2);
                    this.maybePlaceCobWeb(level, box, random, 0.05f, 2, 2, i7 - 2);
                    this.maybePlaceCobWeb(level, box, random, 0.05f, 0, 2, i7 + 2);
                    this.maybePlaceCobWeb(level, box, random, 0.05f, 2, 2, i7 + 2);
                    if (random.nextInt(100) == 0) {
                        this.createChest(level, box, random, 2, 0, i7 - 1, BuiltInLootTables.ABANDONED_MINESHAFT);
                    }
                    if (random.nextInt(100) == 0) {
                        this.createChest(level, box, random, 0, 0, i7 + 1, BuiltInLootTables.ABANDONED_MINESHAFT);
                    }
                    if (this.spiderCorridor && !this.hasPlacedSpider) {
                        final int i8 = 1;
                        final int i9 = i7 - 1 + random.nextInt(3);
                        final BlockPos worldPos = this.getWorldPos(1, 0, i9);
                        if (box.isInside(worldPos) && this.isInterior(level, 1, 0, i9, box)) {
                            this.hasPlacedSpider = true;
                            this.placeCraftSpawner(level, worldPos, org.bukkit.entity.EntityType.CAVE_SPIDER, 2);
                        }
                    }
                }
                for (int i6 = 0; i6 <= 2; ++i6) {
                    for (int i6x = 0; i6x <= i5; ++i6x) {
                        this.setPlanksBlock(level, box, planksState, i6, -1, i6x);
                    }
                }
                int i6 = 2;
                this.placeDoubleLowerOrUpperSupport(level, box, 0, -1, 2);
                if (this.numSections > 1) {
                    final int i6x = i5 - 2;
                    this.placeDoubleLowerOrUpperSupport(level, box, 0, -1, i6x);
                }
                if (this.hasRails) {
                    final BlockState blockState = ((StateHolder<O, BlockState>)Blocks.RAIL.defaultBlockState()).setValue(RailBlock.SHAPE, RailShape.NORTH_SOUTH);
                    for (int i8 = 0; i8 <= i5; ++i8) {
                        final BlockState block = this.getBlock(level, 1, -1, i8, box);
                        if (!block.isAir() && block.isSolidRender()) {
                            final float f = this.isInterior(level, 1, 0, i8, box) ? 0.7f : 0.9f;
                            this.maybeGenerateBlock(level, box, random, f, 1, 0, i8, blockState);
                        }
                    }
                }
            }
        }
        
        private void placeDoubleLowerOrUpperSupport(final WorldGenLevel level, final BoundingBox box, final int x, final int y, final int z) {
            final BlockState woodState = super.type.getWoodState();
            final BlockState planksState = super.type.getPlanksState();
            if (this.getBlock(level, x, y, z, box).is(planksState.getBlock())) {
                this.fillPillarDownOrChainUp(level, woodState, x, y, z, box);
            }
            if (this.getBlock(level, x + 2, y, z, box).is(planksState.getBlock())) {
                this.fillPillarDownOrChainUp(level, woodState, x + 2, y, z, box);
            }
        }
        
        @Override
        protected void fillColumnDown(final WorldGenLevel level, final BlockState state, final int x, final int y, final int z, final BoundingBox box) {
            final BlockPos.MutableBlockPos worldPos = this.getWorldPos(x, y, z);
            if (box.isInside(worldPos)) {
                final int y2 = worldPos.getY();
                while (this.isReplaceableByStructures(level.getBlockState(worldPos)) && worldPos.getY() > level.getMinY() + 1) {
                    worldPos.move(Direction.DOWN);
                }
                if (this.canPlaceColumnOnTopOf(level, worldPos, level.getBlockState(worldPos))) {
                    while (worldPos.getY() < y2) {
                        worldPos.move(Direction.UP);
                        level.setBlock(worldPos, state, 2);
                    }
                }
            }
        }
        
        protected void fillPillarDownOrChainUp(final WorldGenLevel level, final BlockState state, final int x, final int y, final int z, final BoundingBox box) {
            final BlockPos.MutableBlockPos worldPos = this.getWorldPos(x, y, z);
            if (box.isInside(worldPos)) {
                final int y2 = worldPos.getY();
                int i = 1;
                boolean flag = true;
                boolean flag2 = true;
                while (flag || flag2) {
                    if (flag) {
                        worldPos.setY(y2 - i);
                        final BlockState blockState = level.getBlockState(worldPos);
                        final boolean flag3 = this.isReplaceableByStructures(blockState) && !blockState.is(Blocks.LAVA);
                        if (!flag3 && this.canPlaceColumnOnTopOf(level, worldPos, blockState)) {
                            fillColumnBetween(level, state, worldPos, y2 - i + 1, y2);
                            return;
                        }
                        flag = (i <= 20 && flag3 && worldPos.getY() > level.getMinY() + 1);
                    }
                    if (flag2) {
                        worldPos.setY(y2 + i);
                        final BlockState blockState = level.getBlockState(worldPos);
                        final boolean flag3 = this.isReplaceableByStructures(blockState);
                        if (!flag3 && this.canHangChainBelow(level, worldPos, blockState)) {
                            level.setBlock(worldPos.setY(y2 + 1), super.type.getFenceState(), 2);
                            fillColumnBetween(level, Blocks.IRON_CHAIN.defaultBlockState(), worldPos, y2 + 2, y2 + i);
                            return;
                        }
                        flag2 = (i <= 50 && flag3 && worldPos.getY() < level.getMaxY());
                    }
                    ++i;
                }
            }
        }
        
        private static void fillColumnBetween(final WorldGenLevel level, final BlockState state, final BlockPos.MutableBlockPos pos, final int minY, final int maxY) {
            for (int i = minY; i < maxY; ++i) {
                level.setBlock(pos.setY(i), state, 2);
            }
        }
        
        private boolean canPlaceColumnOnTopOf(final LevelReader level, final BlockPos pos, final BlockState state) {
            return state.isFaceSturdy(level, pos, Direction.UP);
        }
        
        private boolean canHangChainBelow(final LevelReader level, final BlockPos pos, final BlockState state) {
            return Block.canSupportCenter(level, pos, Direction.DOWN) && !(state.getBlock() instanceof FallingBlock);
        }
        
        private void placeSupport(final WorldGenLevel level, final BoundingBox box, final int minX, final int minY, final int z, final int maxY, final int maxX, final RandomSource random) {
            if (this.isSupportingBox(level, box, minX, maxX, maxY, z)) {
                final BlockState planksState = super.type.getPlanksState();
                final BlockState fenceState = super.type.getFenceState();
                this.generateBox(level, box, minX, minY, z, minX, maxY - 1, z, ((StateHolder<O, BlockState>)fenceState).setValue((Property<Comparable>)CrossCollisionBlock.WEST, true), StructurePiece.CAVE_AIR, false);
                this.generateBox(level, box, maxX, minY, z, maxX, maxY - 1, z, ((StateHolder<O, BlockState>)fenceState).setValue((Property<Comparable>)CrossCollisionBlock.EAST, true), StructurePiece.CAVE_AIR, false);
                if (random.nextInt(4) == 0) {
                    this.generateBox(level, box, minX, maxY, z, minX, maxY, z, planksState, StructurePiece.CAVE_AIR, false);
                    this.generateBox(level, box, maxX, maxY, z, maxX, maxY, z, planksState, StructurePiece.CAVE_AIR, false);
                }
                else {
                    this.generateBox(level, box, minX, maxY, z, maxX, maxY, z, planksState, StructurePiece.CAVE_AIR, false);
                    this.maybeGenerateBlock(level, box, random, 0.05f, minX + 1, maxY, z - 1, ((StateHolder<O, BlockState>)Blocks.WALL_TORCH.defaultBlockState()).setValue(WallTorchBlock.FACING, Direction.SOUTH));
                    this.maybeGenerateBlock(level, box, random, 0.05f, minX + 1, maxY, z + 1, ((StateHolder<O, BlockState>)Blocks.WALL_TORCH.defaultBlockState()).setValue(WallTorchBlock.FACING, Direction.NORTH));
                }
            }
        }
        
        private void maybePlaceCobWeb(final WorldGenLevel level, final BoundingBox box, final RandomSource random, final float chance, final int x, final int y, final int z) {
            if (this.isInterior(level, x, y, z, box) && random.nextFloat() < chance && this.hasSturdyNeighbours(level, box, x, y, z, 2)) {
                this.placeBlock(level, Blocks.COBWEB.defaultBlockState(), x, y, z, box);
            }
        }
        
        private boolean hasSturdyNeighbours(final WorldGenLevel level, final BoundingBox box, final int x, final int y, final int z, final int required) {
            final BlockPos.MutableBlockPos worldPos = this.getWorldPos(x, y, z);
            int i = 0;
            for (final Direction direction : Direction.VALUES) {
                worldPos.move(direction);
                if (box.isInside(worldPos) && level.getBlockState(worldPos).isFaceSturdy(level, worldPos, direction.getOpposite()) && ++i >= required) {
                    return true;
                }
                worldPos.move(direction.getOpposite());
            }
            return false;
        }
    }
    
    public static class MineShaftCrossing extends MineShaftPiece
    {
        private final Direction direction;
        private final boolean isTwoFloored;
        
        public MineShaftCrossing(final CompoundTag tag) {
            super(StructurePieceType.MINE_SHAFT_CROSSING, tag);
            this.isTwoFloored = tag.getBooleanOr("tf", false);
            this.direction = tag.read("D", Direction.LEGACY_ID_CODEC_2D).orElse(Direction.SOUTH);
        }
        
        @Override
        protected void addAdditionalSaveData(final StructurePieceSerializationContext context, final CompoundTag tag) {
            super.addAdditionalSaveData(context, tag);
            tag.putBoolean("tf", this.isTwoFloored);
            tag.store("D", Direction.LEGACY_ID_CODEC_2D, this.direction);
        }
        
        public MineShaftCrossing(final int genDepth, final BoundingBox boundingBox, final Direction direction, final MineshaftStructure.Type type) {
            super(StructurePieceType.MINE_SHAFT_CROSSING, genDepth, type, boundingBox);
            this.direction = direction;
            this.isTwoFloored = (boundingBox.getYSpan() > 3);
        }
        
        public static BoundingBox findCrossing(final StructurePieceAccessor pieces, final RandomSource random, final int x, final int y, final int z, final Direction direction) {
            int i;
            if (random.nextInt(4) == 0) {
                i = 6;
            }
            else {
                i = 2;
            }
            final BoundingBox boundingBox = switch (direction) {
                default -> new BoundingBox(-1, 0, -4, 3, i, 0);
                case SOUTH -> new BoundingBox(-1, 0, 0, 3, i, 4);
                case WEST -> new BoundingBox(-4, 0, -1, 0, i, 3);
                case EAST -> new BoundingBox(0, 0, -1, 4, i, 3);
            };
            boundingBox.move(x, y, z);
            return (pieces.findCollisionPiece(boundingBox) != null) ? null : boundingBox;
        }
        
        @Override
        public void addChildren(final StructurePiece piece, final StructurePieceAccessor pieces, final RandomSource random) {
            final int genDepth = this.getGenDepth();
            switch (this.direction) {
                default: {
                    MineshaftPieces.generateAndAddPiece(piece, pieces, random, super.boundingBox.minX() + 1, super.boundingBox.minY(), super.boundingBox.minZ() - 1, Direction.NORTH, genDepth);
                    MineshaftPieces.generateAndAddPiece(piece, pieces, random, super.boundingBox.minX() - 1, super.boundingBox.minY(), super.boundingBox.minZ() + 1, Direction.WEST, genDepth);
                    MineshaftPieces.generateAndAddPiece(piece, pieces, random, super.boundingBox.maxX() + 1, super.boundingBox.minY(), super.boundingBox.minZ() + 1, Direction.EAST, genDepth);
                    break;
                }
                case SOUTH: {
                    MineshaftPieces.generateAndAddPiece(piece, pieces, random, super.boundingBox.minX() + 1, super.boundingBox.minY(), super.boundingBox.maxZ() + 1, Direction.SOUTH, genDepth);
                    MineshaftPieces.generateAndAddPiece(piece, pieces, random, super.boundingBox.minX() - 1, super.boundingBox.minY(), super.boundingBox.minZ() + 1, Direction.WEST, genDepth);
                    MineshaftPieces.generateAndAddPiece(piece, pieces, random, super.boundingBox.maxX() + 1, super.boundingBox.minY(), super.boundingBox.minZ() + 1, Direction.EAST, genDepth);
                    break;
                }
                case WEST: {
                    MineshaftPieces.generateAndAddPiece(piece, pieces, random, super.boundingBox.minX() + 1, super.boundingBox.minY(), super.boundingBox.minZ() - 1, Direction.NORTH, genDepth);
                    MineshaftPieces.generateAndAddPiece(piece, pieces, random, super.boundingBox.minX() + 1, super.boundingBox.minY(), super.boundingBox.maxZ() + 1, Direction.SOUTH, genDepth);
                    MineshaftPieces.generateAndAddPiece(piece, pieces, random, super.boundingBox.minX() - 1, super.boundingBox.minY(), super.boundingBox.minZ() + 1, Direction.WEST, genDepth);
                    break;
                }
                case EAST: {
                    MineshaftPieces.generateAndAddPiece(piece, pieces, random, super.boundingBox.minX() + 1, super.boundingBox.minY(), super.boundingBox.minZ() - 1, Direction.NORTH, genDepth);
                    MineshaftPieces.generateAndAddPiece(piece, pieces, random, super.boundingBox.minX() + 1, super.boundingBox.minY(), super.boundingBox.maxZ() + 1, Direction.SOUTH, genDepth);
                    MineshaftPieces.generateAndAddPiece(piece, pieces, random, super.boundingBox.maxX() + 1, super.boundingBox.minY(), super.boundingBox.minZ() + 1, Direction.EAST, genDepth);
                    break;
                }
            }
            if (this.isTwoFloored) {
                if (random.nextBoolean()) {
                    MineshaftPieces.generateAndAddPiece(piece, pieces, random, super.boundingBox.minX() + 1, super.boundingBox.minY() + 3 + 1, super.boundingBox.minZ() - 1, Direction.NORTH, genDepth);
                }
                if (random.nextBoolean()) {
                    MineshaftPieces.generateAndAddPiece(piece, pieces, random, super.boundingBox.minX() - 1, super.boundingBox.minY() + 3 + 1, super.boundingBox.minZ() + 1, Direction.WEST, genDepth);
                }
                if (random.nextBoolean()) {
                    MineshaftPieces.generateAndAddPiece(piece, pieces, random, super.boundingBox.maxX() + 1, super.boundingBox.minY() + 3 + 1, super.boundingBox.minZ() + 1, Direction.EAST, genDepth);
                }
                if (random.nextBoolean()) {
                    MineshaftPieces.generateAndAddPiece(piece, pieces, random, super.boundingBox.minX() + 1, super.boundingBox.minY() + 3 + 1, super.boundingBox.maxZ() + 1, Direction.SOUTH, genDepth);
                }
            }
        }
        
        @Override
        public void postProcess(final WorldGenLevel level, final StructureManager structureManager, final ChunkGenerator generator, final RandomSource random, final BoundingBox box, final ChunkPos chunkPos, final BlockPos pos) {
            if (!this.isInInvalidLocation(level, box)) {
                final BlockState planksState = super.type.getPlanksState();
                if (this.isTwoFloored) {
                    this.generateBox(level, box, super.boundingBox.minX() + 1, super.boundingBox.minY(), super.boundingBox.minZ(), super.boundingBox.maxX() - 1, super.boundingBox.minY() + 3 - 1, super.boundingBox.maxZ(), StructurePiece.CAVE_AIR, StructurePiece.CAVE_AIR, false);
                    this.generateBox(level, box, super.boundingBox.minX(), super.boundingBox.minY(), super.boundingBox.minZ() + 1, super.boundingBox.maxX(), super.boundingBox.minY() + 3 - 1, super.boundingBox.maxZ() - 1, StructurePiece.CAVE_AIR, StructurePiece.CAVE_AIR, false);
                    this.generateBox(level, box, super.boundingBox.minX() + 1, super.boundingBox.maxY() - 2, super.boundingBox.minZ(), super.boundingBox.maxX() - 1, super.boundingBox.maxY(), super.boundingBox.maxZ(), StructurePiece.CAVE_AIR, StructurePiece.CAVE_AIR, false);
                    this.generateBox(level, box, super.boundingBox.minX(), super.boundingBox.maxY() - 2, super.boundingBox.minZ() + 1, super.boundingBox.maxX(), super.boundingBox.maxY(), super.boundingBox.maxZ() - 1, StructurePiece.CAVE_AIR, StructurePiece.CAVE_AIR, false);
                    this.generateBox(level, box, super.boundingBox.minX() + 1, super.boundingBox.minY() + 3, super.boundingBox.minZ() + 1, super.boundingBox.maxX() - 1, super.boundingBox.minY() + 3, super.boundingBox.maxZ() - 1, StructurePiece.CAVE_AIR, StructurePiece.CAVE_AIR, false);
                }
                else {
                    this.generateBox(level, box, super.boundingBox.minX() + 1, super.boundingBox.minY(), super.boundingBox.minZ(), super.boundingBox.maxX() - 1, super.boundingBox.maxY(), super.boundingBox.maxZ(), StructurePiece.CAVE_AIR, StructurePiece.CAVE_AIR, false);
                    this.generateBox(level, box, super.boundingBox.minX(), super.boundingBox.minY(), super.boundingBox.minZ() + 1, super.boundingBox.maxX(), super.boundingBox.maxY(), super.boundingBox.maxZ() - 1, StructurePiece.CAVE_AIR, StructurePiece.CAVE_AIR, false);
                }
                this.placeSupportPillar(level, box, super.boundingBox.minX() + 1, super.boundingBox.minY(), super.boundingBox.minZ() + 1, super.boundingBox.maxY());
                this.placeSupportPillar(level, box, super.boundingBox.minX() + 1, super.boundingBox.minY(), super.boundingBox.maxZ() - 1, super.boundingBox.maxY());
                this.placeSupportPillar(level, box, super.boundingBox.maxX() - 1, super.boundingBox.minY(), super.boundingBox.minZ() + 1, super.boundingBox.maxY());
                this.placeSupportPillar(level, box, super.boundingBox.maxX() - 1, super.boundingBox.minY(), super.boundingBox.maxZ() - 1, super.boundingBox.maxY());
                final int i = super.boundingBox.minY() - 1;
                for (int x = super.boundingBox.minX(); x <= super.boundingBox.maxX(); ++x) {
                    for (int z = super.boundingBox.minZ(); z <= super.boundingBox.maxZ(); ++z) {
                        this.setPlanksBlock(level, box, planksState, x, i, z);
                    }
                }
            }
        }
        
        private void placeSupportPillar(final WorldGenLevel level, final BoundingBox box, final int x, final int y, final int z, final int maxY) {
            if (!this.getBlock(level, x, maxY + 1, z, box).isAir()) {
                this.generateBox(level, box, x, y, z, x, maxY, z, super.type.getPlanksState(), StructurePiece.CAVE_AIR, false);
            }
        }
    }
    
    abstract static class MineShaftPiece extends StructurePiece
    {
        protected MineshaftStructure.Type type;
        
        public MineShaftPiece(final StructurePieceType structurePieceType, final int genDepth, final MineshaftStructure.Type type, final BoundingBox boundingBox) {
            super(structurePieceType, genDepth, boundingBox);
            this.type = type;
        }
        
        public MineShaftPiece(final StructurePieceType type, final CompoundTag tag) {
            super(type, tag);
            this.type = MineshaftStructure.Type.byId(tag.getIntOr("MST", 0));
        }
        
        @Override
        protected boolean canBeReplaced(final LevelReader level, final int x, final int y, final int z, final BoundingBox box) {
            final BlockState block = this.getBlock(level, x, y, z, box);
            return !block.is(this.type.getPlanksState().getBlock()) && !block.is(this.type.getWoodState().getBlock()) && !block.is(this.type.getFenceState().getBlock()) && !block.is(Blocks.IRON_CHAIN);
        }
        
        @Override
        protected void addAdditionalSaveData(final StructurePieceSerializationContext context, final CompoundTag tag) {
            tag.putInt("MST", this.type.ordinal());
        }
        
        protected boolean isSupportingBox(final BlockGetter level, final BoundingBox box, final int xStart, final int xEnd, final int y, final int z) {
            for (int i = xStart; i <= xEnd; ++i) {
                if (this.getBlock(level, i, y + 1, z, box).isAir()) {
                    return false;
                }
            }
            return true;
        }
        
        protected boolean isInInvalidLocation(final LevelAccessor level, final BoundingBox boundingBox) {
            final int max = Math.max(super.boundingBox.minX() - 1, boundingBox.minX());
            final int max2 = Math.max(super.boundingBox.minY() - 1, boundingBox.minY());
            final int max3 = Math.max(super.boundingBox.minZ() - 1, boundingBox.minZ());
            final int min = Math.min(super.boundingBox.maxX() + 1, boundingBox.maxX());
            final int min2 = Math.min(super.boundingBox.maxY() + 1, boundingBox.maxY());
            final int min3 = Math.min(super.boundingBox.maxZ() + 1, boundingBox.maxZ());
            final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos((max + min) / 2, (max2 + min2) / 2, (max3 + min3) / 2);
            if (level.getBiome(mutableBlockPos).is(BiomeTags.MINESHAFT_BLOCKING)) {
                return true;
            }
            for (int i = max; i <= min; ++i) {
                for (int i2 = max3; i2 <= min3; ++i2) {
                    if (level.getBlockState(mutableBlockPos.set(i, max2, i2)).liquid()) {
                        return true;
                    }
                    if (level.getBlockState(mutableBlockPos.set(i, min2, i2)).liquid()) {
                        return true;
                    }
                }
            }
            for (int i = max; i <= min; ++i) {
                for (int i2 = max2; i2 <= min2; ++i2) {
                    if (level.getBlockState(mutableBlockPos.set(i, i2, max3)).liquid()) {
                        return true;
                    }
                    if (level.getBlockState(mutableBlockPos.set(i, i2, min3)).liquid()) {
                        return true;
                    }
                }
            }
            for (int i = max3; i <= min3; ++i) {
                for (int i2 = max2; i2 <= min2; ++i2) {
                    if (level.getBlockState(mutableBlockPos.set(max, i2, i)).liquid()) {
                        return true;
                    }
                    if (level.getBlockState(mutableBlockPos.set(min, i2, i)).liquid()) {
                        return true;
                    }
                }
            }
            return false;
        }
        
        protected void setPlanksBlock(final WorldGenLevel level, final BoundingBox box, final BlockState plankState, final int x, final int y, final int z) {
            if (this.isInterior(level, x, y, z, box)) {
                final BlockPos worldPos = this.getWorldPos(x, y, z);
                final BlockState blockState = level.getBlockState(worldPos);
                if (!blockState.isFaceSturdy(level, worldPos, Direction.UP)) {
                    level.setBlock(worldPos, plankState, 2);
                }
            }
        }
    }
    
    public static class MineShaftRoom extends MineShaftPiece
    {
        private final List<BoundingBox> childEntranceBoxes;
        
        public MineShaftRoom(final int genDepth, final RandomSource random, final int x, final int z, final MineshaftStructure.Type type) {
            super(StructurePieceType.MINE_SHAFT_ROOM, genDepth, type, new BoundingBox(x, 50, z, x + 7 + random.nextInt(6), 54 + random.nextInt(6), z + 7 + random.nextInt(6)));
            this.childEntranceBoxes = (List<BoundingBox>)Lists.newLinkedList();
            super.type = type;
        }
        
        public MineShaftRoom(final CompoundTag tag) {
            super(StructurePieceType.MINE_SHAFT_ROOM, tag);
            (this.childEntranceBoxes = (List<BoundingBox>)Lists.newLinkedList()).addAll(tag.read("Entrances", BoundingBox.CODEC.listOf()).orElse(List.of()));
        }
        
        @Override
        public void addChildren(final StructurePiece piece, final StructurePieceAccessor pieces, final RandomSource random) {
            final int genDepth = this.getGenDepth();
            int i = super.boundingBox.getYSpan() - 3 - 1;
            if (i <= 0) {
                i = 1;
            }
            for (int i2 = 0; i2 < super.boundingBox.getXSpan(); i2 += 4) {
                i2 += random.nextInt(super.boundingBox.getXSpan());
                if (i2 + 3 > super.boundingBox.getXSpan()) {
                    break;
                }
                final MineShaftPiece mineShaftPiece = MineshaftPieces.generateAndAddPiece(piece, pieces, random, super.boundingBox.minX() + i2, super.boundingBox.minY() + random.nextInt(i) + 1, super.boundingBox.minZ() - 1, Direction.NORTH, genDepth);
                if (mineShaftPiece != null) {
                    final BoundingBox boundingBox = mineShaftPiece.getBoundingBox();
                    this.childEntranceBoxes.add(new BoundingBox(boundingBox.minX(), boundingBox.minY(), super.boundingBox.minZ(), boundingBox.maxX(), boundingBox.maxY(), super.boundingBox.minZ() + 1));
                }
            }
            for (int i2 = 0; i2 < super.boundingBox.getXSpan(); i2 += 4) {
                i2 += random.nextInt(super.boundingBox.getXSpan());
                if (i2 + 3 > super.boundingBox.getXSpan()) {
                    break;
                }
                final MineShaftPiece mineShaftPiece = MineshaftPieces.generateAndAddPiece(piece, pieces, random, super.boundingBox.minX() + i2, super.boundingBox.minY() + random.nextInt(i) + 1, super.boundingBox.maxZ() + 1, Direction.SOUTH, genDepth);
                if (mineShaftPiece != null) {
                    final BoundingBox boundingBox = mineShaftPiece.getBoundingBox();
                    this.childEntranceBoxes.add(new BoundingBox(boundingBox.minX(), boundingBox.minY(), super.boundingBox.maxZ() - 1, boundingBox.maxX(), boundingBox.maxY(), super.boundingBox.maxZ()));
                }
            }
            for (int i2 = 0; i2 < super.boundingBox.getZSpan(); i2 += 4) {
                i2 += random.nextInt(super.boundingBox.getZSpan());
                if (i2 + 3 > super.boundingBox.getZSpan()) {
                    break;
                }
                final MineShaftPiece mineShaftPiece = MineshaftPieces.generateAndAddPiece(piece, pieces, random, super.boundingBox.minX() - 1, super.boundingBox.minY() + random.nextInt(i) + 1, super.boundingBox.minZ() + i2, Direction.WEST, genDepth);
                if (mineShaftPiece != null) {
                    final BoundingBox boundingBox = mineShaftPiece.getBoundingBox();
                    this.childEntranceBoxes.add(new BoundingBox(super.boundingBox.minX(), boundingBox.minY(), boundingBox.minZ(), super.boundingBox.minX() + 1, boundingBox.maxY(), boundingBox.maxZ()));
                }
            }
            for (int i2 = 0; i2 < super.boundingBox.getZSpan(); i2 += 4) {
                i2 += random.nextInt(super.boundingBox.getZSpan());
                if (i2 + 3 > super.boundingBox.getZSpan()) {
                    break;
                }
                final StructurePiece structurePiece = MineshaftPieces.generateAndAddPiece(piece, pieces, random, super.boundingBox.maxX() + 1, super.boundingBox.minY() + random.nextInt(i) + 1, super.boundingBox.minZ() + i2, Direction.EAST, genDepth);
                if (structurePiece != null) {
                    final BoundingBox boundingBox = structurePiece.getBoundingBox();
                    this.childEntranceBoxes.add(new BoundingBox(super.boundingBox.maxX() - 1, boundingBox.minY(), boundingBox.minZ(), super.boundingBox.maxX(), boundingBox.maxY(), boundingBox.maxZ()));
                }
            }
        }
        
        @Override
        public void postProcess(final WorldGenLevel level, final StructureManager structureManager, final ChunkGenerator generator, final RandomSource random, final BoundingBox box, final ChunkPos chunkPos, final BlockPos pos) {
            if (!this.isInInvalidLocation(level, box)) {
                this.generateBox(level, box, super.boundingBox.minX(), super.boundingBox.minY() + 1, super.boundingBox.minZ(), super.boundingBox.maxX(), Math.min(super.boundingBox.minY() + 3, super.boundingBox.maxY()), super.boundingBox.maxZ(), StructurePiece.CAVE_AIR, StructurePiece.CAVE_AIR, false);
                for (final BoundingBox boundingBox : this.childEntranceBoxes) {
                    this.generateBox(level, box, boundingBox.minX(), boundingBox.maxY() - 2, boundingBox.minZ(), boundingBox.maxX(), boundingBox.maxY(), boundingBox.maxZ(), StructurePiece.CAVE_AIR, StructurePiece.CAVE_AIR, false);
                }
                this.generateUpperHalfSphere(level, box, super.boundingBox.minX(), super.boundingBox.minY() + 4, super.boundingBox.minZ(), super.boundingBox.maxX(), super.boundingBox.maxY(), super.boundingBox.maxZ(), StructurePiece.CAVE_AIR, false);
            }
        }
        
        @Override
        public void move(final int x, final int y, final int z) {
            super.move(x, y, z);
            for (final BoundingBox boundingBox : this.childEntranceBoxes) {
                boundingBox.move(x, y, z);
            }
        }
        
        @Override
        protected void addAdditionalSaveData(final StructurePieceSerializationContext context, final CompoundTag tag) {
            super.addAdditionalSaveData(context, tag);
            tag.store("Entrances", BoundingBox.CODEC.listOf(), this.childEntranceBoxes);
        }
    }
    
    public static class MineShaftStairs extends MineShaftPiece
    {
        public MineShaftStairs(final int genDepth, final BoundingBox boundingBox, final Direction orientation, final MineshaftStructure.Type type) {
            super(StructurePieceType.MINE_SHAFT_STAIRS, genDepth, type, boundingBox);
            this.setOrientation(orientation);
        }
        
        public MineShaftStairs(final CompoundTag tag) {
            super(StructurePieceType.MINE_SHAFT_STAIRS, tag);
        }
        
        public static BoundingBox findStairs(final StructurePieceAccessor pieces, final RandomSource random, final int x, final int y, final int z, final Direction direction) {
            final BoundingBox boundingBox = switch (direction) {
                default -> new BoundingBox(0, -5, -8, 2, 2, 0);
                case SOUTH -> new BoundingBox(0, -5, 0, 2, 2, 8);
                case WEST -> new BoundingBox(-8, -5, 0, 0, 2, 2);
                case EAST -> new BoundingBox(0, -5, 0, 8, 2, 2);
            };
            boundingBox.move(x, y, z);
            return (pieces.findCollisionPiece(boundingBox) != null) ? null : boundingBox;
        }
        
        @Override
        public void addChildren(final StructurePiece piece, final StructurePieceAccessor pieces, final RandomSource random) {
            final int genDepth = this.getGenDepth();
            final Direction orientation = this.getOrientation();
            if (orientation != null) {
                switch (orientation) {
                    default: {
                        MineshaftPieces.generateAndAddPiece(piece, pieces, random, super.boundingBox.minX(), super.boundingBox.minY(), super.boundingBox.minZ() - 1, Direction.NORTH, genDepth);
                        break;
                    }
                    case SOUTH: {
                        MineshaftPieces.generateAndAddPiece(piece, pieces, random, super.boundingBox.minX(), super.boundingBox.minY(), super.boundingBox.maxZ() + 1, Direction.SOUTH, genDepth);
                        break;
                    }
                    case WEST: {
                        MineshaftPieces.generateAndAddPiece(piece, pieces, random, super.boundingBox.minX() - 1, super.boundingBox.minY(), super.boundingBox.minZ(), Direction.WEST, genDepth);
                        break;
                    }
                    case EAST: {
                        MineshaftPieces.generateAndAddPiece(piece, pieces, random, super.boundingBox.maxX() + 1, super.boundingBox.minY(), super.boundingBox.minZ(), Direction.EAST, genDepth);
                        break;
                    }
                }
            }
        }
        
        @Override
        public void postProcess(final WorldGenLevel level, final StructureManager structureManager, final ChunkGenerator generator, final RandomSource random, final BoundingBox box, final ChunkPos chunkPos, final BlockPos pos) {
            if (!this.isInInvalidLocation(level, box)) {
                this.generateBox(level, box, 0, 5, 0, 2, 7, 1, StructurePiece.CAVE_AIR, StructurePiece.CAVE_AIR, false);
                this.generateBox(level, box, 0, 0, 7, 2, 2, 8, StructurePiece.CAVE_AIR, StructurePiece.CAVE_AIR, false);
                for (int i = 0; i < 5; ++i) {
                    this.generateBox(level, box, 0, 5 - i - ((i < 4) ? 1 : 0), 2 + i, 2, 7 - i, 2 + i, StructurePiece.CAVE_AIR, StructurePiece.CAVE_AIR, false);
                }
            }
        }
    }
}
