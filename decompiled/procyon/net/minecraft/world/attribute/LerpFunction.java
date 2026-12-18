// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.attribute;

import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;

public interface LerpFunction<T>
{
    default LerpFunction<Float> ofFloat() {
        return Mth::lerp;
    }
    
    default LerpFunction<Float> ofDegrees(final float maxDelta) {
        return (delta, start, end) -> {
            final float f = Mth.wrapDegrees(end - start);
            return Float.valueOf((Math.abs(f) >= maxDelta) ? end : (start + delta * f));
        };
    }
    
    default <T> LerpFunction<T> ofConstant() {
        return (LerpFunction<T>)((delta, start, end) -> start);
    }
    
    default <T> LerpFunction<T> ofStep(final float threshold) {
        return (LerpFunction<T>)((delta, start, end) -> (delta >= threshold) ? end : start);
    }
    
    default LerpFunction<Integer> ofColor() {
        return ARGB::srgbLerp;
    }
    
    T apply(final float p0, final T p1, final T p2);
}
