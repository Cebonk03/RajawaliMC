/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.set;

import io.papermc.paper.registry.PaperRegistries;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.set.NamedRegistryKeySetImpl;
import io.papermc.paper.registry.set.RegistryKeySet;
import io.papermc.paper.registry.set.RegistrySet;
import io.papermc.paper.registry.set.RegistryValueSet;
import io.papermc.paper.util.Holderable;
import java.util.ArrayList;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import org.bukkit.Keyed;
import org.bukkit.craftbukkit.CraftRegistry;

public final class PaperRegistrySets {
    private static transient /* synthetic */ String KYgOzZzUfE = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static <A extends Keyed, M> HolderSet<M> convertToNms(ResourceKey<? extends Registry<M>> resourceKey, RegistryOps.RegistryInfoLookup lookup, RegistryKeySet<A> registryKeySet) {
        if (registryKeySet instanceof NamedRegistryKeySetImpl) {
            return ((NamedRegistryKeySetImpl)registryKeySet).namedSet();
        }
        RegistryOps.RegistryInfo registryInfo = lookup.lookup(resourceKey).orElseThrow();
        return HolderSet.direct(key -> registryInfo.getter().getOrThrow(PaperRegistries.toNms(key)), registryKeySet.values());
    }

    public static <A extends Keyed, M> HolderSet<M> convertToNmsWithDirects(ResourceKey<? extends Registry<M>> resourceKey, RegistryOps.RegistryInfoLookup lookup, RegistrySet<A> registrySet) {
        if (registrySet instanceof NamedRegistryKeySetImpl) {
            return ((NamedRegistryKeySetImpl)registrySet).namedSet();
        }
        if (registrySet.isEmpty()) {
            return HolderSet.empty();
        }
        if (registrySet instanceof RegistryValueSet) {
            RegistryValueSet valueSet = (RegistryValueSet)registrySet;
            ArrayList directs = new ArrayList(valueSet.values().size());
            for (Keyed value : valueSet) {
                if (!(value instanceof Holderable)) {
                    throw new UnsupportedOperationException("Cannot convert a registry set containing non-holderable values");
                }
                Holderable holderable = (Holderable)((Object)value);
                directs.add(holderable.getHolder());
            }
            return HolderSet.direct(directs);
        }
        if (registrySet instanceof RegistryKeySet) {
            RegistryKeySet keySet = (RegistryKeySet)registrySet;
            RegistryOps.RegistryInfo registryInfo = lookup.lookup(resourceKey).orElseThrow();
            return HolderSet.direct(key -> registryInfo.getter().getOrThrow(PaperRegistries.toNms(key)), keySet.values());
        }
        throw new UnsupportedOperationException("Cannot convert a registry set of type " + registrySet.getClass().getName());
    }

    public static <A extends Keyed, M> RegistryKeySet<A> convertToApi(RegistryKey<A> registryKey, HolderSet<M> holders) {
        if (holders instanceof HolderSet.Named) {
            HolderSet.Named named = (HolderSet.Named)holders;
            return new NamedRegistryKeySetImpl(PaperRegistries.fromNms(named.key()), named);
        }
        ArrayList keys = new ArrayList();
        for (Holder holder : holders) {
            if (!(holder instanceof Holder.Reference)) {
                throw new UnsupportedOperationException("Cannot convert a holder set containing direct holders");
            }
            Holder.Reference reference = (Holder.Reference)holder;
            keys.add(PaperRegistries.fromNms(reference.key()));
        }
        return RegistrySet.keySet(registryKey, keys);
    }

    public static <A extends Keyed, M> RegistrySet<A> convertToApiWithDirects(RegistryKey<A> registryKey, HolderSet<M> holders) {
        if (holders instanceof HolderSet.Named) {
            HolderSet.Named named = (HolderSet.Named)holders;
            return new NamedRegistryKeySetImpl(PaperRegistries.fromNms(named.key()), named);
        }
        if (holders.size() == 0) {
            return RegistrySet.keySet(registryKey, new TypedKey[0]);
        }
        if (holders.get(0) instanceof Holder.Direct) {
            ArrayList directs = new ArrayList(holders.size());
            ResourceKey nmsRegistryKey = PaperRegistries.registryToNms(registryKey);
            for (Holder holder : holders) {
                directs.add(CraftRegistry.minecraftHolderToBukkit(holder, nmsRegistryKey));
            }
            return RegistrySet.valueSet(registryKey, directs);
        }
        ArrayList keys = new ArrayList(holders.size());
        for (Holder holder : holders) {
            keys.add(PaperRegistries.fromNms(((Holder.Reference)holder).key()));
        }
        return RegistrySet.keySet(registryKey, keys);
    }

    private PaperRegistrySets() {
    }
}

