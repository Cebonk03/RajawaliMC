// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core.component;

import java.util.Collection;
import java.util.ArrayList;
import net.minecraft.network.codec.ByteBufCodecs;
import java.util.stream.Collector;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.Map;
import java.util.Iterator;
import java.util.Objects;
import com.google.common.collect.ImmutableList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import java.util.function.Predicate;

public final class DataComponentExactPredicate implements Predicate<DataComponentGetter>
{
    public static final Codec<DataComponentExactPredicate> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, DataComponentExactPredicate> STREAM_CODEC;
    public static final DataComponentExactPredicate EMPTY;
    private final List<TypedDataComponent<?>> expectedComponents;
    
    DataComponentExactPredicate(final List<TypedDataComponent<?>> expectedComponents) {
        this.expectedComponents = expectedComponents;
    }
    
    public static Builder builder() {
        return new Builder();
    }
    
    public static <T> DataComponentExactPredicate expect(final DataComponentType<T> component, final T value) {
        return new DataComponentExactPredicate(List.of((TypedDataComponent<?>)new TypedDataComponent<Object>(component, value)));
    }
    
    public static DataComponentExactPredicate allOf(final DataComponentMap map) {
        return new DataComponentExactPredicate((List<TypedDataComponent<?>>)ImmutableList.copyOf((Iterable<?>)map));
    }
    
    public static DataComponentExactPredicate someOf(final DataComponentMap map, final DataComponentType<?>... types) {
        final Builder builder = new Builder();
        for (final DataComponentType<?> dataComponentType : types) {
            final TypedDataComponent<?> typed = map.getTyped(dataComponentType);
            if (typed != null) {
                builder.expect(typed);
            }
        }
        return builder.build();
    }
    
    public boolean isEmpty() {
        return this.expectedComponents.isEmpty();
    }
    
    @Override
    public boolean equals(final Object other) {
        if (other instanceof final DataComponentExactPredicate dataComponentExactPredicate) {
            if (this.expectedComponents.equals(dataComponentExactPredicate.expectedComponents)) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public int hashCode() {
        return this.expectedComponents.hashCode();
    }
    
    @Override
    public String toString() {
        return this.expectedComponents.toString();
    }
    
    @Override
    public boolean test(final DataComponentGetter componentGetter) {
        for (final TypedDataComponent<?> typedDataComponent : this.expectedComponents) {
            final Object object = componentGetter.get(typedDataComponent.type());
            if (!Objects.equals(typedDataComponent.value(), object)) {
                return false;
            }
        }
        return true;
    }
    
    public boolean alwaysMatches() {
        return this.expectedComponents.isEmpty();
    }
    
    public DataComponentPatch asPatch() {
        final DataComponentPatch.Builder builder = DataComponentPatch.builder();
        for (final TypedDataComponent<?> typedDataComponent : this.expectedComponents) {
            builder.set(typedDataComponent);
        }
        return builder.build();
    }
    
    static {
        CODEC = DataComponentType.VALUE_MAP_CODEC.xmap(map -> new DataComponentExactPredicate((List<TypedDataComponent<?>>)map.entrySet().stream().map(TypedDataComponent::fromEntryUnchecked).collect(Collectors.toList())), dataComponentExactPredicate -> dataComponentExactPredicate.expectedComponents.stream().filter(typedDataComponent -> !typedDataComponent.type().isTransient()).collect(Collectors.toMap((Function<? super Object, ?>)TypedDataComponent::type, (Function<? super Object, ?>)TypedDataComponent::value)));
        STREAM_CODEC = TypedDataComponent.STREAM_CODEC.apply(ByteBufCodecs.list()).map((Function<? super List<TypedDataComponent<?>>, ? extends DataComponentExactPredicate>)DataComponentExactPredicate::new, dataComponentExactPredicate -> dataComponentExactPredicate.expectedComponents);
        EMPTY = new DataComponentExactPredicate(List.of());
    }
    
    public static class Builder
    {
        private final List<TypedDataComponent<?>> expectedComponents;
        
        Builder() {
            this.expectedComponents = new ArrayList<TypedDataComponent<?>>();
        }
        
        public <T> Builder expect(final TypedDataComponent<T> component) {
            return this.expect(component.type(), component.value());
        }
        
        public <T> Builder expect(final DataComponentType<? super T> component, final T value) {
            for (final TypedDataComponent<?> typedDataComponent : this.expectedComponents) {
                if (typedDataComponent.type() == component) {
                    throw new IllegalArgumentException("Predicate already has component of type: '" + String.valueOf(component));
                }
            }
            this.expectedComponents.add(new TypedDataComponent<Object>((DataComponentType<Object>)component, value));
            return this;
        }
        
        public DataComponentExactPredicate build() {
            return new DataComponentExactPredicate(List.copyOf((Collection<? extends TypedDataComponent<?>>)this.expectedComponents));
        }
    }
}
