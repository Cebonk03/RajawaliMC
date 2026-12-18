package net.minecraft.world.item.component;

import com.mojang.datafixers.util.Function5;
import it.unimi.dsi.fastutil.ints.IntList;

// $VF: synthetic class
final class FireworkExplosion$$Lambda implements Function5 {
   private FireworkExplosion$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5) {
      return new FireworkExplosion((FireworkExplosion.Shape)var1, (IntList)var2, (IntList)var3, (Boolean)var4, (Boolean)var5);
   }
}
