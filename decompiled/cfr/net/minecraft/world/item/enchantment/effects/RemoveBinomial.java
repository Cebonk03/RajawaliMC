/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.enchantment.effects;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentValueEffect;

public record RemoveBinomial(LevelBasedValue chance) implements EnchantmentValueEffect
{
    public static final MapCodec<RemoveBinomial> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(((MapCodec)LevelBasedValue.CODEC.fieldOf("chance")).forGetter(RemoveBinomial::chance)).apply((Applicative<RemoveBinomial, ?>)instance, RemoveBinomial::new));
    private static transient /* synthetic */ String WKrPdIBcND = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public float process(int enchantmentLevel, RandomSource random, float value) {
        float f = this.chance.calculate(enchantmentLevel);
        int i = 0;
        if (!(value <= 128.0f || value * f < 20.0f || value * (1.0f - f) < 20.0f)) {
            double floor = Math.floor(value * f);
            double squareRoot = Math.sqrt(value * f * (1.0f - f));
            i = (int)Math.round(floor + random.nextGaussian() * squareRoot);
            i = Math.clamp((long)i, 0, (int)value);
        } else {
            int i1 = 0;
            while ((float)i1 < value) {
                if (random.nextFloat() < f) {
                    ++i;
                }
                ++i1;
            }
        }
        return value - (float)i;
    }

    public MapCodec<RemoveBinomial> codec() {
        return CODEC;
    }
}

