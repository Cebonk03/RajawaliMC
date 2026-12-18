package net.minecraft.server.packs;

import java.nio.file.Path;
import java.util.function.Consumer;

// $VF: synthetic class
final class PathPackResources$$Lambda implements Consumer {
   private final Path arg$1;
   private final String arg$2;
   private final PackResources.ResourceOutput arg$3;

   private PathPackResources$$Lambda(Path var1, String var2, PackResources.ResourceOutput var3) {
      this.arg$1 = var1;
      this.arg$2 = var2;
      this.arg$3 = var3;
   }

   @Override
   public void accept(Object var1) {
      PathPackResources.lambda$listPath$4(this.arg$1, this.arg$2, this.arg$3, (Path)var1);
   }
}
