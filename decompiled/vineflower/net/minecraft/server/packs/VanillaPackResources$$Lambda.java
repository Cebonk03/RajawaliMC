package net.minecraft.server.packs;

import com.mojang.serialization.DataResult;
import java.util.function.Consumer;

// $VF: synthetic class
final class VanillaPackResources$$Lambda implements Consumer {
   private final String arg$1;

   private VanillaPackResources$$Lambda(String var1) {
      this.arg$1 = var1;
   }

   @Override
   public void accept(Object var1) {
      VanillaPackResources.lambda$listResources$3(this.arg$1, (DataResult.Error)var1);
   }
}
