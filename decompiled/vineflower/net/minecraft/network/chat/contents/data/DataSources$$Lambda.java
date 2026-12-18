package net.minecraft.network.chat.contents.data;

import java.util.function.Function;

// $VF: synthetic class
final class DataSources$$Lambda implements Function {
   private DataSources$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return ((DataSource)var1).codec();
   }
}
