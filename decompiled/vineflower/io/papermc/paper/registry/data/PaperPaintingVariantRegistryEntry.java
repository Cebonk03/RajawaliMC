package io.papermc.paper.registry.data;

import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.registry.PaperRegistryBuilder;
import io.papermc.paper.registry.data.util.Checks;
import io.papermc.paper.registry.data.util.Conversions;
import java.util.Optional;
import java.util.OptionalInt;
import net.kyori.adventure.key.Key;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.decoration.painting.PaintingVariant;
import org.bukkit.Art;
import org.jetbrains.annotations.Range;
import org.jspecify.annotations.Nullable;

public class PaperPaintingVariantRegistryEntry implements PaintingVariantRegistryEntry {
   protected OptionalInt width = OptionalInt.empty();
   protected OptionalInt height = OptionalInt.empty();
   protected @Nullable Component title;
   protected @Nullable Component author;
   protected @Nullable Identifier assetId;
   protected final Conversions conversions;

   public PaperPaintingVariantRegistryEntry(Conversions conversions, @Nullable PaintingVariant internal) {
      this.conversions = conversions;
      if (internal != null) {
         this.width = OptionalInt.of(internal.width());
         this.height = OptionalInt.of(internal.height());
         this.title = internal.title().orElse(null);
         this.author = internal.author().orElse(null);
         this.assetId = internal.assetId();
      }
   }

   @Override
   public @Range(from = 1L, to = 16L) int width() {
      return Checks.asConfigured(this.width, "width");
   }

   @Override
   public @Range(from = 1L, to = 16L) int height() {
      return Checks.asConfigured(this.height, "height");
   }

   @Override
   public @Nullable Component title() {
      return this.title == null ? null : this.conversions.asAdventure(this.title);
   }

   @Override
   public @Nullable Component author() {
      return this.author == null ? null : this.conversions.asAdventure(this.author);
   }

   @Override
   public Key assetId() {
      return PaperAdventure.asAdventure(Checks.asConfigured(this.assetId, "assetId"));
   }

   public static final class PaperBuilder
      extends PaperPaintingVariantRegistryEntry
      implements PaintingVariantRegistryEntry.Builder,
      PaperRegistryBuilder<PaintingVariant, Art> {
      public PaperBuilder(Conversions conversions, @Nullable PaintingVariant internal) {
         super(conversions, internal);
      }

      @Override
      public PaintingVariantRegistryEntry.Builder width(@Range(from = 1L, to = 16L) int width) {
         super.width = OptionalInt.of(Checks.asArgumentRange(width, "width", 1, 16));
         return this;
      }

      @Override
      public PaintingVariantRegistryEntry.Builder height(@Range(from = 1L, to = 16L) int height) {
         super.height = OptionalInt.of(Checks.asArgumentRange(height, "height", 1, 16));
         return this;
      }

      @Override
      public PaintingVariantRegistryEntry.Builder title(@Nullable Component title) {
         super.title = super.conversions.asVanilla(title);
         return this;
      }

      @Override
      public PaintingVariantRegistryEntry.Builder author(@Nullable Component author) {
         super.author = super.conversions.asVanilla(author);
         return this;
      }

      @Override
      public PaintingVariantRegistryEntry.Builder assetId(Key assetId) {
         super.assetId = PaperAdventure.asVanilla(Checks.asArgument(assetId, "assetId"));
         return this;
      }

      public PaintingVariant build() {
         return new PaintingVariant(
            this.width(), this.height(), Checks.asConfigured(super.assetId, "assetId"), Optional.ofNullable(super.title), Optional.ofNullable(super.author)
         );
      }
   }
}
