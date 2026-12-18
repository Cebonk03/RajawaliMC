// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data;

import io.papermc.paper.registry.PaperRegistryBuilderFactory;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.RegistryBuilderFactory;
import java.util.function.Consumer;
import io.papermc.paper.registry.PaperRegistries;
import io.papermc.paper.registry.TypedKey;
import org.bukkit.MusicInstrument;
import io.papermc.paper.registry.PaperRegistryBuilder;
import io.papermc.paper.registry.holder.PaperRegistryHolders;
import io.papermc.paper.registry.data.util.Checks;
import org.bukkit.Sound;
import io.papermc.paper.registry.holder.RegistryHolder;
import net.minecraft.world.item.Instrument;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.Holder;
import io.papermc.paper.registry.data.util.Conversions;

public class PaperInstrumentRegistryEntry implements InstrumentRegistryEntry
{
    protected final Conversions conversions;
    protected Holder<SoundEvent> soundEvent;
    protected Float useDuration;
    protected Float range;
    protected Component description;
    
    public PaperInstrumentRegistryEntry(final Conversions conversions, final Instrument internal) {
        this.conversions = conversions;
        if (internal == null) {
            return;
        }
        this.soundEvent = internal.soundEvent();
        this.useDuration = internal.useDuration();
        this.range = internal.range();
        this.description = internal.description();
    }
    
    @Override
    public RegistryHolder<Sound, SoundEventRegistryEntry> soundEvent() {
        final Holder<SoundEvent> current = Checks.asConfigured(this.soundEvent, "soundEvent");
        return (RegistryHolder<Sound, SoundEventRegistryEntry>)PaperRegistryHolders.create(current, e -> new PaperSoundEventRegistryEntry(this.conversions, e));
    }
    
    @Override
    public float duration() {
        return Checks.asConfigured(this.useDuration, "useDuration");
    }
    
    @Override
    public float range() {
        return Checks.asConfigured(this.range, "range");
    }
    
    @Override
    public net.kyori.adventure.text.Component description() {
        return this.conversions.asAdventure(Checks.asConfigured(this.description, "description"));
    }
    
    public static final class PaperBuilder extends PaperInstrumentRegistryEntry implements Builder, PaperRegistryBuilder<Instrument, MusicInstrument>
    {
        public PaperBuilder(final Conversions conversions, final Instrument internal) {
            super(conversions, internal);
        }
        
        @Override
        public Builder soundEvent(final TypedKey<Sound> soundEvent) {
            super.soundEvent = super.conversions.getReferenceHolder(PaperRegistries.toNms((TypedKey<Object>)Checks.asArgument((TypedKey<T>)soundEvent, "soundEvent")));
            return this;
        }
        
        @Override
        public Builder soundEvent(final Consumer<RegistryBuilderFactory<Sound, ? extends SoundEventRegistryEntry.Builder>> soundEvent) {
            super.soundEvent = super.conversions.createHolderFromBuilder(RegistryKey.SOUND_EVENT, (Consumer<? super PaperRegistryBuilderFactory<SoundEvent, Sound, PaperRegistryBuilder>>)Checks.asArgument((Consumer<? super PaperRegistryBuilderFactory<M, A, B>>)soundEvent, "soundEvent"));
            return this;
        }
        
        @Override
        public Builder soundEvent(final RegistryHolder<Sound, SoundEventRegistryEntry> soundEvent) {
            super.soundEvent = PaperRegistryHolders.convert(soundEvent, super.conversions);
            return this;
        }
        
        @Override
        public Builder duration(final float duration) {
            super.useDuration = Checks.asArgumentMinExclusive(duration, "useDuration", 0.0f);
            return this;
        }
        
        @Override
        public Builder range(final float range) {
            super.range = Checks.asArgumentMinExclusive(range, "range", 0.0f);
            return this;
        }
        
        @Override
        public Builder description(final net.kyori.adventure.text.Component description) {
            super.description = super.conversions.asVanilla(Checks.asArgument(description, "description"));
            return this;
        }
        
        @Override
        public Instrument build() {
            return new Instrument(Checks.asConfigured(super.soundEvent, "soundEvent"), this.duration(), this.range(), Checks.asConfigured(super.description, "description"));
        }
    }
}
