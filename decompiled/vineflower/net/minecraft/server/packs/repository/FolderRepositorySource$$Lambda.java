package net.minecraft.server.packs.repository;

import java.nio.file.Path;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

// $VF: synthetic class
final class FolderRepositorySource$$Lambda implements BiConsumer {
   private final FolderRepositorySource arg$1;
   private final Consumer arg$2;

   private FolderRepositorySource$$Lambda(FolderRepositorySource var1, Consumer var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public void accept(Object var1, Object var2) {
      this.arg$1.lambda$loadPacks$0(this.arg$2, (Path)var1, (Pack.ResourcesSupplier)var2);
   }
}
