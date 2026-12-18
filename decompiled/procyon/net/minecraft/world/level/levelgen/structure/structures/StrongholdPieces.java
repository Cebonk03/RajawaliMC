// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.structures;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.util.ExtraCodecs;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.ServerLevelAccessor;
import org.bukkit.entity.EntityType;
import net.minecraft.world.level.block.EndPortalFrameBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.structure.StructurePieceAccessor;
import java.util.Iterator;
import com.google.common.collect.Lists;
import java.util.List;

public class StrongholdPieces
{
    private static final int SMALL_DOOR_WIDTH = 3;
    private static final int SMALL_DOOR_HEIGHT = 3;
    private static final int MAX_DEPTH = 50;
    private static final int LOWEST_Y_POSITION = 10;
    private static final boolean CHECK_AIR = true;
    public static final int MAGIC_START_Y = 64;
    private static final PieceWeight[] STRONGHOLD_PIECE_WEIGHTS;
    private static List<PieceWeight> currentPieces;
    static Class<? extends StrongholdPiece> imposedPiece;
    private static int totalWeight;
    static final SmoothStoneSelector SMOOTH_STONE_SELECTOR;
    
    public static void resetPieces() {
        StrongholdPieces.currentPieces = (List<PieceWeight>)Lists.newArrayList();
        for (final PieceWeight pieceWeight : StrongholdPieces.STRONGHOLD_PIECE_WEIGHTS) {
            pieceWeight.placeCount = 0;
            StrongholdPieces.currentPieces.add(pieceWeight);
        }
        StrongholdPieces.imposedPiece = null;
    }
    
    private static boolean updatePieceWeight() {
        boolean flag = false;
        StrongholdPieces.totalWeight = 0;
        for (final PieceWeight pieceWeight : StrongholdPieces.currentPieces) {
            if (pieceWeight.maxPlaceCount > 0 && pieceWeight.placeCount < pieceWeight.maxPlaceCount) {
                flag = true;
            }
            StrongholdPieces.totalWeight += pieceWeight.weight;
        }
        return flag;
    }
    
    private static StrongholdPiece findAndCreatePieceFactory(final Class<? extends StrongholdPiece> pieceClass, final StructurePieceAccessor pieces, final RandomSource random, final int x, final int y, final int z, final Direction direction, final int genDepth) {
        StrongholdPiece strongholdPiece = null;
        if (pieceClass == Straight.class) {
            strongholdPiece = Straight.createPiece(pieces, random, x, y, z, direction, genDepth);
        }
        else if (pieceClass == PrisonHall.class) {
            strongholdPiece = PrisonHall.createPiece(pieces, random, x, y, z, direction, genDepth);
        }
        else if (pieceClass == LeftTurn.class) {
            strongholdPiece = LeftTurn.createPiece(pieces, random, x, y, z, direction, genDepth);
        }
        else if (pieceClass == RightTurn.class) {
            strongholdPiece = RightTurn.createPiece(pieces, random, x, y, z, direction, genDepth);
        }
        else if (pieceClass == RoomCrossing.class) {
            strongholdPiece = RoomCrossing.createPiece(pieces, random, x, y, z, direction, genDepth);
        }
        else if (pieceClass == StraightStairsDown.class) {
            strongholdPiece = StraightStairsDown.createPiece(pieces, random, x, y, z, direction, genDepth);
        }
        else if (pieceClass == StairsDown.class) {
            strongholdPiece = StairsDown.createPiece(pieces, random, x, y, z, direction, genDepth);
        }
        else if (pieceClass == FiveCrossing.class) {
            strongholdPiece = FiveCrossing.createPiece(pieces, random, x, y, z, direction, genDepth);
        }
        else if (pieceClass == ChestCorridor.class) {
            strongholdPiece = ChestCorridor.createPiece(pieces, random, x, y, z, direction, genDepth);
        }
        else if (pieceClass == Library.class) {
            strongholdPiece = Library.createPiece(pieces, random, x, y, z, direction, genDepth);
        }
        else if (pieceClass == PortalRoom.class) {
            strongholdPiece = PortalRoom.createPiece(pieces, x, y, z, direction, genDepth);
        }
        return strongholdPiece;
    }
    
    private static StrongholdPiece generatePieceFromSmallDoor(final StartPiece piece, final StructurePieceAccessor pieces, final RandomSource random, final int x, final int y, final int z, final Direction direction, final int genDepth) {
        if (!updatePieceWeight()) {
            return null;
        }
        if (StrongholdPieces.imposedPiece != null) {
            final StrongholdPiece strongholdPiece = findAndCreatePieceFactory(StrongholdPieces.imposedPiece, pieces, random, x, y, z, direction, genDepth);
            StrongholdPieces.imposedPiece = null;
            if (strongholdPiece != null) {
                return strongholdPiece;
            }
        }
        int i = 0;
        while (i < 5) {
            ++i;
            int randomInt = random.nextInt(StrongholdPieces.totalWeight);
            for (final PieceWeight pieceWeight : StrongholdPieces.currentPieces) {
                randomInt -= pieceWeight.weight;
                if (randomInt < 0) {
                    if (!pieceWeight.doPlace(genDepth)) {
                        break;
                    }
                    if (pieceWeight == piece.previousPiece) {
                        break;
                    }
                    final StrongholdPiece strongholdPiece2 = findAndCreatePieceFactory(pieceWeight.pieceClass, pieces, random, x, y, z, direction, genDepth);
                    if (strongholdPiece2 != null) {
                        final PieceWeight pieceWeight2 = pieceWeight;
                        ++pieceWeight2.placeCount;
                        piece.previousPiece = pieceWeight;
                        if (!pieceWeight.isValid()) {
                            StrongholdPieces.currentPieces.remove(pieceWeight);
                        }
                        return strongholdPiece2;
                    }
                    continue;
                }
            }
        }
        final BoundingBox boundingBox = FillerCorridor.findPieceBox(pieces, random, x, y, z, direction);
        return (boundingBox != null && boundingBox.minY() > 1) ? new FillerCorridor(genDepth, boundingBox, direction) : null;
    }
    
    static StructurePiece generateAndAddPiece(final StartPiece piece, final StructurePieceAccessor pieces, final RandomSource random, final int x, final int y, final int z, final Direction direction, final int genDepth) {
        if (genDepth > 50) {
            return null;
        }
        if (Math.abs(x - piece.getBoundingBox().minX()) <= 112 && Math.abs(z - piece.getBoundingBox().minZ()) <= 112) {
            final StructurePiece structurePiece = generatePieceFromSmallDoor(piece, pieces, random, x, y, z, direction, genDepth + 1);
            if (structurePiece != null) {
                pieces.addPiece(structurePiece);
                piece.pendingChildren.add(structurePiece);
            }
            return structurePiece;
        }
        return null;
    }
    
    static {
        STRONGHOLD_PIECE_WEIGHTS = new PieceWeight[] { new PieceWeight(Straight.class, 40, 0), new PieceWeight(PrisonHall.class, 5, 5), new PieceWeight(LeftTurn.class, 20, 0), new PieceWeight(RightTurn.class, 20, 0), new PieceWeight(RoomCrossing.class, 10, 6), new PieceWeight(StraightStairsDown.class, 5, 5), new PieceWeight(StairsDown.class, 5, 5), new PieceWeight(FiveCrossing.class, 5, 4), new PieceWeight(ChestCorridor.class, 5, 4), new PieceWeight(10, 2) {
                @Override
                public boolean doPlace(final int genDepth) {
                    return super.doPlace(genDepth) && genDepth > 4;
                }
            }, new PieceWeight(20, 1) {
                @Override
                public boolean doPlace(final int genDepth) {
                    return super.doPlace(genDepth) && genDepth > 5;
                }
            } };
        SMOOTH_STONE_SELECTOR = new SmoothStoneSelector();
    }
    
    public static class ChestCorridor extends StrongholdPiece
    {
        private static final int WIDTH = 5;
        private static final int HEIGHT = 5;
        private static final int DEPTH = 7;
        private boolean hasPlacedChest;
        
        public ChestCorridor(final int genDepth, final RandomSource random, final BoundingBox box, final Direction orientation) {
            super(StructurePieceType.STRONGHOLD_CHEST_CORRIDOR, genDepth, box);
            this.setOrientation(orientation);
            super.entryDoor = this.randomSmallDoor(random);
        }
        
        public ChestCorridor(final CompoundTag tag) {
            super(StructurePieceType.STRONGHOLD_CHEST_CORRIDOR, tag);
            this.hasPlacedChest = tag.getBooleanOr("Chest", false);
        }
        
        @Override
        protected void addAdditionalSaveData(final StructurePieceSerializationContext context, final CompoundTag tag) {
            super.addAdditionalSaveData(context, tag);
            tag.putBoolean("Chest", this.hasPlacedChest);
        }
        
        @Override
        public void addChildren(final StructurePiece piece, final StructurePieceAccessor pieces, final RandomSource random) {
            this.generateSmallDoorChildForward((StartPiece)piece, pieces, random, 1, 1);
        }
        
        public static ChestCorridor createPiece(final StructurePieceAccessor pieces, final RandomSource random, final int x, final int y, final int z, final Direction orientation, final int genDepth) {
            final BoundingBox boundingBox = BoundingBox.orientBox(x, y, z, -1, -1, 0, 5, 5, 7, orientation);
            return (StrongholdPiece.isOkBox(boundingBox) && pieces.findCollisionPiece(boundingBox) == null) ? new ChestCorridor(genDepth, random, boundingBox, orientation) : null;
        }
        
        @Override
        public void postProcess(final WorldGenLevel level, final StructureManager structureManager, final ChunkGenerator generator, final RandomSource random, final BoundingBox box, final ChunkPos chunkPos, final BlockPos pos) {
            this.generateBox(level, box, 0, 0, 0, 4, 4, 6, true, random, StrongholdPieces.SMOOTH_STONE_SELECTOR);
            this.generateSmallDoor(level, random, box, super.entryDoor, 1, 1, 0);
            this.generateSmallDoor(level, random, box, SmallDoorType.OPENING, 1, 1, 6);
            this.generateBox(level, box, 3, 1, 2, 3, 1, 4, Blocks.STONE_BRICKS.defaultBlockState(), Blocks.STONE_BRICKS.defaultBlockState(), false);
            this.placeBlock(level, Blocks.STONE_BRICK_SLAB.defaultBlockState(), 3, 1, 1, box);
            this.placeBlock(level, Blocks.STONE_BRICK_SLAB.defaultBlockState(), 3, 1, 5, box);
            this.placeBlock(level, Blocks.STONE_BRICK_SLAB.defaultBlockState(), 3, 2, 2, box);
            this.placeBlock(level, Blocks.STONE_BRICK_SLAB.defaultBlockState(), 3, 2, 4, box);
            for (int i = 2; i <= 4; ++i) {
                this.placeBlock(level, Blocks.STONE_BRICK_SLAB.defaultBlockState(), 2, 1, i, box);
            }
            if (!this.hasPlacedChest && box.isInside(this.getWorldPos(3, 2, 3))) {
                this.hasPlacedChest = true;
                this.createChest(level, box, random, 3, 2, 3, BuiltInLootTables.STRONGHOLD_CORRIDOR);
            }
        }
    }
    
    public static class FillerCorridor extends StrongholdPiece
    {
        private final int steps;
        
        public FillerCorridor(final int genDepth, final BoundingBox box, final Direction orientation) {
            super(StructurePieceType.STRONGHOLD_FILLER_CORRIDOR, genDepth, box);
            this.setOrientation(orientation);
            this.steps = ((orientation != Direction.NORTH && orientation != Direction.SOUTH) ? box.getXSpan() : box.getZSpan());
        }
        
        public FillerCorridor(final CompoundTag tag) {
            super(StructurePieceType.STRONGHOLD_FILLER_CORRIDOR, tag);
            this.steps = tag.getIntOr("Steps", 0);
        }
        
        @Override
        protected void addAdditionalSaveData(final StructurePieceSerializationContext context, final CompoundTag tag) {
            super.addAdditionalSaveData(context, tag);
            tag.putInt("Steps", this.steps);
        }
        
        public static BoundingBox findPieceBox(final StructurePieceAccessor pieces, final RandomSource random, final int x, final int y, final int z, final Direction orientation) {
            final int i = 3;
            BoundingBox boundingBox = BoundingBox.orientBox(x, y, z, -1, -1, 0, 5, 5, 4, orientation);
            final StructurePiece structurePiece = pieces.findCollisionPiece(boundingBox);
            if (structurePiece == null) {
                return null;
            }
            if (structurePiece.getBoundingBox().minY() == boundingBox.minY()) {
                for (int i2 = 2; i2 >= 1; --i2) {
                    boundingBox = BoundingBox.orientBox(x, y, z, -1, -1, 0, 5, 5, i2, orientation);
                    if (!structurePiece.getBoundingBox().intersects(boundingBox)) {
                        return BoundingBox.orientBox(x, y, z, -1, -1, 0, 5, 5, i2 + 1, orientation);
                    }
                }
            }
            return null;
        }
        
        @Override
        public void postProcess(final WorldGenLevel level, final StructureManager structureManager, final ChunkGenerator generator, final RandomSource random, final BoundingBox box, final ChunkPos chunkPos, final BlockPos pos) {
            for (int i = 0; i < this.steps; ++i) {
                this.placeBlock(level, Blocks.STONE_BRICKS.defaultBlockState(), 0, 0, i, box);
                this.placeBlock(level, Blocks.STONE_BRICKS.defaultBlockState(), 1, 0, i, box);
                this.placeBlock(level, Blocks.STONE_BRICKS.defaultBlockState(), 2, 0, i, box);
                this.placeBlock(level, Blocks.STONE_BRICKS.defaultBlockState(), 3, 0, i, box);
                this.placeBlock(level, Blocks.STONE_BRICKS.defaultBlockState(), 4, 0, i, box);
                for (int i2 = 1; i2 <= 3; ++i2) {
                    this.placeBlock(level, Blocks.STONE_BRICKS.defaultBlockState(), 0, i2, i, box);
                    this.placeBlock(level, Blocks.CAVE_AIR.defaultBlockState(), 1, i2, i, box);
                    this.placeBlock(level, Blocks.CAVE_AIR.defaultBlockState(), 2, i2, i, box);
                    this.placeBlock(level, Blocks.CAVE_AIR.defaultBlockState(), 3, i2, i, box);
                    this.placeBlock(level, Blocks.STONE_BRICKS.defaultBlockState(), 4, i2, i, box);
                }
                this.placeBlock(level, Blocks.STONE_BRICKS.defaultBlockState(), 0, 4, i, box);
                this.placeBlock(level, Blocks.STONE_BRICKS.defaultBlockState(), 1, 4, i, box);
                this.placeBlock(level, Blocks.STONE_BRICKS.defaultBlockState(), 2, 4, i, box);
                this.placeBlock(level, Blocks.STONE_BRICKS.defaultBlockState(), 3, 4, i, box);
                this.placeBlock(level, Blocks.STONE_BRICKS.defaultBlockState(), 4, 4, i, box);
            }
        }
    }
    
    public static class FiveCrossing extends StrongholdPiece
    {
        protected static final int WIDTH = 10;
        protected static final int HEIGHT = 9;
        protected static final int DEPTH = 11;
        private final boolean leftLow;
        private final boolean leftHigh;
        private final boolean rightLow;
        private final boolean rightHigh;
        
        public FiveCrossing(final int genDepth, final RandomSource random, final BoundingBox box, final Direction orientation) {
            super(StructurePieceType.STRONGHOLD_FIVE_CROSSING, genDepth, box);
            this.setOrientation(orientation);
            super.entryDoor = this.randomSmallDoor(random);
            this.leftLow = random.nextBoolean();
            this.leftHigh = random.nextBoolean();
            this.rightLow = random.nextBoolean();
            this.rightHigh = (random.nextInt(3) > 0);
        }
        
        public FiveCrossing(final CompoundTag tag) {
            super(StructurePieceType.STRONGHOLD_FIVE_CROSSING, tag);
            this.leftLow = tag.getBooleanOr("leftLow", false);
            this.leftHigh = tag.getBooleanOr("leftHigh", false);
            this.rightLow = tag.getBooleanOr("rightLow", false);
            this.rightHigh = tag.getBooleanOr("rightHigh", false);
        }
        
        @Override
        protected void addAdditionalSaveData(final StructurePieceSerializationContext context, final CompoundTag tag) {
            super.addAdditionalSaveData(context, tag);
            tag.putBoolean("leftLow", this.leftLow);
            tag.putBoolean("leftHigh", this.leftHigh);
            tag.putBoolean("rightLow", this.rightLow);
            tag.putBoolean("rightHigh", this.rightHigh);
        }
        
        @Override
        public void addChildren(final StructurePiece piece, final StructurePieceAccessor pieces, final RandomSource random) {
            int i = 3;
            int i2 = 5;
            final Direction orientation = this.getOrientation();
            if (orientation == Direction.WEST || orientation == Direction.NORTH) {
                i = 8 - i;
                i2 = 8 - i2;
            }
            this.generateSmallDoorChildForward((StartPiece)piece, pieces, random, 5, 1);
            if (this.leftLow) {
                this.generateSmallDoorChildLeft((StartPiece)piece, pieces, random, i, 1);
            }
            if (this.leftHigh) {
                this.generateSmallDoorChildLeft((StartPiece)piece, pieces, random, i2, 7);
            }
            if (this.rightLow) {
                this.generateSmallDoorChildRight((StartPiece)piece, pieces, random, i, 1);
            }
            if (this.rightHigh) {
                this.generateSmallDoorChildRight((StartPiece)piece, pieces, random, i2, 7);
            }
        }
        
        public static FiveCrossing createPiece(final StructurePieceAccessor pieces, final RandomSource random, final int x, final int y, final int z, final Direction orientation, final int genDepth) {
            final BoundingBox boundingBox = BoundingBox.orientBox(x, y, z, -4, -3, 0, 10, 9, 11, orientation);
            return (StrongholdPiece.isOkBox(boundingBox) && pieces.findCollisionPiece(boundingBox) == null) ? new FiveCrossing(genDepth, random, boundingBox, orientation) : null;
        }
        
        @Override
        public void postProcess(final WorldGenLevel level, final StructureManager structureManager, final ChunkGenerator generator, final RandomSource random, final BoundingBox box, final ChunkPos chunkPos, final BlockPos pos) {
            this.generateBox(level, box, 0, 0, 0, 9, 8, 10, true, random, StrongholdPieces.SMOOTH_STONE_SELECTOR);
            this.generateSmallDoor(level, random, box, super.entryDoor, 4, 3, 0);
            if (this.leftLow) {
                this.generateBox(level, box, 0, 3, 1, 0, 5, 3, StructurePiece.CAVE_AIR, StructurePiece.CAVE_AIR, false);
            }
            if (this.rightLow) {
                this.generateBox(level, box, 9, 3, 1, 9, 5, 3, StructurePiece.CAVE_AIR, StructurePiece.CAVE_AIR, false);
            }
            if (this.leftHigh) {
                this.generateBox(level, box, 0, 5, 7, 0, 7, 9, StructurePiece.CAVE_AIR, StructurePiece.CAVE_AIR, false);
            }
            if (this.rightHigh) {
                this.generateBox(level, box, 9, 5, 7, 9, 7, 9, StructurePiece.CAVE_AIR, StructurePiece.CAVE_AIR, false);
            }
            this.generateBox(level, box, 5, 1, 10, 7, 3, 10, StructurePiece.CAVE_AIR, StructurePiece.CAVE_AIR, false);
            this.generateBox(level, box, 1, 2, 1, 8, 2, 6, false, random, StrongholdPieces.SMOOTH_STONE_SELECTOR);
            this.generateBox(level, box, 4, 1, 5, 4, 4, 9, false, random, StrongholdPieces.SMOOTH_STONE_SELECTOR);
            this.generateBox(level, box, 8, 1, 5, 8, 4, 9, false, random, StrongholdPieces.SMOOTH_STONE_SELECTOR);
            this.generateBox(level, box, 1, 4, 7, 3, 4, 9, false, random, StrongholdPieces.SMOOTH_STONE_SELECTOR);
            this.generateBox(level, box, 1, 3, 5, 3, 3, 6, false, random, StrongholdPieces.SMOOTH_STONE_SELECTOR);
            this.generateBox(level, box, 1, 3, 4, 3, 3, 4, Blocks.SMOOTH_STONE_SLAB.defaultBlockState(), Blocks.SMOOTH_STONE_SLAB.defaultBlockState(), false);
            this.generateBox(level, box, 1, 4, 6, 3, 4, 6, Blocks.SMOOTH_STONE_SLAB.defaultBlockState(), Blocks.SMOOTH_STONE_SLAB.defaultBlockState(), false);
            this.generateBox(level, box, 5, 1, 7, 7, 1, 8, false, random, StrongholdPieces.SMOOTH_STONE_SELECTOR);
            this.generateBox(level, box, 5, 1, 9, 7, 1, 9, Blocks.SMOOTH_STONE_SLAB.defaultBlockState(), Blocks.SMOOTH_STONE_SLAB.defaultBlockState(), false);
            this.generateBox(level, box, 5, 2, 7, 7, 2, 7, Blocks.SMOOTH_STONE_SLAB.defaultBlockState(), Blocks.SMOOTH_STONE_SLAB.defaultBlockState(), false);
            this.generateBox(level, box, 4, 5, 7, 4, 5, 9, Blocks.SMOOTH_STONE_SLAB.defaultBlockState(), Blocks.SMOOTH_STONE_SLAB.defaultBlockState(), false);
            this.generateBox(level, box, 8, 5, 7, 8, 5, 9, Blocks.SMOOTH_STONE_SLAB.defaultBlockState(), Blocks.SMOOTH_STONE_SLAB.defaultBlockState(), false);
            this.generateBox(level, box, 5, 5, 7, 7, 5, 9, ((StateHolder<O, BlockState>)Blocks.SMOOTH_STONE_SLAB.defaultBlockState()).setValue(SlabBlock.TYPE, SlabType.DOUBLE), ((StateHolder<O, BlockState>)Blocks.SMOOTH_STONE_SLAB.defaultBlockState()).setValue(SlabBlock.TYPE, SlabType.DOUBLE), false);
            this.placeBlock(level, ((StateHolder<O, BlockState>)Blocks.WALL_TORCH.defaultBlockState()).setValue(WallTorchBlock.FACING, Direction.SOUTH), 6, 5, 6, box);
        }
    }
    
    public static class LeftTurn extends Turn
    {
        public LeftTurn(final int genDepth, final RandomSource random, final BoundingBox box, final Direction orientation) {
            super(StructurePieceType.STRONGHOLD_LEFT_TURN, genDepth, box);
            this.setOrientation(orientation);
            super.entryDoor = this.randomSmallDoor(random);
        }
        
        public LeftTurn(final CompoundTag tag) {
            super(StructurePieceType.STRONGHOLD_LEFT_TURN, tag);
        }
        
        @Override
        public void addChildren(final StructurePiece piece, final StructurePieceAccessor pieces, final RandomSource random) {
            final Direction orientation = this.getOrientation();
            if (orientation != Direction.NORTH && orientation != Direction.EAST) {
                this.generateSmallDoorChildRight((StartPiece)piece, pieces, random, 1, 1);
            }
            else {
                this.generateSmallDoorChildLeft((StartPiece)piece, pieces, random, 1, 1);
            }
        }
        
        public static LeftTurn createPiece(final StructurePieceAccessor pieces, final RandomSource random, final int x, final int y, final int z, final Direction orientation, final int genDepth) {
            final BoundingBox boundingBox = BoundingBox.orientBox(x, y, z, -1, -1, 0, 5, 5, 5, orientation);
            return (StrongholdPiece.isOkBox(boundingBox) && pieces.findCollisionPiece(boundingBox) == null) ? new LeftTurn(genDepth, random, boundingBox, orientation) : null;
        }
        
        @Override
        public void postProcess(final WorldGenLevel level, final StructureManager structureManager, final ChunkGenerator generator, final RandomSource random, final BoundingBox box, final ChunkPos chunkPos, final BlockPos pos) {
            this.generateBox(level, box, 0, 0, 0, 4, 4, 4, true, random, StrongholdPieces.SMOOTH_STONE_SELECTOR);
            this.generateSmallDoor(level, random, box, super.entryDoor, 1, 1, 0);
            final Direction orientation = this.getOrientation();
            if (orientation != Direction.NORTH && orientation != Direction.EAST) {
                this.generateBox(level, box, 4, 1, 1, 4, 3, 3, StructurePiece.CAVE_AIR, StructurePiece.CAVE_AIR, false);
            }
            else {
                this.generateBox(level, box, 0, 1, 1, 0, 3, 3, StructurePiece.CAVE_AIR, StructurePiece.CAVE_AIR, false);
            }
        }
    }
    
    public static class Library extends StrongholdPiece
    {
        protected static final int WIDTH = 14;
        protected static final int HEIGHT = 6;
        protected static final int TALL_HEIGHT = 11;
        protected static final int DEPTH = 15;
        private final boolean isTall;
        
        public Library(final int genDepth, final RandomSource random, final BoundingBox box, final Direction orientation) {
            super(StructurePieceType.STRONGHOLD_LIBRARY, genDepth, box);
            this.setOrientation(orientation);
            super.entryDoor = this.randomSmallDoor(random);
            this.isTall = (box.getYSpan() > 6);
        }
        
        public Library(final CompoundTag tag) {
            super(StructurePieceType.STRONGHOLD_LIBRARY, tag);
            this.isTall = tag.getBooleanOr("Tall", false);
        }
        
        @Override
        protected void addAdditionalSaveData(final StructurePieceSerializationContext context, final CompoundTag tag) {
            super.addAdditionalSaveData(context, tag);
            tag.putBoolean("Tall", this.isTall);
        }
        
        public static Library createPiece(final StructurePieceAccessor pieces, final RandomSource random, final int x, final int y, final int z, final Direction orientation, final int genDepth) {
            BoundingBox boundingBox = BoundingBox.orientBox(x, y, z, -4, -1, 0, 14, 11, 15, orientation);
            if (!StrongholdPiece.isOkBox(boundingBox) || pieces.findCollisionPiece(boundingBox) != null) {
                boundingBox = BoundingBox.orientBox(x, y, z, -4, -1, 0, 14, 6, 15, orientation);
                if (!StrongholdPiece.isOkBox(boundingBox) || pieces.findCollisionPiece(boundingBox) != null) {
                    return null;
                }
            }
            return new Library(genDepth, random, boundingBox, orientation);
        }
        
        @Override
        public void postProcess(final WorldGenLevel level, final StructureManager structureManager, final ChunkGenerator generator, final RandomSource random, final BoundingBox box, final ChunkPos chunkPos, final BlockPos pos) {
            int i = 11;
            if (!this.isTall) {
                i = 6;
            }
            this.generateBox(level, box, 0, 0, 0, 13, i - 1, 14, true, random, StrongholdPieces.SMOOTH_STONE_SELECTOR);
            this.generateSmallDoor(level, random, box, super.entryDoor, 4, 1, 0);
            this.generateMaybeBox(level, box, random, 0.07f, 2, 1, 1, 11, 4, 13, Blocks.COBWEB.defaultBlockState(), Blocks.COBWEB.defaultBlockState(), false, false);
            final int i2 = 1;
            final int i3 = 12;
            for (int i4 = 1; i4 <= 13; ++i4) {
                if ((i4 - 1) % 4 == 0) {
                    this.generateBox(level, box, 1, 1, i4, 1, 4, i4, Blocks.OAK_PLANKS.defaultBlockState(), Blocks.OAK_PLANKS.defaultBlockState(), false);
                    this.generateBox(level, box, 12, 1, i4, 12, 4, i4, Blocks.OAK_PLANKS.defaultBlockState(), Blocks.OAK_PLANKS.defaultBlockState(), false);
                    this.placeBlock(level, ((StateHolder<O, BlockState>)Blocks.WALL_TORCH.defaultBlockState()).setValue(WallTorchBlock.FACING, Direction.EAST), 2, 3, i4, box);
                    this.placeBlock(level, ((StateHolder<O, BlockState>)Blocks.WALL_TORCH.defaultBlockState()).setValue(WallTorchBlock.FACING, Direction.WEST), 11, 3, i4, box);
                    if (this.isTall) {
                        this.generateBox(level, box, 1, 6, i4, 1, 9, i4, Blocks.OAK_PLANKS.defaultBlockState(), Blocks.OAK_PLANKS.defaultBlockState(), false);
                        this.generateBox(level, box, 12, 6, i4, 12, 9, i4, Blocks.OAK_PLANKS.defaultBlockState(), Blocks.OAK_PLANKS.defaultBlockState(), false);
                    }
                }
                else {
                    this.generateBox(level, box, 1, 1, i4, 1, 4, i4, Blocks.BOOKSHELF.defaultBlockState(), Blocks.BOOKSHELF.defaultBlockState(), false);
                    this.generateBox(level, box, 12, 1, i4, 12, 4, i4, Blocks.BOOKSHELF.defaultBlockState(), Blocks.BOOKSHELF.defaultBlockState(), false);
                    if (this.isTall) {
                        this.generateBox(level, box, 1, 6, i4, 1, 9, i4, Blocks.BOOKSHELF.defaultBlockState(), Blocks.BOOKSHELF.defaultBlockState(), false);
                        this.generateBox(level, box, 12, 6, i4, 12, 9, i4, Blocks.BOOKSHELF.defaultBlockState(), Blocks.BOOKSHELF.defaultBlockState(), false);
                    }
                }
            }
            for (int i3x = 3; i3x < 12; i3x += 2) {
                this.generateBox(level, box, 3, 1, i3x, 4, 3, i3x, Blocks.BOOKSHELF.defaultBlockState(), Blocks.BOOKSHELF.defaultBlockState(), false);
                this.generateBox(level, box, 6, 1, i3x, 7, 3, i3x, Blocks.BOOKSHELF.defaultBlockState(), Blocks.BOOKSHELF.defaultBlockState(), false);
                this.generateBox(level, box, 9, 1, i3x, 10, 3, i3x, Blocks.BOOKSHELF.defaultBlockState(), Blocks.BOOKSHELF.defaultBlockState(), false);
            }
            if (this.isTall) {
                this.generateBox(level, box, 1, 5, 1, 3, 5, 13, Blocks.OAK_PLANKS.defaultBlockState(), Blocks.OAK_PLANKS.defaultBlockState(), false);
                this.generateBox(level, box, 10, 5, 1, 12, 5, 13, Blocks.OAK_PLANKS.defaultBlockState(), Blocks.OAK_PLANKS.defaultBlockState(), false);
                this.generateBox(level, box, 4, 5, 1, 9, 5, 2, Blocks.OAK_PLANKS.defaultBlockState(), Blocks.OAK_PLANKS.defaultBlockState(), false);
                this.generateBox(level, box, 4, 5, 12, 9, 5, 13, Blocks.OAK_PLANKS.defaultBlockState(), Blocks.OAK_PLANKS.defaultBlockState(), false);
                this.placeBlock(level, Blocks.OAK_PLANKS.defaultBlockState(), 9, 5, 11, box);
                this.placeBlock(level, Blocks.OAK_PLANKS.defaultBlockState(), 8, 5, 11, box);
                this.placeBlock(level, Blocks.OAK_PLANKS.defaultBlockState(), 9, 5, 10, box);
                final BlockState blockState = ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.OAK_FENCE.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.WEST, true)).setValue((Property<Comparable>)CrossCollisionBlock.EAST, true);
                final BlockState blockState2 = ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.OAK_FENCE.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.NORTH, true)).setValue((Property<Comparable>)CrossCollisionBlock.SOUTH, true);
                this.generateBox(level, box, 3, 6, 3, 3, 6, 11, blockState2, blockState2, false);
                this.generateBox(level, box, 10, 6, 3, 10, 6, 9, blockState2, blockState2, false);
                this.generateBox(level, box, 4, 6, 2, 9, 6, 2, blockState, blockState, false);
                this.generateBox(level, box, 4, 6, 12, 7, 6, 12, blockState, blockState, false);
                this.placeBlock(level, ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.OAK_FENCE.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.NORTH, true)).setValue((Property<Comparable>)CrossCollisionBlock.EAST, true), 3, 6, 2, box);
                this.placeBlock(level, ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.OAK_FENCE.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.SOUTH, true)).setValue((Property<Comparable>)CrossCollisionBlock.EAST, true), 3, 6, 12, box);
                this.placeBlock(level, ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.OAK_FENCE.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.NORTH, true)).setValue((Property<Comparable>)CrossCollisionBlock.WEST, true), 10, 6, 2, box);
                for (int i5 = 0; i5 <= 2; ++i5) {
                    this.placeBlock(level, ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.OAK_FENCE.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.SOUTH, true)).setValue((Property<Comparable>)CrossCollisionBlock.WEST, true), 8 + i5, 6, 12 - i5, box);
                    if (i5 != 2) {
                        this.placeBlock(level, ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.OAK_FENCE.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.NORTH, true)).setValue((Property<Comparable>)CrossCollisionBlock.EAST, true), 8 + i5, 6, 11 - i5, box);
                    }
                }
                final BlockState blockState3 = ((StateHolder<O, BlockState>)Blocks.LADDER.defaultBlockState()).setValue(LadderBlock.FACING, Direction.SOUTH);
                this.placeBlock(level, blockState3, 10, 1, 13, box);
                this.placeBlock(level, blockState3, 10, 2, 13, box);
                this.placeBlock(level, blockState3, 10, 3, 13, box);
                this.placeBlock(level, blockState3, 10, 4, 13, box);
                this.placeBlock(level, blockState3, 10, 5, 13, box);
                this.placeBlock(level, blockState3, 10, 6, 13, box);
                this.placeBlock(level, blockState3, 10, 7, 13, box);
                final int i6 = 7;
                final int i7 = 7;
                final BlockState blockState4 = ((StateHolder<O, BlockState>)Blocks.OAK_FENCE.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.EAST, true);
                this.placeBlock(level, blockState4, 6, 9, 7, box);
                final BlockState blockState5 = ((StateHolder<O, BlockState>)Blocks.OAK_FENCE.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.WEST, true);
                this.placeBlock(level, blockState5, 7, 9, 7, box);
                this.placeBlock(level, blockState4, 6, 8, 7, box);
                this.placeBlock(level, blockState5, 7, 8, 7, box);
                final BlockState blockState6 = ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)blockState2).setValue((Property<Comparable>)CrossCollisionBlock.WEST, true)).setValue((Property<Comparable>)CrossCollisionBlock.EAST, true);
                this.placeBlock(level, blockState6, 6, 7, 7, box);
                this.placeBlock(level, blockState6, 7, 7, 7, box);
                this.placeBlock(level, blockState4, 5, 7, 7, box);
                this.placeBlock(level, blockState5, 8, 7, 7, box);
                this.placeBlock(level, ((StateHolder<O, BlockState>)blockState4).setValue((Property<Comparable>)CrossCollisionBlock.NORTH, true), 6, 7, 6, box);
                this.placeBlock(level, ((StateHolder<O, BlockState>)blockState4).setValue((Property<Comparable>)CrossCollisionBlock.SOUTH, true), 6, 7, 8, box);
                this.placeBlock(level, ((StateHolder<O, BlockState>)blockState5).setValue((Property<Comparable>)CrossCollisionBlock.NORTH, true), 7, 7, 6, box);
                this.placeBlock(level, ((StateHolder<O, BlockState>)blockState5).setValue((Property<Comparable>)CrossCollisionBlock.SOUTH, true), 7, 7, 8, box);
                final BlockState blockState7 = Blocks.TORCH.defaultBlockState();
                this.placeBlock(level, blockState7, 5, 8, 7, box);
                this.placeBlock(level, blockState7, 8, 8, 7, box);
                this.placeBlock(level, blockState7, 6, 8, 6, box);
                this.placeBlock(level, blockState7, 6, 8, 8, box);
                this.placeBlock(level, blockState7, 7, 8, 6, box);
                this.placeBlock(level, blockState7, 7, 8, 8, box);
            }
            this.createChest(level, box, random, 3, 3, 5, BuiltInLootTables.STRONGHOLD_LIBRARY);
            if (this.isTall) {
                this.placeBlock(level, StructurePiece.CAVE_AIR, 12, 9, 1, box);
                this.createChest(level, box, random, 12, 8, 1, BuiltInLootTables.STRONGHOLD_LIBRARY);
            }
        }
    }
    
    static class PieceWeight
    {
        public final Class<? extends StrongholdPiece> pieceClass;
        public final int weight;
        public int placeCount;
        public final int maxPlaceCount;
        
        public PieceWeight(final Class<? extends StrongholdPiece> pieceClass, final int weight, final int maxPlaceCount) {
            this.pieceClass = pieceClass;
            this.weight = weight;
            this.maxPlaceCount = maxPlaceCount;
        }
        
        public boolean doPlace(final int genDepth) {
            return this.maxPlaceCount == 0 || this.placeCount < this.maxPlaceCount;
        }
        
        public boolean isValid() {
            return this.maxPlaceCount == 0 || this.placeCount < this.maxPlaceCount;
        }
    }
    
    public static class PortalRoom extends StrongholdPiece
    {
        protected static final int WIDTH = 11;
        protected static final int HEIGHT = 8;
        protected static final int DEPTH = 16;
        private boolean hasPlacedSpawner;
        
        public PortalRoom(final int genDepth, final BoundingBox box, final Direction orientation) {
            super(StructurePieceType.STRONGHOLD_PORTAL_ROOM, genDepth, box);
            this.setOrientation(orientation);
        }
        
        public PortalRoom(final CompoundTag tag) {
            super(StructurePieceType.STRONGHOLD_PORTAL_ROOM, tag);
            this.hasPlacedSpawner = tag.getBooleanOr("Mob", false);
        }
        
        @Override
        protected void addAdditionalSaveData(final StructurePieceSerializationContext context, final CompoundTag tag) {
            super.addAdditionalSaveData(context, tag);
            tag.putBoolean("Mob", this.hasPlacedSpawner);
        }
        
        @Override
        public void addChildren(final StructurePiece piece, final StructurePieceAccessor pieces, final RandomSource random) {
            if (piece != null) {
                ((StartPiece)piece).portalRoomPiece = this;
            }
        }
        
        public static PortalRoom createPiece(final StructurePieceAccessor pieces, final int x, final int y, final int z, final Direction orientation, final int genDepth) {
            final BoundingBox boundingBox = BoundingBox.orientBox(x, y, z, -4, -1, 0, 11, 8, 16, orientation);
            return (StrongholdPiece.isOkBox(boundingBox) && pieces.findCollisionPiece(boundingBox) == null) ? new PortalRoom(genDepth, boundingBox, orientation) : null;
        }
        
        @Override
        public void postProcess(final WorldGenLevel level, final StructureManager structureManager, final ChunkGenerator generator, final RandomSource random, final BoundingBox box, final ChunkPos chunkPos, final BlockPos pos) {
            this.generateBox(level, box, 0, 0, 0, 10, 7, 15, false, random, StrongholdPieces.SMOOTH_STONE_SELECTOR);
            this.generateSmallDoor(level, random, box, SmallDoorType.GRATES, 4, 1, 0);
            final int i = 6;
            this.generateBox(level, box, 1, 6, 1, 1, 6, 14, false, random, StrongholdPieces.SMOOTH_STONE_SELECTOR);
            this.generateBox(level, box, 9, 6, 1, 9, 6, 14, false, random, StrongholdPieces.SMOOTH_STONE_SELECTOR);
            this.generateBox(level, box, 2, 6, 1, 8, 6, 2, false, random, StrongholdPieces.SMOOTH_STONE_SELECTOR);
            this.generateBox(level, box, 2, 6, 14, 8, 6, 14, false, random, StrongholdPieces.SMOOTH_STONE_SELECTOR);
            this.generateBox(level, box, 1, 1, 1, 2, 1, 4, false, random, StrongholdPieces.SMOOTH_STONE_SELECTOR);
            this.generateBox(level, box, 8, 1, 1, 9, 1, 4, false, random, StrongholdPieces.SMOOTH_STONE_SELECTOR);
            this.generateBox(level, box, 1, 1, 1, 1, 1, 3, Blocks.LAVA.defaultBlockState(), Blocks.LAVA.defaultBlockState(), false);
            this.generateBox(level, box, 9, 1, 1, 9, 1, 3, Blocks.LAVA.defaultBlockState(), Blocks.LAVA.defaultBlockState(), false);
            this.generateBox(level, box, 3, 1, 8, 7, 1, 12, false, random, StrongholdPieces.SMOOTH_STONE_SELECTOR);
            this.generateBox(level, box, 4, 1, 9, 6, 1, 11, Blocks.LAVA.defaultBlockState(), Blocks.LAVA.defaultBlockState(), false);
            final BlockState blockState = ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.IRON_BARS.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.NORTH, true)).setValue((Property<Comparable>)CrossCollisionBlock.SOUTH, true);
            final BlockState blockState2 = ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.IRON_BARS.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.WEST, true)).setValue((Property<Comparable>)CrossCollisionBlock.EAST, true);
            for (int i2 = 3; i2 < 14; i2 += 2) {
                this.generateBox(level, box, 0, 3, i2, 0, 4, i2, blockState, blockState, false);
                this.generateBox(level, box, 10, 3, i2, 10, 4, i2, blockState, blockState, false);
            }
            for (int i2 = 2; i2 < 9; i2 += 2) {
                this.generateBox(level, box, i2, 3, 15, i2, 4, 15, blockState2, blockState2, false);
            }
            final BlockState blockState3 = ((StateHolder<O, BlockState>)Blocks.STONE_BRICK_STAIRS.defaultBlockState()).setValue(StairBlock.FACING, Direction.NORTH);
            this.generateBox(level, box, 4, 1, 5, 6, 1, 7, false, random, StrongholdPieces.SMOOTH_STONE_SELECTOR);
            this.generateBox(level, box, 4, 2, 6, 6, 2, 7, false, random, StrongholdPieces.SMOOTH_STONE_SELECTOR);
            this.generateBox(level, box, 4, 3, 7, 6, 3, 7, false, random, StrongholdPieces.SMOOTH_STONE_SELECTOR);
            for (int i3 = 4; i3 <= 6; ++i3) {
                this.placeBlock(level, blockState3, i3, 1, 4, box);
                this.placeBlock(level, blockState3, i3, 2, 5, box);
                this.placeBlock(level, blockState3, i3, 3, 6, box);
            }
            final BlockState blockState4 = ((StateHolder<O, BlockState>)Blocks.END_PORTAL_FRAME.defaultBlockState()).setValue(EndPortalFrameBlock.FACING, Direction.NORTH);
            final BlockState blockState5 = ((StateHolder<O, BlockState>)Blocks.END_PORTAL_FRAME.defaultBlockState()).setValue(EndPortalFrameBlock.FACING, Direction.SOUTH);
            final BlockState blockState6 = ((StateHolder<O, BlockState>)Blocks.END_PORTAL_FRAME.defaultBlockState()).setValue(EndPortalFrameBlock.FACING, Direction.EAST);
            final BlockState blockState7 = ((StateHolder<O, BlockState>)Blocks.END_PORTAL_FRAME.defaultBlockState()).setValue(EndPortalFrameBlock.FACING, Direction.WEST);
            boolean flag = true;
            final boolean[] flags = new boolean[12];
            for (int i4 = 0; i4 < flags.length; ++i4) {
                flags[i4] = (random.nextFloat() > 0.9f);
                flag &= flags[i4];
            }
            this.placeBlock(level, ((StateHolder<O, BlockState>)blockState4).setValue((Property<Comparable>)EndPortalFrameBlock.HAS_EYE, flags[0]), 4, 3, 8, box);
            this.placeBlock(level, ((StateHolder<O, BlockState>)blockState4).setValue((Property<Comparable>)EndPortalFrameBlock.HAS_EYE, flags[1]), 5, 3, 8, box);
            this.placeBlock(level, ((StateHolder<O, BlockState>)blockState4).setValue((Property<Comparable>)EndPortalFrameBlock.HAS_EYE, flags[2]), 6, 3, 8, box);
            this.placeBlock(level, ((StateHolder<O, BlockState>)blockState5).setValue((Property<Comparable>)EndPortalFrameBlock.HAS_EYE, flags[3]), 4, 3, 12, box);
            this.placeBlock(level, ((StateHolder<O, BlockState>)blockState5).setValue((Property<Comparable>)EndPortalFrameBlock.HAS_EYE, flags[4]), 5, 3, 12, box);
            this.placeBlock(level, ((StateHolder<O, BlockState>)blockState5).setValue((Property<Comparable>)EndPortalFrameBlock.HAS_EYE, flags[5]), 6, 3, 12, box);
            this.placeBlock(level, ((StateHolder<O, BlockState>)blockState6).setValue((Property<Comparable>)EndPortalFrameBlock.HAS_EYE, flags[6]), 3, 3, 9, box);
            this.placeBlock(level, ((StateHolder<O, BlockState>)blockState6).setValue((Property<Comparable>)EndPortalFrameBlock.HAS_EYE, flags[7]), 3, 3, 10, box);
            this.placeBlock(level, ((StateHolder<O, BlockState>)blockState6).setValue((Property<Comparable>)EndPortalFrameBlock.HAS_EYE, flags[8]), 3, 3, 11, box);
            this.placeBlock(level, ((StateHolder<O, BlockState>)blockState7).setValue((Property<Comparable>)EndPortalFrameBlock.HAS_EYE, flags[9]), 7, 3, 9, box);
            this.placeBlock(level, ((StateHolder<O, BlockState>)blockState7).setValue((Property<Comparable>)EndPortalFrameBlock.HAS_EYE, flags[10]), 7, 3, 10, box);
            this.placeBlock(level, ((StateHolder<O, BlockState>)blockState7).setValue((Property<Comparable>)EndPortalFrameBlock.HAS_EYE, flags[11]), 7, 3, 11, box);
            if (flag) {
                final BlockState blockState8 = Blocks.END_PORTAL.defaultBlockState();
                this.placeBlock(level, blockState8, 4, 3, 9, box);
                this.placeBlock(level, blockState8, 5, 3, 9, box);
                this.placeBlock(level, blockState8, 6, 3, 9, box);
                this.placeBlock(level, blockState8, 4, 3, 10, box);
                this.placeBlock(level, blockState8, 5, 3, 10, box);
                this.placeBlock(level, blockState8, 6, 3, 10, box);
                this.placeBlock(level, blockState8, 4, 3, 11, box);
                this.placeBlock(level, blockState8, 5, 3, 11, box);
                this.placeBlock(level, blockState8, 6, 3, 11, box);
            }
            if (!this.hasPlacedSpawner) {
                final BlockPos worldPos = this.getWorldPos(5, 3, 6);
                if (box.isInside(worldPos)) {
                    this.hasPlacedSpawner = true;
                    this.placeCraftSpawner(level, worldPos, EntityType.SILVERFISH, 2);
                }
            }
        }
    }
    
    public static class PrisonHall extends StrongholdPiece
    {
        protected static final int WIDTH = 9;
        protected static final int HEIGHT = 5;
        protected static final int DEPTH = 11;
        
        public PrisonHall(final int genDepth, final RandomSource random, final BoundingBox box, final Direction orientation) {
            super(StructurePieceType.STRONGHOLD_PRISON_HALL, genDepth, box);
            this.setOrientation(orientation);
            super.entryDoor = this.randomSmallDoor(random);
        }
        
        public PrisonHall(final CompoundTag tag) {
            super(StructurePieceType.STRONGHOLD_PRISON_HALL, tag);
        }
        
        @Override
        public void addChildren(final StructurePiece piece, final StructurePieceAccessor pieces, final RandomSource random) {
            this.generateSmallDoorChildForward((StartPiece)piece, pieces, random, 1, 1);
        }
        
        public static PrisonHall createPiece(final StructurePieceAccessor pieces, final RandomSource random, final int x, final int y, final int z, final Direction orientation, final int genDepth) {
            final BoundingBox boundingBox = BoundingBox.orientBox(x, y, z, -1, -1, 0, 9, 5, 11, orientation);
            return (StrongholdPiece.isOkBox(boundingBox) && pieces.findCollisionPiece(boundingBox) == null) ? new PrisonHall(genDepth, random, boundingBox, orientation) : null;
        }
        
        @Override
        public void postProcess(final WorldGenLevel level, final StructureManager structureManager, final ChunkGenerator generator, final RandomSource random, final BoundingBox box, final ChunkPos chunkPos, final BlockPos pos) {
            this.generateBox(level, box, 0, 0, 0, 8, 4, 10, true, random, StrongholdPieces.SMOOTH_STONE_SELECTOR);
            this.generateSmallDoor(level, random, box, super.entryDoor, 1, 1, 0);
            this.generateBox(level, box, 1, 1, 10, 3, 3, 10, StructurePiece.CAVE_AIR, StructurePiece.CAVE_AIR, false);
            this.generateBox(level, box, 4, 1, 1, 4, 3, 1, false, random, StrongholdPieces.SMOOTH_STONE_SELECTOR);
            this.generateBox(level, box, 4, 1, 3, 4, 3, 3, false, random, StrongholdPieces.SMOOTH_STONE_SELECTOR);
            this.generateBox(level, box, 4, 1, 7, 4, 3, 7, false, random, StrongholdPieces.SMOOTH_STONE_SELECTOR);
            this.generateBox(level, box, 4, 1, 9, 4, 3, 9, false, random, StrongholdPieces.SMOOTH_STONE_SELECTOR);
            for (int i = 1; i <= 3; ++i) {
                this.placeBlock(level, ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.IRON_BARS.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.NORTH, true)).setValue((Property<Comparable>)CrossCollisionBlock.SOUTH, true), 4, i, 4, box);
                this.placeBlock(level, ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.IRON_BARS.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.NORTH, true)).setValue((Property<Comparable>)CrossCollisionBlock.SOUTH, true)).setValue((Property<Comparable>)CrossCollisionBlock.EAST, true), 4, i, 5, box);
                this.placeBlock(level, ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.IRON_BARS.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.NORTH, true)).setValue((Property<Comparable>)CrossCollisionBlock.SOUTH, true), 4, i, 6, box);
                this.placeBlock(level, ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.IRON_BARS.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.WEST, true)).setValue((Property<Comparable>)CrossCollisionBlock.EAST, true), 5, i, 5, box);
                this.placeBlock(level, ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.IRON_BARS.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.WEST, true)).setValue((Property<Comparable>)CrossCollisionBlock.EAST, true), 6, i, 5, box);
                this.placeBlock(level, ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.IRON_BARS.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.WEST, true)).setValue((Property<Comparable>)CrossCollisionBlock.EAST, true), 7, i, 5, box);
            }
            this.placeBlock(level, ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.IRON_BARS.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.NORTH, true)).setValue((Property<Comparable>)CrossCollisionBlock.SOUTH, true), 4, 3, 2, box);
            this.placeBlock(level, ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.IRON_BARS.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.NORTH, true)).setValue((Property<Comparable>)CrossCollisionBlock.SOUTH, true), 4, 3, 8, box);
            final BlockState blockState = ((StateHolder<O, BlockState>)Blocks.IRON_DOOR.defaultBlockState()).setValue(DoorBlock.FACING, Direction.WEST);
            final BlockState blockState2 = ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.IRON_DOOR.defaultBlockState()).setValue(DoorBlock.FACING, Direction.WEST)).setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER);
            this.placeBlock(level, blockState, 4, 1, 2, box);
            this.placeBlock(level, blockState2, 4, 2, 2, box);
            this.placeBlock(level, blockState, 4, 1, 8, box);
            this.placeBlock(level, blockState2, 4, 2, 8, box);
        }
    }
    
    public static class RightTurn extends Turn
    {
        public RightTurn(final int genDepth, final RandomSource random, final BoundingBox box, final Direction orientation) {
            super(StructurePieceType.STRONGHOLD_RIGHT_TURN, genDepth, box);
            this.setOrientation(orientation);
            super.entryDoor = this.randomSmallDoor(random);
        }
        
        public RightTurn(final CompoundTag tag) {
            super(StructurePieceType.STRONGHOLD_RIGHT_TURN, tag);
        }
        
        @Override
        public void addChildren(final StructurePiece piece, final StructurePieceAccessor pieces, final RandomSource random) {
            final Direction orientation = this.getOrientation();
            if (orientation != Direction.NORTH && orientation != Direction.EAST) {
                this.generateSmallDoorChildLeft((StartPiece)piece, pieces, random, 1, 1);
            }
            else {
                this.generateSmallDoorChildRight((StartPiece)piece, pieces, random, 1, 1);
            }
        }
        
        public static RightTurn createPiece(final StructurePieceAccessor pieces, final RandomSource random, final int x, final int y, final int z, final Direction orientation, final int genDepth) {
            final BoundingBox boundingBox = BoundingBox.orientBox(x, y, z, -1, -1, 0, 5, 5, 5, orientation);
            return (StrongholdPiece.isOkBox(boundingBox) && pieces.findCollisionPiece(boundingBox) == null) ? new RightTurn(genDepth, random, boundingBox, orientation) : null;
        }
        
        @Override
        public void postProcess(final WorldGenLevel level, final StructureManager structureManager, final ChunkGenerator generator, final RandomSource random, final BoundingBox box, final ChunkPos chunkPos, final BlockPos pos) {
            this.generateBox(level, box, 0, 0, 0, 4, 4, 4, true, random, StrongholdPieces.SMOOTH_STONE_SELECTOR);
            this.generateSmallDoor(level, random, box, super.entryDoor, 1, 1, 0);
            final Direction orientation = this.getOrientation();
            if (orientation != Direction.NORTH && orientation != Direction.EAST) {
                this.generateBox(level, box, 0, 1, 1, 0, 3, 3, StructurePiece.CAVE_AIR, StructurePiece.CAVE_AIR, false);
            }
            else {
                this.generateBox(level, box, 4, 1, 1, 4, 3, 3, StructurePiece.CAVE_AIR, StructurePiece.CAVE_AIR, false);
            }
        }
    }
    
    public static class RoomCrossing extends StrongholdPiece
    {
        protected static final int WIDTH = 11;
        protected static final int HEIGHT = 7;
        protected static final int DEPTH = 11;
        protected final int type;
        
        public RoomCrossing(final int genDepth, final RandomSource random, final BoundingBox box, final Direction orientation) {
            super(StructurePieceType.STRONGHOLD_ROOM_CROSSING, genDepth, box);
            this.setOrientation(orientation);
            super.entryDoor = this.randomSmallDoor(random);
            this.type = random.nextInt(5);
        }
        
        public RoomCrossing(final CompoundTag tag) {
            super(StructurePieceType.STRONGHOLD_ROOM_CROSSING, tag);
            this.type = tag.getIntOr("Type", 0);
        }
        
        @Override
        protected void addAdditionalSaveData(final StructurePieceSerializationContext context, final CompoundTag tag) {
            super.addAdditionalSaveData(context, tag);
            tag.putInt("Type", this.type);
        }
        
        @Override
        public void addChildren(final StructurePiece piece, final StructurePieceAccessor pieces, final RandomSource random) {
            this.generateSmallDoorChildForward((StartPiece)piece, pieces, random, 4, 1);
            this.generateSmallDoorChildLeft((StartPiece)piece, pieces, random, 1, 4);
            this.generateSmallDoorChildRight((StartPiece)piece, pieces, random, 1, 4);
        }
        
        public static RoomCrossing createPiece(final StructurePieceAccessor pieces, final RandomSource random, final int x, final int y, final int z, final Direction orientation, final int genDepth) {
            final BoundingBox boundingBox = BoundingBox.orientBox(x, y, z, -4, -1, 0, 11, 7, 11, orientation);
            return (StrongholdPiece.isOkBox(boundingBox) && pieces.findCollisionPiece(boundingBox) == null) ? new RoomCrossing(genDepth, random, boundingBox, orientation) : null;
        }
        
        @Override
        public void postProcess(final WorldGenLevel level, final StructureManager structureManager, final ChunkGenerator generator, final RandomSource random, final BoundingBox box, final ChunkPos chunkPos, final BlockPos pos) {
            this.generateBox(level, box, 0, 0, 0, 10, 6, 10, true, random, StrongholdPieces.SMOOTH_STONE_SELECTOR);
            this.generateSmallDoor(level, random, box, super.entryDoor, 4, 1, 0);
            this.generateBox(level, box, 4, 1, 10, 6, 3, 10, StructurePiece.CAVE_AIR, StructurePiece.CAVE_AIR, false);
            this.generateBox(level, box, 0, 1, 4, 0, 3, 6, StructurePiece.CAVE_AIR, StructurePiece.CAVE_AIR, false);
            this.generateBox(level, box, 10, 1, 4, 10, 3, 6, StructurePiece.CAVE_AIR, StructurePiece.CAVE_AIR, false);
            switch (this.type) {
                case 0: {
                    this.placeBlock(level, Blocks.STONE_BRICKS.defaultBlockState(), 5, 1, 5, box);
                    this.placeBlock(level, Blocks.STONE_BRICKS.defaultBlockState(), 5, 2, 5, box);
                    this.placeBlock(level, Blocks.STONE_BRICKS.defaultBlockState(), 5, 3, 5, box);
                    this.placeBlock(level, ((StateHolder<O, BlockState>)Blocks.WALL_TORCH.defaultBlockState()).setValue(WallTorchBlock.FACING, Direction.WEST), 4, 3, 5, box);
                    this.placeBlock(level, ((StateHolder<O, BlockState>)Blocks.WALL_TORCH.defaultBlockState()).setValue(WallTorchBlock.FACING, Direction.EAST), 6, 3, 5, box);
                    this.placeBlock(level, ((StateHolder<O, BlockState>)Blocks.WALL_TORCH.defaultBlockState()).setValue(WallTorchBlock.FACING, Direction.SOUTH), 5, 3, 4, box);
                    this.placeBlock(level, ((StateHolder<O, BlockState>)Blocks.WALL_TORCH.defaultBlockState()).setValue(WallTorchBlock.FACING, Direction.NORTH), 5, 3, 6, box);
                    this.placeBlock(level, Blocks.SMOOTH_STONE_SLAB.defaultBlockState(), 4, 1, 4, box);
                    this.placeBlock(level, Blocks.SMOOTH_STONE_SLAB.defaultBlockState(), 4, 1, 5, box);
                    this.placeBlock(level, Blocks.SMOOTH_STONE_SLAB.defaultBlockState(), 4, 1, 6, box);
                    this.placeBlock(level, Blocks.SMOOTH_STONE_SLAB.defaultBlockState(), 6, 1, 4, box);
                    this.placeBlock(level, Blocks.SMOOTH_STONE_SLAB.defaultBlockState(), 6, 1, 5, box);
                    this.placeBlock(level, Blocks.SMOOTH_STONE_SLAB.defaultBlockState(), 6, 1, 6, box);
                    this.placeBlock(level, Blocks.SMOOTH_STONE_SLAB.defaultBlockState(), 5, 1, 4, box);
                    this.placeBlock(level, Blocks.SMOOTH_STONE_SLAB.defaultBlockState(), 5, 1, 6, box);
                    break;
                }
                case 1: {
                    for (int i = 0; i < 5; ++i) {
                        this.placeBlock(level, Blocks.STONE_BRICKS.defaultBlockState(), 3, 1, 3 + i, box);
                        this.placeBlock(level, Blocks.STONE_BRICKS.defaultBlockState(), 7, 1, 3 + i, box);
                        this.placeBlock(level, Blocks.STONE_BRICKS.defaultBlockState(), 3 + i, 1, 3, box);
                        this.placeBlock(level, Blocks.STONE_BRICKS.defaultBlockState(), 3 + i, 1, 7, box);
                    }
                    this.placeBlock(level, Blocks.STONE_BRICKS.defaultBlockState(), 5, 1, 5, box);
                    this.placeBlock(level, Blocks.STONE_BRICKS.defaultBlockState(), 5, 2, 5, box);
                    this.placeBlock(level, Blocks.STONE_BRICKS.defaultBlockState(), 5, 3, 5, box);
                    this.placeBlock(level, Blocks.WATER.defaultBlockState(), 5, 4, 5, box);
                    break;
                }
                case 2: {
                    for (int i = 1; i <= 9; ++i) {
                        this.placeBlock(level, Blocks.COBBLESTONE.defaultBlockState(), 1, 3, i, box);
                        this.placeBlock(level, Blocks.COBBLESTONE.defaultBlockState(), 9, 3, i, box);
                    }
                    for (int i = 1; i <= 9; ++i) {
                        this.placeBlock(level, Blocks.COBBLESTONE.defaultBlockState(), i, 3, 1, box);
                        this.placeBlock(level, Blocks.COBBLESTONE.defaultBlockState(), i, 3, 9, box);
                    }
                    this.placeBlock(level, Blocks.COBBLESTONE.defaultBlockState(), 5, 1, 4, box);
                    this.placeBlock(level, Blocks.COBBLESTONE.defaultBlockState(), 5, 1, 6, box);
                    this.placeBlock(level, Blocks.COBBLESTONE.defaultBlockState(), 5, 3, 4, box);
                    this.placeBlock(level, Blocks.COBBLESTONE.defaultBlockState(), 5, 3, 6, box);
                    this.placeBlock(level, Blocks.COBBLESTONE.defaultBlockState(), 4, 1, 5, box);
                    this.placeBlock(level, Blocks.COBBLESTONE.defaultBlockState(), 6, 1, 5, box);
                    this.placeBlock(level, Blocks.COBBLESTONE.defaultBlockState(), 4, 3, 5, box);
                    this.placeBlock(level, Blocks.COBBLESTONE.defaultBlockState(), 6, 3, 5, box);
                    for (int i = 1; i <= 3; ++i) {
                        this.placeBlock(level, Blocks.COBBLESTONE.defaultBlockState(), 4, i, 4, box);
                        this.placeBlock(level, Blocks.COBBLESTONE.defaultBlockState(), 6, i, 4, box);
                        this.placeBlock(level, Blocks.COBBLESTONE.defaultBlockState(), 4, i, 6, box);
                        this.placeBlock(level, Blocks.COBBLESTONE.defaultBlockState(), 6, i, 6, box);
                    }
                    this.placeBlock(level, Blocks.WALL_TORCH.defaultBlockState(), 5, 3, 5, box);
                    for (int i = 2; i <= 8; ++i) {
                        this.placeBlock(level, Blocks.OAK_PLANKS.defaultBlockState(), 2, 3, i, box);
                        this.placeBlock(level, Blocks.OAK_PLANKS.defaultBlockState(), 3, 3, i, box);
                        if (i <= 3 || i >= 7) {
                            this.placeBlock(level, Blocks.OAK_PLANKS.defaultBlockState(), 4, 3, i, box);
                            this.placeBlock(level, Blocks.OAK_PLANKS.defaultBlockState(), 5, 3, i, box);
                            this.placeBlock(level, Blocks.OAK_PLANKS.defaultBlockState(), 6, 3, i, box);
                        }
                        this.placeBlock(level, Blocks.OAK_PLANKS.defaultBlockState(), 7, 3, i, box);
                        this.placeBlock(level, Blocks.OAK_PLANKS.defaultBlockState(), 8, 3, i, box);
                    }
                    final BlockState blockState = ((StateHolder<O, BlockState>)Blocks.LADDER.defaultBlockState()).setValue(LadderBlock.FACING, Direction.WEST);
                    this.placeBlock(level, blockState, 9, 1, 3, box);
                    this.placeBlock(level, blockState, 9, 2, 3, box);
                    this.placeBlock(level, blockState, 9, 3, 3, box);
                    this.createChest(level, box, random, 3, 4, 8, BuiltInLootTables.STRONGHOLD_CROSSING);
                    break;
                }
            }
        }
    }
    
    static class SmoothStoneSelector extends StructurePiece.BlockSelector
    {
        @Override
        public void next(final RandomSource random, final int x, final int y, final int z, final boolean wall) {
            if (wall) {
                final float randomFloat = random.nextFloat();
                if (randomFloat < 0.2f) {
                    super.next = Blocks.CRACKED_STONE_BRICKS.defaultBlockState();
                }
                else if (randomFloat < 0.5f) {
                    super.next = Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
                }
                else if (randomFloat < 0.55f) {
                    super.next = Blocks.INFESTED_STONE_BRICKS.defaultBlockState();
                }
                else {
                    super.next = Blocks.STONE_BRICKS.defaultBlockState();
                }
            }
            else {
                super.next = Blocks.CAVE_AIR.defaultBlockState();
            }
        }
    }
    
    public static class StairsDown extends StrongholdPiece
    {
        private static final int WIDTH = 5;
        private static final int HEIGHT = 11;
        private static final int DEPTH = 5;
        private final boolean isSource;
        
        public StairsDown(final StructurePieceType type, final int genDepth, final int x, final int z, final Direction orientation) {
            super(type, genDepth, StructurePiece.makeBoundingBox(x, 64, z, orientation, 5, 11, 5));
            this.isSource = true;
            this.setOrientation(orientation);
            super.entryDoor = SmallDoorType.OPENING;
        }
        
        public StairsDown(final int genDepth, final RandomSource random, final BoundingBox box, final Direction orientation) {
            super(StructurePieceType.STRONGHOLD_STAIRS_DOWN, genDepth, box);
            this.isSource = false;
            this.setOrientation(orientation);
            super.entryDoor = this.randomSmallDoor(random);
        }
        
        public StairsDown(final StructurePieceType type, final CompoundTag tag) {
            super(type, tag);
            this.isSource = tag.getBooleanOr("Source", false);
        }
        
        public StairsDown(final CompoundTag tag) {
            this(StructurePieceType.STRONGHOLD_STAIRS_DOWN, tag);
        }
        
        @Override
        protected void addAdditionalSaveData(final StructurePieceSerializationContext context, final CompoundTag tag) {
            super.addAdditionalSaveData(context, tag);
            tag.putBoolean("Source", this.isSource);
        }
        
        @Override
        public void addChildren(final StructurePiece piece, final StructurePieceAccessor pieces, final RandomSource random) {
            if (this.isSource) {
                StrongholdPieces.imposedPiece = FiveCrossing.class;
            }
            this.generateSmallDoorChildForward((StartPiece)piece, pieces, random, 1, 1);
        }
        
        public static StairsDown createPiece(final StructurePieceAccessor pieces, final RandomSource random, final int x, final int y, final int z, final Direction orientation, final int genDepth) {
            final BoundingBox boundingBox = BoundingBox.orientBox(x, y, z, -1, -7, 0, 5, 11, 5, orientation);
            return (StrongholdPiece.isOkBox(boundingBox) && pieces.findCollisionPiece(boundingBox) == null) ? new StairsDown(genDepth, random, boundingBox, orientation) : null;
        }
        
        @Override
        public void postProcess(final WorldGenLevel level, final StructureManager structureManager, final ChunkGenerator generator, final RandomSource random, final BoundingBox box, final ChunkPos chunkPos, final BlockPos pos) {
            this.generateBox(level, box, 0, 0, 0, 4, 10, 4, true, random, StrongholdPieces.SMOOTH_STONE_SELECTOR);
            this.generateSmallDoor(level, random, box, super.entryDoor, 1, 7, 0);
            this.generateSmallDoor(level, random, box, SmallDoorType.OPENING, 1, 1, 4);
            this.placeBlock(level, Blocks.STONE_BRICKS.defaultBlockState(), 2, 6, 1, box);
            this.placeBlock(level, Blocks.STONE_BRICKS.defaultBlockState(), 1, 5, 1, box);
            this.placeBlock(level, Blocks.SMOOTH_STONE_SLAB.defaultBlockState(), 1, 6, 1, box);
            this.placeBlock(level, Blocks.STONE_BRICKS.defaultBlockState(), 1, 5, 2, box);
            this.placeBlock(level, Blocks.STONE_BRICKS.defaultBlockState(), 1, 4, 3, box);
            this.placeBlock(level, Blocks.SMOOTH_STONE_SLAB.defaultBlockState(), 1, 5, 3, box);
            this.placeBlock(level, Blocks.STONE_BRICKS.defaultBlockState(), 2, 4, 3, box);
            this.placeBlock(level, Blocks.STONE_BRICKS.defaultBlockState(), 3, 3, 3, box);
            this.placeBlock(level, Blocks.SMOOTH_STONE_SLAB.defaultBlockState(), 3, 4, 3, box);
            this.placeBlock(level, Blocks.STONE_BRICKS.defaultBlockState(), 3, 3, 2, box);
            this.placeBlock(level, Blocks.STONE_BRICKS.defaultBlockState(), 3, 2, 1, box);
            this.placeBlock(level, Blocks.SMOOTH_STONE_SLAB.defaultBlockState(), 3, 3, 1, box);
            this.placeBlock(level, Blocks.STONE_BRICKS.defaultBlockState(), 2, 2, 1, box);
            this.placeBlock(level, Blocks.STONE_BRICKS.defaultBlockState(), 1, 1, 1, box);
            this.placeBlock(level, Blocks.SMOOTH_STONE_SLAB.defaultBlockState(), 1, 2, 1, box);
            this.placeBlock(level, Blocks.STONE_BRICKS.defaultBlockState(), 1, 1, 2, box);
            this.placeBlock(level, Blocks.SMOOTH_STONE_SLAB.defaultBlockState(), 1, 1, 3, box);
        }
    }
    
    public static class StartPiece extends StairsDown
    {
        public PieceWeight previousPiece;
        public PortalRoom portalRoomPiece;
        public final List<StructurePiece> pendingChildren;
        
        public StartPiece(final RandomSource random, final int x, final int z) {
            super(StructurePieceType.STRONGHOLD_START, 0, x, z, StructurePiece.getRandomHorizontalDirection(random));
            this.pendingChildren = (List<StructurePiece>)Lists.newArrayList();
        }
        
        public StartPiece(final CompoundTag tag) {
            super(StructurePieceType.STRONGHOLD_START, tag);
            this.pendingChildren = (List<StructurePiece>)Lists.newArrayList();
        }
        
        @Override
        public BlockPos getLocatorPosition() {
            return (this.portalRoomPiece != null) ? this.portalRoomPiece.getLocatorPosition() : super.getLocatorPosition();
        }
    }
    
    public static class Straight extends StrongholdPiece
    {
        private static final int WIDTH = 5;
        private static final int HEIGHT = 5;
        private static final int DEPTH = 7;
        private final boolean leftChild;
        private final boolean rightChild;
        
        public Straight(final int genDepth, final RandomSource random, final BoundingBox box, final Direction orientation) {
            super(StructurePieceType.STRONGHOLD_STRAIGHT, genDepth, box);
            this.setOrientation(orientation);
            super.entryDoor = this.randomSmallDoor(random);
            this.leftChild = (random.nextInt(2) == 0);
            this.rightChild = (random.nextInt(2) == 0);
        }
        
        public Straight(final CompoundTag tag) {
            super(StructurePieceType.STRONGHOLD_STRAIGHT, tag);
            this.leftChild = tag.getBooleanOr("Left", false);
            this.rightChild = tag.getBooleanOr("Right", false);
        }
        
        @Override
        protected void addAdditionalSaveData(final StructurePieceSerializationContext context, final CompoundTag tag) {
            super.addAdditionalSaveData(context, tag);
            tag.putBoolean("Left", this.leftChild);
            tag.putBoolean("Right", this.rightChild);
        }
        
        @Override
        public void addChildren(final StructurePiece piece, final StructurePieceAccessor pieces, final RandomSource random) {
            this.generateSmallDoorChildForward((StartPiece)piece, pieces, random, 1, 1);
            if (this.leftChild) {
                this.generateSmallDoorChildLeft((StartPiece)piece, pieces, random, 1, 2);
            }
            if (this.rightChild) {
                this.generateSmallDoorChildRight((StartPiece)piece, pieces, random, 1, 2);
            }
        }
        
        public static Straight createPiece(final StructurePieceAccessor pieces, final RandomSource random, final int x, final int y, final int z, final Direction direction, final int genDepth) {
            final BoundingBox boundingBox = BoundingBox.orientBox(x, y, z, -1, -1, 0, 5, 5, 7, direction);
            return (StrongholdPiece.isOkBox(boundingBox) && pieces.findCollisionPiece(boundingBox) == null) ? new Straight(genDepth, random, boundingBox, direction) : null;
        }
        
        @Override
        public void postProcess(final WorldGenLevel level, final StructureManager structureManager, final ChunkGenerator generator, final RandomSource random, final BoundingBox box, final ChunkPos chunkPos, final BlockPos pos) {
            this.generateBox(level, box, 0, 0, 0, 4, 4, 6, true, random, StrongholdPieces.SMOOTH_STONE_SELECTOR);
            this.generateSmallDoor(level, random, box, super.entryDoor, 1, 1, 0);
            this.generateSmallDoor(level, random, box, SmallDoorType.OPENING, 1, 1, 6);
            final BlockState blockState = ((StateHolder<O, BlockState>)Blocks.WALL_TORCH.defaultBlockState()).setValue(WallTorchBlock.FACING, Direction.EAST);
            final BlockState blockState2 = ((StateHolder<O, BlockState>)Blocks.WALL_TORCH.defaultBlockState()).setValue(WallTorchBlock.FACING, Direction.WEST);
            this.maybeGenerateBlock(level, box, random, 0.1f, 1, 2, 1, blockState);
            this.maybeGenerateBlock(level, box, random, 0.1f, 3, 2, 1, blockState2);
            this.maybeGenerateBlock(level, box, random, 0.1f, 1, 2, 5, blockState);
            this.maybeGenerateBlock(level, box, random, 0.1f, 3, 2, 5, blockState2);
            if (this.leftChild) {
                this.generateBox(level, box, 0, 1, 2, 0, 3, 4, StructurePiece.CAVE_AIR, StructurePiece.CAVE_AIR, false);
            }
            if (this.rightChild) {
                this.generateBox(level, box, 4, 1, 2, 4, 3, 4, StructurePiece.CAVE_AIR, StructurePiece.CAVE_AIR, false);
            }
        }
    }
    
    public static class StraightStairsDown extends StrongholdPiece
    {
        private static final int WIDTH = 5;
        private static final int HEIGHT = 11;
        private static final int DEPTH = 8;
        
        public StraightStairsDown(final int genDepth, final RandomSource random, final BoundingBox box, final Direction orientation) {
            super(StructurePieceType.STRONGHOLD_STRAIGHT_STAIRS_DOWN, genDepth, box);
            this.setOrientation(orientation);
            super.entryDoor = this.randomSmallDoor(random);
        }
        
        public StraightStairsDown(final CompoundTag tag) {
            super(StructurePieceType.STRONGHOLD_STRAIGHT_STAIRS_DOWN, tag);
        }
        
        @Override
        public void addChildren(final StructurePiece piece, final StructurePieceAccessor pieces, final RandomSource random) {
            this.generateSmallDoorChildForward((StartPiece)piece, pieces, random, 1, 1);
        }
        
        public static StraightStairsDown createPiece(final StructurePieceAccessor pieces, final RandomSource random, final int x, final int y, final int z, final Direction orientation, final int genDepth) {
            final BoundingBox boundingBox = BoundingBox.orientBox(x, y, z, -1, -7, 0, 5, 11, 8, orientation);
            return (StrongholdPiece.isOkBox(boundingBox) && pieces.findCollisionPiece(boundingBox) == null) ? new StraightStairsDown(genDepth, random, boundingBox, orientation) : null;
        }
        
        @Override
        public void postProcess(final WorldGenLevel level, final StructureManager structureManager, final ChunkGenerator generator, final RandomSource random, final BoundingBox box, final ChunkPos chunkPos, final BlockPos pos) {
            this.generateBox(level, box, 0, 0, 0, 4, 10, 7, true, random, StrongholdPieces.SMOOTH_STONE_SELECTOR);
            this.generateSmallDoor(level, random, box, super.entryDoor, 1, 7, 0);
            this.generateSmallDoor(level, random, box, SmallDoorType.OPENING, 1, 1, 7);
            final BlockState blockState = ((StateHolder<O, BlockState>)Blocks.COBBLESTONE_STAIRS.defaultBlockState()).setValue(StairBlock.FACING, Direction.SOUTH);
            for (int i = 0; i < 6; ++i) {
                this.placeBlock(level, blockState, 1, 6 - i, 1 + i, box);
                this.placeBlock(level, blockState, 2, 6 - i, 1 + i, box);
                this.placeBlock(level, blockState, 3, 6 - i, 1 + i, box);
                if (i < 5) {
                    this.placeBlock(level, Blocks.STONE_BRICKS.defaultBlockState(), 1, 5 - i, 1 + i, box);
                    this.placeBlock(level, Blocks.STONE_BRICKS.defaultBlockState(), 2, 5 - i, 1 + i, box);
                    this.placeBlock(level, Blocks.STONE_BRICKS.defaultBlockState(), 3, 5 - i, 1 + i, box);
                }
            }
        }
    }
    
    abstract static class StrongholdPiece extends StructurePiece
    {
        protected SmallDoorType entryDoor;
        
        protected StrongholdPiece(final StructurePieceType type, final int genDepth, final BoundingBox boundingBox) {
            super(type, genDepth, boundingBox);
            this.entryDoor = SmallDoorType.OPENING;
        }
        
        public StrongholdPiece(final StructurePieceType type, final CompoundTag tag) {
            super(type, tag);
            this.entryDoor = SmallDoorType.OPENING;
            this.entryDoor = tag.read("EntryDoor", SmallDoorType.LEGACY_CODEC).orElseThrow();
        }
        
        @Override
        protected void addAdditionalSaveData(final StructurePieceSerializationContext context, final CompoundTag tag) {
            tag.store("EntryDoor", SmallDoorType.LEGACY_CODEC, this.entryDoor);
        }
        
        protected void generateSmallDoor(final WorldGenLevel level, final RandomSource random, final BoundingBox box, final SmallDoorType type, final int x, final int y, final int z) {
            switch (type.ordinal()) {
                case 0: {
                    this.generateBox(level, box, x, y, z, x + 3 - 1, y + 3 - 1, z, StructurePiece.CAVE_AIR, StructurePiece.CAVE_AIR, false);
                    break;
                }
                case 1: {
                    this.placeBlock(level, Blocks.STONE_BRICKS.defaultBlockState(), x, y, z, box);
                    this.placeBlock(level, Blocks.STONE_BRICKS.defaultBlockState(), x, y + 1, z, box);
                    this.placeBlock(level, Blocks.STONE_BRICKS.defaultBlockState(), x, y + 2, z, box);
                    this.placeBlock(level, Blocks.STONE_BRICKS.defaultBlockState(), x + 1, y + 2, z, box);
                    this.placeBlock(level, Blocks.STONE_BRICKS.defaultBlockState(), x + 2, y + 2, z, box);
                    this.placeBlock(level, Blocks.STONE_BRICKS.defaultBlockState(), x + 2, y + 1, z, box);
                    this.placeBlock(level, Blocks.STONE_BRICKS.defaultBlockState(), x + 2, y, z, box);
                    this.placeBlock(level, Blocks.OAK_DOOR.defaultBlockState(), x + 1, y, z, box);
                    this.placeBlock(level, ((StateHolder<O, BlockState>)Blocks.OAK_DOOR.defaultBlockState()).setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER), x + 1, y + 1, z, box);
                    break;
                }
                case 2: {
                    this.placeBlock(level, Blocks.CAVE_AIR.defaultBlockState(), x + 1, y, z, box);
                    this.placeBlock(level, Blocks.CAVE_AIR.defaultBlockState(), x + 1, y + 1, z, box);
                    this.placeBlock(level, ((StateHolder<O, BlockState>)Blocks.IRON_BARS.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.WEST, true), x, y, z, box);
                    this.placeBlock(level, ((StateHolder<O, BlockState>)Blocks.IRON_BARS.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.WEST, true), x, y + 1, z, box);
                    this.placeBlock(level, ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.IRON_BARS.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.EAST, true)).setValue((Property<Comparable>)CrossCollisionBlock.WEST, true), x, y + 2, z, box);
                    this.placeBlock(level, ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.IRON_BARS.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.EAST, true)).setValue((Property<Comparable>)CrossCollisionBlock.WEST, true), x + 1, y + 2, z, box);
                    this.placeBlock(level, ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.IRON_BARS.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.EAST, true)).setValue((Property<Comparable>)CrossCollisionBlock.WEST, true), x + 2, y + 2, z, box);
                    this.placeBlock(level, ((StateHolder<O, BlockState>)Blocks.IRON_BARS.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.EAST, true), x + 2, y + 1, z, box);
                    this.placeBlock(level, ((StateHolder<O, BlockState>)Blocks.IRON_BARS.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.EAST, true), x + 2, y, z, box);
                    break;
                }
                case 3: {
                    this.placeBlock(level, Blocks.STONE_BRICKS.defaultBlockState(), x, y, z, box);
                    this.placeBlock(level, Blocks.STONE_BRICKS.defaultBlockState(), x, y + 1, z, box);
                    this.placeBlock(level, Blocks.STONE_BRICKS.defaultBlockState(), x, y + 2, z, box);
                    this.placeBlock(level, Blocks.STONE_BRICKS.defaultBlockState(), x + 1, y + 2, z, box);
                    this.placeBlock(level, Blocks.STONE_BRICKS.defaultBlockState(), x + 2, y + 2, z, box);
                    this.placeBlock(level, Blocks.STONE_BRICKS.defaultBlockState(), x + 2, y + 1, z, box);
                    this.placeBlock(level, Blocks.STONE_BRICKS.defaultBlockState(), x + 2, y, z, box);
                    this.placeBlock(level, Blocks.IRON_DOOR.defaultBlockState(), x + 1, y, z, box);
                    this.placeBlock(level, ((StateHolder<O, BlockState>)Blocks.IRON_DOOR.defaultBlockState()).setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER), x + 1, y + 1, z, box);
                    this.placeBlock(level, ((StateHolder<O, BlockState>)Blocks.STONE_BUTTON.defaultBlockState()).setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH), x + 2, y + 1, z + 1, box);
                    this.placeBlock(level, ((StateHolder<O, BlockState>)Blocks.STONE_BUTTON.defaultBlockState()).setValue(HorizontalDirectionalBlock.FACING, Direction.SOUTH), x + 2, y + 1, z - 1, box);
                    break;
                }
            }
        }
        
        protected SmallDoorType randomSmallDoor(final RandomSource random) {
            final int randomInt = random.nextInt(5);
            switch (randomInt) {
                default: {
                    return SmallDoorType.OPENING;
                }
                case 2: {
                    return SmallDoorType.WOOD_DOOR;
                }
                case 3: {
                    return SmallDoorType.GRATES;
                }
                case 4: {
                    return SmallDoorType.IRON_DOOR;
                }
            }
        }
        
        protected StructurePiece generateSmallDoorChildForward(final StartPiece startPiece, final StructurePieceAccessor pieces, final RandomSource random, final int offsetX, final int offsetY) {
            final Direction orientation = this.getOrientation();
            if (orientation != null) {
                switch (orientation) {
                    case NORTH: {
                        return StrongholdPieces.generateAndAddPiece(startPiece, pieces, random, super.boundingBox.minX() + offsetX, super.boundingBox.minY() + offsetY, super.boundingBox.minZ() - 1, orientation, this.getGenDepth());
                    }
                    case SOUTH: {
                        return StrongholdPieces.generateAndAddPiece(startPiece, pieces, random, super.boundingBox.minX() + offsetX, super.boundingBox.minY() + offsetY, super.boundingBox.maxZ() + 1, orientation, this.getGenDepth());
                    }
                    case WEST: {
                        return StrongholdPieces.generateAndAddPiece(startPiece, pieces, random, super.boundingBox.minX() - 1, super.boundingBox.minY() + offsetY, super.boundingBox.minZ() + offsetX, orientation, this.getGenDepth());
                    }
                    case EAST: {
                        return StrongholdPieces.generateAndAddPiece(startPiece, pieces, random, super.boundingBox.maxX() + 1, super.boundingBox.minY() + offsetY, super.boundingBox.minZ() + offsetX, orientation, this.getGenDepth());
                    }
                }
            }
            return null;
        }
        
        protected StructurePiece generateSmallDoorChildLeft(final StartPiece startPiece, final StructurePieceAccessor pieces, final RandomSource random, final int offsetY, final int offsetX) {
            final Direction orientation = this.getOrientation();
            if (orientation != null) {
                switch (orientation) {
                    case NORTH: {
                        return StrongholdPieces.generateAndAddPiece(startPiece, pieces, random, super.boundingBox.minX() - 1, super.boundingBox.minY() + offsetY, super.boundingBox.minZ() + offsetX, Direction.WEST, this.getGenDepth());
                    }
                    case SOUTH: {
                        return StrongholdPieces.generateAndAddPiece(startPiece, pieces, random, super.boundingBox.minX() - 1, super.boundingBox.minY() + offsetY, super.boundingBox.minZ() + offsetX, Direction.WEST, this.getGenDepth());
                    }
                    case WEST: {
                        return StrongholdPieces.generateAndAddPiece(startPiece, pieces, random, super.boundingBox.minX() + offsetX, super.boundingBox.minY() + offsetY, super.boundingBox.minZ() - 1, Direction.NORTH, this.getGenDepth());
                    }
                    case EAST: {
                        return StrongholdPieces.generateAndAddPiece(startPiece, pieces, random, super.boundingBox.minX() + offsetX, super.boundingBox.minY() + offsetY, super.boundingBox.minZ() - 1, Direction.NORTH, this.getGenDepth());
                    }
                }
            }
            return null;
        }
        
        protected StructurePiece generateSmallDoorChildRight(final StartPiece startPiece, final StructurePieceAccessor pieces, final RandomSource random, final int offsetY, final int offsetX) {
            final Direction orientation = this.getOrientation();
            if (orientation != null) {
                switch (orientation) {
                    case NORTH: {
                        return StrongholdPieces.generateAndAddPiece(startPiece, pieces, random, super.boundingBox.maxX() + 1, super.boundingBox.minY() + offsetY, super.boundingBox.minZ() + offsetX, Direction.EAST, this.getGenDepth());
                    }
                    case SOUTH: {
                        return StrongholdPieces.generateAndAddPiece(startPiece, pieces, random, super.boundingBox.maxX() + 1, super.boundingBox.minY() + offsetY, super.boundingBox.minZ() + offsetX, Direction.EAST, this.getGenDepth());
                    }
                    case WEST: {
                        return StrongholdPieces.generateAndAddPiece(startPiece, pieces, random, super.boundingBox.minX() + offsetX, super.boundingBox.minY() + offsetY, super.boundingBox.maxZ() + 1, Direction.SOUTH, this.getGenDepth());
                    }
                    case EAST: {
                        return StrongholdPieces.generateAndAddPiece(startPiece, pieces, random, super.boundingBox.minX() + offsetX, super.boundingBox.minY() + offsetY, super.boundingBox.maxZ() + 1, Direction.SOUTH, this.getGenDepth());
                    }
                }
            }
            return null;
        }
        
        protected static boolean isOkBox(final BoundingBox box) {
            return box.minY() > 10;
        }
        
        protected enum SmallDoorType
        {
            OPENING, 
            WOOD_DOOR, 
            GRATES, 
            IRON_DOOR;
            
            @Deprecated
            public static final Codec<SmallDoorType> LEGACY_CODEC;
            
            static {
                LEGACY_CODEC = ExtraCodecs.legacyEnum(SmallDoorType::valueOf);
            }
        }
    }
    
    public abstract static class Turn extends StrongholdPiece
    {
        protected static final int WIDTH = 5;
        protected static final int HEIGHT = 5;
        protected static final int DEPTH = 5;
        
        protected Turn(final StructurePieceType type, final int genDepth, final BoundingBox boundingBox) {
            super(type, genDepth, boundingBox);
        }
        
        public Turn(final StructurePieceType type, final CompoundTag tag) {
            super(type, tag);
        }
    }
}
