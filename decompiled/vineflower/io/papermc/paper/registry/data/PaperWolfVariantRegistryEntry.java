package io.papermc.paper.registry.data;

import io.papermc.paper.registry.PaperRegistryBuilder;
import io.papermc.paper.registry.data.client.ClientTextureAsset;
import io.papermc.paper.registry.data.util.Checks;
import io.papermc.paper.registry.data.util.Conversions;
import net.minecraft.core.ClientAsset;
import net.minecraft.world.entity.animal.wolf.WolfVariant;
import net.minecraft.world.entity.variant.SpawnPrioritySelectors;
import org.bukkit.entity.Wolf;
import org.jspecify.annotations.Nullable;

public class PaperWolfVariantRegistryEntry implements WolfVariantRegistryEntry {
   protected ClientAsset.@Nullable ResourceTexture angryClientTextureAsset;
   protected ClientAsset.@Nullable ResourceTexture wildClientTextureAsset;
   protected ClientAsset.@Nullable ResourceTexture tameClientTextureAsset;
   protected SpawnPrioritySelectors spawnConditions;
   protected final Conversions conversions;

   public PaperWolfVariantRegistryEntry(Conversions conversions, @Nullable WolfVariant internal) {
      this.conversions = conversions;
      if (internal == null) {
         this.spawnConditions = SpawnPrioritySelectors.EMPTY;
      } else {
         this.angryClientTextureAsset = internal.assetInfo().angry();
         this.wildClientTextureAsset = internal.assetInfo().wild();
         this.tameClientTextureAsset = internal.assetInfo().tame();
         this.spawnConditions = internal.spawnConditions();
      }
   }

   @Override
   public ClientTextureAsset angryClientTextureAsset() {
      return this.conversions.asBukkit(Checks.asConfigured(this.angryClientTextureAsset, "angryClientTextureAsset"));
   }

   @Override
   public ClientTextureAsset wildClientTextureAsset() {
      return this.conversions.asBukkit(Checks.asConfigured(this.wildClientTextureAsset, "wildClientTextureAsset"));
   }

   @Override
   public ClientTextureAsset tameClientTextureAsset() {
      return this.conversions.asBukkit(Checks.asConfigured(this.tameClientTextureAsset, "tameClientTextureAsset"));
   }

   public static final class PaperBuilder
      extends PaperWolfVariantRegistryEntry
      implements WolfVariantRegistryEntry.Builder,
      PaperRegistryBuilder<WolfVariant, Wolf.Variant> {
      public PaperBuilder(Conversions conversions, @Nullable WolfVariant internal) {
         super(conversions, internal);
      }

      @Override
      public WolfVariantRegistryEntry.Builder angryClientTextureAsset(ClientTextureAsset angryClientTextureAsset) {
         super.angryClientTextureAsset = super.conversions.asVanilla(Checks.asArgument(angryClientTextureAsset, "angryClientTextureAsset"));
         return this;
      }

      @Override
      public WolfVariantRegistryEntry.Builder wildClientTextureAsset(ClientTextureAsset wildClientTextureAsset) {
         super.wildClientTextureAsset = super.conversions.asVanilla(Checks.asArgument(wildClientTextureAsset, "wildClientTextureAsset"));
         return this;
      }

      @Override
      public WolfVariantRegistryEntry.Builder tameClientTextureAsset(ClientTextureAsset tameClientTextureAsset) {
         super.tameClientTextureAsset = super.conversions.asVanilla(Checks.asArgument(tameClientTextureAsset, "tameClientTextureAsset"));
         return this;
      }

      public WolfVariant build() {
         return new WolfVariant(
            new WolfVariant.AssetInfo(
               Checks.asConfigured(super.wildClientTextureAsset, "wildClientTextureAsset"),
               Checks.asConfigured(super.tameClientTextureAsset, "tameClientTextureAsset"),
               Checks.asConfigured(super.angryClientTextureAsset, "angryClientTextureAsset")
            ),
            Checks.asConfigured(super.spawnConditions, "spawnConditions")
         );
      }
   }
}
