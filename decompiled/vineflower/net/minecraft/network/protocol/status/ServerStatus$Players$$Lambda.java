package net.minecraft.network.protocol.status;

import com.mojang.datafixers.util.Function3;
import java.util.List;
import net.minecraft.server.players.NameAndId;

// $VF: synthetic class
final class ServerStatus$Players$$Lambda implements Function3 {
   private ServerStatus$Players$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new ServerStatus.Players((Integer)var1, (Integer)var2, (List<NameAndId>)var3);
   }
}
