// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.configuration.type.fallback;

import org.spongepowered.configurate.serialize.SerializationException;
import org.apache.commons.lang3.math.NumberUtils;
import java.util.OptionalInt;
import java.util.Objects;
import java.util.Set;
import java.util.Iterator;
import com.google.common.base.Preconditions;
import java.util.Map;
import net.minecraft.server.MinecraftServer;
import java.util.function.Supplier;
import org.spigotmc.SpigotWorldConfig;

public abstract sealed class FallbackValue permits Int
{
    private static final String DEFAULT_VALUE = "default";
    static final ContextKey<SpigotWorldConfig> SPIGOT_WORLD_CONFIG;
    static final ContextKey<Supplier<MinecraftServer>> MINECRAFT_SERVER;
    private final Map<ContextKey<?>, Object> contextMap;
    
    protected FallbackValue(final Map<ContextKey<?>, Object> contextMap) {
        for (ContextKey<?> contextKey : this.required()) {
            Preconditions.checkArgument(contextMap.containsKey(contextKey), String.valueOf(contextMap) + " is missing " + String.valueOf(contextKey));
        }
        this.contextMap = contextMap;
    }
    
    protected abstract String serialize();
    
    protected abstract Set<ContextKey<?>> required();
    
    protected <T> T get(final ContextKey<T> contextKey) {
        return Objects.requireNonNull((T)this.contextMap.get(contextKey), "Missing " + String.valueOf(contextKey));
    }
    
    static {
        SPIGOT_WORLD_CONFIG = new ContextKey<SpigotWorldConfig>("SpigotWorldConfig");
        MINECRAFT_SERVER = new ContextKey<Supplier<MinecraftServer>>("MinecraftServer");
    }
    
    public abstract static non-sealed class Int extends FallbackValue
    {
        private final OptionalInt value;
        
        Int(final Map<ContextKey<?>, Object> contextMap, final OptionalInt value) {
            super(contextMap);
            if (value.isEmpty()) {
                this.value = value;
            }
            else {
                this.value = this.process(value.getAsInt());
            }
        }
        
        public int value() {
            return this.value.orElseGet(this::fallback);
        }
        
        @Override
        protected final String serialize() {
            return this.value.isPresent() ? String.valueOf(this.value.getAsInt()) : "default";
        }
        
        protected OptionalInt process(final int value) {
            return OptionalInt.of(value);
        }
        
        protected abstract int fallback();
        
        protected static OptionalInt fromObject(final Object obj) throws SerializationException {
            if (obj instanceof final OptionalInt optionalInt) {
                return optionalInt;
            }
            if (obj instanceof final String string) {
                if ("default".equalsIgnoreCase(string)) {
                    return OptionalInt.empty();
                }
                if (NumberUtils.isParsable(string)) {
                    return OptionalInt.of(Integer.parseInt(string));
                }
            }
            else if (obj instanceof final Integer num) {
                return OptionalInt.of(num);
            }
            throw new SerializationException(String.valueOf(obj) + " is not a integer or 'default'");
        }
    }
    
    static class ContextKey<T>
    {
        private final String name;
        
        ContextKey(final String name) {
            this.name = name;
        }
        
        @Override
        public String toString() {
            return this.name;
        }
        
        Map<ContextKey<?>, Object> singleton(final T value) {
            return (Map<ContextKey<?>, Object>)Map.of(this, value);
        }
    }
}
