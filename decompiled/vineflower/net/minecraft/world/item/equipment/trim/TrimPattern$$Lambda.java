package net.minecraft.world.item.equipment.trim;

import com.mojang.datafixers.util.Function3;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

// $VF: synthetic class
final class TrimPattern$$Lambda implements Function3 {
   private TrimPattern$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new TrimPattern((Identifier)var1, (Component)var2, (Boolean)var3);
   }
}
