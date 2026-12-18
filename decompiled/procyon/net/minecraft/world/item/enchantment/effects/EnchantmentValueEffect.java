// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.enchantment.effects;

import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import com.mojang.serialization.Codec;

public interface EnchantmentValueEffect
{
    public static final Codec<EnchantmentValueEffect> CODEC = BuiltInRegistries.ENCHANTMENT_VALUE_EFFECT_TYPE.byNameCodec().dispatch((Function<? super EnchantmentValueEffect, ? extends MapCodec<? extends EnchantmentValueEffect>>)EnchantmentValueEffect::codec, (Function<? super MapCodec<? extends EnchantmentValueEffect>, ? extends MapCodec<? extends EnchantmentValueEffect>>)Function.identity());
    
    default MapCodec<? extends EnchantmentValueEffect> bootstrap(final Registry<MapCodec<? extends EnchantmentValueEffect>> registry) {
        Registry.register(registry, "add", AddValue.CODEC);
        Registry.register(registry, "all_of", AllOf.ValueEffects.CODEC);
        Registry.register(registry, "multiply", MultiplyValue.CODEC);
        Registry.register(registry, "remove_binomial", RemoveBinomial.CODEC);
        Registry.register(registry, "exponential", ScaleExponentially.CODEC);
        return Registry.register(registry, "set", SetValue.CODEC);
    }
    
    float process(final int p0, final RandomSource p1, final float p2);
    
    MapCodec<? extends EnchantmentValueEffect> codec();
}
