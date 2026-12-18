// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.valueproviders;

import java.util.function.Function;
import com.mojang.serialization.Codec;
import net.minecraft.util.RandomSource;
import com.mojang.serialization.MapCodec;

public class ConstantFloat extends FloatProvider
{
    public static final ConstantFloat ZERO;
    public static final MapCodec<ConstantFloat> CODEC;
    private final float value;
    
    public static ConstantFloat of(final float value) {
        return (value == 0.0f) ? ConstantFloat.ZERO : new ConstantFloat(value);
    }
    
    private ConstantFloat(final float value) {
        this.value = value;
    }
    
    public float getValue() {
        return this.value;
    }
    
    @Override
    public float sample(final RandomSource random) {
        return this.value;
    }
    
    @Override
    public float getMinValue() {
        return this.value;
    }
    
    @Override
    public float getMaxValue() {
        return this.value;
    }
    
    @Override
    public FloatProviderType<?> getType() {
        return FloatProviderType.CONSTANT;
    }
    
    @Override
    public String toString() {
        return Float.toString(this.value);
    }
    
    static {
        ZERO = new ConstantFloat(0.0f);
        CODEC = Codec.FLOAT.fieldOf("value").xmap((Function<? super Object, ? extends ConstantFloat>)ConstantFloat::of, (Function<? super ConstantFloat, ?>)ConstantFloat::getValue);
    }
}
