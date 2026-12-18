// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.attribute;

import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.attribute.modifier.AttributeModifier;
import java.util.HashMap;
import java.util.function.Function;
import net.minecraft.util.Util;
import java.util.List;
import com.mojang.serialization.DataResult;
import java.util.Set;
import com.google.common.collect.Maps;
import java.util.Map;
import com.mojang.serialization.Codec;

public final class EnvironmentAttributeMap
{
    public static final EnvironmentAttributeMap EMPTY;
    public static final Codec<EnvironmentAttributeMap> CODEC;
    public static final Codec<EnvironmentAttributeMap> NETWORK_CODEC;
    public static final Codec<EnvironmentAttributeMap> CODEC_ONLY_POSITIONAL;
    final Map<EnvironmentAttribute<?>, Entry<?, ?>> entries;
    
    private static EnvironmentAttributeMap filterSyncable(final EnvironmentAttributeMap attributes) {
        return new EnvironmentAttributeMap(Map.copyOf((Map<? extends EnvironmentAttribute<?>, ? extends Entry<?, ?>>)Maps.filterKeys((Map<? extends K, ? extends V>)attributes.entries, EnvironmentAttribute::isSyncable)));
    }
    
    EnvironmentAttributeMap(final Map<EnvironmentAttribute<?>, Entry<?, ?>> entries) {
        this.entries = entries;
    }
    
    public static Builder builder() {
        return new Builder();
    }
    
    public <Value> Entry<Value, ?> get(final EnvironmentAttribute<Value> attribute) {
        return (Entry)this.entries.get(attribute);
    }
    
    public <Value> Value applyModifier(final EnvironmentAttribute<Value> attribute, final Value value) {
        final Entry<Value, ?> entry = this.get(attribute);
        return (entry != null) ? entry.applyModifier(value) : value;
    }
    
    public boolean contains(final EnvironmentAttribute<?> attribute) {
        return this.entries.containsKey(attribute);
    }
    
    public Set<EnvironmentAttribute<?>> keySet() {
        return this.entries.keySet();
    }
    
    @Override
    public boolean equals(final Object other) {
        if (other != this) {
            if (other instanceof final EnvironmentAttributeMap environmentAttributeMap) {
                if (this.entries.equals(environmentAttributeMap.entries)) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }
    
    @Override
    public int hashCode() {
        return this.entries.hashCode();
    }
    
    @Override
    public String toString() {
        return this.entries.toString();
    }
    
    static {
        EMPTY = new EnvironmentAttributeMap(Map.of());
        CODEC = Codec.lazyInitialized(() -> Codec.dispatchedMap(EnvironmentAttributes.CODEC, (Function<EnvironmentAttribute<?>, Codec<?>>)Util.memoize((Function<K, Codec>)Entry::createCodec)).xmap((Function<? super Map<EnvironmentAttribute<?>, Object>, ?>)EnvironmentAttributeMap::new, environmentAttributeMap -> environmentAttributeMap.entries));
        NETWORK_CODEC = EnvironmentAttributeMap.CODEC.xmap((Function<? super EnvironmentAttributeMap, ? extends EnvironmentAttributeMap>)EnvironmentAttributeMap::filterSyncable, (Function<? super EnvironmentAttributeMap, ? extends EnvironmentAttributeMap>)EnvironmentAttributeMap::filterSyncable);
        CODEC_ONLY_POSITIONAL = EnvironmentAttributeMap.CODEC.validate(environmentAttributeMap -> {
            final List<EnvironmentAttribute<?>> list = environmentAttributeMap.keySet().stream().filter(environmentAttribute -> !environmentAttribute.isPositional()).toList();
            return list.isEmpty() ? DataResult.success(environmentAttributeMap) : DataResult.error(() -> "The following attributes cannot be positional: " + String.valueOf(list));
        });
    }
    
    public static class Builder
    {
        private final Map<EnvironmentAttribute<?>, Entry<?, ?>> entries;
        
        Builder() {
            this.entries = new HashMap<EnvironmentAttribute<?>, Entry<?, ?>>();
        }
        
        public Builder putAll(final EnvironmentAttributeMap attributes) {
            this.entries.putAll(attributes.entries);
            return this;
        }
        
        public <Value, Parameter> Builder modify(final EnvironmentAttribute<Value> attribute, final AttributeModifier<Value, Parameter> modifier, final Parameter argument) {
            attribute.type().checkAllowedModifier(modifier);
            this.entries.put(attribute, new Entry<Object, Object>(argument, (AttributeModifier<Object, Object>)modifier));
            return this;
        }
        
        public <Value> Builder set(final EnvironmentAttribute<Value> attribute, final Value value) {
            return this.modify((EnvironmentAttribute<Object>)attribute, AttributeModifier.override(), value);
        }
        
        public EnvironmentAttributeMap build() {
            return this.entries.isEmpty() ? EnvironmentAttributeMap.EMPTY : new EnvironmentAttributeMap(Map.copyOf((Map<? extends EnvironmentAttribute<?>, ? extends Entry<?, ?>>)this.entries));
        }
    }
    
    record Entry<Value, Argument>(Argument argument, AttributeModifier<Value, Argument> modifier) {
        private static <Value> Codec<Entry<Value, ?>> createCodec(final EnvironmentAttribute<Value> attribute) {
            final Codec<Entry<Value, ?>> codec = attribute.type().modifierCodec().dispatch("modifier", (Function<? super Entry<Value, ?>, ? extends AttributeModifier<Value, ?>>)Entry::modifier, (Function<? super AttributeModifier<Value, ?>, ? extends MapCodec<? extends Entry<Value, ?>>>)Util.memoize(attributeModifier -> createFullCodec(attribute, (AttributeModifier<Object, Object>)attributeModifier)));
            return Codec.either(attribute.valueCodec(), codec).xmap(either -> either.map(object -> new Entry(object, AttributeModifier.override()), entry -> entry), entry -> (entry.modifier == AttributeModifier.override()) ? Either.left(entry.argument()) : Either.right(entry));
        }
        
        private static <Value, Argument> MapCodec<Entry<Value, Argument>> createFullCodec(final EnvironmentAttribute<Value> attribute, final AttributeModifier<Value, Argument> modifier) {
            return RecordCodecBuilder.mapCodec(instance -> instance.group(modifier.argumentCodec(attribute).fieldOf("argument").forGetter(Entry::argument)).apply(instance, object -> new Entry(object, modifier)));
        }
        
        public Value applyModifier(final Value value) {
            return this.modifier.apply(value, this.argument);
        }
    }
}
