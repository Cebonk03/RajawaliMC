package net.minecraft.world.level.chunk;

import java.util.List;

// $VF: synthetic class
final class Strategy$$Lambda implements Palette.Factory {
   private Strategy$$Lambda() {
   }

   @Override
   public Palette create(int var1, List var2) {
      return HashMapPalette.create(var1, var2);
   }
}
