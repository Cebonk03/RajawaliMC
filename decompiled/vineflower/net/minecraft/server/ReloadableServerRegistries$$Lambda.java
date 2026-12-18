package net.minecraft.server;

import java.util.function.BiConsumer;
import net.minecraft.util.ProblemReporter;

// $VF: synthetic class
final class ReloadableServerRegistries$$Lambda implements BiConsumer {
   private ReloadableServerRegistries$$Lambda() {
   }

   @Override
   public void accept(Object var1, Object var2) {
      ReloadableServerRegistries.lambda$validateLootRegistries$5((String)var1, (ProblemReporter.Problem)var2);
   }
}
