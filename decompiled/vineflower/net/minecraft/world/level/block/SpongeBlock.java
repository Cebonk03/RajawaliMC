package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.redstone.Orientation;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.bukkit.craftbukkit.block.CraftBlockState;
import org.bukkit.craftbukkit.util.BlockStateListPopulator;
import org.bukkit.event.block.SpongeAbsorbEvent;
import org.jspecify.annotations.Nullable;

public class SpongeBlock extends Block {
   public static final MapCodec<SpongeBlock> CODEC = simpleCodec(SpongeBlock::new);
   public static final int MAX_DEPTH = 6;
   public static final int MAX_COUNT = 64;
   private static final Direction[] ALL_DIRECTIONS = Direction.VALUES;

   @Override
   public MapCodec<SpongeBlock> codec() {
      return CODEC;
   }

   protected SpongeBlock(BlockBehaviour.Properties properties) {
      super(properties);
   }

   @Override
   protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
      if (!oldState.is(state.getBlock())) {
         this.tryAbsorbWater(level, pos);
      }
   }

   @Override
   protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, @Nullable Orientation orientation, boolean movedByPiston) {
      this.tryAbsorbWater(level, pos);
      super.neighborChanged(state, level, pos, neighborBlock, orientation, movedByPiston);
   }

   protected void tryAbsorbWater(Level level, BlockPos pos) {
      if (this.removeWaterBreadthFirstSearch(level, pos)) {
         level.setBlock(pos, Blocks.WET_SPONGE.defaultBlockState(), 2);
         level.playSound(null, pos, SoundEvents.SPONGE_ABSORB, SoundSource.BLOCKS, 1.0F, 1.0F);
      }
   }

   private boolean removeWaterBreadthFirstSearch(Level level, BlockPos pos) {
      BlockStateListPopulator blockList = new BlockStateListPopulator(level);
      BlockPos.breadthFirstTraversal(
         pos,
         6,
         65,
         (validPos, queueAdder) -> {
            for (Direction direction : ALL_DIRECTIONS) {
               queueAdder.accept(validPos.relative(direction));
            }
         },
         blockPosx -> {
            if (blockPosx.equals(pos)) {
               return BlockPos.TraversalNodeStatus.ACCEPT;
            } else {
               BlockState blockStatex = blockList.getBlockState(blockPosx);
               FluidState fluidStatex = blockList.getFluidState(blockPosx);
               if (!fluidStatex.is(FluidTags.WATER)) {
                  return BlockPos.TraversalNodeStatus.SKIP;
               } else if (blockStatex.getBlock() instanceof BucketPickup bucketPickupx
                  && !bucketPickupx.pickupBlock(null, blockList, blockPosx, blockStatex).isEmpty()) {
                  return BlockPos.TraversalNodeStatus.ACCEPT;
               } else {
                  if (blockStatex.getBlock() instanceof LiquidBlock) {
                     blockList.setBlock(blockPosx, Blocks.AIR.defaultBlockState(), 3);
                  } else {
                     if (!blockStatex.is(Blocks.KELP)
                        && !blockStatex.is(Blocks.KELP_PLANT)
                        && !blockStatex.is(Blocks.SEAGRASS)
                        && !blockStatex.is(Blocks.TALL_SEAGRASS)) {
                        return BlockPos.TraversalNodeStatus.SKIP;
                     }

                     blockList.setBlock(blockPosx, Blocks.AIR.defaultBlockState(), 3);
                  }

                  return BlockPos.TraversalNodeStatus.ACCEPT;
               }
            }
         }
      );
      List<CraftBlockState> snapshots = blockList.getSnapshotBlocks();
      if (snapshots.isEmpty()) {
         return false;
      }

      org.bukkit.block.Block sponge = CraftBlock.at(level, pos);
      SpongeAbsorbEvent event = new SpongeAbsorbEvent(sponge, snapshots);
      if (!event.callEvent()) {
         return false;
      }

      for (CraftBlockState snapshot : snapshots) {
         BlockPos blockPos = snapshot.getPosition();
         BlockState blockState = level.getBlockState(blockPos);
         FluidState fluidState = level.getFluidState(blockPos);
         if (fluidState.is(FluidTags.WATER)
            && !(blockState.getBlock() instanceof BucketPickup bucketPickup && !bucketPickup.pickupBlock(null, level, blockPos, blockState).isEmpty())
            && !(blockState.getBlock() instanceof LiquidBlock)
            && (blockState.is(Blocks.KELP) || blockState.is(Blocks.KELP_PLANT) || blockState.is(Blocks.SEAGRASS) || blockState.is(Blocks.TALL_SEAGRASS))) {
            BlockEntity blockEntity = blockState.hasBlockEntity() ? level.getBlockEntity(blockPos) : null;
            if (snapshot.getHandle().isAir()) {
               dropResources(blockState, level, blockPos, blockEntity);
            }
         }

         snapshot.place(snapshot.getFlags());
      }

      return true;
   }
}
