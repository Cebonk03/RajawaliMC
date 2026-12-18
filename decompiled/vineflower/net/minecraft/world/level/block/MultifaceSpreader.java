package net.minecraft.world.level.block;

import com.google.common.annotations.VisibleForTesting;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.jspecify.annotations.Nullable;

public class MultifaceSpreader {
   public static final MultifaceSpreader.SpreadType[] DEFAULT_SPREAD_ORDER = new MultifaceSpreader.SpreadType[]{
      MultifaceSpreader.SpreadType.SAME_POSITION, MultifaceSpreader.SpreadType.SAME_PLANE, MultifaceSpreader.SpreadType.WRAP_AROUND
   };
   private final MultifaceSpreader.SpreadConfig config;

   public MultifaceSpreader(MultifaceBlock config) {
      this(new MultifaceSpreader.DefaultSpreaderConfig(config));
   }

   public MultifaceSpreader(MultifaceSpreader.SpreadConfig config) {
      this.config = config;
   }

   public boolean canSpreadInAnyDirection(BlockState state, BlockGetter level, BlockPos pos, Direction spreadDirection) {
      for (Direction face : Direction.VALUES) {
         if (this.getSpreadFromFaceTowardDirection(state, level, pos, spreadDirection, face, this.config::canSpreadInto).isPresent()) {
            return true;
         }
      }

      return false;
   }

   public Optional<MultifaceSpreader.SpreadPos> spreadFromRandomFaceTowardRandomDirection(
      BlockState state, LevelAccessor level, BlockPos pos, RandomSource random
   ) {
      for (Direction enumdirection : Direction.allShuffled(random)) {
         if (this.config.canSpreadFrom(state, enumdirection)) {
            Optional<MultifaceSpreader.SpreadPos> spreadResult = this.spreadFromFaceTowardRandomDirection(state, level, pos, enumdirection, random, false);
            if (spreadResult.isPresent()) {
               return spreadResult;
            }
         }
      }

      return Optional.empty();
   }

   public long spreadAll(BlockState state, LevelAccessor level, BlockPos pos, boolean markForPostprocessing) {
      long count = 0L;

      for (Direction enumdirection : Direction.VALUES) {
         if (this.config.canSpreadFrom(state, enumdirection)) {
            count += this.spreadFromFaceTowardAllDirections(state, level, pos, enumdirection, markForPostprocessing);
         }
      }

      return count;
   }

   public Optional<MultifaceSpreader.SpreadPos> spreadFromFaceTowardRandomDirection(
      BlockState state, LevelAccessor level, BlockPos pos, Direction spreadDirection, RandomSource random, boolean markForPostprocessing
   ) {
      for (Direction enumdirection1 : Direction.allShuffled(random)) {
         Optional<MultifaceSpreader.SpreadPos> spreadResult = this.spreadFromFaceTowardDirection(
            state, level, pos, spreadDirection, enumdirection1, markForPostprocessing
         );
         if (spreadResult.isPresent()) {
            return spreadResult;
         }
      }

      return Optional.empty();
   }

   private long spreadFromFaceTowardAllDirections(BlockState state, LevelAccessor level, BlockPos pos, Direction spreadDirection, boolean markForPostprocessing) {
      long count = 0L;

      for (Direction enumdirection1 : Direction.VALUES) {
         if (this.spreadFromFaceTowardDirection(state, level, pos, spreadDirection, enumdirection1, markForPostprocessing).isPresent()) {
            count++;
         }
      }

      return count;
   }

   @VisibleForTesting
   public Optional<MultifaceSpreader.SpreadPos> spreadFromFaceTowardDirection(
      BlockState state, LevelAccessor level, BlockPos pos, Direction spreadDirection, Direction face, boolean markForPostprocessing
   ) {
      return this.getSpreadFromFaceTowardDirection(state, level, pos, spreadDirection, face, this.config::canSpreadInto)
         .flatMap(spreadPos -> this.spreadToFace(level, spreadPos, markForPostprocessing));
   }

   public Optional<MultifaceSpreader.SpreadPos> getSpreadFromFaceTowardDirection(
      BlockState state, BlockGetter level, BlockPos pos, Direction spreadDirection, Direction face, MultifaceSpreader.SpreadPredicate predicate
   ) {
      if (face.getAxis() == spreadDirection.getAxis()) {
         return Optional.empty();
      }

      if (this.config.isOtherBlockValidAsSource(state) || this.config.hasFace(state, spreadDirection) && !this.config.hasFace(state, face)) {
         for (MultifaceSpreader.SpreadType spreadType : this.config.getSpreadTypes()) {
            MultifaceSpreader.SpreadPos spreadPos = spreadType.getSpreadPos(pos, face, spreadDirection);
            if (predicate.test(level, pos, spreadPos)) {
               return Optional.of(spreadPos);
            }
         }

         return Optional.empty();
      } else {
         return Optional.empty();
      }
   }

   public Optional<MultifaceSpreader.SpreadPos> spreadToFace(LevelAccessor level, MultifaceSpreader.SpreadPos pos, boolean markForPostprocessing) {
      BlockState blockState = level.getBlockState(pos.pos());
      return this.config.placeBlock(level, pos, blockState, markForPostprocessing) ? Optional.of(pos) : Optional.empty();
   }

   public static class DefaultSpreaderConfig implements MultifaceSpreader.SpreadConfig {
      protected MultifaceBlock block;

      public DefaultSpreaderConfig(MultifaceBlock block) {
         this.block = block;
      }

      @Override
      public @Nullable BlockState getStateForPlacement(BlockState currentState, BlockGetter level, BlockPos pos, Direction lookingDirection) {
         return this.block.getStateForPlacement(currentState, level, pos, lookingDirection);
      }

      protected boolean stateCanBeReplaced(BlockGetter level, BlockPos pos, BlockPos spreadPos, Direction direction, BlockState state) {
         return state.isAir() || state.is(this.block) || state.is(Blocks.WATER) && state.getFluidState().isSource();
      }

      @Override
      public boolean canSpreadInto(BlockGetter level, BlockPos pos, MultifaceSpreader.SpreadPos spreadPos) {
         BlockState blockState = level.getBlockState(spreadPos.pos());
         return this.stateCanBeReplaced(level, pos, spreadPos.pos(), spreadPos.face(), blockState)
            && this.block.isValidStateForPlacement(level, blockState, spreadPos.pos(), spreadPos.face());
      }
   }

   public interface SpreadConfig {
      @Nullable BlockState getStateForPlacement(BlockState var1, BlockGetter var2, BlockPos var3, Direction var4);

      boolean canSpreadInto(BlockGetter var1, BlockPos var2, MultifaceSpreader.SpreadPos var3);

      default MultifaceSpreader.SpreadType[] getSpreadTypes() {
         return MultifaceSpreader.DEFAULT_SPREAD_ORDER;
      }

      default boolean hasFace(BlockState state, Direction direction) {
         return MultifaceBlock.hasFace(state, direction);
      }

      default boolean isOtherBlockValidAsSource(BlockState otherBlock) {
         return false;
      }

      default boolean canSpreadFrom(BlockState state, Direction direction) {
         return this.isOtherBlockValidAsSource(state) || this.hasFace(state, direction);
      }

      default boolean placeBlock(LevelAccessor level, MultifaceSpreader.SpreadPos pos, BlockState state, boolean markForPostprocessing) {
         BlockState stateForPlacement = this.getStateForPlacement(state, level, pos.pos(), pos.face());
         if (stateForPlacement != null) {
            if (markForPostprocessing) {
               level.getChunk(pos.pos()).markPosForPostprocessing(pos.pos());
            }

            return CraftEventFactory.handleBlockSpreadEvent(level, pos.source(), pos.pos(), stateForPlacement, 2, true);
         } else {
            return false;
         }
      }
   }

   public record SpreadPos(BlockPos pos, Direction face, BlockPos source) {
   }

   @FunctionalInterface
   public interface SpreadPredicate {
      boolean test(BlockGetter var1, BlockPos var2, MultifaceSpreader.SpreadPos var3);
   }

   public enum SpreadType {
      SAME_POSITION {
         @Override
         public MultifaceSpreader.SpreadPos getSpreadPos(BlockPos pos, Direction face, Direction spreadDirection) {
            return new MultifaceSpreader.SpreadPos(pos, face, pos);
         }
      },
      SAME_PLANE {
         @Override
         public MultifaceSpreader.SpreadPos getSpreadPos(BlockPos pos, Direction face, Direction spreadDirection) {
            return new MultifaceSpreader.SpreadPos(pos.relative(face), spreadDirection, pos);
         }
      },
      WRAP_AROUND {
         @Override
         public MultifaceSpreader.SpreadPos getSpreadPos(BlockPos pos, Direction face, Direction spreadDirection) {
            return new MultifaceSpreader.SpreadPos(pos.relative(face).relative(spreadDirection), face.getOpposite(), pos);
         }
      };

      public abstract MultifaceSpreader.SpreadPos getSpreadPos(BlockPos var1, Direction var2, Direction var3);
   }
}
