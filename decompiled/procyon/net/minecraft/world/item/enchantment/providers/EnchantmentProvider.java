// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.enchantment.providers;

import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.ItemStack;
import com.mojang.serialization.Codec;

public interface EnchantmentProvider
{
    public static final Codec<EnchantmentProvider> DIRECT_CODEC = BuiltInRegistries.ENCHANTMENT_PROVIDER_TYPE.byNameCodec().dispatch((Function<? super EnchantmentProvider, ? extends MapCodec<? extends EnchantmentProvider>>)EnchantmentProvider::codec, (Function<? super MapCodec<? extends EnchantmentProvider>, ? extends MapCodec<? extends EnchantmentProvider>>)Function.identity());
    
    void enchant(final ItemStack p0, final ItemEnchantments.Mutable p1, final RandomSource p2, final DifficultyInstance p3);
    
    MapCodec<? extends EnchantmentProvider> codec();
}
