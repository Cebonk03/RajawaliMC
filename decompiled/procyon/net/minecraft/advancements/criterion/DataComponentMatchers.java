// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements.criterion;

import net.minecraft.core.component.DataComponentType;
import com.google.common.collect.ImmutableMap;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Iterator;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.component.predicates.DataComponentPredicate;
import java.util.Map;
import net.minecraft.core.component.DataComponentExactPredicate;
import net.minecraft.core.component.DataComponentGetter;
import java.util.function.Predicate;

record DataComponentMatchers(DataComponentExactPredicate exact, Map<DataComponentPredicate.Type<?>, DataComponentPredicate> partial) implements Predicate<DataComponentGetter> {
    public static final DataComponentMatchers ANY;
    public static final MapCodec<DataComponentMatchers> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, DataComponentMatchers> STREAM_CODEC;
    
    @Override
    public boolean test(final DataComponentGetter componentGetter) {
        if (!this.exact.test(componentGetter)) {
            return false;
        }
        for (final DataComponentPredicate dataComponentPredicate : this.partial.values()) {
            if (!dataComponentPredicate.matches(componentGetter)) {
                return false;
            }
        }
        return true;
    }
    
    public boolean isEmpty() {
        return this.exact.isEmpty() && this.partial.isEmpty();
    }
    
    static {
        ANY = new DataComponentMatchers(DataComponentExactPredicate.EMPTY, Map.of());
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(DataComponentExactPredicate.CODEC.optionalFieldOf("components", DataComponentExactPredicate.EMPTY).forGetter(DataComponentMatchers::exact), DataComponentPredicate.CODEC.optionalFieldOf("predicates", Map.of()).forGetter(DataComponentMatchers::partial)).apply(instance, DataComponentMatchers::new));
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, DataComponentExactPredicate>)DataComponentExactPredicate.STREAM_CODEC, DataComponentMatchers::exact, (StreamCodec<? super RegistryFriendlyByteBuf, Map<DataComponentPredicate.Type<?>, DataComponentPredicate>>)DataComponentPredicate.STREAM_CODEC, DataComponentMatchers::partial, DataComponentMatchers::new);
    }
    
    public static class Builder
    {
        private DataComponentExactPredicate exact;
        private final ImmutableMap.Builder<DataComponentPredicate.Type<?>, DataComponentPredicate> partial;
        
        private Builder() {
            this.exact = DataComponentExactPredicate.EMPTY;
            this.partial = ImmutableMap.builder();
        }
        
        public static Builder components() {
            return new Builder();
        }
        
        public <T extends DataComponentType<?>> Builder any(final DataComponentType<?> types) {
            final DataComponentPredicate.AnyValueType anyValueType = DataComponentPredicate.AnyValueType.create(types);
            this.partial.put(anyValueType, anyValueType.predicate());
            return this;
        }
        
        public <T extends DataComponentPredicate> Builder partial(final DataComponentPredicate.Type<T> type, final T value) {
            this.partial.put((DataComponentPredicate.Type<?>)type, (Object)value);
            return this;
        }
        
        public Builder exact(final DataComponentExactPredicate exact) {
            this.exact = exact;
            return this;
        }
        
        public DataComponentMatchers build() {
            return new DataComponentMatchers(this.exact, this.partial.buildOrThrow());
        }
    }
}
