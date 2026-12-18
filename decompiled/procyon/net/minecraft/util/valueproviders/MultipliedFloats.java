// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.valueproviders;

import java.util.Arrays;
import net.minecraft.util.RandomSource;

public class MultipliedFloats implements SampledFloat
{
    private final SampledFloat[] values;
    
    public MultipliedFloats(final SampledFloat... values) {
        this.values = values;
    }
    
    @Override
    public float sample(final RandomSource random) {
        float f = 1.0f;
        for (final SampledFloat sampledFloat : this.values) {
            f *= sampledFloat.sample(random);
        }
        return f;
    }
    
    @Override
    public String toString() {
        return "MultipliedFloats" + Arrays.toString(this.values);
    }
}
