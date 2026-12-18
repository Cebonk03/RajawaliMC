package net.minecraft.network.chat.contents.objects;

import java.util.function.Function;

// $VF: synthetic class
final class ObjectInfos$$Lambda implements Function {
   private ObjectInfos$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return ((ObjectInfo)var1).codec();
   }
}
