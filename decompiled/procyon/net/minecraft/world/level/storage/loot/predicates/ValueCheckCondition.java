// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.predicates;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.world.level.storage.loot.providers.number.NumberProviders;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.storage.loot.LootContext;
import com.google.common.collect.Sets;
import net.minecraft.util.context.ContextKey;
import java.util.Set;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.storage.loot.IntRange;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;

record ValueCheckCondition(NumberProvider provider, IntRange range) implements LootItemCondition {
    public static final MapCodec<ValueCheckCondition> CODEC;
    
    @Override
    public LootItemConditionType getType() {
        return LootItemConditions.VALUE_CHECK;
    }
    
    @Override
    public Set<ContextKey<?>> getReferencedContextParams() {
        return (Set<ContextKey<?>>)Sets.union((Set<?>)this.provider.getReferencedContextParams(), (Set<?>)this.range.getReferencedContextParams());
    }
    
    @Override
    public boolean test(final LootContext context) {
        return this.range.test(context, this.provider.getInt(context));
    }
    
    public static Builder hasValue(final NumberProvider provider, final IntRange range) {
        return () -> new ValueCheckCondition(provider, range);
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(NumberProviders.CODEC.fieldOf("value").forGetter(ValueCheckCondition::provider), IntRange.CODEC.fieldOf("range").forGetter(ValueCheckCondition::range)).apply(instance, ValueCheckCondition::new));
    }
}
