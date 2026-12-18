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
import io.papermc.paper.registry.PaperRegistryBuilder;
import io.papermc.paper.registry.holder.PaperRegistryHolders;
import io.papermc.paper.registry.data.util.Checks;
import org.bukkit.Sound;
import io.papermc.paper.registry.holder.RegistryHolder;
import net.minecraft.world.item.JukeboxSong;
import java.util.OptionalInt;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.Holder;
import io.papermc.paper.registry.data.util.Conversions;

public class PaperJukeboxSongRegistryEntry implements JukeboxSongRegistryEntry
{
    protected final Conversions conversions;
    protected Holder<SoundEvent> soundEvent;
    protected Component description;
    protected Float lengthInSeconds;
    protected OptionalInt comparatorOutput;
    
    public PaperJukeboxSongRegistryEntry(final Conversions conversions, final JukeboxSong internal) {
        this.comparatorOutput = OptionalInt.empty();
        this.conversions = conversions;
        if (internal == null) {
            return;
        }
        this.soundEvent = internal.soundEvent();
        this.description = internal.description();
        this.lengthInSeconds = internal.lengthInSeconds();
        this.comparatorOutput = OptionalInt.of(internal.comparatorOutput());
    }
    
    @Override
    public RegistryHolder<Sound, SoundEventRegistryEntry> soundEvent() {
        final Holder<SoundEvent> current = Checks.asConfigured(this.soundEvent, "soundEvent");
        return (RegistryHolder<Sound, SoundEventRegistryEntry>)PaperRegistryHolders.create(current, e -> new PaperSoundEventRegistryEntry(this.conversions, e));
    }
    
    @Override
    public net.kyori.adventure.text.Component description() {
        return this.conversions.asAdventure(Checks.asConfigured(this.description, "description"));
    }
    
    @Override
    public float lengthInSeconds() {
        return Checks.asConfigured(this.lengthInSeconds, "lengthInSeconds");
    }
    
    @Override
    public int comparatorOutput() {
        return Checks.asConfigured(this.comparatorOutput, "comparatorOutput");
    }
    
    public static final class PaperBuilder extends PaperJukeboxSongRegistryEntry implements Builder, PaperRegistryBuilder<JukeboxSong, org.bukkit.JukeboxSong>
    {
        public PaperBuilder(final Conversions conversions, final JukeboxSong internal) {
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
        public Builder description(final net.kyori.adventure.text.Component description) {
            super.description = super.conversions.asVanilla(Checks.asArgument(description, "description"));
            return this;
        }
        
        @Override
        public Builder lengthInSeconds(final float lengthInSeconds) {
            super.lengthInSeconds = Checks.asArgumentMinExclusive(lengthInSeconds, "lengthInSeconds", 0.0f);
            return this;
        }
        
        @Override
        public Builder comparatorOutput(final int comparatorOutput) {
            super.comparatorOutput = OptionalInt.of(Checks.asArgumentRange(comparatorOutput, "comparatorOutput", 0, 15));
            return this;
        }
        
        @Override
        public JukeboxSong build() {
            return new JukeboxSong(Checks.asConfigured(super.soundEvent, "soundEvent"), Checks.asConfigured(super.description, "description"), this.lengthInSeconds(), this.comparatorOutput());
        }
    }
}
