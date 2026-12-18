// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.configuration.type.fallback;

import java.util.HashMap;
import net.minecraft.server.MinecraftServer;
import java.util.function.Supplier;
import org.spigotmc.SpigotWorldConfig;
import java.util.function.Predicate;
import org.spongepowered.configurate.serialize.SerializationException;
import io.leangen.geantyref.GenericTypeReflector;
import java.lang.reflect.Type;
import java.util.Map;
import org.spongepowered.configurate.serialize.ScalarSerializer;

public class FallbackValueSerializer extends ScalarSerializer<FallbackValue>
{
    private static final Map<Class<?>, FallbackCreator<?>> REGISTRY;
    private final Map<FallbackValue.ContextKey<?>, Object> contextMap;
    
    FallbackValueSerializer(final Map<FallbackValue.ContextKey<?>, Object> contextMap) {
        super((Class)FallbackValue.class);
        this.contextMap = contextMap;
    }
    
    public FallbackValue deserialize(final Type type, final Object obj) throws SerializationException {
        final FallbackCreator<?> creator = FallbackValueSerializer.REGISTRY.get(GenericTypeReflector.erase(type));
        if (creator == null) {
            throw new SerializationException(String.valueOf(type) + " does not have a FallbackCreator registered");
        }
        return (FallbackValue)creator.create(this.contextMap, obj);
    }
    
    protected Object serialize(final FallbackValue item, final Predicate<Class<?>> typeSupported) {
        return item.serialize();
    }
    
    public static FallbackValueSerializer create(final SpigotWorldConfig config, final Supplier<MinecraftServer> server) {
        return new FallbackValueSerializer((Map<FallbackValue.ContextKey<?>, Object>)Map.of(FallbackValue.SPIGOT_WORLD_CONFIG, config, (FallbackValue.ContextKey<SpigotWorldConfig>)FallbackValue.MINECRAFT_SERVER, server));
    }
    
    static {
        (REGISTRY = new HashMap<Class<?>, FallbackCreator<?>>()).put(ArrowDespawnRate.class, ArrowDespawnRate::new);
        FallbackValueSerializer.REGISTRY.put(AutosavePeriod.class, AutosavePeriod::new);
    }
    
    @FunctionalInterface
    private interface FallbackCreator<T extends FallbackValue>
    {
        T create(final Map<FallbackValue.ContextKey<?>, Object> p0, final Object p1) throws SerializationException;
    }
}
