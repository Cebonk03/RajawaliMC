/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.core.component;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.TypedDataComponent;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public final class DataComponentExactPredicate
implements Predicate<DataComponentGetter> {
    public static final Codec<DataComponentExactPredicate> CODEC = DataComponentType.VALUE_MAP_CODEC.xmap(map -> new DataComponentExactPredicate(map.entrySet().stream().map(TypedDataComponent::fromEntryUnchecked).collect(Collectors.toList())), dataComponentExactPredicate -> dataComponentExactPredicate.expectedComponents.stream().filter(typedDataComponent -> !typedDataComponent.type().isTransient()).collect(Collectors.toMap(TypedDataComponent::type, TypedDataComponent::value)));
    public static final StreamCodec<RegistryFriendlyByteBuf, DataComponentExactPredicate> STREAM_CODEC = TypedDataComponent.STREAM_CODEC.apply(ByteBufCodecs.list()).map(DataComponentExactPredicate::new, dataComponentExactPredicate -> dataComponentExactPredicate.expectedComponents);
    public static final DataComponentExactPredicate EMPTY = new DataComponentExactPredicate(List.of());
    private final List<TypedDataComponent<?>> expectedComponents;
    private static transient /* synthetic */ String zDucFmxoGb = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    DataComponentExactPredicate(List<TypedDataComponent<?>> expectedComponents) {
        this.expectedComponents = expectedComponents;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static <T> DataComponentExactPredicate expect(DataComponentType<T> component, T value) {
        return new DataComponentExactPredicate(List.of(new TypedDataComponent<T>(component, value)));
    }

    public static DataComponentExactPredicate allOf(DataComponentMap map) {
        return new DataComponentExactPredicate(ImmutableList.copyOf(map));
    }

    public static DataComponentExactPredicate someOf(DataComponentMap map, DataComponentType<?> ... types) {
        Builder builder = new Builder();
        for (DataComponentType<?> dataComponentType : types) {
            TypedDataComponent<?> typed = map.getTyped(dataComponentType);
            if (typed == null) continue;
            builder.expect(typed);
        }
        return builder.build();
    }

    public boolean isEmpty() {
        return this.expectedComponents.isEmpty();
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public boolean equals(Object other) {
        if (!(other instanceof DataComponentExactPredicate)) return false;
        DataComponentExactPredicate dataComponentExactPredicate = (DataComponentExactPredicate)other;
        if (!this.expectedComponents.equals(dataComponentExactPredicate.expectedComponents)) return false;
        return true;
    }

    public int hashCode() {
        return this.expectedComponents.hashCode();
    }

    public String toString() {
        return this.expectedComponents.toString();
    }

    @Override
    public boolean test(DataComponentGetter componentGetter) {
        for (TypedDataComponent<?> typedDataComponent : this.expectedComponents) {
            Object object = componentGetter.get(typedDataComponent.type());
            if (Objects.equals(typedDataComponent.value(), object)) continue;
            return false;
        }
        return true;
    }

    public boolean alwaysMatches() {
        return this.expectedComponents.isEmpty();
    }

    public DataComponentPatch asPatch() {
        DataComponentPatch.Builder builder = DataComponentPatch.builder();
        for (TypedDataComponent<?> typedDataComponent : this.expectedComponents) {
            builder.set(typedDataComponent);
        }
        return builder.build();
    }

    public static class Builder {
        private final List<TypedDataComponent<?>> expectedComponents = new ArrayList();
        private static transient /* synthetic */ String NKooIYjHAR = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        Builder() {
        }

        public <T> Builder expect(TypedDataComponent<T> component) {
            return this.expect(component.type(), component.value());
        }

        public <T> Builder expect(DataComponentType<? super T> component, T value) {
            for (TypedDataComponent<?> typedDataComponent : this.expectedComponents) {
                if (typedDataComponent.type() != component) continue;
                throw new IllegalArgumentException("Predicate already has component of type: '" + String.valueOf(component) + "'");
            }
            this.expectedComponents.add(new TypedDataComponent<T>(component, value));
            return this;
        }

        public DataComponentExactPredicate build() {
            return new DataComponentExactPredicate(List.copyOf(this.expectedComponents));
        }
    }
}

