package net.minecraft.server.packs.resources;

import java.util.Map;
import java.util.function.BiConsumer;
import net.minecraft.resources.Identifier;

// $VF: synthetic class
final class FallbackResourceManager$$Lambda implements BiConsumer {
   private final Map arg$1;
   private final Map arg$2;

   private FallbackResourceManager$$Lambda(Map var1, Map var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public void accept(Object var1, Object var2) {
      FallbackResourceManager.lambda$listResources$3(this.arg$1, this.arg$2, (Identifier)var1, (ResourceWithSourceAndIndex)var2);
   }
}
