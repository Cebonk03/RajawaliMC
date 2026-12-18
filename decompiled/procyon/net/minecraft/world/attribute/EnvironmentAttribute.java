// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.attribute;

import net.minecraft.util.Util;
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.serialization.DataResult;
import java.util.function.Function;
import java.util.Objects;
import com.mojang.serialization.Codec;

public class EnvironmentAttribute<Value>
{
    private final AttributeType<Value> type;
    private final Value defaultValue;
    private final AttributeRange<Value> valueRange;
    private final boolean isSyncable;
    private final boolean isPositional;
    private final boolean isSpatiallyInterpolated;
    public final int index;
    
    EnvironmentAttribute(final AttributeType<Value> type, final Value defaultValue, final AttributeRange<Value> valueRange, final boolean isSyncable, final boolean isPositional, final boolean isSpatiallyInterpolated) {
        this((AttributeType<Object>)type, defaultValue, (AttributeRange<Object>)valueRange, isSyncable, isPositional, isSpatiallyInterpolated, -1);
    }
    
    EnvironmentAttribute(final AttributeType<Value> type, final Value defaultValue, final AttributeRange<Value> valueRange, final boolean isSyncable, final boolean isPositional, final boolean isSpatiallyInterpolated, final int index) {
        this.type = type;
        this.defaultValue = defaultValue;
        this.valueRange = valueRange;
        this.isSyncable = isSyncable;
        this.isPositional = isPositional;
        this.isSpatiallyInterpolated = isSpatiallyInterpolated;
        this.index = index;
    }
    
    public static <Value> Builder<Value> builder(final AttributeType<Value> type) {
        return new Builder<Value>(type);
    }
    
    public AttributeType<Value> type() {
        return this.type;
    }
    
    public Value defaultValue() {
        return this.defaultValue;
    }
    
    public Codec<Value> valueCodec() {
        final Codec<Value> valueCodec = this.type.valueCodec();
        final AttributeRange<Value> valueRange = this.valueRange;
        Objects.requireNonNull(valueRange);
        return valueCodec.validate((Function<Value, DataResult<Value>>)valueRange::validate);
    }
    
    public Value sanitizeValue(final Value value) {
        return this.valueRange.sanitize(value);
    }
    
    public boolean isSyncable() {
        return this.isSyncable;
    }
    
    public boolean isPositional() {
        return this.isPositional;
    }
    
    public boolean isSpatiallyInterpolated() {
        return this.isSpatiallyInterpolated;
    }
    
    @Override
    public String toString() {
        return Util.getRegisteredName(BuiltInRegistries.ENVIRONMENT_ATTRIBUTE, this);
    }
    
    public static class Builder<Value>
    {
        private final AttributeType<Value> type;
        private Value defaultValue;
        private AttributeRange<Value> valueRange;
        private boolean isSyncable;
        private boolean isPositional;
        private boolean isSpatiallyInterpolated;
        public int index;
        
        public Builder(final AttributeType<Value> type) {
            this.valueRange = AttributeRange.any();
            this.isSyncable = false;
            this.isPositional = true;
            this.isSpatiallyInterpolated = false;
            this.type = type;
        }
        
        public Builder<Value> defaultValue(final Value defaultValue) {
            this.defaultValue = defaultValue;
            return this;
        }
        
        public Builder<Value> valueRange(final AttributeRange<Value> valueRange) {
            this.valueRange = valueRange;
            return this;
        }
        
        public Builder<Value> syncable() {
            this.isSyncable = true;
            return this;
        }
        
        public Builder<Value> notPositional() {
            this.isPositional = false;
            return this;
        }
        
        public Builder<Value> spatiallyInterpolated() {
            this.isSpatiallyInterpolated = true;
            return this;
        }
        
        public EnvironmentAttribute<Value> build() {
            return new EnvironmentAttribute<Value>(this.type, (Value)Objects.requireNonNull((Value)this.defaultValue, "Missing default value"), this.valueRange, this.isSyncable, this.isPositional, this.isSpatiallyInterpolated, this.index);
        }
    }
}
