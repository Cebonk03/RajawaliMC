// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.option;

import net.kyori.option.value.ValueSource;
import java.util.Iterator;
import java.util.Objects;
import java.util.Map;
import java.util.IdentityHashMap;

final class OptionStateImpl implements OptionState
{
    private final OptionSchema schema;
    private final IdentityHashMap<Option<?>, Object> values;
    
    OptionStateImpl(final OptionSchema schema, final IdentityHashMap<Option<?>, Object> values) {
        this.schema = schema;
        this.values = new IdentityHashMap<Option<?>, Object>(values);
    }
    
    @Override
    public OptionSchema schema() {
        return this.schema;
    }
    
    @Override
    public boolean has(final Option<?> option) {
        return this.values.containsKey(Objects.requireNonNull(option, "flag"));
    }
    
    @Override
    public <V> V value(final Option<V> option) {
        final V value = option.valueType().type().cast(this.values.get(Objects.requireNonNull(option, "flag")));
        return (value == null) ? option.defaultValue() : value;
    }
    
    @Override
    public boolean equals(final Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || this.getClass() != other.getClass()) {
            return false;
        }
        final OptionStateImpl that = (OptionStateImpl)other;
        return Objects.equals(this.values, that.values);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(this.values);
    }
    
    @Override
    public String toString() {
        return this.getClass().getSimpleName() + "{values=" + this.values + '}';
    }
    
    static final class BuilderImpl implements Builder
    {
        private final OptionSchema schema;
        private final IdentityHashMap<Option<?>, Object> values;
        
        BuilderImpl(final OptionSchema schema) {
            this.values = new IdentityHashMap<Option<?>, Object>();
            this.schema = schema;
        }
        
        @Override
        public OptionState build() {
            if (this.values.isEmpty()) {
                return this.schema.emptyState();
            }
            return new OptionStateImpl(this.schema, this.values);
        }
        
        @Override
        public <V> Builder value(final Option<V> option, final V value) {
            if (!this.schema.has(Objects.requireNonNull(option, "option"))) {
                throw new IllegalStateException("Option '" + option.id() + "' was not present in active schema");
            }
            if (value == null) {
                this.values.remove(option);
            }
            else {
                this.values.put(option, value);
            }
            return this;
        }
        
        private void putAll(final Map<Option<?>, Object> values) {
            for (final Map.Entry<Option<?>, Object> entry : values.entrySet()) {
                if (!this.schema.has(entry.getKey())) {
                    throw new IllegalStateException("Option '" + entry.getKey().id() + "' was not present in active schema");
                }
                this.values.put(entry.getKey(), entry.getValue());
            }
        }
        
        @Override
        public Builder values(final OptionState existing) {
            if (existing instanceof OptionStateImpl) {
                this.putAll(((OptionStateImpl)existing).values);
            }
            else {
                if (!(existing instanceof OptionStateImpl.VersionedImpl)) {
                    throw new IllegalArgumentException("existing set " + existing + " is of an unknown implementation type");
                }
                this.putAll(((OptionStateImpl)OptionStateImpl.VersionedImpl.access$100((OptionStateImpl.VersionedImpl)existing)).values);
            }
            return this;
        }
        
        @Override
        public Builder values(final ValueSource source) {
            for (final Option<?> opt : this.schema.knownOptions()) {
                final Object value = source.value(opt);
                if (value != null) {
                    this.values.put(opt, value);
                }
            }
            return this;
        }
    }
}
