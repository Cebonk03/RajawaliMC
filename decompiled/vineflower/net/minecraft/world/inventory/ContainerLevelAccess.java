package net.minecraft.world.inventory;

import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.bukkit.Location;
import org.bukkit.craftbukkit.inventory.CraftBlockInventoryHolder;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.inventory.BlockInventoryHolder;

public interface ContainerLevelAccess {
   ContainerLevelAccess NULL = new ContainerLevelAccess() {
      @Override
      public <T> Optional<T> evaluate(BiFunction<Level, BlockPos, T> levelPosConsumer) {
         return Optional.empty();
      }

      @Override
      public Location getLocation() {
         return null;
      }
   };

   static ContainerLevelAccess create(final Level level, final BlockPos pos) {
      return new ContainerLevelAccess() {
         @Override
         public <T> Optional<T> evaluate(BiFunction<Level, BlockPos, T> levelPosConsumer) {
            return Optional.of(levelPosConsumer.apply(level, pos));
         }

         @Override
         public Level getWorld() {
            return level;
         }

         @Override
         public BlockPos getPosition() {
            return pos;
         }

         @Override
         public boolean isBlock() {
            return true;
         }
      };
   }

   <T> Optional<T> evaluate(BiFunction<Level, BlockPos, T> var1);

   default <T> T evaluate(BiFunction<Level, BlockPos, T> levelPosConsumer, T defaultValue) {
      return this.evaluate(levelPosConsumer).orElse(defaultValue);
   }

   default void execute(BiConsumer<Level, BlockPos> levelPosConsumer) {
      this.evaluate((level, pos) -> {
         levelPosConsumer.accept(level, pos);
         return Optional.empty();
      });
   }

   default Level getWorld() {
      throw new UnsupportedOperationException("Not supported yet.");
   }

   default BlockPos getPosition() {
      throw new UnsupportedOperationException("Not supported yet.");
   }

   default Location getLocation() {
      return CraftLocation.toBukkit(this.getPosition(), this.getWorld());
   }

   default boolean isBlock() {
      return false;
   }

   @Nullable
   default BlockInventoryHolder createBlockHolder(AbstractContainerMenu menu) {
      return !this.isBlock() ? null : new CraftBlockInventoryHolder(this, menu.getBukkitView().getTopInventory());
   }
}
