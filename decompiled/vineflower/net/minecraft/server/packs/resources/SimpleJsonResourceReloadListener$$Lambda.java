package net.minecraft.server.packs.resources;

import com.mojang.serialization.DataResult;
import java.util.function.Consumer;
import net.minecraft.resources.Identifier;

// $VF: synthetic class
final class SimpleJsonResourceReloadListener$$Lambda implements Consumer {
   private final Identifier arg$1;
   private final Identifier arg$2;

   private SimpleJsonResourceReloadListener$$Lambda(Identifier var1, Identifier var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public void accept(Object var1) {
      SimpleJsonResourceReloadListener.lambda$scanDirectory$1(this.arg$1, this.arg$2, (DataResult.Error)var1);
   }
}
