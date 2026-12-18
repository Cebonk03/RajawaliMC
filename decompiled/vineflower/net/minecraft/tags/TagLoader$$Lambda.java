package net.minecraft.tags;

import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.core.WritableRegistry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

// $VF: synthetic class
final class TagLoader$$Lambda implements BiConsumer {
   private final WritableRegistry arg$1;
   private final ResourceKey arg$2;

   private TagLoader$$Lambda(WritableRegistry var1, ResourceKey var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public void accept(Object var1, Object var2) {
      TagLoader.lambda$loadTagsForRegistry$7(this.arg$1, this.arg$2, (Identifier)var1, (List)var2);
   }
}
