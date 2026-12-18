package net.minecraft.server;

import java.util.function.Function;
import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.server.packs.resources.CloseableResourceManager;

// $VF: synthetic class
final class WorldLoader$$Lambda implements Function {
   private final WorldLoader.ResultFactory arg$1;
   private final CloseableResourceManager arg$2;
   private final LayeredRegistryAccess arg$3;
   private final WorldLoader.DataLoadOutput arg$4;

   private WorldLoader$$Lambda(WorldLoader.ResultFactory var1, CloseableResourceManager var2, LayeredRegistryAccess var3, WorldLoader.DataLoadOutput var4) {
      this.arg$1 = var1;
      this.arg$2 = var2;
      this.arg$3 = var3;
      this.arg$4 = var4;
   }

   @Override
   public Object apply(Object var1) {
      return WorldLoader.lambda$load$1(this.arg$1, this.arg$2, this.arg$3, this.arg$4, (ReloadableServerResources)var1);
   }
}
