package net.minecraft.world.scores;

import com.mojang.datafixers.util.Function6;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.numbers.NumberFormat;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;

// $VF: synthetic class
final class Objective$Packed$$Lambda implements Function6 {
   private Objective$Packed$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5, Object var6) {
      return new Objective.Packed(
         (String)var1, (ObjectiveCriteria)var2, (Component)var3, (ObjectiveCriteria.RenderType)var4, (Boolean)var5, (Optional<NumberFormat>)var6
      );
   }
}
