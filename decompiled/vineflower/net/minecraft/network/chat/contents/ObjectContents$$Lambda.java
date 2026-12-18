package net.minecraft.network.chat.contents;

import java.util.function.Function;
import net.minecraft.network.chat.contents.objects.ObjectInfo;

// $VF: synthetic class
final class ObjectContents$$Lambda implements Function {
   private ObjectContents$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return new ObjectContents((ObjectInfo)var1);
   }
}
