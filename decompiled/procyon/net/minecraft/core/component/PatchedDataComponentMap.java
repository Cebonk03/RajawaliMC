// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core.component;

import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.function.Function;
import java.util.List;
import java.util.ArrayList;
import it.unimi.dsi.fastutil.objects.ReferenceArraySet;
import java.util.Set;
import it.unimi.dsi.fastutil.objects.Reference2ObjectArrayMap;
import java.util.Iterator;
import java.util.Objects;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.Map;
import it.unimi.dsi.fastutil.objects.Reference2ObjectMaps;
import com.universeprojects.util.ChangeSubscriber;
import java.util.Optional;
import it.unimi.dsi.fastutil.objects.Reference2ObjectMap;
import com.universeprojects.util.ChangePublisher;

public final class PatchedDataComponentMap implements DataComponentMap, ChangePublisher<PatchedDataComponentMap>
{
    private final DataComponentMap prototype;
    private Reference2ObjectMap<DataComponentType<?>, Optional<?>> patch;
    private boolean copyOnWrite;
    private ChangeSubscriber<PatchedDataComponentMap> subscriber;
    
    public PatchedDataComponentMap(final DataComponentMap prototype) {
        this(prototype, Reference2ObjectMaps.emptyMap(), true);
    }
    
    private PatchedDataComponentMap(final DataComponentMap prototype, final Reference2ObjectMap<DataComponentType<?>, Optional<?>> patch, final boolean copyOnWrite) {
        this.prototype = prototype;
        this.patch = patch;
        this.copyOnWrite = copyOnWrite;
    }
    
    public static PatchedDataComponentMap fromPatch(final DataComponentMap prototype, final DataComponentPatch patch) {
        if (isPatchSanitized(prototype, patch.map)) {
            return new PatchedDataComponentMap(prototype, patch.map, true);
        }
        final PatchedDataComponentMap patchedDataComponentMap = new PatchedDataComponentMap(prototype);
        patchedDataComponentMap.applyPatch(patch);
        return patchedDataComponentMap;
    }
    
    private static boolean isPatchSanitized(final DataComponentMap prototype, final Reference2ObjectMap<DataComponentType<?>, Optional<?>> map) {
        for (final Map.Entry<DataComponentType<?>, Optional<?>> entry : Reference2ObjectMaps.fastIterable(map)) {
            final Object object = prototype.get((DataComponentType<?>)entry.getKey());
            final Optional<?> optional = entry.getValue();
            if (optional.isPresent() && optional.get().equals(object)) {
                return false;
            }
            if (optional.isEmpty() && object == null) {
                return false;
            }
        }
        return true;
    }
    
    @Override
    public <T> T get(final DataComponentType<? extends T> component) {
        final Optional<? extends T> optional = this.patch.get(component);
        return (T)((optional != null) ? optional.orElse(null) : this.prototype.get(component));
    }
    
    public boolean hasNonDefault(final DataComponentType<?> component) {
        return this.patch.containsKey(component);
    }
    
    public <T> T set(final DataComponentType<T> component, final T value) {
        this.ensureMapOwnership();
        final T object = this.prototype.get((DataComponentType<? extends T>)component);
        Optional<T> optional;
        if (Objects.equals(value, object)) {
            optional = (Optional)this.patch.remove(component);
        }
        else {
            optional = (Optional)this.patch.put(component, Optional.ofNullable((Object)value));
        }
        return (optional != null) ? optional.orElse(object) : object;
    }
    
    public <T> T set(final TypedDataComponent<T> component) {
        return this.set(component.type(), component.value());
    }
    
    public <T> T remove(final DataComponentType<? extends T> component) {
        this.ensureMapOwnership();
        final T object = this.prototype.get(component);
        Optional<? extends T> optional;
        if (object != null) {
            optional = this.patch.put(component, Optional.empty());
        }
        else {
            optional = this.patch.remove(component);
        }
        return (optional != null) ? optional.orElse(null) : object;
    }
    
    public void applyPatch(final DataComponentPatch patch) {
        this.ensureMapOwnership();
        for (final Map.Entry<DataComponentType<?>, Optional<?>> entry : Reference2ObjectMaps.fastIterable(patch.map)) {
            this.applyPatch(entry.getKey(), entry.getValue());
        }
    }
    
    private void applyPatch(final DataComponentType<?> component, final Optional<?> value) {
        final Object object = this.prototype.get(component);
        if (value.isPresent()) {
            if (value.get().equals(object)) {
                this.patch.remove(component);
            }
            else {
                this.patch.put(component, value);
            }
        }
        else if (object != null) {
            this.patch.put(component, Optional.empty());
        }
        else {
            this.patch.remove(component);
        }
    }
    
    public void restorePatch(final DataComponentPatch patch) {
        this.ensureMapOwnership();
        this.patch.clear();
        this.patch.putAll((Map<?, ?>)patch.map);
    }
    
    public void clearPatch() {
        this.ensureMapOwnership();
        this.patch.clear();
    }
    
    public void setAll(final DataComponentMap map) {
        for (final TypedDataComponent<?> typedDataComponent : map) {
            typedDataComponent.applyTo(this);
        }
    }
    
    private void ensureMapOwnership() {
        if (this.subscriber != null) {
            this.subscriber.notify(this, 0);
        }
        if (this.copyOnWrite) {
            this.patch = new Reference2ObjectArrayMap<DataComponentType<?>, Optional<?>>(this.patch);
            this.copyOnWrite = false;
        }
    }
    
    @Override
    public void subscribe(final ChangeSubscriber<PatchedDataComponentMap> subscriber, final int subscriberData) {
        if (subscriberData != 0) {
            throw new UnsupportedOperationException("ComponentMapImpl does not support subscriber data");
        }
        this.subscriber = ChangeSubscriber.combine(this.subscriber, 0, subscriber, 0);
    }
    
    @Override
    public int unsubscribe(final ChangeSubscriber<PatchedDataComponentMap> subscriber) {
        this.subscriber = ChangeSubscriber.without(this.subscriber, subscriber);
        return 0;
    }
    
    @Override
    public Set<DataComponentType<?>> keySet() {
        if (this.patch.isEmpty()) {
            return this.prototype.keySet();
        }
        final Set<DataComponentType<?>> set = (Set<DataComponentType<?>>)new ReferenceArraySet((Set)this.prototype.keySet());
        for (final Reference2ObjectMap.Entry<DataComponentType<?>, Optional<?>> entry : Reference2ObjectMaps.fastIterable(this.patch)) {
            final Optional<?> optional = entry.getValue();
            if (optional.isPresent()) {
                set.add(entry.getKey());
            }
            else {
                set.remove(entry.getKey());
            }
        }
        return set;
    }
    
    @Override
    public Iterator<TypedDataComponent<?>> iterator() {
        if (this.patch.isEmpty()) {
            return this.prototype.iterator();
        }
        final List<TypedDataComponent<?>> list = new ArrayList<TypedDataComponent<?>>(this.patch.size() + this.prototype.size());
        for (final Reference2ObjectMap.Entry<DataComponentType<?>, Optional<?>> entry : Reference2ObjectMaps.fastIterable(this.patch)) {
            if (entry.getValue().isPresent()) {
                list.add(TypedDataComponent.createUnchecked(entry.getKey(), entry.getValue().get()));
            }
        }
        for (final TypedDataComponent<?> typedDataComponent : this.prototype) {
            if (!this.patch.containsKey(typedDataComponent.type())) {
                list.add(typedDataComponent);
            }
        }
        return list.iterator();
    }
    
    @Override
    public int size() {
        int size = this.prototype.size();
        for (final Reference2ObjectMap.Entry<DataComponentType<?>, Optional<?>> entry : Reference2ObjectMaps.fastIterable(this.patch)) {
            final boolean isPresent = entry.getValue().isPresent();
            final boolean hasDataComponentType = this.prototype.has(entry.getKey());
            if (isPresent != hasDataComponentType) {
                size += (isPresent ? 1 : -1);
            }
        }
        return size;
    }
    
    public DataComponentPatch asPatch() {
        if (this.patch.isEmpty()) {
            return DataComponentPatch.EMPTY;
        }
        this.copyOnWrite = true;
        return new DataComponentPatch(this.patch);
    }
    
    public PatchedDataComponentMap copy() {
        this.copyOnWrite = true;
        return new PatchedDataComponentMap(this.prototype, this.patch, true);
    }
    
    public DataComponentMap toImmutableMap() {
        return this.patch.isEmpty() ? this.prototype : this.copy();
    }
    
    @Override
    public boolean equals(final Object other) {
        if (this != other) {
            if (other instanceof final PatchedDataComponentMap patchedDataComponentMap) {
                if (this.prototype.equals(patchedDataComponentMap.prototype) && this.patch.equals(patchedDataComponentMap.patch)) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }
    
    @Override
    public int hashCode() {
        return this.prototype.hashCode() + this.patch.hashCode() * 31;
    }
    
    @Override
    public String toString() {
        return "{" + (String)this.stream().map((Function<? super TypedDataComponent<?>, ?>)TypedDataComponent::toString).collect((Collector<? super Object, ?, String>)Collectors.joining(", "));
    }
}
