package net.minecraft.world.scores;

import com.mojang.datafixers.util.Function4;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.numbers.NumberFormat;

// $VF: synthetic class
final class Score$Packed$$Lambda implements Function4 {
   private Score$Packed$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4) {
      return new Score.Packed((Integer)var1, (Boolean)var2, (Optional<Component>)var3, (Optional<NumberFormat>)var4);
   }
}
