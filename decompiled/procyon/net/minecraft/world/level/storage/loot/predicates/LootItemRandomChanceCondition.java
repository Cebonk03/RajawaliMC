// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.predicates;

import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.world.level.storage.loot.providers.number.NumberProviders;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.LootContext;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;

record LootItemRandomChanceCondition(NumberProvider chance) implements LootItemCondition {
    public static final MapCodec<LootItemRandomChanceCondition> CODEC;
    
    @Override
    public LootItemConditionType getType() {
        return LootItemConditions.RANDOM_CHANCE;
    }
    
    @Override
    public boolean test(final LootContext context) {
        final float _float = this.chance.getFloat(context);
        return context.getRandom().nextFloat() < _float;
    }
    
    public static Builder randomChance(final float chance) {
        return () -> new LootItemRandomChanceCondition(ConstantValue.exactly(chance));
    }
    
    public static Builder randomChance(final NumberProvider chance) {
        return () -> new LootItemRandomChanceCondition(chance);
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(NumberProviders.CODEC.fieldOf("chance").forGetter(LootItemRandomChanceCondition::chance)).apply(instance, LootItemRandomChanceCondition::new));
    }
}
