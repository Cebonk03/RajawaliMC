package io.papermc.paper.registry.data;

import io.papermc.paper.registry.PaperRegistryBuilder;
import io.papermc.paper.registry.data.client.ClientTextureAsset;
import io.papermc.paper.registry.data.util.Checks;
import io.papermc.paper.registry.data.util.Conversions;
import net.minecraft.core.ClientAsset;
import net.minecraft.world.entity.animal.nautilus.ZombieNautilusVariant;
import net.minecraft.world.entity.variant.ModelAndTexture;
import net.minecraft.world.entity.variant.SpawnPrioritySelectors;
import org.bukkit.entity.ZombieNautilus;
import org.jspecify.annotations.Nullable;

public class PaperZombieNautilusVariantRegistryEntry implements ZombieNautilusVariantRegistryEntry {
   protected ZombieNautilusVariant.@Nullable ModelType model;
   protected ClientAsset.@Nullable ResourceTexture clientTextureAsset;
   protected SpawnPrioritySelectors spawnConditions;
   protected final Conversions conversions;

   public PaperZombieNautilusVariantRegistryEntry(Conversions conversions, @Nullable ZombieNautilusVariant internal) {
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
   public ZombieNautilusVariantRegistryEntry.Model model() {
      return switch ((ZombieNautilusVariant.ModelType)Checks.asConfigured(this.model, "model")) {
         case NORMAL -> ZombieNautilusVariantRegistryEntry.Model.NORMAL;
         case WARM -> ZombieNautilusVariantRegistryEntry.Model.WARM;
      };
   }

   public static final class PaperBuilder
      extends PaperZombieNautilusVariantRegistryEntry
      implements ZombieNautilusVariantRegistryEntry.Builder,
      PaperRegistryBuilder<ZombieNautilusVariant, ZombieNautilus.Variant> {
      public PaperBuilder(Conversions conversions, @Nullable ZombieNautilusVariant internal) {
         super(conversions, internal);
      }

      @Override
      public ZombieNautilusVariantRegistryEntry.Builder clientTextureAsset(ClientTextureAsset clientTextureAsset) {
         super.clientTextureAsset = super.conversions.asVanilla(Checks.asArgument(clientTextureAsset, "clientTextureAsset"));
         return this;
      }

      @Override
      public ZombieNautilusVariantRegistryEntry.Builder model(ZombieNautilusVariantRegistryEntry.Model model) {
         super.model = switch ((ZombieNautilusVariantRegistryEntry.Model)Checks.asArgument(model, "model")) {
            case NORMAL -> ZombieNautilusVariant.ModelType.NORMAL;
            case WARM -> ZombieNautilusVariant.ModelType.WARM;
         };
         return this;
      }

      public ZombieNautilusVariant build() {
         return new ZombieNautilusVariant(
            new ModelAndTexture<>(Checks.asConfigured(super.model, "model"), Checks.asConfigured(super.clientTextureAsset, "clientTextureAsset")),
            Checks.asConfigured(super.spawnConditions, "spawnConditions")
         );
      }
   }
}
