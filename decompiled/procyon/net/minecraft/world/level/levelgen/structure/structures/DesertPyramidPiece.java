// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.structures;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.Rotation;
import java.util.Iterator;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.nbt.CompoundTag;
import java.util.ArrayList;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import java.util.List;
import net.minecraft.world.level.levelgen.structure.ScatteredFeaturePiece;

public class DesertPyramidPiece extends ScatteredFeaturePiece
{
    public static final int WIDTH = 21;
    public static final int DEPTH = 21;
    private final boolean[] hasPlacedChest;
    private final List<BlockPos> potentialSuspiciousSandWorldPositions;
    private BlockPos randomCollapsedRoofPos;
    
    public DesertPyramidPiece(final RandomSource random, final int x, final int z) {
        super(StructurePieceType.DESERT_PYRAMID_PIECE, x, 64, z, 21, 15, 21, StructurePiece.getRandomHorizontalDirection(random));
        this.hasPlacedChest = new boolean[4];
        this.potentialSuspiciousSandWorldPositions = new ArrayList<BlockPos>();
        this.randomCollapsedRoofPos = BlockPos.ZERO;
    }
    
    public DesertPyramidPiece(final CompoundTag tag) {
        super(StructurePieceType.DESERT_PYRAMID_PIECE, tag);
        this.hasPlacedChest = new boolean[4];
        this.potentialSuspiciousSandWorldPositions = new ArrayList<BlockPos>();
        this.randomCollapsedRoofPos = BlockPos.ZERO;
        this.hasPlacedChest[0] = tag.getBooleanOr("hasPlacedChest0", false);
        this.hasPlacedChest[1] = tag.getBooleanOr("hasPlacedChest1", false);
        this.hasPlacedChest[2] = tag.getBooleanOr("hasPlacedChest2", false);
        this.hasPlacedChest[3] = tag.getBooleanOr("hasPlacedChest3", false);
    }
    
    @Override
    protected void addAdditionalSaveData(final StructurePieceSerializationContext context, final CompoundTag tag) {
        super.addAdditionalSaveData(context, tag);
        tag.putBoolean("hasPlacedChest0", this.hasPlacedChest[0]);
        tag.putBoolean("hasPlacedChest1", this.hasPlacedChest[1]);
        tag.putBoolean("hasPlacedChest2", this.hasPlacedChest[2]);
        tag.putBoolean("hasPlacedChest3", this.hasPlacedChest[3]);
    }
    
    @Override
    public void postProcess(final WorldGenLevel level, final StructureManager structureManager, final ChunkGenerator generator, final RandomSource random, final BoundingBox box, final ChunkPos chunkPos, final BlockPos pos) {
        if (this.updateHeightPositionToLowestGroundHeight(level, -random.nextInt(3))) {
            this.generateBox(level, box, 0, -4, 0, super.width - 1, 0, super.depth - 1, Blocks.SANDSTONE.defaultBlockState(), Blocks.SANDSTONE.defaultBlockState(), false);
            for (int i = 1; i <= 9; ++i) {
                this.generateBox(level, box, i, i, i, super.width - 1 - i, i, super.depth - 1 - i, Blocks.SANDSTONE.defaultBlockState(), Blocks.SANDSTONE.defaultBlockState(), false);
                this.generateBox(level, box, i + 1, i, i + 1, super.width - 2 - i, i, super.depth - 2 - i, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), false);
            }
            for (int i = 0; i < super.width; ++i) {
                for (int i2 = 0; i2 < super.depth; ++i2) {
                    final int i3 = -5;
                    this.fillColumnDown(level, Blocks.SANDSTONE.defaultBlockState(), i, -5, i2, box);
                }
            }
            final BlockState blockState = ((StateHolder<O, BlockState>)Blocks.SANDSTONE_STAIRS.defaultBlockState()).setValue(StairBlock.FACING, Direction.NORTH);
            final BlockState blockState2 = ((StateHolder<O, BlockState>)Blocks.SANDSTONE_STAIRS.defaultBlockState()).setValue(StairBlock.FACING, Direction.SOUTH);
            final BlockState blockState3 = ((StateHolder<O, BlockState>)Blocks.SANDSTONE_STAIRS.defaultBlockState()).setValue(StairBlock.FACING, Direction.EAST);
            final BlockState blockState4 = ((StateHolder<O, BlockState>)Blocks.SANDSTONE_STAIRS.defaultBlockState()).setValue(StairBlock.FACING, Direction.WEST);
            this.generateBox(level, box, 0, 0, 0, 4, 9, 4, Blocks.SANDSTONE.defaultBlockState(), Blocks.AIR.defaultBlockState(), false);
            this.generateBox(level, box, 1, 10, 1, 3, 10, 3, Blocks.SANDSTONE.defaultBlockState(), Blocks.SANDSTONE.defaultBlockState(), false);
            this.placeBlock(level, blockState, 2, 10, 0, box);
            this.placeBlock(level, blockState2, 2, 10, 4, box);
            this.placeBlock(level, blockState3, 0, 10, 2, box);
            this.placeBlock(level, blockState4, 4, 10, 2, box);
            this.generateBox(level, box, super.width - 5, 0, 0, super.width - 1, 9, 4, Blocks.SANDSTONE.defaultBlockState(), Blocks.AIR.defaultBlockState(), false);
            this.generateBox(level, box, super.width - 4, 10, 1, super.width - 2, 10, 3, Blocks.SANDSTONE.defaultBlockState(), Blocks.SANDSTONE.defaultBlockState(), false);
            this.placeBlock(level, blockState, super.width - 3, 10, 0, box);
            this.placeBlock(level, blockState2, super.width - 3, 10, 4, box);
            this.placeBlock(level, blockState3, super.width - 5, 10, 2, box);
            this.placeBlock(level, blockState4, super.width - 1, 10, 2, box);
            this.generateBox(level, box, 8, 0, 0, 12, 4, 4, Blocks.SANDSTONE.defaultBlockState(), Blocks.AIR.defaultBlockState(), false);
            this.generateBox(level, box, 9, 1, 0, 11, 3, 4, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), false);
            this.placeBlock(level, Blocks.CUT_SANDSTONE.defaultBlockState(), 9, 1, 1, box);
            this.placeBlock(level, Blocks.CUT_SANDSTONE.defaultBlockState(), 9, 2, 1, box);
            this.placeBlock(level, Blocks.CUT_SANDSTONE.defaultBlockState(), 9, 3, 1, box);
            this.placeBlock(level, Blocks.CUT_SANDSTONE.defaultBlockState(), 10, 3, 1, box);
            this.placeBlock(level, Blocks.CUT_SANDSTONE.defaultBlockState(), 11, 3, 1, box);
            this.placeBlock(level, Blocks.CUT_SANDSTONE.defaultBlockState(), 11, 2, 1, box);
            this.placeBlock(level, Blocks.CUT_SANDSTONE.defaultBlockState(), 11, 1, 1, box);
            this.generateBox(level, box, 4, 1, 1, 8, 3, 3, Blocks.SANDSTONE.defaultBlockState(), Blocks.AIR.defaultBlockState(), false);
            this.generateBox(level, box, 4, 1, 2, 8, 2, 2, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), false);
            this.generateBox(level, box, 12, 1, 1, 16, 3, 3, Blocks.SANDSTONE.defaultBlockState(), Blocks.AIR.defaultBlockState(), false);
            this.generateBox(level, box, 12, 1, 2, 16, 2, 2, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), false);
            this.generateBox(level, box, 5, 4, 5, super.width - 6, 4, super.depth - 6, Blocks.SANDSTONE.defaultBlockState(), Blocks.SANDSTONE.defaultBlockState(), false);
            this.generateBox(level, box, 9, 4, 9, 11, 4, 11, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), false);
            this.generateBox(level, box, 8, 1, 8, 8, 3, 8, Blocks.CUT_SANDSTONE.defaultBlockState(), Blocks.CUT_SANDSTONE.defaultBlockState(), false);
            this.generateBox(level, box, 12, 1, 8, 12, 3, 8, Blocks.CUT_SANDSTONE.defaultBlockState(), Blocks.CUT_SANDSTONE.defaultBlockState(), false);
            this.generateBox(level, box, 8, 1, 12, 8, 3, 12, Blocks.CUT_SANDSTONE.defaultBlockState(), Blocks.CUT_SANDSTONE.defaultBlockState(), false);
            this.generateBox(level, box, 12, 1, 12, 12, 3, 12, Blocks.CUT_SANDSTONE.defaultBlockState(), Blocks.CUT_SANDSTONE.defaultBlockState(), false);
            this.generateBox(level, box, 1, 1, 5, 4, 4, 11, Blocks.SANDSTONE.defaultBlockState(), Blocks.SANDSTONE.defaultBlockState(), false);
            this.generateBox(level, box, super.width - 5, 1, 5, super.width - 2, 4, 11, Blocks.SANDSTONE.defaultBlockState(), Blocks.SANDSTONE.defaultBlockState(), false);
            this.generateBox(level, box, 6, 7, 9, 6, 7, 11, Blocks.SANDSTONE.defaultBlockState(), Blocks.SANDSTONE.defaultBlockState(), false);
            this.generateBox(level, box, super.width - 7, 7, 9, super.width - 7, 7, 11, Blocks.SANDSTONE.defaultBlockState(), Blocks.SANDSTONE.defaultBlockState(), false);
            this.generateBox(level, box, 5, 5, 9, 5, 7, 11, Blocks.CUT_SANDSTONE.defaultBlockState(), Blocks.CUT_SANDSTONE.defaultBlockState(), false);
            this.generateBox(level, box, super.width - 6, 5, 9, super.width - 6, 7, 11, Blocks.CUT_SANDSTONE.defaultBlockState(), Blocks.CUT_SANDSTONE.defaultBlockState(), false);
            this.placeBlock(level, Blocks.AIR.defaultBlockState(), 5, 5, 10, box);
            this.placeBlock(level, Blocks.AIR.defaultBlockState(), 5, 6, 10, box);
            this.placeBlock(level, Blocks.AIR.defaultBlockState(), 6, 6, 10, box);
            this.placeBlock(level, Blocks.AIR.defaultBlockState(), super.width - 6, 5, 10, box);
            this.placeBlock(level, Blocks.AIR.defaultBlockState(), super.width - 6, 6, 10, box);
            this.placeBlock(level, Blocks.AIR.defaultBlockState(), super.width - 7, 6, 10, box);
            this.generateBox(level, box, 2, 4, 4, 2, 6, 4, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), false);
            this.generateBox(level, box, super.width - 3, 4, 4, super.width - 3, 6, 4, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), false);
            this.placeBlock(level, blockState, 2, 4, 5, box);
            this.placeBlock(level, blockState, 2, 3, 4, box);
            this.placeBlock(level, blockState, super.width - 3, 4, 5, box);
            this.placeBlock(level, blockState, super.width - 3, 3, 4, box);
            this.generateBox(level, box, 1, 1, 3, 2, 2, 3, Blocks.SANDSTONE.defaultBlockState(), Blocks.SANDSTONE.defaultBlockState(), false);
            this.generateBox(level, box, super.width - 3, 1, 3, super.width - 2, 2, 3, Blocks.SANDSTONE.defaultBlockState(), Blocks.SANDSTONE.defaultBlockState(), false);
            this.placeBlock(level, Blocks.SANDSTONE.defaultBlockState(), 1, 1, 2, box);
            this.placeBlock(level, Blocks.SANDSTONE.defaultBlockState(), super.width - 2, 1, 2, box);
            this.placeBlock(level, Blocks.SANDSTONE_SLAB.defaultBlockState(), 1, 2, 2, box);
            this.placeBlock(level, Blocks.SANDSTONE_SLAB.defaultBlockState(), super.width - 2, 2, 2, box);
            this.placeBlock(level, blockState4, 2, 1, 2, box);
            this.placeBlock(level, blockState3, super.width - 3, 1, 2, box);
            this.generateBox(level, box, 4, 3, 5, 4, 3, 17, Blocks.SANDSTONE.defaultBlockState(), Blocks.SANDSTONE.defaultBlockState(), false);
            this.generateBox(level, box, super.width - 5, 3, 5, super.width - 5, 3, 17, Blocks.SANDSTONE.defaultBlockState(), Blocks.SANDSTONE.defaultBlockState(), false);
            this.generateBox(level, box, 3, 1, 5, 4, 2, 16, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), false);
            this.generateBox(level, box, super.width - 6, 1, 5, super.width - 5, 2, 16, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), false);
            for (int i4 = 5; i4 <= 17; i4 += 2) {
                this.placeBlock(level, Blocks.CUT_SANDSTONE.defaultBlockState(), 4, 1, i4, box);
                this.placeBlock(level, Blocks.CHISELED_SANDSTONE.defaultBlockState(), 4, 2, i4, box);
                this.placeBlock(level, Blocks.CUT_SANDSTONE.defaultBlockState(), super.width - 5, 1, i4, box);
                this.placeBlock(level, Blocks.CHISELED_SANDSTONE.defaultBlockState(), super.width - 5, 2, i4, box);
            }
            this.placeBlock(level, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), 10, 0, 7, box);
            this.placeBlock(level, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), 10, 0, 8, box);
            this.placeBlock(level, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), 9, 0, 9, box);
            this.placeBlock(level, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), 11, 0, 9, box);
            this.placeBlock(level, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), 8, 0, 10, box);
            this.placeBlock(level, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), 12, 0, 10, box);
            this.placeBlock(level, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), 7, 0, 10, box);
            this.placeBlock(level, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), 13, 0, 10, box);
            this.placeBlock(level, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), 9, 0, 11, box);
            this.placeBlock(level, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), 11, 0, 11, box);
            this.placeBlock(level, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), 10, 0, 12, box);
            this.placeBlock(level, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), 10, 0, 13, box);
            this.placeBlock(level, Blocks.BLUE_TERRACOTTA.defaultBlockState(), 10, 0, 10, box);
            for (int i4 = 0; i4 <= super.width - 1; i4 += super.width - 1) {
                this.placeBlock(level, Blocks.CUT_SANDSTONE.defaultBlockState(), i4, 2, 1, box);
                this.placeBlock(level, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), i4, 2, 2, box);
                this.placeBlock(level, Blocks.CUT_SANDSTONE.defaultBlockState(), i4, 2, 3, box);
                this.placeBlock(level, Blocks.CUT_SANDSTONE.defaultBlockState(), i4, 3, 1, box);
                this.placeBlock(level, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), i4, 3, 2, box);
                this.placeBlock(level, Blocks.CUT_SANDSTONE.defaultBlockState(), i4, 3, 3, box);
                this.placeBlock(level, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), i4, 4, 1, box);
                this.placeBlock(level, Blocks.CHISELED_SANDSTONE.defaultBlockState(), i4, 4, 2, box);
                this.placeBlock(level, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), i4, 4, 3, box);
                this.placeBlock(level, Blocks.CUT_SANDSTONE.defaultBlockState(), i4, 5, 1, box);
                this.placeBlock(level, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), i4, 5, 2, box);
                this.placeBlock(level, Blocks.CUT_SANDSTONE.defaultBlockState(), i4, 5, 3, box);
                this.placeBlock(level, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), i4, 6, 1, box);
                this.placeBlock(level, Blocks.CHISELED_SANDSTONE.defaultBlockState(), i4, 6, 2, box);
                this.placeBlock(level, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), i4, 6, 3, box);
                this.placeBlock(level, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), i4, 7, 1, box);
                this.placeBlock(level, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), i4, 7, 2, box);
                this.placeBlock(level, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), i4, 7, 3, box);
                this.placeBlock(level, Blocks.CUT_SANDSTONE.defaultBlockState(), i4, 8, 1, box);
                this.placeBlock(level, Blocks.CUT_SANDSTONE.defaultBlockState(), i4, 8, 2, box);
                this.placeBlock(level, Blocks.CUT_SANDSTONE.defaultBlockState(), i4, 8, 3, box);
            }
            for (int i4 = 2; i4 <= super.width - 3; i4 += super.width - 3 - 2) {
                this.placeBlock(level, Blocks.CUT_SANDSTONE.defaultBlockState(), i4 - 1, 2, 0, box);
                this.placeBlock(level, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), i4, 2, 0, box);
                this.placeBlock(level, Blocks.CUT_SANDSTONE.defaultBlockState(), i4 + 1, 2, 0, box);
                this.placeBlock(level, Blocks.CUT_SANDSTONE.defaultBlockState(), i4 - 1, 3, 0, box);
                this.placeBlock(level, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), i4, 3, 0, box);
                this.placeBlock(level, Blocks.CUT_SANDSTONE.defaultBlockState(), i4 + 1, 3, 0, box);
                this.placeBlock(level, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), i4 - 1, 4, 0, box);
                this.placeBlock(level, Blocks.CHISELED_SANDSTONE.defaultBlockState(), i4, 4, 0, box);
                this.placeBlock(level, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), i4 + 1, 4, 0, box);
                this.placeBlock(level, Blocks.CUT_SANDSTONE.defaultBlockState(), i4 - 1, 5, 0, box);
                this.placeBlock(level, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), i4, 5, 0, box);
                this.placeBlock(level, Blocks.CUT_SANDSTONE.defaultBlockState(), i4 + 1, 5, 0, box);
                this.placeBlock(level, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), i4 - 1, 6, 0, box);
                this.placeBlock(level, Blocks.CHISELED_SANDSTONE.defaultBlockState(), i4, 6, 0, box);
                this.placeBlock(level, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), i4 + 1, 6, 0, box);
                this.placeBlock(level, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), i4 - 1, 7, 0, box);
                this.placeBlock(level, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), i4, 7, 0, box);
                this.placeBlock(level, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), i4 + 1, 7, 0, box);
                this.placeBlock(level, Blocks.CUT_SANDSTONE.defaultBlockState(), i4 - 1, 8, 0, box);
                this.placeBlock(level, Blocks.CUT_SANDSTONE.defaultBlockState(), i4, 8, 0, box);
                this.placeBlock(level, Blocks.CUT_SANDSTONE.defaultBlockState(), i4 + 1, 8, 0, box);
            }
            this.generateBox(level, box, 8, 4, 0, 12, 6, 0, Blocks.CUT_SANDSTONE.defaultBlockState(), Blocks.CUT_SANDSTONE.defaultBlockState(), false);
            this.placeBlock(level, Blocks.AIR.defaultBlockState(), 8, 6, 0, box);
            this.placeBlock(level, Blocks.AIR.defaultBlockState(), 12, 6, 0, box);
            this.placeBlock(level, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), 9, 5, 0, box);
            this.placeBlock(level, Blocks.CHISELED_SANDSTONE.defaultBlockState(), 10, 5, 0, box);
            this.placeBlock(level, Blocks.ORANGE_TERRACOTTA.defaultBlockState(), 11, 5, 0, box);
            this.generateBox(level, box, 8, -14, 8, 12, -11, 12, Blocks.CUT_SANDSTONE.defaultBlockState(), Blocks.CUT_SANDSTONE.defaultBlockState(), false);
            this.generateBox(level, box, 8, -10, 8, 12, -10, 12, Blocks.CHISELED_SANDSTONE.defaultBlockState(), Blocks.CHISELED_SANDSTONE.defaultBlockState(), false);
            this.generateBox(level, box, 8, -9, 8, 12, -9, 12, Blocks.CUT_SANDSTONE.defaultBlockState(), Blocks.CUT_SANDSTONE.defaultBlockState(), false);
            this.generateBox(level, box, 8, -8, 8, 12, -1, 12, Blocks.SANDSTONE.defaultBlockState(), Blocks.SANDSTONE.defaultBlockState(), false);
            this.generateBox(level, box, 9, -11, 9, 11, -1, 11, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), false);
            this.placeBlock(level, Blocks.STONE_PRESSURE_PLATE.defaultBlockState(), 10, -11, 10, box);
            this.generateBox(level, box, 9, -13, 9, 11, -13, 11, Blocks.TNT.defaultBlockState(), Blocks.AIR.defaultBlockState(), false);
            this.placeBlock(level, Blocks.AIR.defaultBlockState(), 8, -11, 10, box);
            this.placeBlock(level, Blocks.AIR.defaultBlockState(), 8, -10, 10, box);
            this.placeBlock(level, Blocks.CHISELED_SANDSTONE.defaultBlockState(), 7, -10, 10, box);
            this.placeBlock(level, Blocks.CUT_SANDSTONE.defaultBlockState(), 7, -11, 10, box);
            this.placeBlock(level, Blocks.AIR.defaultBlockState(), 12, -11, 10, box);
            this.placeBlock(level, Blocks.AIR.defaultBlockState(), 12, -10, 10, box);
            this.placeBlock(level, Blocks.CHISELED_SANDSTONE.defaultBlockState(), 13, -10, 10, box);
            this.placeBlock(level, Blocks.CUT_SANDSTONE.defaultBlockState(), 13, -11, 10, box);
            this.placeBlock(level, Blocks.AIR.defaultBlockState(), 10, -11, 8, box);
            this.placeBlock(level, Blocks.AIR.defaultBlockState(), 10, -10, 8, box);
            this.placeBlock(level, Blocks.CHISELED_SANDSTONE.defaultBlockState(), 10, -10, 7, box);
            this.placeBlock(level, Blocks.CUT_SANDSTONE.defaultBlockState(), 10, -11, 7, box);
            this.placeBlock(level, Blocks.AIR.defaultBlockState(), 10, -11, 12, box);
            this.placeBlock(level, Blocks.AIR.defaultBlockState(), 10, -10, 12, box);
            this.placeBlock(level, Blocks.CHISELED_SANDSTONE.defaultBlockState(), 10, -10, 13, box);
            this.placeBlock(level, Blocks.CUT_SANDSTONE.defaultBlockState(), 10, -11, 13, box);
            for (final Direction direction : Direction.Plane.HORIZONTAL) {
                if (!this.hasPlacedChest[direction.get2DDataValue()]) {
                    final int i5 = direction.getStepX() * 2;
                    final int i6 = direction.getStepZ() * 2;
                    this.hasPlacedChest[direction.get2DDataValue()] = this.createChest(level, box, random, 10 + i5, -11, 10 + i6, BuiltInLootTables.DESERT_PYRAMID);
                }
            }
            this.addCellar(level, box);
        }
    }
    
    private void addCellar(final WorldGenLevel level, final BoundingBox box) {
        final BlockPos blockPos = new BlockPos(16, -4, 13);
        this.addCellarStairs(blockPos, level, box);
        this.addCellarRoom(blockPos, level, box);
    }
    
    private void addCellarStairs(final BlockPos pos, final WorldGenLevel level, final BoundingBox box) {
        final int x = pos.getX();
        final int y = pos.getY();
        final int z = pos.getZ();
        final BlockState blockState = Blocks.SANDSTONE_STAIRS.defaultBlockState();
        this.placeBlock(level, blockState.rotate(Rotation.COUNTERCLOCKWISE_90), 13, -1, 17, box);
        this.placeBlock(level, blockState.rotate(Rotation.COUNTERCLOCKWISE_90), 14, -2, 17, box);
        this.placeBlock(level, blockState.rotate(Rotation.COUNTERCLOCKWISE_90), 15, -3, 17, box);
        final BlockState blockState2 = Blocks.SAND.defaultBlockState();
        final BlockState blockState3 = Blocks.SANDSTONE.defaultBlockState();
        final boolean randomBoolean = level.getRandom().nextBoolean();
        this.placeBlock(level, blockState2, x - 4, y + 4, z + 4, box);
        this.placeBlock(level, blockState2, x - 3, y + 4, z + 4, box);
        this.placeBlock(level, blockState2, x - 2, y + 4, z + 4, box);
        this.placeBlock(level, blockState2, x - 1, y + 4, z + 4, box);
        this.placeBlock(level, blockState2, x, y + 4, z + 4, box);
        this.placeBlock(level, blockState2, x - 2, y + 3, z + 4, box);
        this.placeBlock(level, randomBoolean ? blockState2 : blockState3, x - 1, y + 3, z + 4, box);
        this.placeBlock(level, randomBoolean ? blockState3 : blockState2, x, y + 3, z + 4, box);
        this.placeBlock(level, blockState2, x - 1, y + 2, z + 4, box);
        this.placeBlock(level, blockState3, x, y + 2, z + 4, box);
        this.placeBlock(level, blockState2, x, y + 1, z + 4, box);
    }
    
    private void addCellarRoom(final BlockPos pos, final WorldGenLevel level, final BoundingBox box) {
        final int x = pos.getX();
        final int y = pos.getY();
        final int z = pos.getZ();
        final BlockState blockState = Blocks.CUT_SANDSTONE.defaultBlockState();
        final BlockState blockState2 = Blocks.CHISELED_SANDSTONE.defaultBlockState();
        this.generateBox(level, box, x - 3, y + 1, z - 3, x - 3, y + 1, z + 2, blockState, blockState, true);
        this.generateBox(level, box, x + 3, y + 1, z - 3, x + 3, y + 1, z + 2, blockState, blockState, true);
        this.generateBox(level, box, x - 3, y + 1, z - 3, x + 3, y + 1, z - 2, blockState, blockState, true);
        this.generateBox(level, box, x - 3, y + 1, z + 3, x + 3, y + 1, z + 3, blockState, blockState, true);
        this.generateBox(level, box, x - 3, y + 2, z - 3, x - 3, y + 2, z + 2, blockState2, blockState2, true);
        this.generateBox(level, box, x + 3, y + 2, z - 3, x + 3, y + 2, z + 2, blockState2, blockState2, true);
        this.generateBox(level, box, x - 3, y + 2, z - 3, x + 3, y + 2, z - 2, blockState2, blockState2, true);
        this.generateBox(level, box, x - 3, y + 2, z + 3, x + 3, y + 2, z + 3, blockState2, blockState2, true);
        this.generateBox(level, box, x - 3, -1, z - 3, x - 3, -1, z + 2, blockState, blockState, true);
        this.generateBox(level, box, x + 3, -1, z - 3, x + 3, -1, z + 2, blockState, blockState, true);
        this.generateBox(level, box, x - 3, -1, z - 3, x + 3, -1, z - 2, blockState, blockState, true);
        this.generateBox(level, box, x - 3, -1, z + 3, x + 3, -1, z + 3, blockState, blockState, true);
        this.placeSandBox(x - 2, y + 1, z - 2, x + 2, y + 3, z + 2);
        this.placeCollapsedRoof(level, box, x - 2, y + 4, z - 2, x + 2, z + 2);
        final BlockState blockState3 = Blocks.ORANGE_TERRACOTTA.defaultBlockState();
        final BlockState blockState4 = Blocks.BLUE_TERRACOTTA.defaultBlockState();
        this.placeBlock(level, blockState4, x, y, z, box);
        this.placeBlock(level, blockState3, x + 1, y, z - 1, box);
        this.placeBlock(level, blockState3, x + 1, y, z + 1, box);
        this.placeBlock(level, blockState3, x - 1, y, z - 1, box);
        this.placeBlock(level, blockState3, x - 1, y, z + 1, box);
        this.placeBlock(level, blockState3, x + 2, y, z, box);
        this.placeBlock(level, blockState3, x - 2, y, z, box);
        this.placeBlock(level, blockState3, x, y, z + 2, box);
        this.placeBlock(level, blockState3, x, y, z - 2, box);
        this.placeBlock(level, blockState3, x + 3, y, z, box);
        this.placeSand(x + 3, y + 1, z);
        this.placeSand(x + 3, y + 2, z);
        this.placeBlock(level, blockState, x + 4, y + 1, z, box);
        this.placeBlock(level, blockState2, x + 4, y + 2, z, box);
        this.placeBlock(level, blockState3, x - 3, y, z, box);
        this.placeSand(x - 3, y + 1, z);
        this.placeSand(x - 3, y + 2, z);
        this.placeBlock(level, blockState, x - 4, y + 1, z, box);
        this.placeBlock(level, blockState2, x - 4, y + 2, z, box);
        this.placeBlock(level, blockState3, x, y, z + 3, box);
        this.placeSand(x, y + 1, z + 3);
        this.placeSand(x, y + 2, z + 3);
        this.placeBlock(level, blockState3, x, y, z - 3, box);
        this.placeSand(x, y + 1, z - 3);
        this.placeSand(x, y + 2, z - 3);
        this.placeBlock(level, blockState, x, y + 1, z - 4, box);
        this.placeBlock(level, blockState2, x, -2, z - 4, box);
    }
    
    private void placeSand(final int x, final int y, final int z) {
        final BlockPos worldPos = this.getWorldPos(x, y, z);
        this.potentialSuspiciousSandWorldPositions.add(worldPos);
    }
    
    private void placeSandBox(final int minX, final int minY, final int minZ, final int maxX, final int maxY, final int maxZ) {
        for (int i = minY; i <= maxY; ++i) {
            for (int i2 = minX; i2 <= maxX; ++i2) {
                for (int i3 = minZ; i3 <= maxZ; ++i3) {
                    this.placeSand(i2, i, i3);
                }
            }
        }
    }
    
    private void placeCollapsedRoofPiece(final WorldGenLevel level, final int x, final int y, final int z, final BoundingBox box) {
        if (level.getRandom().nextFloat() < 0.33f) {
            final BlockState blockState = Blocks.SANDSTONE.defaultBlockState();
            this.placeBlock(level, blockState, x, y, z, box);
        }
        else {
            final BlockState blockState = Blocks.SAND.defaultBlockState();
            this.placeBlock(level, blockState, x, y, z, box);
        }
    }
    
    private void placeCollapsedRoof(final WorldGenLevel level, final BoundingBox box, final int minX, final int y, final int minZ, final int maxX, final int maxZ) {
        for (int i = minX; i <= maxX; ++i) {
            for (int i2 = minZ; i2 <= maxZ; ++i2) {
                this.placeCollapsedRoofPiece(level, i, y, i2, box);
            }
        }
        final RandomSource randomSource = RandomSource.create(level.getSeed()).forkPositional().at(this.getWorldPos(minX, y, minZ));
        int i2 = randomSource.nextIntBetweenInclusive(minX, maxX);
        final int randomInt = randomSource.nextIntBetweenInclusive(minZ, maxZ);
        this.randomCollapsedRoofPos = new BlockPos(this.getWorldX(i2, randomInt), this.getWorldY(y), this.getWorldZ(i2, randomInt));
    }
    
    public List<BlockPos> getPotentialSuspiciousSandWorldPositions() {
        return this.potentialSuspiciousSandWorldPositions;
    }
    
    public BlockPos getRandomCollapsedRoofPos() {
        return this.randomCollapsedRoofPos;
    }
}
