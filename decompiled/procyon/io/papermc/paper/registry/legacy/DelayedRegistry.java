// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.legacy;

import java.util.Collection;
import io.papermc.paper.registry.tag.Tag;
import io.papermc.paper.registry.tag.TagKey;
import java.util.stream.Stream;
import java.util.Iterator;
import org.bukkit.NamespacedKey;
import java.util.function.Supplier;
import org.bukkit.Registry;
import org.bukkit.Keyed;

public final class DelayedRegistry<T extends Keyed, R extends Registry<T>> implements Registry<T>
{
    private Supplier<? extends R> delegate;
    
    public void load(final Supplier<? extends R> registry) {
        if (this.delegate != null) {
            throw new IllegalStateException("Registry already loaded!");
        }
        this.delegate = registry;
    }
    
    public Registry<T> delegate() {
        if (this.delegate == null) {
            throw new IllegalStateException("You are trying to access this registry too early!");
        }
        return (Registry)this.delegate.get();
    }
    
    @Override
    public T get(final NamespacedKey key) {
        return this.delegate().get(key);
    }
    
    @Override
    public Iterator<T> iterator() {
        return this.delegate().iterator();
    }
    
    @Override
    public Stream<T> stream() {
        return this.delegate().stream();
    }
    
    @Override
    public Stream<NamespacedKey> keyStream() {
        return this.delegate().keyStream();
    }
    
    @Override
    public int size() {
        return this.delegate().size();
    }
    
    @Override
    public NamespacedKey getKey(final T value) {
        return this.delegate().getKey(value);
    }
    
    @Override
    public boolean hasTag(final TagKey<T> key) {
        return this.delegate().hasTag(key);
    }
    
    @Override
    public Tag<T> getTag(final TagKey<T> key) {
        return this.delegate().getTag(key);
    }
    
    @Override
    public Collection<Tag<T>> getTags() {
        return this.delegate().getTags();
    }
}
