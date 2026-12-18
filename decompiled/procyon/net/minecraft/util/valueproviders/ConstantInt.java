// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.valueproviders;

import java.util.function.Function;
import com.mojang.serialization.Codec;
import net.minecraft.util.RandomSource;
import com.mojang.serialization.MapCodec;

public class ConstantInt extends IntProvider
{
    public static final ConstantInt ZERO;
    public static final MapCodec<ConstantInt> CODEC;
    private final int value;
    
    public static ConstantInt of(final int value) {
        return (value == 0) ? ConstantInt.ZERO : new ConstantInt(value);
    }
    
    private ConstantInt(final int value) {
        this.value = value;
    }
    
    public int getValue() {
        return this.value;
    }
    
    @Override
    public int sample(final RandomSource random) {
        return this.value;
    }
    
    @Override
    public int getMinValue() {
        return this.value;
    }
    
    @Override
    public int getMaxValue() {
        return this.value;
    }
    
    @Override
    public IntProviderType<?> getType() {
        return IntProviderType.CONSTANT;
    }
    
    @Override
    public String toString() {
        return Integer.toString(this.value);
    }
    
    static {
        ZERO = new ConstantInt(0);
        CODEC = Codec.INT.fieldOf("value").xmap((Function<? super Object, ? extends ConstantInt>)ConstantInt::of, (Function<? super ConstantInt, ?>)ConstantInt::getValue);
    }
}
