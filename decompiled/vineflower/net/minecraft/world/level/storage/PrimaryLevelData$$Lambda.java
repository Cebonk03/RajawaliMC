package net.minecraft.world.level.storage;

import java.util.function.Consumer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.border.WorldBorder;

// $VF: synthetic class
final class PrimaryLevelData$$Lambda implements Consumer {
   private final CompoundTag arg$1;

   private PrimaryLevelData$$Lambda(CompoundTag var1) {
      this.arg$1 = var1;
   }

   @Override
   public void accept(Object var1) {
      PrimaryLevelData.lambda$setTagData$3(this.arg$1, (WorldBorder.Settings)var1);
   }
}
