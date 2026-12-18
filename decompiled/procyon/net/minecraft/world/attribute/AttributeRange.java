// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.attribute;

import net.minecraft.util.Mth;
import com.mojang.serialization.DataResult;

public interface AttributeRange<Value>
{
    public static final AttributeRange<Float> UNIT_FLOAT = ofFloat(0.0f, 1.0f);
    public static final AttributeRange<Float> NON_NEGATIVE_FLOAT = ofFloat(0.0f, Float.POSITIVE_INFINITY);
    
    default <Value> AttributeRange<Value> any() {
        return new AttributeRange<Value>() {
            @Override
            public DataResult<Value> validate(final Value value) {
                return DataResult.success(value);
            }
            
            @Override
            public Value sanitize(final Value value) {
                return value;
            }
        };
    }
    
    default AttributeRange<Float> ofFloat(final float min, final float max) {
        return new AttributeRange<Float>() {
            @Override
            public DataResult<Float> validate(final Float value) {
                return (value >= min && value <= max) ? DataResult.success(value) : DataResult.error(() -> {
                    final Object val$min = min;
                    final Object val$max = max;
                    return value + " is not in range [" + min + "; " + max;
                });
            }
            
            @Override
            public Float sanitize(final Float value) {
                return (value >= min && value <= max) ? value : Mth.clamp(value, min, max);
            }
        };
    }
    
    DataResult<Value> validate(final Value p0);
    
    Value sanitize(final Value p0);
}
