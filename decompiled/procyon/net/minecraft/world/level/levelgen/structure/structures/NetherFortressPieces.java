// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.structures;

import net.minecraft.world.level.block.state.StateHolder;
import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.world.level.ServerLevelAccessor;
import org.bukkit.entity.EntityType;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.structure.StructurePieceAccessor;

public class NetherFortressPieces
{
    private static final int MAX_DEPTH = 30;
    private static final int LOWEST_Y_POSITION = 10;
    public static final int MAGIC_START_Y = 64;
    static final PieceWeight[] BRIDGE_PIECE_WEIGHTS;
    static final PieceWeight[] CASTLE_PIECE_WEIGHTS;
    
    static NetherBridgePiece findAndCreateBridgePieceFactory(final PieceWeight weight, final StructurePieceAccessor pieces, final RandomSource random, final int x, final int y, final int z, final Direction orientation, final int genDepth) {
        final Class<? extends NetherBridgePiece> clazz = weight.pieceClass;
        NetherBridgePiece netherBridgePiece = null;
        if (clazz == BridgeStraight.class) {
            netherBridgePiece = BridgeStraight.createPiece(pieces, random, x, y, z, orientation, genDepth);
        }
        else if (clazz == BridgeCrossing.class) {
            netherBridgePiece = BridgeCrossing.createPiece(pieces, x, y, z, orientation, genDepth);
        }
        else if (clazz == RoomCrossing.class) {
            netherBridgePiece = RoomCrossing.createPiece(pieces, x, y, z, orientation, genDepth);
        }
        else if (clazz == StairsRoom.class) {
            netherBridgePiece = StairsRoom.createPiece(pieces, x, y, z, genDepth, orientation);
        }
        else if (clazz == MonsterThrone.class) {
            netherBridgePiece = MonsterThrone.createPiece(pieces, x, y, z, genDepth, orientation);
        }
        else if (clazz == CastleEntrance.class) {
            netherBridgePiece = CastleEntrance.createPiece(pieces, random, x, y, z, orientation, genDepth);
        }
        else if (clazz == CastleSmallCorridorPiece.class) {
            netherBridgePiece = CastleSmallCorridorPiece.createPiece(pieces, x, y, z, orientation, genDepth);
        }
        else if (clazz == CastleSmallCorridorRightTurnPiece.class) {
            netherBridgePiece = CastleSmallCorridorRightTurnPiece.createPiece(pieces, random, x, y, z, orientation, genDepth);
        }
        else if (clazz == CastleSmallCorridorLeftTurnPiece.class) {
            netherBridgePiece = CastleSmallCorridorLeftTurnPiece.createPiece(pieces, random, x, y, z, orientation, genDepth);
        }
        else if (clazz == CastleCorridorStairsPiece.class) {
            netherBridgePiece = CastleCorridorStairsPiece.createPiece(pieces, x, y, z, orientation, genDepth);
        }
        else if (clazz == CastleCorridorTBalconyPiece.class) {
            netherBridgePiece = CastleCorridorTBalconyPiece.createPiece(pieces, x, y, z, orientation, genDepth);
        }
        else if (clazz == CastleSmallCorridorCrossingPiece.class) {
            netherBridgePiece = CastleSmallCorridorCrossingPiece.createPiece(pieces, x, y, z, orientation, genDepth);
        }
        else if (clazz == CastleStalkRoom.class) {
            netherBridgePiece = CastleStalkRoom.createPiece(pieces, x, y, z, orientation, genDepth);
        }
        return netherBridgePiece;
    }
    
    static {
        BRIDGE_PIECE_WEIGHTS = new PieceWeight[] { new PieceWeight(BridgeStraight.class, 30, 0, true), new PieceWeight(BridgeCrossing.class, 10, 4), new PieceWeight(RoomCrossing.class, 10, 4), new PieceWeight(StairsRoom.class, 10, 3), new PieceWeight(MonsterThrone.class, 5, 2), new PieceWeight(CastleEntrance.class, 5, 1) };
        CASTLE_PIECE_WEIGHTS = new PieceWeight[] { new PieceWeight(CastleSmallCorridorPiece.class, 25, 0, true), new PieceWeight(CastleSmallCorridorCrossingPiece.class, 15, 5), new PieceWeight(CastleSmallCorridorRightTurnPiece.class, 5, 10), new PieceWeight(CastleSmallCorridorLeftTurnPiece.class, 5, 10), new PieceWeight(CastleCorridorStairsPiece.class, 10, 3, true), new PieceWeight(CastleCorridorTBalconyPiece.class, 7, 2), new PieceWeight(CastleStalkRoom.class, 5, 2) };
    }
    
    public static class BridgeCrossing extends NetherBridgePiece
    {
        private static final int WIDTH = 19;
        private static final int HEIGHT = 10;
        private static final int DEPTH = 19;
        
        public BridgeCrossing(final int genDepth, final BoundingBox box, final Direction orientation) {
            super(StructurePieceType.NETHER_FORTRESS_BRIDGE_CROSSING, genDepth, box);
            this.setOrientation(orientation);
        }
        
        protected BridgeCrossing(final int x, final int z, final Direction orientation) {
            super(StructurePieceType.NETHER_FORTRESS_BRIDGE_CROSSING, 0, StructurePiece.makeBoundingBox(x, 64, z, orientation, 19, 10, 19));
            this.setOrientation(orientation);
        }
        
        protected BridgeCrossing(final StructurePieceType type, final CompoundTag tag) {
            super(type, tag);
        }
        
        public BridgeCrossing(final CompoundTag tag) {
            this(StructurePieceType.NETHER_FORTRESS_BRIDGE_CROSSING, tag);
        }
        
        @Override
        public void addChildren(final StructurePiece piece, final StructurePieceAccessor pieces, final RandomSource random) {
            this.generateChildForward((StartPiece)piece, pieces, random, 8, 3, false);
            this.generateChildLeft((StartPiece)piece, pieces, random, 3, 8, false);
            this.generateChildRight((StartPiece)piece, pieces, random, 3, 8, false);
        }
        
        public static BridgeCrossing createPiece(final StructurePieceAccessor pieces, final int x, final int y, final int z, final Direction orientation, final int genDepth) {
            final BoundingBox boundingBox = BoundingBox.orientBox(x, y, z, -8, -3, 0, 19, 10, 19, orientation);
            return (NetherBridgePiece.isOkBox(boundingBox) && pieces.findCollisionPiece(boundingBox) == null) ? new BridgeCrossing(genDepth, boundingBox, orientation) : null;
        }
        
        @Override
        public void postProcess(final WorldGenLevel level, final StructureManager structureManager, final ChunkGenerator generator, final RandomSource random, final BoundingBox box, final ChunkPos chunkPos, final BlockPos pos) {
            this.generateBox(level, box, 7, 3, 0, 11, 4, 18, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 0, 3, 7, 18, 4, 11, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 8, 5, 0, 10, 7, 18, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), false);
            this.generateBox(level, box, 0, 5, 8, 18, 7, 10, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), false);
            this.generateBox(level, box, 7, 5, 0, 7, 5, 7, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 7, 5, 11, 7, 5, 18, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 11, 5, 0, 11, 5, 7, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 11, 5, 11, 11, 5, 18, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 0, 5, 7, 7, 5, 7, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 11, 5, 7, 18, 5, 7, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 0, 5, 11, 7, 5, 11, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 11, 5, 11, 18, 5, 11, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 7, 2, 0, 11, 2, 5, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 7, 2, 13, 11, 2, 18, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 7, 0, 0, 11, 1, 3, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 7, 0, 15, 11, 1, 18, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            for (int i = 7; i <= 11; ++i) {
                for (int i2 = 0; i2 <= 2; ++i2) {
                    this.fillColumnDown(level, Blocks.NETHER_BRICKS.defaultBlockState(), i, -1, i2, box);
                    this.fillColumnDown(level, Blocks.NETHER_BRICKS.defaultBlockState(), i, -1, 18 - i2, box);
                }
            }
            this.generateBox(level, box, 0, 2, 7, 5, 2, 11, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 13, 2, 7, 18, 2, 11, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 0, 0, 7, 3, 1, 11, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 15, 0, 7, 18, 1, 11, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            for (int i = 0; i <= 2; ++i) {
                for (int i2 = 7; i2 <= 11; ++i2) {
                    this.fillColumnDown(level, Blocks.NETHER_BRICKS.defaultBlockState(), i, -1, i2, box);
                    this.fillColumnDown(level, Blocks.NETHER_BRICKS.defaultBlockState(), 18 - i, -1, i2, box);
                }
            }
        }
    }
    
    public static class BridgeEndFiller extends NetherBridgePiece
    {
        private static final int WIDTH = 5;
        private static final int HEIGHT = 10;
        private static final int DEPTH = 8;
        private final int selfSeed;
        
        public BridgeEndFiller(final int genDepth, final RandomSource random, final BoundingBox box, final Direction orientation) {
            super(StructurePieceType.NETHER_FORTRESS_BRIDGE_END_FILLER, genDepth, box);
            this.setOrientation(orientation);
            this.selfSeed = random.nextInt();
        }
        
        public BridgeEndFiller(final CompoundTag tag) {
            super(StructurePieceType.NETHER_FORTRESS_BRIDGE_END_FILLER, tag);
            this.selfSeed = tag.getIntOr("Seed", 0);
        }
        
        public static BridgeEndFiller createPiece(final StructurePieceAccessor pieces, final RandomSource random, final int x, final int y, final int z, final Direction orientation, final int genDepth) {
            final BoundingBox boundingBox = BoundingBox.orientBox(x, y, z, -1, -3, 0, 5, 10, 8, orientation);
            return (NetherBridgePiece.isOkBox(boundingBox) && pieces.findCollisionPiece(boundingBox) == null) ? new BridgeEndFiller(genDepth, random, boundingBox, orientation) : null;
        }
        
        @Override
        protected void addAdditionalSaveData(final StructurePieceSerializationContext context, final CompoundTag tag) {
            super.addAdditionalSaveData(context, tag);
            tag.putInt("Seed", this.selfSeed);
        }
        
        @Override
        public void postProcess(final WorldGenLevel level, final StructureManager structureManager, final ChunkGenerator generator, final RandomSource random, final BoundingBox box, final ChunkPos chunkPos, final BlockPos pos) {
            final RandomSource randomSource = RandomSource.create(this.selfSeed);
            for (int i = 0; i <= 4; ++i) {
                for (int i2 = 3; i2 <= 4; ++i2) {
                    final int randomInt = randomSource.nextInt(8);
                    this.generateBox(level, box, i, i2, 0, i, i2, randomInt, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
                }
            }
            int i = randomSource.nextInt(8);
            this.generateBox(level, box, 0, 5, 0, 0, 5, i, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            i = randomSource.nextInt(8);
            this.generateBox(level, box, 4, 5, 0, 4, 5, i, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            for (int ix = 0; ix <= 4; ++ix) {
                final int i3 = randomSource.nextInt(5);
                this.generateBox(level, box, ix, 2, 0, ix, 2, i3, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            }
            for (int ix = 0; ix <= 4; ++ix) {
                for (int i3 = 0; i3 <= 1; ++i3) {
                    final int randomInt2 = randomSource.nextInt(3);
                    this.generateBox(level, box, ix, i3, 0, ix, i3, randomInt2, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
                }
            }
        }
    }
    
    public static class BridgeStraight extends NetherBridgePiece
    {
        private static final int WIDTH = 5;
        private static final int HEIGHT = 10;
        private static final int DEPTH = 19;
        
        public BridgeStraight(final int genDepth, final RandomSource random, final BoundingBox box, final Direction orientation) {
            super(StructurePieceType.NETHER_FORTRESS_BRIDGE_STRAIGHT, genDepth, box);
            this.setOrientation(orientation);
        }
        
        public BridgeStraight(final CompoundTag tag) {
            super(StructurePieceType.NETHER_FORTRESS_BRIDGE_STRAIGHT, tag);
        }
        
        @Override
        public void addChildren(final StructurePiece piece, final StructurePieceAccessor pieces, final RandomSource random) {
            this.generateChildForward((StartPiece)piece, pieces, random, 1, 3, false);
        }
        
        public static BridgeStraight createPiece(final StructurePieceAccessor pieces, final RandomSource random, final int x, final int y, final int z, final Direction orientation, final int genDepth) {
            final BoundingBox boundingBox = BoundingBox.orientBox(x, y, z, -1, -3, 0, 5, 10, 19, orientation);
            return (NetherBridgePiece.isOkBox(boundingBox) && pieces.findCollisionPiece(boundingBox) == null) ? new BridgeStraight(genDepth, random, boundingBox, orientation) : null;
        }
        
        @Override
        public void postProcess(final WorldGenLevel level, final StructureManager structureManager, final ChunkGenerator generator, final RandomSource random, final BoundingBox box, final ChunkPos chunkPos, final BlockPos pos) {
            this.generateBox(level, box, 0, 3, 0, 4, 4, 18, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 1, 5, 0, 3, 7, 18, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), false);
            this.generateBox(level, box, 0, 5, 0, 0, 5, 18, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 4, 5, 0, 4, 5, 18, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 0, 2, 0, 4, 2, 5, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 0, 2, 13, 4, 2, 18, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 0, 0, 0, 4, 1, 3, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 0, 0, 15, 4, 1, 18, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            for (int i = 0; i <= 4; ++i) {
                for (int i2 = 0; i2 <= 2; ++i2) {
                    this.fillColumnDown(level, Blocks.NETHER_BRICKS.defaultBlockState(), i, -1, i2, box);
                    this.fillColumnDown(level, Blocks.NETHER_BRICKS.defaultBlockState(), i, -1, 18 - i2, box);
                }
            }
            final BlockState blockState = ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.NETHER_BRICK_FENCE.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.NORTH, true)).setValue((Property<Comparable>)CrossCollisionBlock.SOUTH, true);
            final BlockState blockState2 = ((StateHolder<O, BlockState>)blockState).setValue((Property<Comparable>)CrossCollisionBlock.EAST, true);
            final BlockState blockState3 = ((StateHolder<O, BlockState>)blockState).setValue((Property<Comparable>)CrossCollisionBlock.WEST, true);
            this.generateBox(level, box, 0, 1, 1, 0, 4, 1, blockState2, blockState2, false);
            this.generateBox(level, box, 0, 3, 4, 0, 4, 4, blockState2, blockState2, false);
            this.generateBox(level, box, 0, 3, 14, 0, 4, 14, blockState2, blockState2, false);
            this.generateBox(level, box, 0, 1, 17, 0, 4, 17, blockState2, blockState2, false);
            this.generateBox(level, box, 4, 1, 1, 4, 4, 1, blockState3, blockState3, false);
            this.generateBox(level, box, 4, 3, 4, 4, 4, 4, blockState3, blockState3, false);
            this.generateBox(level, box, 4, 3, 14, 4, 4, 14, blockState3, blockState3, false);
            this.generateBox(level, box, 4, 1, 17, 4, 4, 17, blockState3, blockState3, false);
        }
    }
    
    public static class CastleCorridorStairsPiece extends NetherBridgePiece
    {
        private static final int WIDTH = 5;
        private static final int HEIGHT = 14;
        private static final int DEPTH = 10;
        
        public CastleCorridorStairsPiece(final int genDepth, final BoundingBox box, final Direction orientation) {
            super(StructurePieceType.NETHER_FORTRESS_CASTLE_CORRIDOR_STAIRS, genDepth, box);
            this.setOrientation(orientation);
        }
        
        public CastleCorridorStairsPiece(final CompoundTag tag) {
            super(StructurePieceType.NETHER_FORTRESS_CASTLE_CORRIDOR_STAIRS, tag);
        }
        
        @Override
        public void addChildren(final StructurePiece piece, final StructurePieceAccessor pieces, final RandomSource random) {
            this.generateChildForward((StartPiece)piece, pieces, random, 1, 0, true);
        }
        
        public static CastleCorridorStairsPiece createPiece(final StructurePieceAccessor pieces, final int x, final int y, final int z, final Direction orientation, final int genDepth) {
            final BoundingBox boundingBox = BoundingBox.orientBox(x, y, z, -1, -7, 0, 5, 14, 10, orientation);
            return (NetherBridgePiece.isOkBox(boundingBox) && pieces.findCollisionPiece(boundingBox) == null) ? new CastleCorridorStairsPiece(genDepth, boundingBox, orientation) : null;
        }
        
        @Override
        public void postProcess(final WorldGenLevel level, final StructureManager structureManager, final ChunkGenerator generator, final RandomSource random, final BoundingBox box, final ChunkPos chunkPos, final BlockPos pos) {
            final BlockState blockState = ((StateHolder<O, BlockState>)Blocks.NETHER_BRICK_STAIRS.defaultBlockState()).setValue(StairBlock.FACING, Direction.SOUTH);
            final BlockState blockState2 = ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.NETHER_BRICK_FENCE.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.NORTH, true)).setValue((Property<Comparable>)CrossCollisionBlock.SOUTH, true);
            for (int i = 0; i <= 9; ++i) {
                final int max = Math.max(1, 7 - i);
                final int min = Math.min(Math.max(max + 5, 14 - i), 13);
                final int i2 = i;
                this.generateBox(level, box, 0, 0, i, 4, max, i, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
                this.generateBox(level, box, 1, max + 1, i, 3, min - 1, i, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), false);
                if (i <= 6) {
                    this.placeBlock(level, blockState, 1, max + 1, i, box);
                    this.placeBlock(level, blockState, 2, max + 1, i, box);
                    this.placeBlock(level, blockState, 3, max + 1, i, box);
                }
                this.generateBox(level, box, 0, min, i, 4, min, i, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
                this.generateBox(level, box, 0, max + 1, i, 0, min - 1, i, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
                this.generateBox(level, box, 4, max + 1, i, 4, min - 1, i, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
                if ((i & 0x1) == 0x0) {
                    this.generateBox(level, box, 0, max + 2, i, 0, max + 3, i, blockState2, blockState2, false);
                    this.generateBox(level, box, 4, max + 2, i, 4, max + 3, i, blockState2, blockState2, false);
                }
                for (int i3 = 0; i3 <= 4; ++i3) {
                    this.fillColumnDown(level, Blocks.NETHER_BRICKS.defaultBlockState(), i3, -1, i2, box);
                }
            }
        }
    }
    
    public static class CastleCorridorTBalconyPiece extends NetherBridgePiece
    {
        private static final int WIDTH = 9;
        private static final int HEIGHT = 7;
        private static final int DEPTH = 9;
        
        public CastleCorridorTBalconyPiece(final int genDepth, final BoundingBox box, final Direction orientation) {
            super(StructurePieceType.NETHER_FORTRESS_CASTLE_CORRIDOR_T_BALCONY, genDepth, box);
            this.setOrientation(orientation);
        }
        
        public CastleCorridorTBalconyPiece(final CompoundTag tag) {
            super(StructurePieceType.NETHER_FORTRESS_CASTLE_CORRIDOR_T_BALCONY, tag);
        }
        
        @Override
        public void addChildren(final StructurePiece piece, final StructurePieceAccessor pieces, final RandomSource random) {
            int i = 1;
            final Direction orientation = this.getOrientation();
            if (orientation == Direction.WEST || orientation == Direction.NORTH) {
                i = 5;
            }
            this.generateChildLeft((StartPiece)piece, pieces, random, 0, i, random.nextInt(8) > 0);
            this.generateChildRight((StartPiece)piece, pieces, random, 0, i, random.nextInt(8) > 0);
        }
        
        public static CastleCorridorTBalconyPiece createPiece(final StructurePieceAccessor pieces, final int x, final int y, final int z, final Direction orientation, final int genDepth) {
            final BoundingBox boundingBox = BoundingBox.orientBox(x, y, z, -3, 0, 0, 9, 7, 9, orientation);
            return (NetherBridgePiece.isOkBox(boundingBox) && pieces.findCollisionPiece(boundingBox) == null) ? new CastleCorridorTBalconyPiece(genDepth, boundingBox, orientation) : null;
        }
        
        @Override
        public void postProcess(final WorldGenLevel level, final StructureManager structureManager, final ChunkGenerator generator, final RandomSource random, final BoundingBox box, final ChunkPos chunkPos, final BlockPos pos) {
            final BlockState blockState = ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.NETHER_BRICK_FENCE.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.NORTH, true)).setValue((Property<Comparable>)CrossCollisionBlock.SOUTH, true);
            final BlockState blockState2 = ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.NETHER_BRICK_FENCE.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.WEST, true)).setValue((Property<Comparable>)CrossCollisionBlock.EAST, true);
            this.generateBox(level, box, 0, 0, 0, 8, 1, 8, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 0, 2, 0, 8, 5, 8, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), false);
            this.generateBox(level, box, 0, 6, 0, 8, 6, 5, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 0, 2, 0, 2, 5, 0, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 6, 2, 0, 8, 5, 0, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 1, 3, 0, 1, 4, 0, blockState2, blockState2, false);
            this.generateBox(level, box, 7, 3, 0, 7, 4, 0, blockState2, blockState2, false);
            this.generateBox(level, box, 0, 2, 4, 8, 2, 8, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 1, 1, 4, 2, 2, 4, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), false);
            this.generateBox(level, box, 6, 1, 4, 7, 2, 4, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), false);
            this.generateBox(level, box, 1, 3, 8, 7, 3, 8, blockState2, blockState2, false);
            this.placeBlock(level, ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.NETHER_BRICK_FENCE.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.EAST, true)).setValue((Property<Comparable>)CrossCollisionBlock.SOUTH, true), 0, 3, 8, box);
            this.placeBlock(level, ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.NETHER_BRICK_FENCE.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.WEST, true)).setValue((Property<Comparable>)CrossCollisionBlock.SOUTH, true), 8, 3, 8, box);
            this.generateBox(level, box, 0, 3, 6, 0, 3, 7, blockState, blockState, false);
            this.generateBox(level, box, 8, 3, 6, 8, 3, 7, blockState, blockState, false);
            this.generateBox(level, box, 0, 3, 4, 0, 5, 5, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 8, 3, 4, 8, 5, 5, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 1, 3, 5, 2, 5, 5, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 6, 3, 5, 7, 5, 5, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 1, 4, 5, 1, 5, 5, blockState2, blockState2, false);
            this.generateBox(level, box, 7, 4, 5, 7, 5, 5, blockState2, blockState2, false);
            for (int i = 0; i <= 5; ++i) {
                for (int i2 = 0; i2 <= 8; ++i2) {
                    this.fillColumnDown(level, Blocks.NETHER_BRICKS.defaultBlockState(), i2, -1, i, box);
                }
            }
        }
    }
    
    public static class CastleEntrance extends NetherBridgePiece
    {
        private static final int WIDTH = 13;
        private static final int HEIGHT = 14;
        private static final int DEPTH = 13;
        
        public CastleEntrance(final int genDepth, final RandomSource random, final BoundingBox box, final Direction orientation) {
            super(StructurePieceType.NETHER_FORTRESS_CASTLE_ENTRANCE, genDepth, box);
            this.setOrientation(orientation);
        }
        
        public CastleEntrance(final CompoundTag tag) {
            super(StructurePieceType.NETHER_FORTRESS_CASTLE_ENTRANCE, tag);
        }
        
        @Override
        public void addChildren(final StructurePiece piece, final StructurePieceAccessor pieces, final RandomSource random) {
            this.generateChildForward((StartPiece)piece, pieces, random, 5, 3, true);
        }
        
        public static CastleEntrance createPiece(final StructurePieceAccessor pieces, final RandomSource random, final int x, final int y, final int z, final Direction orientation, final int genDepth) {
            final BoundingBox boundingBox = BoundingBox.orientBox(x, y, z, -5, -3, 0, 13, 14, 13, orientation);
            return (NetherBridgePiece.isOkBox(boundingBox) && pieces.findCollisionPiece(boundingBox) == null) ? new CastleEntrance(genDepth, random, boundingBox, orientation) : null;
        }
        
        @Override
        public void postProcess(final WorldGenLevel level, final StructureManager structureManager, final ChunkGenerator generator, final RandomSource random, final BoundingBox box, final ChunkPos chunkPos, final BlockPos pos) {
            this.generateBox(level, box, 0, 3, 0, 12, 4, 12, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 0, 5, 0, 12, 13, 12, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), false);
            this.generateBox(level, box, 0, 5, 0, 1, 12, 12, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 11, 5, 0, 12, 12, 12, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 2, 5, 11, 4, 12, 12, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 8, 5, 11, 10, 12, 12, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 5, 9, 11, 7, 12, 12, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 2, 5, 0, 4, 12, 1, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 8, 5, 0, 10, 12, 1, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 5, 9, 0, 7, 12, 1, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 2, 11, 2, 10, 12, 10, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 5, 8, 0, 7, 8, 0, Blocks.NETHER_BRICK_FENCE.defaultBlockState(), Blocks.NETHER_BRICK_FENCE.defaultBlockState(), false);
            final BlockState blockState = ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.NETHER_BRICK_FENCE.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.WEST, true)).setValue((Property<Comparable>)CrossCollisionBlock.EAST, true);
            final BlockState blockState2 = ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.NETHER_BRICK_FENCE.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.NORTH, true)).setValue((Property<Comparable>)CrossCollisionBlock.SOUTH, true);
            for (int i = 1; i <= 11; i += 2) {
                this.generateBox(level, box, i, 10, 0, i, 11, 0, blockState, blockState, false);
                this.generateBox(level, box, i, 10, 12, i, 11, 12, blockState, blockState, false);
                this.generateBox(level, box, 0, 10, i, 0, 11, i, blockState2, blockState2, false);
                this.generateBox(level, box, 12, 10, i, 12, 11, i, blockState2, blockState2, false);
                this.placeBlock(level, Blocks.NETHER_BRICKS.defaultBlockState(), i, 13, 0, box);
                this.placeBlock(level, Blocks.NETHER_BRICKS.defaultBlockState(), i, 13, 12, box);
                this.placeBlock(level, Blocks.NETHER_BRICKS.defaultBlockState(), 0, 13, i, box);
                this.placeBlock(level, Blocks.NETHER_BRICKS.defaultBlockState(), 12, 13, i, box);
                if (i != 11) {
                    this.placeBlock(level, blockState, i + 1, 13, 0, box);
                    this.placeBlock(level, blockState, i + 1, 13, 12, box);
                    this.placeBlock(level, blockState2, 0, 13, i + 1, box);
                    this.placeBlock(level, blockState2, 12, 13, i + 1, box);
                }
            }
            this.placeBlock(level, ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.NETHER_BRICK_FENCE.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.NORTH, true)).setValue((Property<Comparable>)CrossCollisionBlock.EAST, true), 0, 13, 0, box);
            this.placeBlock(level, ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.NETHER_BRICK_FENCE.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.SOUTH, true)).setValue((Property<Comparable>)CrossCollisionBlock.EAST, true), 0, 13, 12, box);
            this.placeBlock(level, ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.NETHER_BRICK_FENCE.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.SOUTH, true)).setValue((Property<Comparable>)CrossCollisionBlock.WEST, true), 12, 13, 12, box);
            this.placeBlock(level, ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.NETHER_BRICK_FENCE.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.NORTH, true)).setValue((Property<Comparable>)CrossCollisionBlock.WEST, true), 12, 13, 0, box);
            for (int ix = 3; ix <= 9; ix += 2) {
                this.generateBox(level, box, 1, 7, ix, 1, 8, ix, ((StateHolder<O, BlockState>)blockState2).setValue((Property<Comparable>)CrossCollisionBlock.WEST, true), ((StateHolder<O, BlockState>)blockState2).setValue((Property<Comparable>)CrossCollisionBlock.WEST, true), false);
                this.generateBox(level, box, 11, 7, ix, 11, 8, ix, ((StateHolder<O, BlockState>)blockState2).setValue((Property<Comparable>)CrossCollisionBlock.EAST, true), ((StateHolder<O, BlockState>)blockState2).setValue((Property<Comparable>)CrossCollisionBlock.EAST, true), false);
            }
            this.generateBox(level, box, 4, 2, 0, 8, 2, 12, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 0, 2, 4, 12, 2, 8, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 4, 0, 0, 8, 1, 3, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 4, 0, 9, 8, 1, 12, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 0, 0, 4, 3, 1, 8, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 9, 0, 4, 12, 1, 8, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            for (int ix = 4; ix <= 8; ++ix) {
                for (int i2 = 0; i2 <= 2; ++i2) {
                    this.fillColumnDown(level, Blocks.NETHER_BRICKS.defaultBlockState(), ix, -1, i2, box);
                    this.fillColumnDown(level, Blocks.NETHER_BRICKS.defaultBlockState(), ix, -1, 12 - i2, box);
                }
            }
            for (int ix = 0; ix <= 2; ++ix) {
                for (int i2 = 4; i2 <= 8; ++i2) {
                    this.fillColumnDown(level, Blocks.NETHER_BRICKS.defaultBlockState(), ix, -1, i2, box);
                    this.fillColumnDown(level, Blocks.NETHER_BRICKS.defaultBlockState(), 12 - ix, -1, i2, box);
                }
            }
            this.generateBox(level, box, 5, 5, 5, 7, 5, 7, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 6, 1, 6, 6, 4, 6, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), false);
            this.placeBlock(level, Blocks.NETHER_BRICKS.defaultBlockState(), 6, 0, 6, box);
            this.placeBlock(level, Blocks.LAVA.defaultBlockState(), 6, 5, 6, box);
            final BlockPos worldPos = this.getWorldPos(6, 5, 6);
            if (box.isInside(worldPos)) {
                level.scheduleTick(worldPos, Fluids.LAVA, 0);
            }
        }
    }
    
    public static class CastleSmallCorridorCrossingPiece extends NetherBridgePiece
    {
        private static final int WIDTH = 5;
        private static final int HEIGHT = 7;
        private static final int DEPTH = 5;
        
        public CastleSmallCorridorCrossingPiece(final int genDepth, final BoundingBox box, final Direction orientation) {
            super(StructurePieceType.NETHER_FORTRESS_CASTLE_SMALL_CORRIDOR_CROSSING, genDepth, box);
            this.setOrientation(orientation);
        }
        
        public CastleSmallCorridorCrossingPiece(final CompoundTag tag) {
            super(StructurePieceType.NETHER_FORTRESS_CASTLE_SMALL_CORRIDOR_CROSSING, tag);
        }
        
        @Override
        public void addChildren(final StructurePiece piece, final StructurePieceAccessor pieces, final RandomSource random) {
            this.generateChildForward((StartPiece)piece, pieces, random, 1, 0, true);
            this.generateChildLeft((StartPiece)piece, pieces, random, 0, 1, true);
            this.generateChildRight((StartPiece)piece, pieces, random, 0, 1, true);
        }
        
        public static CastleSmallCorridorCrossingPiece createPiece(final StructurePieceAccessor pieces, final int x, final int y, final int z, final Direction orientation, final int genDepth) {
            final BoundingBox boundingBox = BoundingBox.orientBox(x, y, z, -1, 0, 0, 5, 7, 5, orientation);
            return (NetherBridgePiece.isOkBox(boundingBox) && pieces.findCollisionPiece(boundingBox) == null) ? new CastleSmallCorridorCrossingPiece(genDepth, boundingBox, orientation) : null;
        }
        
        @Override
        public void postProcess(final WorldGenLevel level, final StructureManager structureManager, final ChunkGenerator generator, final RandomSource random, final BoundingBox box, final ChunkPos chunkPos, final BlockPos pos) {
            this.generateBox(level, box, 0, 0, 0, 4, 1, 4, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 0, 2, 0, 4, 5, 4, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), false);
            this.generateBox(level, box, 0, 2, 0, 0, 5, 0, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 4, 2, 0, 4, 5, 0, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 0, 2, 4, 0, 5, 4, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 4, 2, 4, 4, 5, 4, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 0, 6, 0, 4, 6, 4, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            for (int i = 0; i <= 4; ++i) {
                for (int i2 = 0; i2 <= 4; ++i2) {
                    this.fillColumnDown(level, Blocks.NETHER_BRICKS.defaultBlockState(), i, -1, i2, box);
                }
            }
        }
    }
    
    public static class CastleSmallCorridorLeftTurnPiece extends NetherBridgePiece
    {
        private static final int WIDTH = 5;
        private static final int HEIGHT = 7;
        private static final int DEPTH = 5;
        private boolean isNeedingChest;
        
        public CastleSmallCorridorLeftTurnPiece(final int genDepth, final RandomSource random, final BoundingBox box, final Direction orientation) {
            super(StructurePieceType.NETHER_FORTRESS_CASTLE_SMALL_CORRIDOR_LEFT_TURN, genDepth, box);
            this.setOrientation(orientation);
            this.isNeedingChest = (random.nextInt(3) == 0);
        }
        
        public CastleSmallCorridorLeftTurnPiece(final CompoundTag tag) {
            super(StructurePieceType.NETHER_FORTRESS_CASTLE_SMALL_CORRIDOR_LEFT_TURN, tag);
            this.isNeedingChest = tag.getBooleanOr("Chest", false);
        }
        
        @Override
        protected void addAdditionalSaveData(final StructurePieceSerializationContext context, final CompoundTag tag) {
            super.addAdditionalSaveData(context, tag);
            tag.putBoolean("Chest", this.isNeedingChest);
        }
        
        @Override
        public void addChildren(final StructurePiece piece, final StructurePieceAccessor pieces, final RandomSource random) {
            this.generateChildLeft((StartPiece)piece, pieces, random, 0, 1, true);
        }
        
        public static CastleSmallCorridorLeftTurnPiece createPiece(final StructurePieceAccessor pieces, final RandomSource random, final int x, final int y, final int z, final Direction orientation, final int genDepth) {
            final BoundingBox boundingBox = BoundingBox.orientBox(x, y, z, -1, 0, 0, 5, 7, 5, orientation);
            return (NetherBridgePiece.isOkBox(boundingBox) && pieces.findCollisionPiece(boundingBox) == null) ? new CastleSmallCorridorLeftTurnPiece(genDepth, random, boundingBox, orientation) : null;
        }
        
        @Override
        public void postProcess(final WorldGenLevel level, final StructureManager structureManager, final ChunkGenerator generator, final RandomSource random, final BoundingBox box, final ChunkPos chunkPos, final BlockPos pos) {
            this.generateBox(level, box, 0, 0, 0, 4, 1, 4, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 0, 2, 0, 4, 5, 4, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), false);
            final BlockState blockState = ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.NETHER_BRICK_FENCE.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.WEST, true)).setValue((Property<Comparable>)CrossCollisionBlock.EAST, true);
            final BlockState blockState2 = ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.NETHER_BRICK_FENCE.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.NORTH, true)).setValue((Property<Comparable>)CrossCollisionBlock.SOUTH, true);
            this.generateBox(level, box, 4, 2, 0, 4, 5, 4, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 4, 3, 1, 4, 4, 1, blockState2, blockState2, false);
            this.generateBox(level, box, 4, 3, 3, 4, 4, 3, blockState2, blockState2, false);
            this.generateBox(level, box, 0, 2, 0, 0, 5, 0, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 0, 2, 4, 3, 5, 4, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 1, 3, 4, 1, 4, 4, blockState, blockState, false);
            this.generateBox(level, box, 3, 3, 4, 3, 4, 4, blockState, blockState, false);
            if (this.isNeedingChest && box.isInside(this.getWorldPos(3, 2, 3))) {
                this.isNeedingChest = false;
                this.createChest(level, box, random, 3, 2, 3, BuiltInLootTables.NETHER_BRIDGE);
            }
            this.generateBox(level, box, 0, 6, 0, 4, 6, 4, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            for (int i = 0; i <= 4; ++i) {
                for (int i2 = 0; i2 <= 4; ++i2) {
                    this.fillColumnDown(level, Blocks.NETHER_BRICKS.defaultBlockState(), i, -1, i2, box);
                }
            }
        }
    }
    
    public static class CastleSmallCorridorPiece extends NetherBridgePiece
    {
        private static final int WIDTH = 5;
        private static final int HEIGHT = 7;
        private static final int DEPTH = 5;
        
        public CastleSmallCorridorPiece(final int genDepth, final BoundingBox box, final Direction orientation) {
            super(StructurePieceType.NETHER_FORTRESS_CASTLE_SMALL_CORRIDOR, genDepth, box);
            this.setOrientation(orientation);
        }
        
        public CastleSmallCorridorPiece(final CompoundTag tag) {
            super(StructurePieceType.NETHER_FORTRESS_CASTLE_SMALL_CORRIDOR, tag);
        }
        
        @Override
        public void addChildren(final StructurePiece piece, final StructurePieceAccessor pieces, final RandomSource random) {
            this.generateChildForward((StartPiece)piece, pieces, random, 1, 0, true);
        }
        
        public static CastleSmallCorridorPiece createPiece(final StructurePieceAccessor pieces, final int x, final int y, final int z, final Direction orientation, final int genDepth) {
            final BoundingBox boundingBox = BoundingBox.orientBox(x, y, z, -1, 0, 0, 5, 7, 5, orientation);
            return (NetherBridgePiece.isOkBox(boundingBox) && pieces.findCollisionPiece(boundingBox) == null) ? new CastleSmallCorridorPiece(genDepth, boundingBox, orientation) : null;
        }
        
        @Override
        public void postProcess(final WorldGenLevel level, final StructureManager structureManager, final ChunkGenerator generator, final RandomSource random, final BoundingBox box, final ChunkPos chunkPos, final BlockPos pos) {
            this.generateBox(level, box, 0, 0, 0, 4, 1, 4, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 0, 2, 0, 4, 5, 4, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), false);
            final BlockState blockState = ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.NETHER_BRICK_FENCE.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.NORTH, true)).setValue((Property<Comparable>)CrossCollisionBlock.SOUTH, true);
            this.generateBox(level, box, 0, 2, 0, 0, 5, 4, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 4, 2, 0, 4, 5, 4, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 0, 3, 1, 0, 4, 1, blockState, blockState, false);
            this.generateBox(level, box, 0, 3, 3, 0, 4, 3, blockState, blockState, false);
            this.generateBox(level, box, 4, 3, 1, 4, 4, 1, blockState, blockState, false);
            this.generateBox(level, box, 4, 3, 3, 4, 4, 3, blockState, blockState, false);
            this.generateBox(level, box, 0, 6, 0, 4, 6, 4, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            for (int i = 0; i <= 4; ++i) {
                for (int i2 = 0; i2 <= 4; ++i2) {
                    this.fillColumnDown(level, Blocks.NETHER_BRICKS.defaultBlockState(), i, -1, i2, box);
                }
            }
        }
    }
    
    public static class CastleSmallCorridorRightTurnPiece extends NetherBridgePiece
    {
        private static final int WIDTH = 5;
        private static final int HEIGHT = 7;
        private static final int DEPTH = 5;
        private boolean isNeedingChest;
        
        public CastleSmallCorridorRightTurnPiece(final int genDepth, final RandomSource random, final BoundingBox box, final Direction orientation) {
            super(StructurePieceType.NETHER_FORTRESS_CASTLE_SMALL_CORRIDOR_RIGHT_TURN, genDepth, box);
            this.setOrientation(orientation);
            this.isNeedingChest = (random.nextInt(3) == 0);
        }
        
        public CastleSmallCorridorRightTurnPiece(final CompoundTag tag) {
            super(StructurePieceType.NETHER_FORTRESS_CASTLE_SMALL_CORRIDOR_RIGHT_TURN, tag);
            this.isNeedingChest = tag.getBooleanOr("Chest", false);
        }
        
        @Override
        protected void addAdditionalSaveData(final StructurePieceSerializationContext context, final CompoundTag tag) {
            super.addAdditionalSaveData(context, tag);
            tag.putBoolean("Chest", this.isNeedingChest);
        }
        
        @Override
        public void addChildren(final StructurePiece piece, final StructurePieceAccessor pieces, final RandomSource random) {
            this.generateChildRight((StartPiece)piece, pieces, random, 0, 1, true);
        }
        
        public static CastleSmallCorridorRightTurnPiece createPiece(final StructurePieceAccessor pieces, final RandomSource random, final int x, final int y, final int z, final Direction orientation, final int genDepth) {
            final BoundingBox boundingBox = BoundingBox.orientBox(x, y, z, -1, 0, 0, 5, 7, 5, orientation);
            return (NetherBridgePiece.isOkBox(boundingBox) && pieces.findCollisionPiece(boundingBox) == null) ? new CastleSmallCorridorRightTurnPiece(genDepth, random, boundingBox, orientation) : null;
        }
        
        @Override
        public void postProcess(final WorldGenLevel level, final StructureManager structureManager, final ChunkGenerator generator, final RandomSource random, final BoundingBox box, final ChunkPos chunkPos, final BlockPos pos) {
            this.generateBox(level, box, 0, 0, 0, 4, 1, 4, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 0, 2, 0, 4, 5, 4, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), false);
            final BlockState blockState = ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.NETHER_BRICK_FENCE.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.WEST, true)).setValue((Property<Comparable>)CrossCollisionBlock.EAST, true);
            final BlockState blockState2 = ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.NETHER_BRICK_FENCE.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.NORTH, true)).setValue((Property<Comparable>)CrossCollisionBlock.SOUTH, true);
            this.generateBox(level, box, 0, 2, 0, 0, 5, 4, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 0, 3, 1, 0, 4, 1, blockState2, blockState2, false);
            this.generateBox(level, box, 0, 3, 3, 0, 4, 3, blockState2, blockState2, false);
            this.generateBox(level, box, 4, 2, 0, 4, 5, 0, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 1, 2, 4, 4, 5, 4, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 1, 3, 4, 1, 4, 4, blockState, blockState, false);
            this.generateBox(level, box, 3, 3, 4, 3, 4, 4, blockState, blockState, false);
            if (this.isNeedingChest && box.isInside(this.getWorldPos(1, 2, 3))) {
                this.isNeedingChest = false;
                this.createChest(level, box, random, 1, 2, 3, BuiltInLootTables.NETHER_BRIDGE);
            }
            this.generateBox(level, box, 0, 6, 0, 4, 6, 4, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            for (int i = 0; i <= 4; ++i) {
                for (int i2 = 0; i2 <= 4; ++i2) {
                    this.fillColumnDown(level, Blocks.NETHER_BRICKS.defaultBlockState(), i, -1, i2, box);
                }
            }
        }
    }
    
    public static class CastleStalkRoom extends NetherBridgePiece
    {
        private static final int WIDTH = 13;
        private static final int HEIGHT = 14;
        private static final int DEPTH = 13;
        
        public CastleStalkRoom(final int genDepth, final BoundingBox box, final Direction orientation) {
            super(StructurePieceType.NETHER_FORTRESS_CASTLE_STALK_ROOM, genDepth, box);
            this.setOrientation(orientation);
        }
        
        public CastleStalkRoom(final CompoundTag tag) {
            super(StructurePieceType.NETHER_FORTRESS_CASTLE_STALK_ROOM, tag);
        }
        
        @Override
        public void addChildren(final StructurePiece piece, final StructurePieceAccessor pieces, final RandomSource random) {
            this.generateChildForward((StartPiece)piece, pieces, random, 5, 3, true);
            this.generateChildForward((StartPiece)piece, pieces, random, 5, 11, true);
        }
        
        public static CastleStalkRoom createPiece(final StructurePieceAccessor pieces, final int x, final int y, final int z, final Direction orientation, final int genDepth) {
            final BoundingBox boundingBox = BoundingBox.orientBox(x, y, z, -5, -3, 0, 13, 14, 13, orientation);
            return (NetherBridgePiece.isOkBox(boundingBox) && pieces.findCollisionPiece(boundingBox) == null) ? new CastleStalkRoom(genDepth, boundingBox, orientation) : null;
        }
        
        @Override
        public void postProcess(final WorldGenLevel level, final StructureManager structureManager, final ChunkGenerator generator, final RandomSource random, final BoundingBox box, final ChunkPos chunkPos, final BlockPos pos) {
            this.generateBox(level, box, 0, 3, 0, 12, 4, 12, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 0, 5, 0, 12, 13, 12, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), false);
            this.generateBox(level, box, 0, 5, 0, 1, 12, 12, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 11, 5, 0, 12, 12, 12, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 2, 5, 11, 4, 12, 12, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 8, 5, 11, 10, 12, 12, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 5, 9, 11, 7, 12, 12, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 2, 5, 0, 4, 12, 1, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 8, 5, 0, 10, 12, 1, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 5, 9, 0, 7, 12, 1, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 2, 11, 2, 10, 12, 10, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            final BlockState blockState = ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.NETHER_BRICK_FENCE.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.WEST, true)).setValue((Property<Comparable>)CrossCollisionBlock.EAST, true);
            final BlockState blockState2 = ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.NETHER_BRICK_FENCE.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.NORTH, true)).setValue((Property<Comparable>)CrossCollisionBlock.SOUTH, true);
            final BlockState blockState3 = ((StateHolder<O, BlockState>)blockState2).setValue((Property<Comparable>)CrossCollisionBlock.WEST, true);
            final BlockState blockState4 = ((StateHolder<O, BlockState>)blockState2).setValue((Property<Comparable>)CrossCollisionBlock.EAST, true);
            for (int i = 1; i <= 11; i += 2) {
                this.generateBox(level, box, i, 10, 0, i, 11, 0, blockState, blockState, false);
                this.generateBox(level, box, i, 10, 12, i, 11, 12, blockState, blockState, false);
                this.generateBox(level, box, 0, 10, i, 0, 11, i, blockState2, blockState2, false);
                this.generateBox(level, box, 12, 10, i, 12, 11, i, blockState2, blockState2, false);
                this.placeBlock(level, Blocks.NETHER_BRICKS.defaultBlockState(), i, 13, 0, box);
                this.placeBlock(level, Blocks.NETHER_BRICKS.defaultBlockState(), i, 13, 12, box);
                this.placeBlock(level, Blocks.NETHER_BRICKS.defaultBlockState(), 0, 13, i, box);
                this.placeBlock(level, Blocks.NETHER_BRICKS.defaultBlockState(), 12, 13, i, box);
                if (i != 11) {
                    this.placeBlock(level, blockState, i + 1, 13, 0, box);
                    this.placeBlock(level, blockState, i + 1, 13, 12, box);
                    this.placeBlock(level, blockState2, 0, 13, i + 1, box);
                    this.placeBlock(level, blockState2, 12, 13, i + 1, box);
                }
            }
            this.placeBlock(level, ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.NETHER_BRICK_FENCE.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.NORTH, true)).setValue((Property<Comparable>)CrossCollisionBlock.EAST, true), 0, 13, 0, box);
            this.placeBlock(level, ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.NETHER_BRICK_FENCE.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.SOUTH, true)).setValue((Property<Comparable>)CrossCollisionBlock.EAST, true), 0, 13, 12, box);
            this.placeBlock(level, ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.NETHER_BRICK_FENCE.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.SOUTH, true)).setValue((Property<Comparable>)CrossCollisionBlock.WEST, true), 12, 13, 12, box);
            this.placeBlock(level, ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.NETHER_BRICK_FENCE.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.NORTH, true)).setValue((Property<Comparable>)CrossCollisionBlock.WEST, true), 12, 13, 0, box);
            for (int ix = 3; ix <= 9; ix += 2) {
                this.generateBox(level, box, 1, 7, ix, 1, 8, ix, blockState3, blockState3, false);
                this.generateBox(level, box, 11, 7, ix, 11, 8, ix, blockState4, blockState4, false);
            }
            final BlockState blockState5 = ((StateHolder<O, BlockState>)Blocks.NETHER_BRICK_STAIRS.defaultBlockState()).setValue(StairBlock.FACING, Direction.NORTH);
            for (int i2 = 0; i2 <= 6; ++i2) {
                final int i3 = i2 + 4;
                for (int i4 = 5; i4 <= 7; ++i4) {
                    this.placeBlock(level, blockState5, i4, 5 + i2, i3, box);
                }
                if (i3 >= 5 && i3 <= 8) {
                    this.generateBox(level, box, 5, 5, i3, 7, i2 + 4, i3, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
                }
                else if (i3 >= 9 && i3 <= 10) {
                    this.generateBox(level, box, 5, 8, i3, 7, i2 + 4, i3, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
                }
                if (i2 >= 1) {
                    this.generateBox(level, box, 5, 6 + i2, i3, 7, 9 + i2, i3, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), false);
                }
            }
            for (int i2 = 5; i2 <= 7; ++i2) {
                this.placeBlock(level, blockState5, i2, 12, 11, box);
            }
            this.generateBox(level, box, 5, 6, 7, 5, 7, 7, blockState4, blockState4, false);
            this.generateBox(level, box, 7, 6, 7, 7, 7, 7, blockState3, blockState3, false);
            this.generateBox(level, box, 5, 13, 12, 7, 13, 12, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), false);
            this.generateBox(level, box, 2, 5, 2, 3, 5, 3, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 2, 5, 9, 3, 5, 10, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 2, 5, 4, 2, 5, 8, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 9, 5, 2, 10, 5, 3, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 9, 5, 9, 10, 5, 10, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 10, 5, 4, 10, 5, 8, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            final BlockState blockState6 = ((StateHolder<O, BlockState>)blockState5).setValue(StairBlock.FACING, Direction.EAST);
            final BlockState blockState7 = ((StateHolder<O, BlockState>)blockState5).setValue(StairBlock.FACING, Direction.WEST);
            this.placeBlock(level, blockState7, 4, 5, 2, box);
            this.placeBlock(level, blockState7, 4, 5, 3, box);
            this.placeBlock(level, blockState7, 4, 5, 9, box);
            this.placeBlock(level, blockState7, 4, 5, 10, box);
            this.placeBlock(level, blockState6, 8, 5, 2, box);
            this.placeBlock(level, blockState6, 8, 5, 3, box);
            this.placeBlock(level, blockState6, 8, 5, 9, box);
            this.placeBlock(level, blockState6, 8, 5, 10, box);
            this.generateBox(level, box, 3, 4, 4, 4, 4, 8, Blocks.SOUL_SAND.defaultBlockState(), Blocks.SOUL_SAND.defaultBlockState(), false);
            this.generateBox(level, box, 8, 4, 4, 9, 4, 8, Blocks.SOUL_SAND.defaultBlockState(), Blocks.SOUL_SAND.defaultBlockState(), false);
            this.generateBox(level, box, 3, 5, 4, 4, 5, 8, Blocks.NETHER_WART.defaultBlockState(), Blocks.NETHER_WART.defaultBlockState(), false);
            this.generateBox(level, box, 8, 5, 4, 9, 5, 8, Blocks.NETHER_WART.defaultBlockState(), Blocks.NETHER_WART.defaultBlockState(), false);
            this.generateBox(level, box, 4, 2, 0, 8, 2, 12, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 0, 2, 4, 12, 2, 8, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 4, 0, 0, 8, 1, 3, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 4, 0, 9, 8, 1, 12, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 0, 0, 4, 3, 1, 8, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 9, 0, 4, 12, 1, 8, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            for (int i4 = 4; i4 <= 8; ++i4) {
                for (int i5 = 0; i5 <= 2; ++i5) {
                    this.fillColumnDown(level, Blocks.NETHER_BRICKS.defaultBlockState(), i4, -1, i5, box);
                    this.fillColumnDown(level, Blocks.NETHER_BRICKS.defaultBlockState(), i4, -1, 12 - i5, box);
                }
            }
            for (int i4 = 0; i4 <= 2; ++i4) {
                for (int i5 = 4; i5 <= 8; ++i5) {
                    this.fillColumnDown(level, Blocks.NETHER_BRICKS.defaultBlockState(), i4, -1, i5, box);
                    this.fillColumnDown(level, Blocks.NETHER_BRICKS.defaultBlockState(), 12 - i4, -1, i5, box);
                }
            }
        }
    }
    
    public static class MonsterThrone extends NetherBridgePiece
    {
        private static final int WIDTH = 7;
        private static final int HEIGHT = 8;
        private static final int DEPTH = 9;
        private boolean hasPlacedSpawner;
        
        public MonsterThrone(final int genDepth, final BoundingBox box, final Direction orientation) {
            super(StructurePieceType.NETHER_FORTRESS_MONSTER_THRONE, genDepth, box);
            this.setOrientation(orientation);
        }
        
        public MonsterThrone(final CompoundTag tag) {
            super(StructurePieceType.NETHER_FORTRESS_MONSTER_THRONE, tag);
            this.hasPlacedSpawner = tag.getBooleanOr("Mob", false);
        }
        
        @Override
        protected void addAdditionalSaveData(final StructurePieceSerializationContext context, final CompoundTag tag) {
            super.addAdditionalSaveData(context, tag);
            tag.putBoolean("Mob", this.hasPlacedSpawner);
        }
        
        public static MonsterThrone createPiece(final StructurePieceAccessor pieces, final int x, final int y, final int z, final int genDepth, final Direction orientation) {
            final BoundingBox boundingBox = BoundingBox.orientBox(x, y, z, -2, 0, 0, 7, 8, 9, orientation);
            return (NetherBridgePiece.isOkBox(boundingBox) && pieces.findCollisionPiece(boundingBox) == null) ? new MonsterThrone(genDepth, boundingBox, orientation) : null;
        }
        
        @Override
        public void postProcess(final WorldGenLevel level, final StructureManager structureManager, final ChunkGenerator generator, final RandomSource random, final BoundingBox box, final ChunkPos chunkPos, final BlockPos pos) {
            this.generateBox(level, box, 0, 2, 0, 6, 7, 7, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), false);
            this.generateBox(level, box, 1, 0, 0, 5, 1, 7, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 1, 2, 1, 5, 2, 7, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 1, 3, 2, 5, 3, 7, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 1, 4, 3, 5, 4, 7, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 1, 2, 0, 1, 4, 2, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 5, 2, 0, 5, 4, 2, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 1, 5, 2, 1, 5, 3, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 5, 5, 2, 5, 5, 3, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 0, 5, 3, 0, 5, 8, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 6, 5, 3, 6, 5, 8, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 1, 5, 8, 5, 5, 8, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            final BlockState blockState = ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.NETHER_BRICK_FENCE.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.WEST, true)).setValue((Property<Comparable>)CrossCollisionBlock.EAST, true);
            final BlockState blockState2 = ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.NETHER_BRICK_FENCE.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.NORTH, true)).setValue((Property<Comparable>)CrossCollisionBlock.SOUTH, true);
            this.placeBlock(level, ((StateHolder<O, BlockState>)Blocks.NETHER_BRICK_FENCE.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.WEST, true), 1, 6, 3, box);
            this.placeBlock(level, ((StateHolder<O, BlockState>)Blocks.NETHER_BRICK_FENCE.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.EAST, true), 5, 6, 3, box);
            this.placeBlock(level, ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.NETHER_BRICK_FENCE.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.EAST, true)).setValue((Property<Comparable>)CrossCollisionBlock.NORTH, true), 0, 6, 3, box);
            this.placeBlock(level, ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.NETHER_BRICK_FENCE.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.WEST, true)).setValue((Property<Comparable>)CrossCollisionBlock.NORTH, true), 6, 6, 3, box);
            this.generateBox(level, box, 0, 6, 4, 0, 6, 7, blockState2, blockState2, false);
            this.generateBox(level, box, 6, 6, 4, 6, 6, 7, blockState2, blockState2, false);
            this.placeBlock(level, ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.NETHER_BRICK_FENCE.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.EAST, true)).setValue((Property<Comparable>)CrossCollisionBlock.SOUTH, true), 0, 6, 8, box);
            this.placeBlock(level, ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.NETHER_BRICK_FENCE.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.WEST, true)).setValue((Property<Comparable>)CrossCollisionBlock.SOUTH, true), 6, 6, 8, box);
            this.generateBox(level, box, 1, 6, 8, 5, 6, 8, blockState, blockState, false);
            this.placeBlock(level, ((StateHolder<O, BlockState>)Blocks.NETHER_BRICK_FENCE.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.EAST, true), 1, 7, 8, box);
            this.generateBox(level, box, 2, 7, 8, 4, 7, 8, blockState, blockState, false);
            this.placeBlock(level, ((StateHolder<O, BlockState>)Blocks.NETHER_BRICK_FENCE.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.WEST, true), 5, 7, 8, box);
            this.placeBlock(level, ((StateHolder<O, BlockState>)Blocks.NETHER_BRICK_FENCE.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.EAST, true), 2, 8, 8, box);
            this.placeBlock(level, blockState, 3, 8, 8, box);
            this.placeBlock(level, ((StateHolder<O, BlockState>)Blocks.NETHER_BRICK_FENCE.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.WEST, true), 4, 8, 8, box);
            if (!this.hasPlacedSpawner) {
                final BlockPos worldPos = this.getWorldPos(3, 5, 5);
                if (box.isInside(worldPos)) {
                    this.hasPlacedSpawner = true;
                    this.placeCraftSpawner(level, worldPos, EntityType.BLAZE, 2);
                }
            }
            for (int i = 0; i <= 6; ++i) {
                for (int i2 = 0; i2 <= 6; ++i2) {
                    this.fillColumnDown(level, Blocks.NETHER_BRICKS.defaultBlockState(), i, -1, i2, box);
                }
            }
        }
    }
    
    abstract static class NetherBridgePiece extends StructurePiece
    {
        protected NetherBridgePiece(final StructurePieceType type, final int genDepth, final BoundingBox boundingBox) {
            super(type, genDepth, boundingBox);
        }
        
        public NetherBridgePiece(final StructurePieceType type, final CompoundTag tag) {
            super(type, tag);
        }
        
        @Override
        protected void addAdditionalSaveData(final StructurePieceSerializationContext context, final CompoundTag tag) {
        }
        
        private int updatePieceWeight(final List<PieceWeight> weights) {
            boolean flag = false;
            int i = 0;
            for (final PieceWeight pieceWeight : weights) {
                if (pieceWeight.maxPlaceCount > 0 && pieceWeight.placeCount < pieceWeight.maxPlaceCount) {
                    flag = true;
                }
                i += pieceWeight.weight;
            }
            return flag ? i : -1;
        }
        
        private NetherBridgePiece generatePiece(final StartPiece startPiece, final List<PieceWeight> weights, final StructurePieceAccessor pieces, final RandomSource random, final int x, final int y, final int z, final Direction orientation, final int genDepth) {
            final int i = this.updatePieceWeight(weights);
            final boolean flag = i > 0 && genDepth <= 30;
            int i2 = 0;
            while (i2 < 5 && flag) {
                ++i2;
                int randomInt = random.nextInt(i);
                for (final PieceWeight pieceWeight : weights) {
                    randomInt -= pieceWeight.weight;
                    if (randomInt < 0) {
                        if (!pieceWeight.doPlace(genDepth)) {
                            break;
                        }
                        if (pieceWeight == startPiece.previousPiece && !pieceWeight.allowInRow) {
                            break;
                        }
                        final NetherBridgePiece netherBridgePiece = NetherFortressPieces.findAndCreateBridgePieceFactory(pieceWeight, pieces, random, x, y, z, orientation, genDepth);
                        if (netherBridgePiece != null) {
                            final PieceWeight pieceWeight2 = pieceWeight;
                            ++pieceWeight2.placeCount;
                            startPiece.previousPiece = pieceWeight;
                            if (!pieceWeight.isValid()) {
                                weights.remove(pieceWeight);
                            }
                            return netherBridgePiece;
                        }
                        continue;
                    }
                }
            }
            return BridgeEndFiller.createPiece(pieces, random, x, y, z, orientation, genDepth);
        }
        
        private StructurePiece generateAndAddPiece(final StartPiece startPiece, final StructurePieceAccessor pieces, final RandomSource random, final int x, final int y, final int z, final Direction orientation, final int genDepth, final boolean castlePiece) {
            if (Math.abs(x - startPiece.getBoundingBox().minX()) <= 112 && Math.abs(z - startPiece.getBoundingBox().minZ()) <= 112) {
                List<PieceWeight> list = startPiece.availableBridgePieces;
                if (castlePiece) {
                    list = startPiece.availableCastlePieces;
                }
                final StructurePiece structurePiece = this.generatePiece(startPiece, list, pieces, random, x, y, z, orientation, genDepth + 1);
                if (structurePiece != null) {
                    pieces.addPiece(structurePiece);
                    startPiece.pendingChildren.add(structurePiece);
                }
                return structurePiece;
            }
            return BridgeEndFiller.createPiece(pieces, random, x, y, z, orientation, genDepth);
        }
        
        protected StructurePiece generateChildForward(final StartPiece startPiece, final StructurePieceAccessor pieces, final RandomSource random, final int offsetX, final int offsetY, final boolean castlePiece) {
            final Direction orientation = this.getOrientation();
            if (orientation != null) {
                switch (orientation) {
                    case NORTH: {
                        return this.generateAndAddPiece(startPiece, pieces, random, super.boundingBox.minX() + offsetX, super.boundingBox.minY() + offsetY, super.boundingBox.minZ() - 1, orientation, this.getGenDepth(), castlePiece);
                    }
                    case SOUTH: {
                        return this.generateAndAddPiece(startPiece, pieces, random, super.boundingBox.minX() + offsetX, super.boundingBox.minY() + offsetY, super.boundingBox.maxZ() + 1, orientation, this.getGenDepth(), castlePiece);
                    }
                    case WEST: {
                        return this.generateAndAddPiece(startPiece, pieces, random, super.boundingBox.minX() - 1, super.boundingBox.minY() + offsetY, super.boundingBox.minZ() + offsetX, orientation, this.getGenDepth(), castlePiece);
                    }
                    case EAST: {
                        return this.generateAndAddPiece(startPiece, pieces, random, super.boundingBox.maxX() + 1, super.boundingBox.minY() + offsetY, super.boundingBox.minZ() + offsetX, orientation, this.getGenDepth(), castlePiece);
                    }
                }
            }
            return null;
        }
        
        protected StructurePiece generateChildLeft(final StartPiece startPiece, final StructurePieceAccessor pieces, final RandomSource random, final int offsetY, final int offsetX, final boolean castlePiece) {
            final Direction orientation = this.getOrientation();
            if (orientation != null) {
                switch (orientation) {
                    case NORTH: {
                        return this.generateAndAddPiece(startPiece, pieces, random, super.boundingBox.minX() - 1, super.boundingBox.minY() + offsetY, super.boundingBox.minZ() + offsetX, Direction.WEST, this.getGenDepth(), castlePiece);
                    }
                    case SOUTH: {
                        return this.generateAndAddPiece(startPiece, pieces, random, super.boundingBox.minX() - 1, super.boundingBox.minY() + offsetY, super.boundingBox.minZ() + offsetX, Direction.WEST, this.getGenDepth(), castlePiece);
                    }
                    case WEST: {
                        return this.generateAndAddPiece(startPiece, pieces, random, super.boundingBox.minX() + offsetX, super.boundingBox.minY() + offsetY, super.boundingBox.minZ() - 1, Direction.NORTH, this.getGenDepth(), castlePiece);
                    }
                    case EAST: {
                        return this.generateAndAddPiece(startPiece, pieces, random, super.boundingBox.minX() + offsetX, super.boundingBox.minY() + offsetY, super.boundingBox.minZ() - 1, Direction.NORTH, this.getGenDepth(), castlePiece);
                    }
                }
            }
            return null;
        }
        
        protected StructurePiece generateChildRight(final StartPiece startPiece, final StructurePieceAccessor pieces, final RandomSource random, final int offsetY, final int offsetX, final boolean castlePiece) {
            final Direction orientation = this.getOrientation();
            if (orientation != null) {
                switch (orientation) {
                    case NORTH: {
                        return this.generateAndAddPiece(startPiece, pieces, random, super.boundingBox.maxX() + 1, super.boundingBox.minY() + offsetY, super.boundingBox.minZ() + offsetX, Direction.EAST, this.getGenDepth(), castlePiece);
                    }
                    case SOUTH: {
                        return this.generateAndAddPiece(startPiece, pieces, random, super.boundingBox.maxX() + 1, super.boundingBox.minY() + offsetY, super.boundingBox.minZ() + offsetX, Direction.EAST, this.getGenDepth(), castlePiece);
                    }
                    case WEST: {
                        return this.generateAndAddPiece(startPiece, pieces, random, super.boundingBox.minX() + offsetX, super.boundingBox.minY() + offsetY, super.boundingBox.maxZ() + 1, Direction.SOUTH, this.getGenDepth(), castlePiece);
                    }
                    case EAST: {
                        return this.generateAndAddPiece(startPiece, pieces, random, super.boundingBox.minX() + offsetX, super.boundingBox.minY() + offsetY, super.boundingBox.maxZ() + 1, Direction.SOUTH, this.getGenDepth(), castlePiece);
                    }
                }
            }
            return null;
        }
        
        protected static boolean isOkBox(final BoundingBox box) {
            return box.minY() > 10;
        }
    }
    
    static class PieceWeight
    {
        public final Class<? extends NetherBridgePiece> pieceClass;
        public final int weight;
        public int placeCount;
        public final int maxPlaceCount;
        public final boolean allowInRow;
        
        public PieceWeight(final Class<? extends NetherBridgePiece> pieceClass, final int weight, final int maxPlaceCount, final boolean allowInRow) {
            this.pieceClass = pieceClass;
            this.weight = weight;
            this.maxPlaceCount = maxPlaceCount;
            this.allowInRow = allowInRow;
        }
        
        public PieceWeight(final Class<? extends NetherBridgePiece> pieceClass, final int weight, final int maxPlaceCount) {
            this(pieceClass, weight, maxPlaceCount, false);
        }
        
        public boolean doPlace(final int genDepth) {
            return this.maxPlaceCount == 0 || this.placeCount < this.maxPlaceCount;
        }
        
        public boolean isValid() {
            return this.maxPlaceCount == 0 || this.placeCount < this.maxPlaceCount;
        }
    }
    
    public static class RoomCrossing extends NetherBridgePiece
    {
        private static final int WIDTH = 7;
        private static final int HEIGHT = 9;
        private static final int DEPTH = 7;
        
        public RoomCrossing(final int genDepth, final BoundingBox box, final Direction orientation) {
            super(StructurePieceType.NETHER_FORTRESS_ROOM_CROSSING, genDepth, box);
            this.setOrientation(orientation);
        }
        
        public RoomCrossing(final CompoundTag tag) {
            super(StructurePieceType.NETHER_FORTRESS_ROOM_CROSSING, tag);
        }
        
        @Override
        public void addChildren(final StructurePiece piece, final StructurePieceAccessor pieces, final RandomSource random) {
            this.generateChildForward((StartPiece)piece, pieces, random, 2, 0, false);
            this.generateChildLeft((StartPiece)piece, pieces, random, 0, 2, false);
            this.generateChildRight((StartPiece)piece, pieces, random, 0, 2, false);
        }
        
        public static RoomCrossing createPiece(final StructurePieceAccessor pieces, final int x, final int y, final int z, final Direction orientation, final int genDepth) {
            final BoundingBox boundingBox = BoundingBox.orientBox(x, y, z, -2, 0, 0, 7, 9, 7, orientation);
            return (NetherBridgePiece.isOkBox(boundingBox) && pieces.findCollisionPiece(boundingBox) == null) ? new RoomCrossing(genDepth, boundingBox, orientation) : null;
        }
        
        @Override
        public void postProcess(final WorldGenLevel level, final StructureManager structureManager, final ChunkGenerator generator, final RandomSource random, final BoundingBox box, final ChunkPos chunkPos, final BlockPos pos) {
            this.generateBox(level, box, 0, 0, 0, 6, 1, 6, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 0, 2, 0, 6, 7, 6, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), false);
            this.generateBox(level, box, 0, 2, 0, 1, 6, 0, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 0, 2, 6, 1, 6, 6, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 5, 2, 0, 6, 6, 0, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 5, 2, 6, 6, 6, 6, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 0, 2, 0, 0, 6, 1, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 0, 2, 5, 0, 6, 6, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 6, 2, 0, 6, 6, 1, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 6, 2, 5, 6, 6, 6, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            final BlockState blockState = ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.NETHER_BRICK_FENCE.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.WEST, true)).setValue((Property<Comparable>)CrossCollisionBlock.EAST, true);
            final BlockState blockState2 = ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.NETHER_BRICK_FENCE.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.NORTH, true)).setValue((Property<Comparable>)CrossCollisionBlock.SOUTH, true);
            this.generateBox(level, box, 2, 6, 0, 4, 6, 0, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 2, 5, 0, 4, 5, 0, blockState, blockState, false);
            this.generateBox(level, box, 2, 6, 6, 4, 6, 6, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 2, 5, 6, 4, 5, 6, blockState, blockState, false);
            this.generateBox(level, box, 0, 6, 2, 0, 6, 4, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 0, 5, 2, 0, 5, 4, blockState2, blockState2, false);
            this.generateBox(level, box, 6, 6, 2, 6, 6, 4, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 6, 5, 2, 6, 5, 4, blockState2, blockState2, false);
            for (int i = 0; i <= 6; ++i) {
                for (int i2 = 0; i2 <= 6; ++i2) {
                    this.fillColumnDown(level, Blocks.NETHER_BRICKS.defaultBlockState(), i, -1, i2, box);
                }
            }
        }
    }
    
    public static class StairsRoom extends NetherBridgePiece
    {
        private static final int WIDTH = 7;
        private static final int HEIGHT = 11;
        private static final int DEPTH = 7;
        
        public StairsRoom(final int genDepth, final BoundingBox box, final Direction orientation) {
            super(StructurePieceType.NETHER_FORTRESS_STAIRS_ROOM, genDepth, box);
            this.setOrientation(orientation);
        }
        
        public StairsRoom(final CompoundTag tag) {
            super(StructurePieceType.NETHER_FORTRESS_STAIRS_ROOM, tag);
        }
        
        @Override
        public void addChildren(final StructurePiece piece, final StructurePieceAccessor pieces, final RandomSource random) {
            this.generateChildRight((StartPiece)piece, pieces, random, 6, 2, false);
        }
        
        public static StairsRoom createPiece(final StructurePieceAccessor pieces, final int x, final int y, final int z, final int genDepth, final Direction orientation) {
            final BoundingBox boundingBox = BoundingBox.orientBox(x, y, z, -2, 0, 0, 7, 11, 7, orientation);
            return (NetherBridgePiece.isOkBox(boundingBox) && pieces.findCollisionPiece(boundingBox) == null) ? new StairsRoom(genDepth, boundingBox, orientation) : null;
        }
        
        @Override
        public void postProcess(final WorldGenLevel level, final StructureManager structureManager, final ChunkGenerator generator, final RandomSource random, final BoundingBox box, final ChunkPos chunkPos, final BlockPos pos) {
            this.generateBox(level, box, 0, 0, 0, 6, 1, 6, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 0, 2, 0, 6, 10, 6, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), false);
            this.generateBox(level, box, 0, 2, 0, 1, 8, 0, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 5, 2, 0, 6, 8, 0, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 0, 2, 1, 0, 8, 6, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 6, 2, 1, 6, 8, 6, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 1, 2, 6, 5, 8, 6, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            final BlockState blockState = ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.NETHER_BRICK_FENCE.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.WEST, true)).setValue((Property<Comparable>)CrossCollisionBlock.EAST, true);
            final BlockState blockState2 = ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.NETHER_BRICK_FENCE.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.NORTH, true)).setValue((Property<Comparable>)CrossCollisionBlock.SOUTH, true);
            this.generateBox(level, box, 0, 3, 2, 0, 5, 4, blockState2, blockState2, false);
            this.generateBox(level, box, 6, 3, 2, 6, 5, 2, blockState2, blockState2, false);
            this.generateBox(level, box, 6, 3, 4, 6, 5, 4, blockState2, blockState2, false);
            this.placeBlock(level, Blocks.NETHER_BRICKS.defaultBlockState(), 5, 2, 5, box);
            this.generateBox(level, box, 4, 2, 5, 4, 3, 5, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 3, 2, 5, 3, 4, 5, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 2, 2, 5, 2, 5, 5, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 1, 2, 5, 1, 6, 5, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 1, 7, 1, 5, 7, 4, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 6, 8, 2, 6, 8, 4, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), false);
            this.generateBox(level, box, 2, 6, 0, 4, 8, 0, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.NETHER_BRICKS.defaultBlockState(), false);
            this.generateBox(level, box, 2, 5, 0, 4, 5, 0, blockState, blockState, false);
            for (int i = 0; i <= 6; ++i) {
                for (int i2 = 0; i2 <= 6; ++i2) {
                    this.fillColumnDown(level, Blocks.NETHER_BRICKS.defaultBlockState(), i, -1, i2, box);
                }
            }
        }
    }
    
    public static class StartPiece extends BridgeCrossing
    {
        PieceWeight previousPiece;
        final List<PieceWeight> availableBridgePieces;
        final List<PieceWeight> availableCastlePieces;
        public final List<StructurePiece> pendingChildren;
        
        public StartPiece(final RandomSource random, final int x, final int z) {
            super(x, z, StructurePiece.getRandomHorizontalDirection(random));
            this.availableBridgePieces = new ArrayList<PieceWeight>();
            this.availableCastlePieces = new ArrayList<PieceWeight>();
            this.pendingChildren = (List<StructurePiece>)Lists.newArrayList();
            for (final PieceWeight pieceWeight : NetherFortressPieces.BRIDGE_PIECE_WEIGHTS) {
                pieceWeight.placeCount = 0;
                this.availableBridgePieces.add(pieceWeight);
            }
            for (final PieceWeight pieceWeight : NetherFortressPieces.CASTLE_PIECE_WEIGHTS) {
                pieceWeight.placeCount = 0;
                this.availableCastlePieces.add(pieceWeight);
            }
        }
        
        public StartPiece(final CompoundTag tag) {
            super(StructurePieceType.NETHER_FORTRESS_START, tag);
            this.availableBridgePieces = new ArrayList<PieceWeight>();
            this.availableCastlePieces = new ArrayList<PieceWeight>();
            this.pendingChildren = (List<StructurePiece>)Lists.newArrayList();
        }
    }
}
