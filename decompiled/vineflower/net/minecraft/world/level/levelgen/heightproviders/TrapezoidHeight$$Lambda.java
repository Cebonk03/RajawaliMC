package net.minecraft.world.level.levelgen.heightproviders;

import com.mojang.datafixers.util.Function3;
import net.minecraft.world.level.levelgen.VerticalAnchor;

// $VF: synthetic class
final class TrapezoidHeight$$Lambda implements Function3 {
   private TrapezoidHeight$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new TrapezoidHeight((VerticalAnchor)var1, (VerticalAnchor)var2, (Integer)var3);
   }
}
