package net.minecraft.world.level.chunk;

import com.mojang.serialization.DataResult;

// $VF: synthetic class
final class PalettedContainer$$Lambda implements PalettedContainerRO.Unpacker {
   private final Object arg$1;

   private PalettedContainer$$Lambda(Object var1) {
      this.arg$1 = var1;
   }

   @Override
   public DataResult read(Strategy var1, PalettedContainerRO.PackedData var2) {
      return PalettedContainer.lambda$codecRO$2(this.arg$1, var1, var2);
   }
}
