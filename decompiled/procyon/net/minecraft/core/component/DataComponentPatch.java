// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core.component;

import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.serialization.DataResult;
import net.minecraft.network.codec.ByteBufCodecs;
import java.util.Iterator;
import net.minecraft.util.Unit;
import com.google.common.collect.Sets;
import java.util.function.Predicate;
import java.util.Map;
import java.util.Set;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import io.papermc.paper.util.sanitizer.ItemComponentSanitizer;
import it.unimi.dsi.fastutil.objects.Reference2ObjectMaps;
import io.papermc.paper.util.sanitizer.ItemObfuscationSession;
import it.unimi.dsi.fastutil.objects.Reference2ObjectArrayMap;
import java.util.Optional;
import it.unimi.dsi.fastutil.objects.Reference2ObjectMap;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;

public final class DataComponentPatch
{
    public static final DataComponentPatch EMPTY;
    public static final Codec<DataComponentPatch> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, DataComponentPatch> STREAM_CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, DataComponentPatch> DELIMITED_STREAM_CODEC;
    private static final String REMOVED_PREFIX = "!";
    final Reference2ObjectMap<DataComponentType<?>, Optional<?>> map;
    
    private static StreamCodec<RegistryFriendlyByteBuf, DataComponentPatch> createStreamCodec(final CodecGetter codecGetter) {
        return new StreamCodec<RegistryFriendlyByteBuf, DataComponentPatch>() {
            @Override
            public DataComponentPatch decode(final RegistryFriendlyByteBuf buffer) {
                final int varInt = buffer.readVarInt();
                final int varInt2 = buffer.readVarInt();
                if (varInt == 0 && varInt2 == 0) {
                    return DataComponentPatch.EMPTY;
                }
                final int i = varInt + varInt2;
                final Reference2ObjectMap<DataComponentType<?>, Optional<?>> map = new Reference2ObjectArrayMap<DataComponentType<?>, Optional<?>>(Math.min(i, 65536));
                for (int i2 = 0; i2 < varInt; ++i2) {
                    final DataComponentType<?> dataComponentType = DataComponentType.STREAM_CODEC.decode(buffer);
                    final Object object = codecGetter.apply(dataComponentType).decode(buffer);
                    map.put(dataComponentType, Optional.of(object));
                }
                for (int i2 = 0; i2 < varInt2; ++i2) {
                    final DataComponentType<?> dataComponentType = DataComponentType.STREAM_CODEC.decode(buffer);
                    map.put(dataComponentType, Optional.empty());
                }
                return new DataComponentPatch(map);
            }
            
            @Override
            public void encode(final RegistryFriendlyByteBuf buffer, final DataComponentPatch value) {
                if (value.isEmpty()) {
                    buffer.writeVarInt(0);
                    buffer.writeVarInt(0);
                }
                else {
                    final ItemObfuscationSession itemObfuscationSession = value.map.isEmpty() ? null : ItemObfuscationSession.currentSession();
                    int i = 0;
                    int i2 = 0;
                    for (final Reference2ObjectMap.Entry<DataComponentType<?>, Optional<?>> entry : Reference2ObjectMaps.fastIterable(value.map)) {
                        if (entry.getValue().isPresent()) {
                            if (ItemComponentSanitizer.shouldDrop(itemObfuscationSession, entry.getKey())) {
                                continue;
                            }
                            ++i;
                        }
                        else {
                            ++i2;
                        }
                    }
                    buffer.writeVarInt(i);
                    buffer.writeVarInt(i2);
                    for (final Reference2ObjectMap.Entry<DataComponentType<?>, Optional<?>> entryx : Reference2ObjectMaps.fastIterable(value.map)) {
                        Optional<?> optional = entryx.getValue();
                        optional = ItemComponentSanitizer.override(itemObfuscationSession, entryx.getKey(), entryx.getValue());
                        if (optional.isPresent()) {
                            final DataComponentType<?> dataComponentType = entryx.getKey();
                            DataComponentType.STREAM_CODEC.encode(buffer, dataComponentType);
                            this.encodeComponent(buffer, dataComponentType, optional.get());
                        }
                    }
                    for (final Reference2ObjectMap.Entry<DataComponentType<?>, Optional<?>> entryxx : Reference2ObjectMaps.fastIterable(value.map)) {
                        if (entryxx.getValue().isEmpty()) {
                            final DataComponentType<?> dataComponentType2 = entryxx.getKey();
                            DataComponentType.STREAM_CODEC.encode(buffer, dataComponentType2);
                        }
                    }
                }
            }
            
            private <T> void encodeComponent(final RegistryFriendlyByteBuf buffer, final DataComponentType<T> component, final Object value) {
                try {
                    codecGetter.apply(component).encode(buffer, (T)value);
                }
                catch (final Exception e) {
                    throw new RuntimeException("Error encoding component " + String.valueOf(component), (Throwable)e);
                }
            }
        };
    }
    
    DataComponentPatch(final Reference2ObjectMap<DataComponentType<?>, Optional<?>> map) {
        this.map = map;
    }
    
    public static Builder builder() {
        return new Builder();
    }
    
    public <T> Optional<? extends T> get(final DataComponentType<? extends T> component) {
        return this.map.get(component);
    }
    
    public Set<Map.Entry<DataComponentType<?>, Optional<?>>> entrySet() {
        return this.map.entrySet();
    }
    
    public int size() {
        return this.map.size();
    }
    
    public DataComponentPatch forget(final Predicate<DataComponentType<?>> predicate) {
        if (this.isEmpty()) {
            return DataComponentPatch.EMPTY;
        }
        final Reference2ObjectMap<DataComponentType<?>, Optional<?>> map = new Reference2ObjectArrayMap<DataComponentType<?>, Optional<?>>(this.map);
        map.keySet().removeIf(predicate);
        return map.isEmpty() ? DataComponentPatch.EMPTY : new DataComponentPatch(map);
    }
    
    public boolean isEmpty() {
        return this.map.isEmpty();
    }
    
    public SplitResult split() {
        if (this.isEmpty()) {
            return SplitResult.EMPTY;
        }
        final DataComponentMap.Builder builder = DataComponentMap.builder();
        final Set<DataComponentType<?>> set = Sets.newIdentityHashSet();
        this.map.forEach((component, value) -> {
            if (value.isPresent()) {
                builder.setUnchecked((DataComponentType<Object>)component, value.get());
            }
            else {
                set.add(component);
            }
            return;
        });
        return new SplitResult(builder.build(), set);
    }
    
    @Override
    public boolean equals(final Object other) {
        if (this != other) {
            if (other instanceof final DataComponentPatch dataComponentPatch) {
                if (this.map.equals(dataComponentPatch.map)) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }
    
    @Override
    public int hashCode() {
        return this.map.hashCode();
    }
    
    @Override
    public String toString() {
        return toString(this.map);
    }
    
    static String toString(final Reference2ObjectMap<DataComponentType<?>, Optional<?>> map) {
        final StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append('{');
        boolean flag = true;
        for (final Map.Entry<DataComponentType<?>, Optional<?>> entry : Reference2ObjectMaps.fastIterable(map)) {
            if (flag) {
                flag = false;
            }
            else {
                stringBuilder.append(", ");
            }
            final Optional<?> optional = entry.getValue();
            if (optional.isPresent()) {
                stringBuilder.append(entry.getKey());
                stringBuilder.append("=>");
                stringBuilder.append(optional.get());
            }
            else {
                stringBuilder.append("!");
                stringBuilder.append(entry.getKey());
            }
        }
        stringBuilder.append('}');
        return stringBuilder.toString();
    }
    
    static {
        EMPTY = new DataComponentPatch(Reference2ObjectMaps.emptyMap());
        CODEC = Codec.dispatchedMap(PatchKey.CODEC, PatchKey::valueCodec).xmap(map -> {
            if (map.isEmpty()) {
                return DataComponentPatch.EMPTY;
            }
            else {
                final Reference2ObjectArrayMap<DataComponentType<?>, Optional<?>> map2 = new Reference2ObjectArrayMap<DataComponentType<?>, Optional<?>>(map.size());
                map.entrySet().iterator();
                final Iterator iterator;
                while (iterator.hasNext()) {
                    final Map.Entry<PatchKey, ?> entry = iterator.next();
                    final PatchKey patchKey = entry.getKey();
                    if (patchKey.removed()) {
                        map2.put(patchKey.type(), Optional.empty());
                    }
                    else {
                        map2.put(patchKey.type(), Optional.of(entry.getValue()));
                    }
                }
                return new DataComponentPatch(map2);
            }
        }, dataComponentPatch -> {
            final Reference2ObjectArrayMap<PatchKey, Unit> map3 = new Reference2ObjectArrayMap<PatchKey, Unit>(dataComponentPatch.map.size());
            Reference2ObjectMaps.fastIterable(dataComponentPatch.map).iterator();
            final ObjectIterator objectIterator;
            while (objectIterator.hasNext()) {
                final Map.Entry entry2 = (Map.Entry)objectIterator.next();
                final DataComponentType<?> dataComponentType = entry2.getKey();
                if (!dataComponentType.isTransient()) {
                    final Optional<?> optional = entry2.getValue();
                    if (optional.isPresent()) {
                        map3.put(new PatchKey(dataComponentType, false), (Unit)optional.get());
                    }
                    else {
                        map3.put(new PatchKey(dataComponentType, true), Unit.INSTANCE);
                    }
                }
            }
            return (Reference2ObjectMap<PatchKey, Object>)map3;
        });
        STREAM_CODEC = createStreamCodec(new CodecGetter() {
            @Override
            public <T> StreamCodec<RegistryFriendlyByteBuf, T> apply(final DataComponentType<T> component) {
                return component.streamCodec().cast();
            }
        });
        DELIMITED_STREAM_CODEC = createStreamCodec(new CodecGetter() {
            @Override
            public <T> StreamCodec<RegistryFriendlyByteBuf, T> apply(final DataComponentType<T> component) {
                final StreamCodec<RegistryFriendlyByteBuf, T> streamCodec = component.streamCodec().cast();
                return streamCodec.apply(ByteBufCodecs.registryFriendlyLengthPrefixed(Integer.MAX_VALUE));
            }
        });
    }
    
    public static class Builder
    {
        private final Reference2ObjectMap<DataComponentType<?>, Optional<?>> map;
        
        Builder() {
            this.map = new Reference2ObjectArrayMap<DataComponentType<?>, Optional<?>>();
        }
        
        public void copy(final DataComponentPatch orig) {
            this.map.putAll((Map<?, ?>)orig.map);
        }
        
        public void clear(final DataComponentType<?> type) {
            this.map.remove(type);
        }
        
        public boolean isSet(final DataComponentType<?> type) {
            return this.map.containsKey(type);
        }
        
        public boolean isEmpty() {
            return this.map.isEmpty();
        }
        
        @Override
        public boolean equals(final Object object) {
            if (this == object) {
                return true;
            }
            if (object instanceof final Builder patch) {
                return this.map.equals(patch.map);
            }
            return false;
        }
        
        @Override
        public int hashCode() {
            return this.map.hashCode();
        }
        
        public <T> Builder set(final DataComponentType<T> component, final T value) {
            this.map.put(component, Optional.of((Object)value));
            return this;
        }
        
        public <T> Builder remove(final DataComponentType<T> component) {
            this.map.put(component, Optional.empty());
            return this;
        }
        
        public <T> Builder set(final TypedDataComponent<T> component) {
            return this.set(component.type(), component.value());
        }
        
        public DataComponentPatch build() {
            return this.map.isEmpty() ? DataComponentPatch.EMPTY : new DataComponentPatch(this.map);
        }
    }
    
    record PatchKey(DataComponentType<?> type, boolean removed) {
        public static final Codec<PatchKey> CODEC;
        
        public Codec<?> valueCodec() {
            return this.removed ? Codec.EMPTY.codec() : this.type.codecOrThrow();
        }
        
        static {
            CODEC = Codec.STRING.flatXmap(str -> {
                final boolean flag = str.startsWith("!");
                if (flag) {
                    str = str.substring("!".length());
                }
                final Identifier identifier = Identifier.tryParse(str);
                final DataComponentType<?> dataComponentType = BuiltInRegistries.DATA_COMPONENT_TYPE.getValue(identifier);
                if (dataComponentType == null) {
                    return DataResult.error(() -> "No component with type: '" + String.valueOf(identifier));
                }
                else {
                    Object o;
                    if (dataComponentType.isTransient()) {
                        o = DataResult.error(() -> "'" + String.valueOf(identifier) + "' is not a persistent component");
                    }
                    else {
                        o = DataResult.success(new PatchKey(dataComponentType, flag));
                    }
                    return (DataResult<Object>)o;
                }
            }, key -> {
                final DataComponentType<?> dataComponentType2 = key.type();
                final Identifier key2 = BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(dataComponentType2);
                Object o2;
                if (key2 == null) {
                    o2 = DataResult.error(() -> "Unregistered component: " + String.valueOf(dataComponentType));
                }
                else {
                    o2 = DataResult.success(key.removed() ? ("!" + String.valueOf(key2)) : key2.toString());
                }
                return o2;
            });
        }
    }
    
    record SplitResult(DataComponentMap added, Set<DataComponentType<?>> removed) {
        public static final SplitResult EMPTY;
        
        static {
            EMPTY = new SplitResult(DataComponentMap.EMPTY, Set.of());
        }
    }
    
    @FunctionalInterface
    interface CodecGetter
    {
         <T> StreamCodec<? super RegistryFriendlyByteBuf, T> apply(final DataComponentType<T> p0);
    }
}
