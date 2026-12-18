package io.papermc.paper.registry.data;

import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.registry.PaperRegistryBuilder;
import io.papermc.paper.registry.data.util.Checks;
import io.papermc.paper.registry.data.util.Conversions;
import java.util.Optional;
import net.kyori.adventure.key.Key;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import org.bukkit.Sound;
import org.jspecify.annotations.Nullable;

public class PaperSoundEventRegistryEntry implements SoundEventRegistryEntry {
   protected final Conversions conversions;
   protected @Nullable Identifier location;
   protected @Nullable Float fixedRange;

   public PaperSoundEventRegistryEntry(Conversions conversions, @Nullable SoundEvent soundEvent) {
      this.conversions = conversions;
      if (soundEvent != null) {
         this.location = soundEvent.location();
         this.fixedRange = soundEvent.fixedRange().orElse(null);
      }
   }

   @Override
   public Key location() {
      return PaperAdventure.asAdventure(Checks.asConfigured(this.location, "location"));
   }

   @Override
   public @Nullable Float fixedRange() {
      return this.fixedRange;
   }

   public static final class PaperBuilder
      extends PaperSoundEventRegistryEntry
      implements SoundEventRegistryEntry.Builder,
      PaperRegistryBuilder<SoundEvent, Sound> {
      public PaperBuilder(Conversions conversions, @Nullable SoundEvent soundEvent) {
         super(conversions, soundEvent);
      }

      @Override
      public SoundEventRegistryEntry.Builder location(Key location) {
         super.location = PaperAdventure.asVanilla(Checks.asArgument(location, "location"));
         return this;
      }

      @Override
      public SoundEventRegistryEntry.Builder fixedRange(@Nullable Float fixedRange) {
         super.fixedRange = fixedRange;
         return this;
      }

      public SoundEvent build() {
         return new SoundEvent(Checks.asConfigured(super.location, "location"), Optional.ofNullable(super.fixedRange));
      }
   }
}
