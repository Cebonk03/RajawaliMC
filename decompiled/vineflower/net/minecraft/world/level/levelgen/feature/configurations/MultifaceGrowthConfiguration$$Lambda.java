package net.minecraft.world.level.levelgen.feature.configurations;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.function.Consumer;
import net.minecraft.core.Direction;

// $VF: synthetic class
final class MultifaceGrowthConfiguration$$Lambda implements Consumer {
   private final ObjectArrayList arg$1;

   private MultifaceGrowthConfiguration$$Lambda(ObjectArrayList var1) {
      this.arg$1 = var1;
   }

   @Override
   public void accept(Object var1) {
      this.arg$1.add((Direction)var1);
   }
}
