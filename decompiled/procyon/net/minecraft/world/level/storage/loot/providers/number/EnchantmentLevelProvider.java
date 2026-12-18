// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.providers.number;

import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.LootContext;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.item.enchantment.LevelBasedValue;

record EnchantmentLevelProvider(LevelBasedValue amount) implements NumberProvider {
    public static final MapCodec<EnchantmentLevelProvider> CODEC;
    
    @Override
    public float getFloat(final LootContext lootContext) {
        final int parameter = lootContext.getParameter(LootContextParams.ENCHANTMENT_LEVEL);
        return this.amount.calculate(parameter);
    }
    
    @Override
    public LootNumberProviderType getType() {
        return NumberProviders.ENCHANTMENT_LEVEL;
    }
    
    public static EnchantmentLevelProvider forEnchantmentLevel(final LevelBasedValue amount) {
        return new EnchantmentLevelProvider(amount);
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(LevelBasedValue.CODEC.fieldOf("amount").forGetter(EnchantmentLevelProvider::amount)).apply(instance, EnchantmentLevelProvider::new));
    }
}
