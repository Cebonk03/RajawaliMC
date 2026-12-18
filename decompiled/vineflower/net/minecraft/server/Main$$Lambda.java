package net.minecraft.server;

import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import joptsimple.OptionSet;
import net.minecraft.server.dedicated.DedicatedServerSettings;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.world.level.storage.LevelStorageSource;

// $VF: synthetic class
final class Main$$Lambda implements Function {
   private final OptionSet arg$1;
   private final AtomicReference arg$2;
   private final LevelStorageSource.LevelStorageAccess arg$3;
   private final PackRepository arg$4;
   private final WorldStem arg$5;
   private final DedicatedServerSettings arg$6;
   private final Services arg$7;

   private Main$$Lambda(
      OptionSet var1,
      AtomicReference var2,
      LevelStorageSource.LevelStorageAccess var3,
      PackRepository var4,
      WorldStem var5,
      DedicatedServerSettings var6,
      Services var7
   ) {
      this.arg$1 = var1;
      this.arg$2 = var2;
      this.arg$3 = var3;
      this.arg$4 = var4;
      this.arg$5 = var5;
      this.arg$6 = var6;
      this.arg$7 = var7;
   }

   @Override
   public Object apply(Object var1) {
      return Main.lambda$main$2(this.arg$1, this.arg$2, this.arg$3, this.arg$4, this.arg$5, this.arg$6, this.arg$7, (Thread)var1);
   }
}
