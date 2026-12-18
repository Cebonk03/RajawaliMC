// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Either;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.state.properties.Property;
import com.google.common.collect.ImmutableList;
import net.minecraft.network.codec.ByteBufCodecs;
import java.util.stream.Collector;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.Map;
import java.util.Optional;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.block.state.BlockState;
import java.util.Iterator;
import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.StateDefinition;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import java.util.List;

record StatePropertiesPredicate(List<PropertyMatcher> properties) {
    private static final Codec<List<PropertyMatcher>> PROPERTIES_CODEC;
    public static final Codec<StatePropertiesPredicate> CODEC;
    public static final StreamCodec<ByteBuf, StatePropertiesPredicate> STREAM_CODEC;
    
    public <S extends StateHolder<?, S>> boolean matches(final StateDefinition<?, S> properties, final S targetProperty) {
        for (final PropertyMatcher propertyMatcher : this.properties) {
            if (!propertyMatcher.match(properties, targetProperty)) {
                return false;
            }
        }
        return true;
    }
    
    public boolean matches(final BlockState state) {
        return this.matches(state.getBlock().getStateDefinition(), state);
    }
    
    public boolean matches(final FluidState state) {
        return this.matches(state.getType().getStateDefinition(), state);
    }
    
    public Optional<String> checkState(final StateDefinition<?, ?> state) {
        for (final PropertyMatcher propertyMatcher : this.properties) {
            final Optional<String> optional = propertyMatcher.checkState(state);
            if (optional.isPresent()) {
                return optional;
            }
        }
        return Optional.empty();
    }
    
    static {
        PROPERTIES_CODEC = Codec.unboundedMap(Codec.STRING, ValueMatcher.CODEC).xmap(stateProperties -> stateProperties.entrySet().stream().map(propertyName -> new PropertyMatcher(propertyName.getKey(), propertyName.getValue())).toList(), properties -> properties.stream().collect(Collectors.toMap((Function<? super Object, ?>)PropertyMatcher::name, (Function<? super Object, ?>)PropertyMatcher::valueMatcher)));
        CODEC = StatePropertiesPredicate.PROPERTIES_CODEC.xmap((Function<? super List<PropertyMatcher>, ? extends StatePropertiesPredicate>)StatePropertiesPredicate::new, (Function<? super StatePropertiesPredicate, ? extends List<PropertyMatcher>>)StatePropertiesPredicate::properties);
        STREAM_CODEC = PropertyMatcher.STREAM_CODEC.apply(ByteBufCodecs.list()).map((Function<? super List<PropertyMatcher>, ? extends StatePropertiesPredicate>)StatePropertiesPredicate::new, (Function<? super StatePropertiesPredicate, ? extends List<PropertyMatcher>>)StatePropertiesPredicate::properties);
    }
    
    public static class Builder
    {
        private final ImmutableList.Builder<PropertyMatcher> matchers;
        
        private Builder() {
            this.matchers = ImmutableList.builder();
        }
        
        public static Builder properties() {
            return new Builder();
        }
        
        public Builder hasProperty(final Property<?> property, final String value) {
            this.matchers.add(new PropertyMatcher(property.getName(), new ExactMatcher(value)));
            return this;
        }
        
        public Builder hasProperty(final Property<Integer> property, final int value) {
            return this.hasProperty(property, Integer.toString(value));
        }
        
        public Builder hasProperty(final Property<Boolean> property, final boolean value) {
            return this.hasProperty(property, Boolean.toString(value));
        }
        
        public <T extends Comparable<T> & StringRepresentable> Builder hasProperty(final Property<T> property, final T value) {
            return this.hasProperty(property, value.getSerializedName());
        }
        
        public Optional<StatePropertiesPredicate> build() {
            return Optional.of(new StatePropertiesPredicate(this.matchers.build()));
        }
    }
    
    record ExactMatcher(String value) implements ValueMatcher {
        public static final Codec<ExactMatcher> CODEC;
        public static final StreamCodec<ByteBuf, ExactMatcher> STREAM_CODEC;
        
        @Override
        public <T extends Comparable<T>> boolean match(final StateHolder<?, ?> stateHolder, final Property<T> property) {
            final T value = stateHolder.getValue(property);
            final Optional<T> value2 = property.getValue(this.value);
            return value2.isPresent() && value.compareTo(value2.get()) == 0;
        }
        
        static {
            CODEC = Codec.STRING.xmap((Function<? super Object, ? extends ExactMatcher>)ExactMatcher::new, (Function<? super ExactMatcher, ?>)ExactMatcher::value);
            STREAM_CODEC = ByteBufCodecs.STRING_UTF8.map((Function<? super String, ? extends ExactMatcher>)ExactMatcher::new, (Function<? super ExactMatcher, ? extends String>)ExactMatcher::value);
        }
    }
    
    record PropertyMatcher(String name, ValueMatcher valueMatcher) {
        public static final StreamCodec<ByteBuf, PropertyMatcher> STREAM_CODEC;
        
        public <S extends StateHolder<?, S>> boolean match(final StateDefinition<?, S> properties, final S propertyToMatch) {
            final Property<?> property = properties.getProperty(this.name);
            return property != null && this.valueMatcher.match(propertyToMatch, property);
        }
        
        public Optional<String> checkState(final StateDefinition<?, ?> state) {
            final Property<?> property = state.getProperty(this.name);
            return (property != null) ? Optional.empty() : Optional.of(this.name);
        }
        
        static {
            STREAM_CODEC = StreamCodec.composite((StreamCodec<? super ByteBuf, String>)ByteBufCodecs.STRING_UTF8, PropertyMatcher::name, (StreamCodec<? super ByteBuf, ValueMatcher>)ValueMatcher.STREAM_CODEC, PropertyMatcher::valueMatcher, PropertyMatcher::new);
        }
    }
    
    record RangedMatcher(Optional<String> minValue, Optional<String> maxValue) implements ValueMatcher {
        public static final Codec<RangedMatcher> CODEC;
        public static final StreamCodec<ByteBuf, RangedMatcher> STREAM_CODEC;
        
        @Override
        public <T extends Comparable<T>> boolean match(final StateHolder<?, ?> stateHolder, final Property<T> property) {
            final T value = stateHolder.getValue(property);
            if (this.minValue.isPresent()) {
                final Optional<T> value2 = property.getValue(this.minValue.get());
                if (value2.isEmpty() || value.compareTo(value2.get()) < 0) {
                    return false;
                }
            }
            if (this.maxValue.isPresent()) {
                final Optional<T> value2 = property.getValue(this.maxValue.get());
                if (value2.isEmpty() || value.compareTo(value2.get()) > 0) {
                    return false;
                }
            }
            return true;
        }
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.STRING.optionalFieldOf("min").forGetter(RangedMatcher::minValue), Codec.STRING.optionalFieldOf("max").forGetter(RangedMatcher::maxValue)).apply(instance, RangedMatcher::new));
            STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.optional(ByteBufCodecs.STRING_UTF8), RangedMatcher::minValue, ByteBufCodecs.optional(ByteBufCodecs.STRING_UTF8), RangedMatcher::maxValue, RangedMatcher::new);
        }
    }
    
    interface ValueMatcher
    {
        public static final Codec<ValueMatcher> CODEC = Codec.either(ExactMatcher.CODEC, RangedMatcher.CODEC).xmap((Function<? super Either<ExactMatcher, RangedMatcher>, ? extends ValueMatcher>)Either::unwrap, valueMatcher -> {
            if (valueMatcher instanceof final ExactMatcher exactMatcher) {
                return Either.left(exactMatcher);
            }
            else if (valueMatcher instanceof final RangedMatcher rangedMatcher) {
                return (Either<ExactMatcher, Object>)Either.right(rangedMatcher);
            }
            else {
                throw new UnsupportedOperationException();
            }
        });
        public static final StreamCodec<ByteBuf, ValueMatcher> STREAM_CODEC = ByteBufCodecs.either(ExactMatcher.STREAM_CODEC, RangedMatcher.STREAM_CODEC).map((Function<? super Either<ExactMatcher, RangedMatcher>, ? extends ValueMatcher>)Either::unwrap, valueMatcher -> {
            if (valueMatcher instanceof final ExactMatcher exactMatcher2) {
                return Either.left(exactMatcher2);
            }
            else if (valueMatcher instanceof final RangedMatcher rangedMatcher2) {
                return (Either<ExactMatcher, Object>)Either.right(rangedMatcher2);
            }
            else {
                throw new UnsupportedOperationException();
            }
        });
        
         <T extends Comparable<T>> boolean match(final StateHolder<?, ?> p0, final Property<T> p1);
    }
}
