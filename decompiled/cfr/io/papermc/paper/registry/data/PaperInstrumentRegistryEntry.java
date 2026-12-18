/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.data;

import io.papermc.paper.registry.PaperRegistries;
import io.papermc.paper.registry.PaperRegistryBuilder;
import io.papermc.paper.registry.RegistryBuilderFactory;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.data.InstrumentRegistryEntry;
import io.papermc.paper.registry.data.PaperSoundEventRegistryEntry;
import io.papermc.paper.registry.data.SoundEventRegistryEntry;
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

public class PaperInstrumentRegistryEntry
implements InstrumentRegistryEntry {
    protected final Conversions conversions;
    protected @Nullable Holder<SoundEvent> soundEvent;
    protected @Nullable Float useDuration;
    protected @Nullable Float range;
    protected @Nullable Component description;
    private static transient /* synthetic */ String ILydpVbArh = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public PaperInstrumentRegistryEntry(Conversions conversions, @Nullable Instrument internal) {
        this.conversions = conversions;
        if (internal == null) {
            return;
        }
        this.soundEvent = internal.soundEvent();
        this.useDuration = Float.valueOf(internal.useDuration());
        this.range = Float.valueOf(internal.range());
        this.description = internal.description();
    }

    @Override
    public RegistryHolder<Sound, SoundEventRegistryEntry> soundEvent() {
        Holder<SoundEvent> current = Checks.asConfigured(this.soundEvent, "soundEvent");
        return PaperRegistryHolders.create(current, e -> new PaperSoundEventRegistryEntry(this.conversions, (SoundEvent)e));
    }

    @Override
    public @Positive float duration() {
        return Checks.asConfigured(this.useDuration, "useDuration").floatValue();
    }

    @Override
    public @Positive float range() {
        return Checks.asConfigured(this.range, "range").floatValue();
    }

    @Override
    public net.kyori.adventure.text.Component description() {
        return this.conversions.asAdventure(Checks.asConfigured(this.description, "description"));
    }

    public static final class PaperBuilder
    extends PaperInstrumentRegistryEntry
    implements InstrumentRegistryEntry.Builder,
    PaperRegistryBuilder<Instrument, MusicInstrument> {
        private static transient /* synthetic */ String vjcFxlVGGu = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public PaperBuilder(Conversions conversions, @Nullable Instrument internal) {
            super(conversions, internal);
        }

        @Override
        public InstrumentRegistryEntry.Builder soundEvent(TypedKey<Sound> soundEvent) {
            this.soundEvent = this.conversions.getReferenceHolder(PaperRegistries.toNms(Checks.asArgument(soundEvent, "soundEvent")));
            return this;
        }

        @Override
        public InstrumentRegistryEntry.Builder soundEvent(Consumer<RegistryBuilderFactory<Sound, ? extends SoundEventRegistryEntry.Builder>> soundEvent) {
            this.soundEvent = this.conversions.createHolderFromBuilder(RegistryKey.SOUND_EVENT, Checks.asArgument(soundEvent, "soundEvent"));
            return this;
        }

        @Override
        public InstrumentRegistryEntry.Builder soundEvent(RegistryHolder<Sound, SoundEventRegistryEntry> soundEvent) {
            this.soundEvent = PaperRegistryHolders.convert(soundEvent, this.conversions);
            return this;
        }

        @Override
        public InstrumentRegistryEntry.Builder duration(@Positive float duration) {
            this.useDuration = Float.valueOf(Checks.asArgumentMinExclusive(duration, "useDuration", 0.0f));
            return this;
        }

        @Override
        public InstrumentRegistryEntry.Builder range(@Positive float range) {
            this.range = Float.valueOf(Checks.asArgumentMinExclusive(range, "range", 0.0f));
            return this;
        }

        @Override
        public InstrumentRegistryEntry.Builder description(net.kyori.adventure.text.Component description) {
            this.description = this.conversions.asVanilla(Checks.asArgument(description, "description"));
            return this;
        }

        @Override
        public Instrument build() {
            return new Instrument(Checks.asConfigured(this.soundEvent, "soundEvent"), this.duration(), this.range(), Checks.asConfigured(this.description, "description"));
        }
    }
}

