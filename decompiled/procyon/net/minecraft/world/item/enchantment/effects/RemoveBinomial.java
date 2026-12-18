// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.enchantment.effects;

import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.RandomSource;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.item.enchantment.LevelBasedValue;

record RemoveBinomial(LevelBasedValue chance) implements EnchantmentValueEffect {
    public static final MapCodec<RemoveBinomial> CODEC;
    
    @Override
    public float process(final int enchantmentLevel, final RandomSource random, final float value) {
        final float f = this.chance.calculate(enchantmentLevel);
        int i = 0;
        if (value > 128.0f && value * f >= 20.0f && value * (1.0f - f) >= 20.0f) {
            final double floor = Math.floor(value * f);
            final double squareRoot = Math.sqrt(value * f * (1.0f - f));
            i = (int)Math.round(floor + random.nextGaussian() * squareRoot);
            i = Math.clamp(i, 0, (int)value);
        }
        else {
            for (int i2 = 0; i2 < value; ++i2) {
                if (random.nextFloat() < f) {
                    ++i;
                }
            }
        }
        return value - i;
    }
    
    @Override
    public MapCodec<RemoveBinomial> codec() {
        return RemoveBinomial.CODEC;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(LevelBasedValue.CODEC.fieldOf("chance").forGetter(RemoveBinomial::chance)).apply(instance, RemoveBinomial::new));
    }
}
