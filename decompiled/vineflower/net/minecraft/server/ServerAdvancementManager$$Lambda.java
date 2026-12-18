package net.minecraft.server;

import com.google.common.collect.ImmutableMap;
import java.util.function.BiConsumer;
import net.minecraft.advancements.Advancement;
import net.minecraft.resources.Identifier;

// $VF: synthetic class
final class ServerAdvancementManager$$Lambda implements BiConsumer {
   private final ServerAdvancementManager arg$1;
   private final ImmutableMap.Builder arg$2;

   private ServerAdvancementManager$$Lambda(ServerAdvancementManager var1, ImmutableMap.Builder var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public void accept(Object var1, Object var2) {
      this.arg$1.lambda$apply$0(this.arg$2, (Identifier)var1, (Advancement)var2);
   }
}
