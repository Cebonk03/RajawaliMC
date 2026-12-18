package io.papermc.paper.registry.data;

import io.papermc.paper.registry.PaperRegistryBuilder;
import io.papermc.paper.registry.data.client.ClientTextureAsset;
import io.papermc.paper.registry.data.util.Checks;
import io.papermc.paper.registry.data.util.Conversions;
import net.minecraft.core.ClientAsset;
import net.minecraft.world.entity.animal.frog.FrogVariant;
import net.minecraft.world.entity.variant.SpawnPrioritySelectors;
import org.bukkit.entity.Frog;
import org.jspecify.annotations.Nullable;

public class PaperFrogVariantRegistryEntry implements FrogVariantRegistryEntry {
   protected ClientAsset.@Nullable ResourceTexture clientTextureAsset;
   protected SpawnPrioritySelectors spawnConditions;
   protected final Conversions conversions;

   public PaperFrogVariantRegistryEntry(Conversions conversions, @Nullable FrogVariant internal) {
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

   public static final class PaperBuilder
      extends PaperFrogVariantRegistryEntry
      implements FrogVariantRegistryEntry.Builder,
      PaperRegistryBuilder<FrogVariant, Frog.Variant> {
      public PaperBuilder(Conversions conversions, @Nullable FrogVariant internal) {
         super(conversions, internal);
      }

      @Override
      public FrogVariantRegistryEntry.Builder clientTextureAsset(ClientTextureAsset clientTextureAsset) {
         super.clientTextureAsset = super.conversions.asVanilla(Checks.asArgument(clientTextureAsset, "clientTextureAsset"));
         return this;
      }

      public FrogVariant build() {
         return new FrogVariant(
            Checks.asConfigured(super.clientTextureAsset, "clientTextureAsset"), Checks.asConfigured(super.spawnConditions, "spawnConditions")
         );
      }
   }
}
