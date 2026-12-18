package net.minecraft.gametest.framework;

import com.mojang.datafixers.util.Function10;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Rotation;

// $VF: synthetic class
final class TestData$$Lambda implements Function10 {
   private TestData$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5, Object var6, Object var7, Object var8, Object var9, Object var10) {
      return new TestData<>(
         (Holder)var1,
         (Identifier)var2,
         (Integer)var3,
         (Integer)var4,
         (Boolean)var5,
         (Rotation)var6,
         (Boolean)var7,
         (Integer)var8,
         (Integer)var9,
         (Boolean)var10
      );
   }
}
