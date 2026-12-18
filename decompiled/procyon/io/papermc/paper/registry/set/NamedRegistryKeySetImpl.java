// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.set;

import org.bukkit.NamespacedKey;
import io.papermc.paper.registry.RegistryAccess;
import java.util.Set;
import org.bukkit.Registry;
import com.google.common.collect.Iterables;
import io.papermc.paper.registry.RegistryKey;
import java.util.Iterator;
import net.kyori.adventure.key.Key;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;
import net.minecraft.core.Holder;
import com.google.common.collect.ImmutableList;
import io.papermc.paper.registry.TypedKey;
import java.util.Collection;
import io.papermc.paper.registry.PaperRegistries;
import net.minecraft.core.HolderSet;
import io.papermc.paper.registry.tag.TagKey;
import io.papermc.paper.registry.tag.Tag;
import org.bukkit.Keyed;

record NamedRegistryKeySetImpl<T extends Keyed, M>(TagKey<T> tagKey, HolderSet.Named<M> namedSet) implements Tag<T>, org.bukkit.Tag<T> {
    public NamedRegistryKeySetImpl(final HolderSet.Named<M> namedSet) {
        this(PaperRegistries.fromNms(namedSet.key()), namedSet);
    }
    
    @Override
    public Collection<TypedKey<T>> values() {
        final ImmutableList.Builder<TypedKey<T>> builder = ImmutableList.builder();
        for (final Holder<M> holder : this.namedSet) {
            builder.add(TypedKey.create(this.tagKey.registryKey(), CraftNamespacedKey.fromMinecraft(((Holder.Reference)holder).key().identifier())));
        }
        return builder.build();
    }
    
    @Override
    public RegistryKey<T> registryKey() {
        return this.tagKey.registryKey();
    }
    
    @Override
    public boolean contains(final TypedKey<T> valueKey) {
        return Iterables.any(this.namedSet, h -> PaperRegistries.fromNms(((Holder.Reference)h).key()).equals(valueKey));
    }
    
    @Override
    public Collection<T> resolve(final Registry<T> registry) {
        final ImmutableList.Builder<T> builder = ImmutableList.builder();
        for (final Holder<M> holder : this.namedSet) {
            builder.add(registry.getOrThrow(CraftNamespacedKey.fromMinecraft(((Holder.Reference)holder).key().identifier())));
        }
        return builder.build();
    }
    
    @Override
    public boolean isTagged(final T item) {
        return this.getValues().contains(item);
    }
    
    @Override
    public Set<T> getValues() {
        return Set.copyOf((Collection<? extends T>)this.resolve((Registry<? extends E>)RegistryAccess.registryAccess().getRegistry(this.registryKey())));
    }
    
    @Override
    public NamespacedKey getKey() {
        final Key key = this.tagKey().key();
        return new NamespacedKey(key.namespace(), key.value());
    }
}
