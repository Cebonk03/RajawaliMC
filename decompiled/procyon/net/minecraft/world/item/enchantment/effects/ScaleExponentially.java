// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.enchantment.effects;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.RandomSource;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.item.enchantment.LevelBasedValue;

record ScaleExponentially(LevelBasedValue base, LevelBasedValue exponent) implements EnchantmentValueEffect {
    public static final MapCodec<ScaleExponentially> CODEC;
    
    @Override
    public float process(final int enchantmentLevel, final RandomSource random, final float value) {
        return (float)(value * Math.pow(this.base.calculate(enchantmentLevel), this.exponent.calculate(enchantmentLevel)));
    }
    
    @Override
    public MapCodec<ScaleExponentially> codec() {
        return ScaleExponentially.CODEC;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(LevelBasedValue.CODEC.fieldOf("base").forGetter(ScaleExponentially::base), LevelBasedValue.CODEC.fieldOf("exponent").forGetter(ScaleExponentially::exponent)).apply(instance, ScaleExponentially::new));
    }
}
