// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.configuration;

import java.util.Iterator;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.Objects;
import net.minecraft.core.Holder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.tags.TagKey;
import net.minecraft.resources.Identifier;
import org.bukkit.craftbukkit.CraftRegistry;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.HolderSet;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.Map;

public final class ConfigSerializationUtil
{
    public static String getString(final Map<?, ?> map, final String key, final boolean nullable) {
        return getObject(String.class, map, key, nullable);
    }
    
    public static UUID getUuid(final Map<?, ?> map, final String key, final boolean nullable) {
        final String uuidString = getString(map, key, nullable);
        if (uuidString == null) {
            return null;
        }
        return UUID.fromString(uuidString);
    }
    
    public static <T> T getObject(final Class<T> clazz, final Map<?, ?> map, final String key, final boolean nullable) {
        final Object object = map.get(key);
        if (clazz.isInstance(object)) {
            return clazz.cast(object);
        }
        if (object != null) {
            throw new IllegalArgumentException(key + "(" + String.valueOf(object) + ") is not a valid " + String.valueOf(clazz));
        }
        if (!nullable) {
            throw new NoSuchElementException(String.valueOf(map) + " does not contain " + key);
        }
        return null;
    }
    
    public static void setHolderSet(final Map<String, Object> result, final String key, final HolderSet<?> holders) {
        holders.unwrap().ifLeft(tag -> result.put(key, "#" + tag.location().toString())).ifRight(list -> result.put(key, list.stream().map(entry -> ((ResourceKey)entry.unwrapKey().orElseThrow()).identifier().toString()).toList()));
    }
    
    public static <T> HolderSet<T> getHolderSet(final Object from, final ResourceKey<Registry<T>> registryKey) {
        final Registry<T> registry = CraftRegistry.getMinecraftRegistry((ResourceKey<? extends Registry<T>>)registryKey);
        if (from instanceof String parseString) {
            if (parseString.startsWith("#")) {
                parseString = parseString.substring(1);
                final Identifier key = Identifier.tryParse(parseString);
                if (key != null) {
                    final Optional<HolderSet.Named<T>> tag = registry.get(TagKey.create((ResourceKey<? extends Registry<T>>)registryKey, key));
                    if (tag.isPresent()) {
                        return tag.get();
                    }
                }
                return HolderSet.empty();
            }
        }
        if (from instanceof List) {
            final List<?> parseList = (List<?>)from;
            final List<Holder.Reference<T>> holderList = new ArrayList<Holder.Reference<T>>(parseList.size());
            for (final Object entry : parseList) {
                final Identifier key2 = Identifier.tryParse(entry.toString());
                if (key2 == null) {
                    continue;
                }
                final Optional<Holder.Reference<T>> value = registry.get(key2);
                final List<Holder.Reference<T>> obj = holderList;
                Objects.requireNonNull(obj);
                value.ifPresent(obj::add);
            }
            return (HolderSet<T>)HolderSet.direct((List<? extends Holder<Object>>)holderList);
        }
        throw new IllegalArgumentException("(" + String.valueOf(from) + ") is not a valid String or List");
    }
    
    private ConfigSerializationUtil() {
    }
}
