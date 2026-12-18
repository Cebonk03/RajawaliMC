package io.papermc.paper.registry.data;

import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.registry.PaperRegistryBuilder;
import io.papermc.paper.registry.data.util.Checks;
import io.papermc.paper.registry.data.util.Conversions;
import net.kyori.adventure.key.Key;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BannerPattern;
import org.bukkit.block.banner.PatternType;
import org.jspecify.annotations.Nullable;

public class PaperBannerPatternRegistryEntry implements BannerPatternRegistryEntry {
   protected @Nullable Identifier assetId;
   protected @Nullable String translationKey;

   public PaperBannerPatternRegistryEntry(Conversions ignoredConversions, @Nullable BannerPattern internal) {
      if (internal != null) {
         this.assetId = internal.assetId();
         this.translationKey = internal.translationKey();
      }
   }

   @Override
   public Key assetId() {
      return PaperAdventure.asAdventure(Checks.asConfigured(this.assetId, "assetId"));
   }

   @Override
   public String translationKey() {
      return Checks.asConfigured(this.translationKey, "translationKey");
   }

   public static final class PaperBuilder
      extends PaperBannerPatternRegistryEntry
      implements BannerPatternRegistryEntry.Builder,
      PaperRegistryBuilder<BannerPattern, PatternType> {
      public PaperBuilder(Conversions conversions, @Nullable BannerPattern internal) {
         super(conversions, internal);
      }

      @Override
      public BannerPatternRegistryEntry.Builder assetId(Key assetId) {
         super.assetId = PaperAdventure.asVanilla(Checks.asArgument(assetId, "assetId"));
         return this;
      }

      @Override
      public BannerPatternRegistryEntry.Builder translationKey(String translationKey) {
         super.translationKey = Checks.asArgument(translationKey, "translationKey");
         return this;
      }

      public BannerPattern build() {
         return new BannerPattern(Checks.asConfigured(super.assetId, "assetId"), this.translationKey());
      }
   }
}
