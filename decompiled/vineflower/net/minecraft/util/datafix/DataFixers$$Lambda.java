package net.minecraft.util.datafix;

import com.mojang.datafixers.schemas.Schema;
import java.util.function.BiFunction;
import net.minecraft.util.datafix.schemas.V4656;

// $VF: synthetic class
final class DataFixers$$Lambda implements BiFunction {
   private DataFixers$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new V4656((Integer)var1, (Schema)var2);
   }
}
