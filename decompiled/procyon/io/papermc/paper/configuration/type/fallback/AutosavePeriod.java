// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.configuration.type.fallback;

import java.util.function.Supplier;
import net.minecraft.server.MinecraftServer;
import java.util.Set;
import java.util.OptionalInt;
import org.spongepowered.configurate.serialize.SerializationException;
import java.util.Map;

public class AutosavePeriod extends Int
{
    AutosavePeriod(final Map<ContextKey<?>, Object> contextMap, final Object value) throws SerializationException {
        super(contextMap, Int.fromObject(value));
    }
    
    private AutosavePeriod(final Map<ContextKey<?>, Object> contextMap) {
        super(contextMap, OptionalInt.empty());
    }
    
    @Override
    protected OptionalInt process(final int value) {
        return Util.negToDef(value);
    }
    
    @Override
    protected Set<ContextKey<?>> required() {
        return (Set<ContextKey<?>>)Set.of(FallbackValue.MINECRAFT_SERVER);
    }
    
    @Override
    protected int fallback() {
        return this.get(FallbackValue.MINECRAFT_SERVER).get().autosavePeriod;
    }
    
    public static AutosavePeriod def() {
        return new AutosavePeriod(FallbackValue.MINECRAFT_SERVER.singleton(MinecraftServer::getServer));
    }
}
