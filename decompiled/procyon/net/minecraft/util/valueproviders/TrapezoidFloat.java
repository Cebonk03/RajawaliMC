// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.valueproviders;

import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.DataResult;
import net.minecraft.util.RandomSource;
import com.mojang.serialization.MapCodec;

public class TrapezoidFloat extends FloatProvider
{
    public static final MapCodec<TrapezoidFloat> CODEC;
    private final float min;
    private final float max;
    private final float plateau;
    
    public static TrapezoidFloat of(final float min, final float max, final float plateau) {
        return new TrapezoidFloat(min, max, plateau);
    }
    
    private TrapezoidFloat(final float min, final float max, final float plateau) {
        this.min = min;
        this.max = max;
        this.plateau = plateau;
    }
    
    @Override
    public float sample(final RandomSource random) {
        final float f = this.max - this.min;
        final float f2 = (f - this.plateau) / 2.0f;
        final float f3 = f - f2;
        return this.min + random.nextFloat() * f3 + random.nextFloat() * f2;
    }
    
    @Override
    public float getMinValue() {
        return this.min;
    }
    
    @Override
    public float getMaxValue() {
        return this.max;
    }
    
    @Override
    public FloatProviderType<?> getType() {
        return FloatProviderType.TRAPEZOID;
    }
    
    @Override
    public String toString() {
        return "trapezoid(" + this.plateau + ") in [" + this.min + "-" + this.max;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.FLOAT.fieldOf("min").forGetter(trapezoidFloat -> trapezoidFloat.min), Codec.FLOAT.fieldOf("max").forGetter(trapezoidFloat -> trapezoidFloat.max), Codec.FLOAT.fieldOf("plateau").forGetter(trapezoidFloat -> trapezoidFloat.plateau)).apply(instance, TrapezoidFloat::new)).validate(trapezoidFloat -> {
            if (trapezoidFloat.max < trapezoidFloat.min) {
                return DataResult.error(() -> "Max must be larger than min: [" + trapezoidFloat.min + ", " + trapezoidFloat.max);
            }
            else {
                return (DataResult<Object>)((trapezoidFloat.plateau > trapezoidFloat.max - trapezoidFloat.min) ? DataResult.error(() -> "Plateau can at most be the full span: [" + trapezoidFloat.min + ", " + trapezoidFloat.max) : DataResult.success(trapezoidFloat));
            }
        });
    }
}
