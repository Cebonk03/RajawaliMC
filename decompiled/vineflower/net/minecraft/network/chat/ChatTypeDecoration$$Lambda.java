package net.minecraft.network.chat;

import com.mojang.datafixers.util.Function3;
import java.util.List;

// $VF: synthetic class
final class ChatTypeDecoration$$Lambda implements Function3 {
   private ChatTypeDecoration$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new ChatTypeDecoration((String)var1, (List<ChatTypeDecoration.Parameter>)var2, (Style)var3);
   }
}
