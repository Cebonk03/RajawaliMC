package net.minecraft.server.players;

import com.google.gson.JsonObject;
import java.util.function.Consumer;

// $VF: synthetic class
final class StoredUserList$$Lambda implements Consumer {
   private final StoredUserEntry arg$1;

   private StoredUserList$$Lambda(StoredUserEntry var1) {
      this.arg$1 = var1;
   }

   @Override
   public void accept(Object var1) {
      this.arg$1.serialize((JsonObject)var1);
   }
}
