package io.papermc.paper.registry.data;

import io.papermc.paper.registry.PaperRegistries;
import io.papermc.paper.registry.PaperRegistryBuilder;
import io.papermc.paper.registry.RegistryBuilderFactory;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.data.util.Checks;
import io.papermc.paper.registry.data.util.Conversions;
import io.papermc.paper.registry.holder.PaperRegistryHolders;
import io.papermc.paper.registry.holder.RegistryHolder;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.Instrument;
import org.bukkit.MusicInstrument;
import org.bukkit.Sound;
import org.checkerframework.checker.index.qual.Positive;
import org.jspecify.annotations.Nullable;

public class PaperInstrumentRegistryEntry implements InstrumentRegistryEntry {
   protected final Conversions conversions;
   protected @Nullable Holder<SoundEvent> soundEvent;
   protected @Nullable Float useDuration;
   protected @Nullable Float range;
   protected @Nullable Component description;

   public PaperInstrumentRegistryEntry(Conversions conversions, @Nullable Instrument internal) {
      this.conversions = conversions;
      if (internal != null) {
         this.soundEvent = internal.soundEvent();
         this.useDuration = internal.useDuration();
         this.range = internal.range();
         this.description = internal.description();
      }
   }

   @Override
   public RegistryHolder<Sound, SoundEventRegistryEntry> soundEvent() {
      Holder<SoundEvent> current = Checks.asConfigured(this.soundEvent, "soundEvent");
      return PaperRegistryHolders.create(current, e -> new PaperSoundEventRegistryEntry(this.conversions, e));
   }

   @Override
   public @Positive float duration() {
      return Checks.asConfigured(this.useDuration, "useDuration");
   }

   @Override
   public @Positive float range() {
      return Checks.asConfigured(this.range, "range");
   }

   @Override
   public net.kyori.adventure.text.Component description() {
      return this.conversions.asAdventure(Checks.asConfigured(this.description, "description"));
   }

   public static final class PaperBuilder
      extends PaperInstrumentRegistryEntry
      implements InstrumentRegistryEntry.Builder,
      PaperRegistryBuilder<Instrument, MusicInstrument> {
      public PaperBuilder(Conversions conversions, @Nullable Instrument internal) {
         super(conversions, internal);
      }

      @Override
      public InstrumentRegistryEntry.Builder soundEvent(TypedKey<Sound> soundEvent) {
         super.soundEvent = super.conversions.getReferenceHolder(PaperRegistries.toNms(Checks.asArgument(soundEvent, "soundEvent")));
         return this;
      }

      @Override
      public InstrumentRegistryEntry.Builder soundEvent(Consumer<RegistryBuilderFactory<Sound, ? extends SoundEventRegistryEntry.Builder>> soundEvent) {
         super.soundEvent = super.conversions.createHolderFromBuilder(RegistryKey.SOUND_EVENT, Checks.asArgument(soundEvent, "soundEvent"));
         return this;
      }

      @Override
      public InstrumentRegistryEntry.Builder soundEvent(RegistryHolder<Sound, SoundEventRegistryEntry> soundEvent) {
         super.soundEvent = PaperRegistryHolders.convert(soundEvent, super.conversions);
         return this;
      }

      @Override
      public InstrumentRegistryEntry.Builder duration(@Positive float duration) {
         super.useDuration = Checks.asArgumentMinExclusive(duration, "useDuration", 0.0F);
         return this;
      }

      @Override
      public InstrumentRegistryEntry.Builder range(@Positive float range) {
         super.range = Checks.asArgumentMinExclusive(range, "range", 0.0F);
         return this;
      }

      @Override
      public InstrumentRegistryEntry.Builder description(net.kyori.adventure.text.Component description) {
         super.description = super.conversions.asVanilla(Checks.asArgument(description, "description"));
         return this;
      }

      public Instrument build() {
         return new Instrument(
            Checks.asConfigured(super.soundEvent, "soundEvent"), this.duration(), this.range(), Checks.asConfigured(super.description, "description")
         );
      }
   }
}
