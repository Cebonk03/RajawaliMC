// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data;

import java.util.Optional;
import org.bukkit.Sound;
import io.papermc.paper.registry.PaperRegistryBuilder;
import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.registry.data.util.Checks;
import net.kyori.adventure.key.Key;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.resources.Identifier;
import io.papermc.paper.registry.data.util.Conversions;

public class PaperSoundEventRegistryEntry implements SoundEventRegistryEntry
{
    protected final Conversions conversions;
    protected Identifier location;
    protected Float fixedRange;
    
    public PaperSoundEventRegistryEntry(final Conversions conversions, final SoundEvent soundEvent) {
        this.conversions = conversions;
        if (soundEvent == null) {
            return;
        }
        this.location = soundEvent.location();
        this.fixedRange = soundEvent.fixedRange().orElse(null);
    }
    
    @Override
    public Key location() {
        return PaperAdventure.asAdventure(Checks.asConfigured(this.location, "location"));
    }
    
    @Override
    public Float fixedRange() {
        return this.fixedRange;
    }
    
    public static final class PaperBuilder extends PaperSoundEventRegistryEntry implements Builder, PaperRegistryBuilder<SoundEvent, Sound>
    {
        public PaperBuilder(final Conversions conversions, final SoundEvent soundEvent) {
            super(conversions, soundEvent);
        }
        
        @Override
        public Builder location(final Key location) {
            super.location = PaperAdventure.asVanilla(Checks.asArgument(location, "location"));
            return this;
        }
        
        @Override
        public Builder fixedRange(final Float fixedRange) {
            super.fixedRange = fixedRange;
            return this;
        }
        
        @Override
        public SoundEvent build() {
            return new SoundEvent(Checks.asConfigured(super.location, "location"), Optional.ofNullable(super.fixedRange));
        }
    }
}
