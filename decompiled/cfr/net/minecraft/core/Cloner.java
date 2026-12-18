/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.core;

import com.mojang.serialization.Codec;
import com.mojang.serialization.JavaOps;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import org.jspecify.annotations.Nullable;

public class Cloner<T> {
    private final Codec<T> directCodec;
    private static transient /* synthetic */ String gHzIAQqvkZ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    Cloner(Codec<T> directCodec) {
        this.directCodec = directCodec;
    }

    public T clone(T object, HolderLookup.Provider lookupProvider1, HolderLookup.Provider lookupProvider2) {
        RegistryOps<Object> dynamicOps = lookupProvider1.createSerializationContext(JavaOps.INSTANCE);
        RegistryOps<Object> dynamicOps1 = lookupProvider2.createSerializationContext(JavaOps.INSTANCE);
        Object orThrow = this.directCodec.encodeStart(dynamicOps, object).getOrThrow(exception -> new IllegalStateException("Failed to encode: " + exception));
        return (T)this.directCodec.parse(dynamicOps1, orThrow).getOrThrow(exception -> new IllegalStateException("Failed to decode: " + exception));
    }

    public static class Factory {
        private final Map<ResourceKey<? extends Registry<?>>, Cloner<?>> codecs = new HashMap();
        private static transient /* synthetic */ String wZtWpQhSsh = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public <T> Factory addCodec(ResourceKey<? extends Registry<? extends T>> registryKey, Codec<T> codec) {
            this.codecs.put(registryKey, new Cloner<T>(codec));
            return this;
        }

        public <T> @Nullable Cloner<T> cloner(ResourceKey<? extends Registry<? extends T>> registryKey) {
            return this.codecs.get(registryKey);
        }
    }
}

