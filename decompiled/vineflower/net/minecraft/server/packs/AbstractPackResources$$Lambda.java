package net.minecraft.server.packs;

import com.mojang.serialization.DataResult;
import java.util.function.Consumer;
import net.minecraft.server.packs.metadata.MetadataSectionType;

// $VF: synthetic class
final class AbstractPackResources$$Lambda implements Consumer {
   private final PackLocationInfo arg$1;
   private final MetadataSectionType arg$2;

   private AbstractPackResources$$Lambda(PackLocationInfo var1, MetadataSectionType var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public void accept(Object var1) {
      AbstractPackResources.lambda$getMetadataFromStream$0(this.arg$1, this.arg$2, (DataResult.Error)var1);
   }
}
