// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.set;

import org.bukkit.craftbukkit.CraftRegistry;
import io.papermc.paper.registry.RegistryKey;
import java.util.Iterator;
import java.util.List;
import io.papermc.paper.util.Holderable;
import net.minecraft.core.Holder;
import java.util.ArrayList;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.PaperRegistries;
import net.minecraft.core.HolderSet;
import org.bukkit.Keyed;
import net.minecraft.resources.RegistryOps;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

public final class PaperRegistrySets
{
    public static <A extends Keyed, M> HolderSet<M> convertToNms(final ResourceKey<? extends Registry<M>> resourceKey, final RegistryOps.RegistryInfoLookup lookup, final RegistryKeySet<A> registryKeySet) {
        if (registryKeySet instanceof final NamedRegistryKeySetImpl namedRegistryKeySetImpl) {
            return namedRegistryKeySetImpl.namedSet();
        }
        final RegistryOps.RegistryInfo<M> registryInfo = (RegistryOps.RegistryInfo<M>)lookup.lookup((ResourceKey<? extends Registry<?>>)resourceKey).orElseThrow();
        return (HolderSet<M>)HolderSet.direct(key -> registryInfo.getter().getOrThrow(PaperRegistries.toNms((TypedKey<Object>)key)), registryKeySet.values());
    }
    
    public static <A extends Keyed, M> HolderSet<M> convertToNmsWithDirects(final ResourceKey<? extends Registry<M>> resourceKey, final RegistryOps.RegistryInfoLookup lookup, final RegistrySet<A> registrySet) {
        if (registrySet instanceof final NamedRegistryKeySetImpl namedRegistryKeySetImpl) {
            return namedRegistryKeySetImpl.namedSet();
        }
        if (registrySet.isEmpty()) {
            return HolderSet.empty();
        }
        if (registrySet instanceof final RegistryValueSet set) {
            final RegistryValueSet<A> valueSet = set;
            final List<Holder<M>> directs = new ArrayList<Holder<M>>(valueSet.values().size());
            for (final A value : valueSet) {
                if (!(value instanceof Holderable)) {
                    throw new UnsupportedOperationException("Cannot convert a registry set containing non-holderable values");
                }
                final Holderable<?> holderable = (Holderable<?>)value;
                directs.add((Holder<M>)holderable.getHolder());
            }
            return (HolderSet<M>)HolderSet.direct((List<? extends Holder<Object>>)directs);
        }
        if (registrySet instanceof final RegistryKeySet set2) {
            final RegistryKeySet<A> keySet = set2;
            final RegistryOps.RegistryInfo<M> registryInfo = (RegistryOps.RegistryInfo<M>)lookup.lookup((ResourceKey<? extends Registry<?>>)resourceKey).orElseThrow();
            return (HolderSet<M>)HolderSet.direct(key -> registryInfo.getter().getOrThrow(PaperRegistries.toNms((TypedKey<Object>)key)), keySet.values());
        }
        throw new UnsupportedOperationException("Cannot convert a registry set of type " + registrySet.getClass().getName());
    }
    
    public static <A extends Keyed, M> RegistryKeySet<A> convertToApi(final RegistryKey<A> registryKey, final HolderSet<M> holders) {
        if (holders instanceof final HolderSet.Named named2) {
            final HolderSet.Named<M> named = named2;
            return new NamedRegistryKeySetImpl<A, Object>(PaperRegistries.fromNms(named.key()), named);
        }
        final List<TypedKey<A>> keys = new ArrayList<TypedKey<A>>();
        for (final Holder<M> holder : holders) {
            if (!(holder instanceof Holder.Reference)) {
                throw new UnsupportedOperationException("Cannot convert a holder set containing direct holders");
            }
            final Holder.Reference<M> reference = (Holder.Reference)holder;
            keys.add(PaperRegistries.fromNms(reference.key()));
        }
        return RegistrySet.keySet(registryKey, keys);
    }
    
    public static <A extends Keyed, M> RegistrySet<A> convertToApiWithDirects(final RegistryKey<A> registryKey, final HolderSet<M> holders) {
        if (holders instanceof final HolderSet.Named named2) {
            final HolderSet.Named<M> named = named2;
            return new NamedRegistryKeySetImpl<A, Object>(PaperRegistries.fromNms(named.key()), named);
        }
        if (holders.size() == 0) {
            return RegistrySet.keySet(registryKey, (TypedKey<A>[])new TypedKey[0]);
        }
        if (holders.get(0) instanceof Holder.Direct) {
            final List<A> directs = new ArrayList<A>(holders.size());
            final ResourceKey<? extends Registry<M>> nmsRegistryKey = (ResourceKey<? extends Registry<M>>)PaperRegistries.registryToNms(registryKey);
            for (final Holder<M> holder : holders) {
                directs.add(CraftRegistry.minecraftHolderToBukkit(holder, nmsRegistryKey));
            }
            return RegistrySet.valueSet(registryKey, (Iterable<? extends A>)directs);
        }
        final List<TypedKey<A>> keys = new ArrayList<TypedKey<A>>(holders.size());
        for (final Holder<M> holder2 : holders) {
            keys.add(PaperRegistries.fromNms(((Holder.Reference)holder2).key()));
        }
        return RegistrySet.keySet(registryKey, keys);
    }
    
    private PaperRegistrySets() {
    }
}
