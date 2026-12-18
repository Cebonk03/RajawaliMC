package net.minecraft.world.level.levelgen.structure.structures;

import com.mojang.datafixers.util.Function8;

// $VF: synthetic class
final class RuinedPortalStructure$Setup$$Lambda implements Function8 {
   private RuinedPortalStructure$Setup$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5, Object var6, Object var7, Object var8) {
      return new RuinedPortalStructure.Setup(
         (RuinedPortalPiece.VerticalPlacement)var1, (Float)var2, (Float)var3, (Boolean)var4, (Boolean)var5, (Boolean)var6, (Boolean)var7, (Float)var8
      );
   }
}
