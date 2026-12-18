// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import java.util.function.Function;
import it.unimi.dsi.fastutil.floats.Float2FloatFunction;

public interface BoundedFloatFunction<C>
{
    public static final BoundedFloatFunction<Float> IDENTITY = createUnlimited(f -> f);
    
    float apply(final C p0);
    
    float minValue();
    
    float maxValue();
    
    default BoundedFloatFunction<Float> createUnlimited(final Float2FloatFunction operation) {
        return new BoundedFloatFunction<Float>() {
            @Override
            public float apply(final Float value) {
                return operation.apply(value);
            }
            
            @Override
            public float minValue() {
                return Float.NEGATIVE_INFINITY;
            }
            
            @Override
            public float maxValue() {
                return Float.POSITIVE_INFINITY;
            }
        };
    }
    
    default <C2> BoundedFloatFunction<C2> comap(final Function<C2, C> mapper) {
        final BoundedFloatFunction<C> boundedFloatFunction = this;
        return new BoundedFloatFunction<C2>(this) {
            @Override
            public float apply(final C2 value) {
                return boundedFloatFunction.apply(mapper.apply(value));
            }
            
            @Override
            public float minValue() {
                return boundedFloatFunction.minValue();
            }
            
            @Override
            public float maxValue() {
                return boundedFloatFunction.maxValue();
            }
        };
    }
}
