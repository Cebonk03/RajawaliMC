// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.structures;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.structure.StructurePiece;

public class BuriedTreasurePieces
{
    public static class BuriedTreasurePiece extends StructurePiece
    {
        public BuriedTreasurePiece(final BlockPos pos) {
            super(StructurePieceType.BURIED_TREASURE_PIECE, 0, new BoundingBox(pos));
        }
        
        public BuriedTreasurePiece(final CompoundTag tag) {
            super(StructurePieceType.BURIED_TREASURE_PIECE, tag);
        }
        
        @Override
        protected void addAdditionalSaveData(final StructurePieceSerializationContext context, final CompoundTag tag) {
        }
        
        @Override
        public void postProcess(final WorldGenLevel level, final StructureManager structureManager, final ChunkGenerator generator, final RandomSource random, final BoundingBox box, final ChunkPos chunkPos, final BlockPos pos) {
            final int height = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, super.boundingBox.minX(), super.boundingBox.minZ());
            final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos(super.boundingBox.minX(), height, super.boundingBox.minZ());
            while (mutableBlockPos.getY() > level.getMinY()) {
                final BlockState blockState = level.getBlockState(mutableBlockPos);
                final BlockState blockState2 = level.getBlockState(mutableBlockPos.below());
                if (blockState2 == Blocks.SANDSTONE.defaultBlockState() || blockState2 == Blocks.STONE.defaultBlockState() || blockState2 == Blocks.ANDESITE.defaultBlockState() || blockState2 == Blocks.GRANITE.defaultBlockState() || blockState2 == Blocks.DIORITE.defaultBlockState()) {
                    final BlockState blockState3 = (!blockState.isAir() && !this.isLiquid(blockState)) ? blockState : Blocks.SAND.defaultBlockState();
                    for (final Direction direction : Direction.VALUES) {
                        final BlockPos blockPos = mutableBlockPos.relative(direction);
                        final BlockState blockState4 = level.getBlockState(blockPos);
                        if (blockState4.isAir() || this.isLiquid(blockState4)) {
                            final BlockPos blockPos2 = blockPos.below();
                            final BlockState blockState5 = level.getBlockState(blockPos2);
                            if ((blockState5.isAir() || this.isLiquid(blockState5)) && direction != Direction.UP) {
                                level.setBlock(blockPos, blockState2, 3);
                            }
                            else {
                                level.setBlock(blockPos, blockState3, 3);
                            }
                        }
                    }
                    super.boundingBox = new BoundingBox(mutableBlockPos);
                    this.createChest(level, box, random, mutableBlockPos, BuiltInLootTables.BURIED_TREASURE, null);
                    return;
                }
                mutableBlockPos.move(0, -1, 0);
            }
        }
        
        private boolean isLiquid(final BlockState state) {
            return state == Blocks.WATER.defaultBlockState() || state == Blocks.LAVA.defaultBlockState();
        }
    }
}
