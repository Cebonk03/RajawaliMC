// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.stats;

import java.util.Iterator;
import java.util.function.Function;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.codec.ByteBufCodecs;
import java.util.IdentityHashMap;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.chat.Component;
import java.util.Map;
import net.minecraft.core.Registry;

public class StatType<T> implements Iterable<Stat<T>>
{
    private final Registry<T> registry;
    private final Map<T, Stat<T>> map;
    private final Component displayName;
    private final StreamCodec<RegistryFriendlyByteBuf, Stat<T>> streamCodec;
    
    public StatType(final Registry<T> registry, final Component displayName) {
        this.map = new IdentityHashMap<T, Stat<T>>();
        this.registry = registry;
        this.displayName = displayName;
        this.streamCodec = ByteBufCodecs.registry((ResourceKey<? extends Registry<Object>>)registry.key()).map((Function<? super Object, ? extends Stat<T>>)this::get, (Function<? super Stat<T>, ?>)Stat::getValue);
    }
    
    public StreamCodec<RegistryFriendlyByteBuf, Stat<T>> streamCodec() {
        return this.streamCodec;
    }
    
    public boolean contains(final T value) {
        return this.map.containsKey(value);
    }
    
    public Stat<T> get(final T value, final StatFormatter formatter) {
        return this.map.computeIfAbsent(value, key -> new Stat((StatType<Object>)this, key, formatter));
    }
    
    public Registry<T> getRegistry() {
        return this.registry;
    }
    
    @Override
    public Iterator<Stat<T>> iterator() {
        return this.map.values().iterator();
    }
    
    public Stat<T> get(final T value) {
        return this.get(value, StatFormatter.DEFAULT);
    }
    
    public Component getDisplayName() {
        return this.displayName;
    }
}
