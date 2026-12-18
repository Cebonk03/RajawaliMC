// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.option;

import java.util.Objects;
import net.kyori.option.value.ValueType;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

final class OptionSchemaImpl implements OptionSchema
{
    final OptionState emptyState;
    final ConcurrentMap<String, Option<?>> options;
    
    OptionSchemaImpl(final OptionSchemaImpl parent) {
        this.options = new ConcurrentHashMap<String, Option<?>>();
        if (parent != null) {
            this.options.putAll((Map<?, ?>)parent.options);
        }
        this.emptyState = new OptionStateImpl(this, new IdentityHashMap<Option<?>, Object>());
    }
    
    @Override
    public Set<Option<?>> knownOptions() {
        return Collections.unmodifiableSet((Set<? extends Option<?>>)new HashSet<Option<?>>(this.options.values()));
    }
    
    @Override
    public boolean has(final Option<?> option) {
        final Option<?> own = this.options.get(option.id());
        return own != null && own.equals(option);
    }
    
    @Override
    public OptionState.Builder stateBuilder() {
        return new OptionStateImpl.BuilderImpl(this);
    }
    
    @Override
    public OptionState.VersionedBuilder versionedStateBuilder() {
        return (OptionState.VersionedBuilder)new OptionStateImpl.VersionedBuilderImpl((OptionSchema)this);
    }
    
    @Override
    public OptionState emptyState() {
        return this.emptyState;
    }
    
    @Override
    public String toString() {
        return "OptionSchemaImpl{options=" + this.options + '}';
    }
    
    final class MutableImpl implements Mutable
    {
         <T> Option<T> register(final String id, final ValueType<T> type, final T defaultValue) {
            final Option<T> ret = new OptionImpl<T>(Objects.requireNonNull(id, "id"), Objects.requireNonNull(type, "type"), defaultValue);
            if (OptionSchemaImpl.this.options.putIfAbsent(id, ret) != null) {
                throw new IllegalStateException("Key " + id + " has already been used. Option keys must be unique within a schema.");
            }
            return ret;
        }
        
        @Override
        public Option<String> stringOption(final String id, final String defaultValue) {
            return this.register(id, ValueType.stringType(), defaultValue);
        }
        
        @Override
        public Option<Boolean> booleanOption(final String id, final boolean defaultValue) {
            return this.register(id, ValueType.booleanType(), defaultValue);
        }
        
        @Override
        public Option<Integer> intOption(final String id, final int defaultValue) {
            return this.register(id, ValueType.integerType(), defaultValue);
        }
        
        @Override
        public Option<Double> doubleOption(final String id, final double defaultValue) {
            return this.register(id, ValueType.doubleType(), defaultValue);
        }
        
        @Override
        public <E extends Enum<E>> Option<E> enumOption(final String id, final Class<E> enumClazz, final E defaultValue) {
            return this.register(id, (ValueType<E>)ValueType.enumType((Class<T>)enumClazz), defaultValue);
        }
        
        @Override
        public OptionSchema frozenView() {
            return OptionSchemaImpl.this;
        }
        
        @Override
        public Set<Option<?>> knownOptions() {
            return OptionSchemaImpl.this.knownOptions();
        }
        
        @Override
        public boolean has(final Option<?> option) {
            return OptionSchemaImpl.this.has(option);
        }
        
        @Override
        public OptionState.Builder stateBuilder() {
            return OptionSchemaImpl.this.stateBuilder();
        }
        
        @Override
        public OptionState.VersionedBuilder versionedStateBuilder() {
            return OptionSchemaImpl.this.versionedStateBuilder();
        }
        
        @Override
        public OptionState emptyState() {
            return OptionSchemaImpl.this.emptyState();
        }
        
        @Override
        public String toString() {
            return "MutableImpl{schema=" + OptionSchemaImpl.this + "}";
        }
    }
}
