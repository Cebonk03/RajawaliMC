package net.minecraft.world.level.storage;

import it.unimi.dsi.fastutil.io.FastByteArrayOutputStream;
import java.nio.file.Path;

// $VF: synthetic class
final class LevelStorageSource$LevelStorageAccess$$Lambda implements Runnable {
   private final LevelStorageSource.LevelStorageAccess arg$1;
   private final Path arg$2;
   private final FastByteArrayOutputStream arg$3;

   private LevelStorageSource$LevelStorageAccess$$Lambda(LevelStorageSource.LevelStorageAccess var1, Path var2, FastByteArrayOutputStream var3) {
      this.arg$1 = var1;
      this.arg$2 = var2;
      this.arg$3 = var3;
   }

   @Override
   public void run() {
      this.arg$1.lambda$saveLevelData$0(this.arg$2, this.arg$3);
   }
}
