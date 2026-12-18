// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.configuration.type.fallback;

import org.spigotmc.SpigotWorldConfig;
import java.util.Set;
import java.util.OptionalInt;
import org.spongepowered.configurate.serialize.SerializationException;
import java.util.Map;

public class ArrowDespawnRate extends Int
{
    ArrowDespawnRate(final Map<ContextKey<?>, Object> context, final Object value) throws SerializationException {
        super(context, Int.fromObject(value));
    }
    
    private ArrowDespawnRate(final Map<ContextKey<?>, Object> context) {
        super(context, OptionalInt.empty());
    }
    
    @Override
    protected OptionalInt process(final int value) {
        return Util.negToDef(value);
    }
    
    public Set<ContextKey<?>> required() {
        return (Set<ContextKey<?>>)Set.of(FallbackValue.SPIGOT_WORLD_CONFIG);
    }
    
    @Override
    protected int fallback() {
        return this.get(FallbackValue.SPIGOT_WORLD_CONFIG).arrowDespawnRate;
    }
    
    public static ArrowDespawnRate def(final SpigotWorldConfig spigotConfig) {
        return new ArrowDespawnRate(FallbackValue.SPIGOT_WORLD_CONFIG.singleton(spigotConfig));
    }
}
