package io.papermc.paper.registry.data;

import io.papermc.paper.registry.PaperRegistryBuilder;
import io.papermc.paper.registry.data.client.ClientTextureAsset;
import io.papermc.paper.registry.data.util.Checks;
import io.papermc.paper.registry.data.util.Conversions;
import net.minecraft.core.ClientAsset;
import net.minecraft.world.entity.animal.pig.PigVariant;
import net.minecraft.world.entity.variant.ModelAndTexture;
import net.minecraft.world.entity.variant.SpawnPrioritySelectors;
import org.bukkit.entity.Pig;
import org.jspecify.annotations.Nullable;

public class PaperPigVariantRegistryEntry implements PigVariantRegistryEntry {
   protected PigVariant.@Nullable ModelType model;
   protected ClientAsset.@Nullable ResourceTexture clientTextureAsset;
   protected SpawnPrioritySelectors spawnConditions;
   protected final Conversions conversions;

   public PaperPigVariantRegistryEntry(Conversions conversions, @Nullable PigVariant internal) {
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
   public PigVariantRegistryEntry.Model model() {
      return switch ((PigVariant.ModelType)Checks.asConfigured(this.model, "model")) {
         case NORMAL -> PigVariantRegistryEntry.Model.NORMAL;
         case COLD -> PigVariantRegistryEntry.Model.COLD;
      };
   }

   public static final class PaperBuilder
      extends PaperPigVariantRegistryEntry
      implements PigVariantRegistryEntry.Builder,
      PaperRegistryBuilder<PigVariant, Pig.Variant> {
      public PaperBuilder(Conversions conversions, @Nullable PigVariant internal) {
         super(conversions, internal);
      }

      @Override
      public PigVariantRegistryEntry.Builder clientTextureAsset(ClientTextureAsset clientTextureAsset) {
         super.clientTextureAsset = super.conversions.asVanilla(Checks.asArgument(clientTextureAsset, "clientTextureAsset"));
         return this;
      }

      @Override
      public PigVariantRegistryEntry.Builder model(PigVariantRegistryEntry.Model model) {
         super.model = switch ((PigVariantRegistryEntry.Model)Checks.asArgument(model, "model")) {
            case NORMAL -> PigVariant.ModelType.NORMAL;
            case COLD -> PigVariant.ModelType.COLD;
         };
         return this;
      }

      public PigVariant build() {
         return new PigVariant(
            new ModelAndTexture<>(Checks.asConfigured(super.model, "model"), Checks.asConfigured(super.clientTextureAsset, "clientTextureAsset")),
            Checks.asConfigured(super.spawnConditions, "spawnConditions")
         );
      }
   }
}
