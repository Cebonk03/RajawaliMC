package io.papermc.paper.registry.data;

import io.papermc.paper.registry.PaperRegistryBuilder;
import io.papermc.paper.registry.data.client.ClientTextureAsset;
import io.papermc.paper.registry.data.util.Checks;
import io.papermc.paper.registry.data.util.Conversions;
import net.minecraft.core.ClientAsset;
import net.minecraft.world.entity.animal.chicken.ChickenVariant;
import net.minecraft.world.entity.variant.ModelAndTexture;
import net.minecraft.world.entity.variant.SpawnPrioritySelectors;
import org.bukkit.entity.Chicken;
import org.jspecify.annotations.Nullable;

public class PaperChickenVariantRegistryEntry implements ChickenVariantRegistryEntry {
   protected ChickenVariant.@Nullable ModelType model;
   protected ClientAsset.@Nullable ResourceTexture clientTextureAsset;
   protected SpawnPrioritySelectors spawnConditions;
   protected final Conversions conversions;

   public PaperChickenVariantRegistryEntry(Conversions conversions, @Nullable ChickenVariant internal) {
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
   public ChickenVariantRegistryEntry.Model model() {
      return switch ((ChickenVariant.ModelType)Checks.asConfigured(this.model, "model")) {
         case NORMAL -> ChickenVariantRegistryEntry.Model.NORMAL;
         case COLD -> ChickenVariantRegistryEntry.Model.COLD;
      };
   }

   public static final class PaperBuilder
      extends PaperChickenVariantRegistryEntry
      implements ChickenVariantRegistryEntry.Builder,
      PaperRegistryBuilder<ChickenVariant, Chicken.Variant> {
      public PaperBuilder(Conversions conversions, @Nullable ChickenVariant internal) {
         super(conversions, internal);
      }

      @Override
      public ChickenVariantRegistryEntry.Builder clientTextureAsset(ClientTextureAsset clientTextureAsset) {
         super.clientTextureAsset = super.conversions.asVanilla(Checks.asArgument(clientTextureAsset, "clientTextureAsset"));
         return this;
      }

      @Override
      public ChickenVariantRegistryEntry.Builder model(ChickenVariantRegistryEntry.Model model) {
         super.model = switch ((ChickenVariantRegistryEntry.Model)Checks.asArgument(model, "model")) {
            case NORMAL -> ChickenVariant.ModelType.NORMAL;
            case COLD -> ChickenVariant.ModelType.COLD;
         };
         return this;
      }

      public ChickenVariant build() {
         return new ChickenVariant(
            new ModelAndTexture<>(Checks.asConfigured(super.model, "model"), Checks.asConfigured(super.clientTextureAsset, "clientTextureAsset")),
            Checks.asConfigured(super.spawnConditions, "spawnConditions")
         );
      }
   }
}
