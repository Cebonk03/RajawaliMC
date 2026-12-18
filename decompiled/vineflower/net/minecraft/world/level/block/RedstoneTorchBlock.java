package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import java.util.Iterator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.redstone.ExperimentalRedstoneUtils;
import net.minecraft.world.level.redstone.Orientation;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.bukkit.event.block.BlockRedstoneEvent;
import org.bukkit.plugin.PluginManager;
import org.jspecify.annotations.Nullable;

public class RedstoneTorchBlock extends BaseTorchBlock {
   public static final MapCodec<RedstoneTorchBlock> CODEC = simpleCodec(RedstoneTorchBlock::new);
   public static final BooleanProperty LIT = BlockStateProperties.LIT;
   public static final int RECENT_TOGGLE_TIMER = 60;
   public static final int MAX_RECENT_TOGGLES = 8;
   public static final int RESTART_DELAY = 160;
   private static final int TOGGLE_DELAY = 2;

   @Override
   public MapCodec<? extends RedstoneTorchBlock> codec() {
      return CODEC;
   }

   protected RedstoneTorchBlock(BlockBehaviour.Properties properties) {
      super(properties);
      this.registerDefaultState(super.stateDefinition.any().setValue(LIT, true));
   }

   @Override
   protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
      this.notifyNeighbors(level, pos, state);
   }

   private void notifyNeighbors(Level level, BlockPos pos, BlockState state) {
      Orientation orientation = this.randomOrientation(level, state);

      for (Direction direction : Direction.VALUES) {
         level.updateNeighborsAt(pos.relative(direction), this, ExperimentalRedstoneUtils.withFront(orientation, direction));
      }
   }

   @Override
   protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
      if (!movedByPiston) {
         this.notifyNeighbors(level, pos, state);
      }
   }

   @Override
   protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
      return state.getValue(LIT) && Direction.UP != side ? 15 : 0;
   }

   protected boolean hasNeighborSignal(Level level, BlockPos pos, BlockState state) {
      return level.hasSignal(pos.below(), Direction.DOWN);
   }

   @Override
   protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      boolean hasNeighborSignal = this.hasNeighborSignal(level, pos, state);
      Long2ObjectLinkedOpenHashMap<RedstoneTorchBlock.Toggle> redstoneUpdateInfos = level.redstoneUpdateInfos;
      if (redstoneUpdateInfos != null) {
         this.removeExpiredEntries(level);
      }

      PluginManager manager = level.getCraftServer().getPluginManager();
      org.bukkit.block.Block block = CraftBlock.at(level, pos);
      int oldCurrent = state.getValue(LIT) ? 15 : 0;
      BlockRedstoneEvent event = new BlockRedstoneEvent(block, oldCurrent, oldCurrent);
      if (state.getValue(LIT)) {
         if (hasNeighborSignal) {
            if (oldCurrent != 0) {
               event.setNewCurrent(0);
               manager.callEvent(event);
               if (event.getNewCurrent() != 0) {
                  return;
               }
            }

            level.setBlock(pos, state.setValue(LIT, false), 3);
            if (isToggledTooFrequently(level, pos, true)) {
               level.levelEvent(1502, pos, 0);
               level.scheduleTick(pos, level.getBlockState(pos).getBlock(), 160);
            }
         }
      } else if (!hasNeighborSignal && !isToggledTooFrequently(level, pos, false)) {
         if (oldCurrent != 15) {
            event.setNewCurrent(15);
            manager.callEvent(event);
            if (event.getNewCurrent() != 15) {
               return;
            }
         }

         level.setBlock(pos, state.setValue(LIT, true), 3);
      }
   }

   @Override
   protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, @Nullable Orientation orientation, boolean movedByPiston) {
      if (state.getValue(LIT) == this.hasNeighborSignal(level, pos, state) && !level.getBlockTicks().willTickThisTick(pos, this)) {
         level.scheduleTick(pos, this, 2);
      }
   }

   @Override
   protected int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
      return side == Direction.DOWN ? state.getSignal(level, pos, side) : 0;
   }

   @Override
   protected boolean isSignalSource(BlockState state) {
      return true;
   }

   @Override
   public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
      if (state.getValue(LIT)) {
         double d = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.2;
         double d1 = pos.getY() + 0.7 + (random.nextDouble() - 0.5) * 0.2;
         double d2 = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.2;
         level.addParticle(DustParticleOptions.REDSTONE, d, d1, d2, 0.0, 0.0, 0.0);
      }
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
      builder.add(LIT);
   }

   private static boolean isToggledTooFrequently(Level level, BlockPos pos, boolean logToggle) {
      Long2ObjectLinkedOpenHashMap<RedstoneTorchBlock.Toggle> list = level.redstoneUpdateInfos;
      if (list == null) {
         list = level.redstoneUpdateInfos = new Long2ObjectLinkedOpenHashMap<>();
      }

      long packed = pos.asLong();
      RedstoneTorchBlock.Toggle info;
      if (logToggle) {
         info = list.computeIfAbsent(packed, toggle -> new RedstoneTorchBlock.Toggle(pos.immutable(), level.getGameTime()));
         info.count++;
      } else {
         info = list.get(packed);
      }

      int i = 0;
      return info != null && info.count >= 8;
   }

   public void removeExpiredEntries(Level world) {
      Iterator<RedstoneTorchBlock.Toggle> it = world.redstoneUpdateInfos.values().iterator();

      while (it.hasNext() && world.getGameTime() - it.next().when > 60L) {
         it.remove();
      }
   }

   protected @Nullable Orientation randomOrientation(Level level, BlockState state) {
      return ExperimentalRedstoneUtils.initialOrientation(level, null, Direction.UP);
   }

   public static class Toggle {
      final BlockPos pos;
      final long when;
      int count;

      public Toggle(BlockPos pos, long when) {
         this.pos = pos;
         this.when = when;
      }
   }
}
