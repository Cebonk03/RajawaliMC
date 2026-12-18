package io.papermc.paper.registry.data;

import io.papermc.paper.registry.PaperRegistryBuilder;
import io.papermc.paper.registry.data.client.ClientTextureAsset;
import io.papermc.paper.registry.data.util.Checks;
import io.papermc.paper.registry.data.util.Conversions;
import net.minecraft.core.ClientAsset;
import net.minecraft.world.entity.animal.cow.CowVariant;
import net.minecraft.world.entity.variant.ModelAndTexture;
import net.minecraft.world.entity.variant.SpawnPrioritySelectors;
import org.bukkit.entity.Cow;
import org.jspecify.annotations.Nullable;

public class PaperCowVariantRegistryEntry implements CowVariantRegistryEntry {
   protected CowVariant.@Nullable ModelType model = null;
   protected ClientAsset.@Nullable ResourceTexture clientTextureAsset = null;
   protected SpawnPrioritySelectors spawnConditions;
   protected final Conversions conversions;

   public PaperCowVariantRegistryEntry(Conversions conversions, @Nullable CowVariant internal) {
      this.conversions = conversions;
      if (internal == null) {
         this.spawnConditions = SpawnPrioritySelectors.EMPTY;
      } else {
         this.clientTextureAsset = internal.modelAndTexture().asset();
         this.model = internal.modelAndTexture().model();
         this.spawnConditions = internal.spawnConditions();
      }
   }

   @Override
   public ClientTextureAsset clientTextureAsset() {
      return this.conversions.asBukkit(Checks.asConfigured(this.clientTextureAsset, "clientTextureAsset"));
   }

   @Override
   public CowVariantRegistryEntry.Model model() {
      return switch ((CowVariant.ModelType)Checks.asConfigured(this.model, "model")) {
         case NORMAL -> CowVariantRegistryEntry.Model.NORMAL;
         case COLD -> CowVariantRegistryEntry.Model.COLD;
         case WARM -> CowVariantRegistryEntry.Model.WARM;
      };
   }

   public static final class PaperBuilder
      extends PaperCowVariantRegistryEntry
      implements CowVariantRegistryEntry.Builder,
      PaperRegistryBuilder<CowVariant, Cow.Variant> {
      public PaperBuilder(Conversions conversions, @Nullable CowVariant internal) {
         super(conversions, internal);
      }

      @Override
      public CowVariantRegistryEntry.Builder clientTextureAsset(ClientTextureAsset clientTextureAsset) {
         super.clientTextureAsset = super.conversions.asVanilla(Checks.asArgument(clientTextureAsset, "clientTextureAsset"));
         return this;
      }

      @Override
      public CowVariantRegistryEntry.Builder model(CowVariantRegistryEntry.Model model) {
         super.model = switch ((CowVariantRegistryEntry.Model)Checks.asArgument(model, "model")) {
            case NORMAL -> CowVariant.ModelType.NORMAL;
            case COLD -> CowVariant.ModelType.COLD;
            case WARM -> CowVariant.ModelType.WARM;
         };
         return this;
      }

      public CowVariant build() {
         return new CowVariant(
            new ModelAndTexture<>(Checks.asConfigured(super.model, "model"), Checks.asConfigured(super.clientTextureAsset, "clientTextureAsset")),
            super.spawnConditions
         );
      }
   }
}
