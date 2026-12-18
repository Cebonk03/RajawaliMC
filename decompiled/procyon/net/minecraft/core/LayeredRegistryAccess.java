// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core;

import java.util.HashMap;
import java.util.stream.Stream;
import java.util.ArrayList;
import net.minecraft.resources.ResourceKey;
import java.util.Map;
import java.util.Collection;
import net.minecraft.util.Util;
import java.util.Arrays;
import java.util.List;

public class LayeredRegistryAccess<T>
{
    private final List<T> keys;
    private final List<RegistryAccess.Frozen> values;
    private final RegistryAccess.Frozen composite;
    
    public LayeredRegistryAccess(final List<T> keys) {
        this(keys, Util.make(() -> {
            final RegistryAccess.Frozen[] frozens = new RegistryAccess.Frozen[keys.size()];
            Arrays.fill(frozens, RegistryAccess.EMPTY);
            return Arrays.asList(frozens);
        }));
    }
    
    private LayeredRegistryAccess(final List<T> keys, final List<RegistryAccess.Frozen> values) {
        this.keys = List.copyOf((Collection<? extends T>)keys);
        this.values = List.copyOf((Collection<? extends RegistryAccess.Frozen>)values);
        this.composite = new RegistryAccess.ImmutableRegistryAccess(collectRegistries(values.stream())).freeze();
    }
    
    private int getLayerIndexOrThrow(final T key) {
        final int index = this.keys.indexOf(key);
        if (index == -1) {
            throw new IllegalStateException("Can't find " + String.valueOf(key) + " inside " + String.valueOf(this.keys));
        }
        return index;
    }
    
    public RegistryAccess.Frozen getLayer(final T key) {
        final int layerIndexOrThrow = this.getLayerIndexOrThrow(key);
        return this.values.get(layerIndexOrThrow);
    }
    
    public RegistryAccess.Frozen getAccessForLoading(final T key) {
        final int layerIndexOrThrow = this.getLayerIndexOrThrow(key);
        return this.getCompositeAccessForLayers(0, layerIndexOrThrow);
    }
    
    public RegistryAccess.Frozen getAccessFrom(final T key) {
        final int layerIndexOrThrow = this.getLayerIndexOrThrow(key);
        return this.getCompositeAccessForLayers(layerIndexOrThrow, this.values.size());
    }
    
    private RegistryAccess.Frozen getCompositeAccessForLayers(final int startIndex, final int endIndex) {
        return new RegistryAccess.ImmutableRegistryAccess(collectRegistries(this.values.subList(startIndex, endIndex).stream())).freeze();
    }
    
    public LayeredRegistryAccess<T> replaceFrom(final T key, final RegistryAccess.Frozen... values) {
        return this.replaceFrom(key, Arrays.asList(values));
    }
    
    public LayeredRegistryAccess<T> replaceFrom(final T key, final List<RegistryAccess.Frozen> values) {
        final int layerIndexOrThrow = this.getLayerIndexOrThrow(key);
        if (values.size() > this.values.size() - layerIndexOrThrow) {
            throw new IllegalStateException("Too many values to replace");
        }
        final List<RegistryAccess.Frozen> list = new ArrayList<RegistryAccess.Frozen>();
        for (int i = 0; i < layerIndexOrThrow; ++i) {
            list.add(this.values.get(i));
        }
        list.addAll(values);
        while (list.size() < this.values.size()) {
            list.add(RegistryAccess.EMPTY);
        }
        return new LayeredRegistryAccess<T>(this.keys, list);
    }
    
    public RegistryAccess.Frozen compositeAccess() {
        return this.composite;
    }
    
    private static Map<ResourceKey<? extends Registry<?>>, Registry<?>> collectRegistries(final Stream<? extends RegistryAccess> accesses) {
        final Map<ResourceKey<? extends Registry<?>>, Registry<?>> map = new HashMap<ResourceKey<? extends Registry<?>>, Registry<?>>();
        accesses.forEach(access -> access.registries().forEach(registry -> {
            if (map.put(registry.key(), registry.value()) != null) {
                throw new IllegalStateException("Duplicated registry " + String.valueOf(registry.key()));
            }
        }));
        return map;
    }
}
