package io.papermc.paper.entity;

import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.sound.Sound.Source;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.NotNull;

public interface PaperShearable extends Shearable {
   net.minecraft.world.entity.Shearable getHandle();

   @Override
   default boolean readyToBeSheared() {
      return this.getHandle().readyForShearing();
   }

   @Override
   default void shear(@NotNull Sound.Sound source) {
      if (this.getHandle().level() instanceof ServerLevel serverLevel) {
         this.getHandle().shear(serverLevel, PaperAdventure.asVanilla(source), new ItemStack(Items.SHEARS));
      }
   }
}
