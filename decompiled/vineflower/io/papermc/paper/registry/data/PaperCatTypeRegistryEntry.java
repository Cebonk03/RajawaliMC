package io.papermc.paper.registry.data;

import io.papermc.paper.registry.PaperRegistryBuilder;
import io.papermc.paper.registry.data.client.ClientTextureAsset;
import io.papermc.paper.registry.data.util.Checks;
import io.papermc.paper.registry.data.util.Conversions;
import net.minecraft.core.ClientAsset;
import net.minecraft.world.entity.animal.feline.CatVariant;
import net.minecraft.world.entity.variant.SpawnPrioritySelectors;
import org.bukkit.entity.Cat;
import org.jspecify.annotations.Nullable;

public class PaperCatTypeRegistryEntry implements CatTypeRegistryEntry {
   protected ClientAsset.@Nullable ResourceTexture clientTextureAsset;
   protected SpawnPrioritySelectors spawnConditions;
   protected final Conversions conversions;

   public PaperCatTypeRegistryEntry(Conversions conversions, @Nullable CatVariant internal) {
      this.conversions = conversions;
      if (internal == null) {
         this.spawnConditions = SpawnPrioritySelectors.EMPTY;
      } else {
         this.clientTextureAsset = internal.assetInfo();
         this.spawnConditions = internal.spawnConditions();
      }
   }

   @Override
   public ClientTextureAsset clientTextureAsset() {
      return this.conversions.asBukkit(Checks.asConfigured(this.clientTextureAsset, "clientTextureAsset"));
   }

   public static final class PaperBuilder extends PaperCatTypeRegistryEntry implements CatTypeRegistryEntry.Builder, PaperRegistryBuilder<CatVariant, Cat.Type> {
      public PaperBuilder(Conversions conversions, @Nullable CatVariant internal) {
         super(conversions, internal);
      }

      @Override
      public CatTypeRegistryEntry.Builder clientTextureAsset(ClientTextureAsset clientTextureAsset) {
         super.clientTextureAsset = super.conversions.asVanilla(Checks.asArgument(clientTextureAsset, "clientTextureAsset"));
         return this;
      }

      public CatVariant build() {
         return new CatVariant(
            Checks.asConfigured(super.clientTextureAsset, "clientTextureAsset"), Checks.asConfigured(super.spawnConditions, "spawnConditions")
         );
      }
   }
}
