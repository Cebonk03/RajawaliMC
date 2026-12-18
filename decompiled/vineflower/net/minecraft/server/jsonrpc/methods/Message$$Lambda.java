package net.minecraft.server.jsonrpc.methods;

import com.mojang.datafixers.util.Function3;
import java.util.List;
import java.util.Optional;

// $VF: synthetic class
final class Message$$Lambda implements Function3 {
   private Message$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new Message((Optional<String>)var1, (Optional<String>)var2, (Optional<List<String>>)var3);
   }
}
