package net.minecraft.world.entity;

import java.util.Collections;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public interface Shearable {
   default void shear(ServerLevel level, SoundSource source, ItemStack shears, List<ItemStack> drops) {
      this.shear(level, source, shears);
   }

   void shear(ServerLevel var1, SoundSource var2, ItemStack var3);

   boolean readyForShearing();

   Level level();

   default List<ItemStack> generateDefaultDrops(ServerLevel level, ItemStack shears) {
      return Collections.emptyList();
   }
}
