// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core;

import net.minecraft.resources.RegistryFixedCodec;
import net.minecraft.resources.HolderSetCodec;
import net.minecraft.resources.RegistryFileCodec;
import com.mojang.serialization.Codec;
import net.minecraft.resources.ResourceKey;

public class RegistryCodecs
{
    public static <E> Codec<HolderSet<E>> homogeneousList(final ResourceKey<? extends Registry<E>> registryKey, final Codec<E> elementCodec) {
        return homogeneousList(registryKey, elementCodec, false);
    }
    
    public static <E> Codec<HolderSet<E>> homogeneousList(final ResourceKey<? extends Registry<E>> registryKey, final Codec<E> elementCodec, final boolean disallowInline) {
        return HolderSetCodec.create(registryKey, (Codec<Holder<E>>)RegistryFileCodec.create(registryKey, elementCodec), disallowInline);
    }
    
    public static <E> Codec<HolderSet<E>> homogeneousList(final ResourceKey<? extends Registry<E>> registryKey) {
        return homogeneousList(registryKey, false);
    }
    
    public static <E> Codec<HolderSet<E>> homogeneousList(final ResourceKey<? extends Registry<E>> registryKey, final boolean disallowInline) {
        return HolderSetCodec.create(registryKey, (Codec<Holder<E>>)RegistryFixedCodec.create((ResourceKey<? extends Registry<Object>>)registryKey), disallowInline);
    }
}
