// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data;

import io.papermc.paper.registry.PaperRegistryBuilder;
import io.papermc.paper.registry.data.util.Checks;
import net.minecraft.world.level.gameevent.GameEvent;
import io.papermc.paper.registry.data.util.Conversions;
import java.util.OptionalInt;

public class PaperGameEventRegistryEntry implements GameEventRegistryEntry
{
    protected OptionalInt range;
    
    public PaperGameEventRegistryEntry(final Conversions ignoredConversions, final GameEvent internal) {
        this.range = OptionalInt.empty();
        if (internal == null) {
            return;
        }
        this.range = OptionalInt.of(internal.notificationRadius());
    }
    
    @Override
    public int range() {
        return Checks.asConfigured(this.range, "range");
    }
    
    public static final class PaperBuilder extends PaperGameEventRegistryEntry implements Builder, PaperRegistryBuilder<GameEvent, org.bukkit.GameEvent>
    {
        public PaperBuilder(final Conversions conversions, final GameEvent internal) {
            super(conversions, internal);
        }
        
        @Override
        public Builder range(final int range) {
            super.range = OptionalInt.of(Checks.asArgumentMin(range, "range", 0));
            return this;
        }
        
        @Override
        public GameEvent build() {
            return new GameEvent(this.range());
        }
    }
}
