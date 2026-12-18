// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.predicates;

import java.util.Collection;
import net.minecraft.world.level.storage.loot.LootContext;
import java.util.function.Predicate;
import net.minecraft.util.Util;
import java.util.List;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

public class AllOfCondition extends CompositeLootItemCondition
{
    public static final MapCodec<AllOfCondition> CODEC;
    public static final Codec<AllOfCondition> INLINE_CODEC;
    
    AllOfCondition(final List<LootItemCondition> conditions) {
        super(conditions, Util.allOf((List<? extends Predicate<? super LootContext>>)conditions));
    }
    
    public static AllOfCondition allOf(final List<LootItemCondition> conditions) {
        return new AllOfCondition(List.copyOf((Collection<? extends LootItemCondition>)conditions));
    }
    
    @Override
    public LootItemConditionType getType() {
        return LootItemConditions.ALL_OF;
    }
    
    public static Builder allOf(final LootItemCondition.Builder... conditions) {
        return new Builder(conditions);
    }
    
    static {
        CODEC = CompositeLootItemCondition.createCodec(AllOfCondition::new);
        INLINE_CODEC = CompositeLootItemCondition.createInlineCodec(AllOfCondition::new);
    }
    
    public static class Builder extends CompositeLootItemCondition.Builder
    {
        public Builder(final LootItemCondition.Builder... conditions) {
            super(conditions);
        }
        
        @Override
        public Builder and(final LootItemCondition.Builder condition) {
            this.addTerm(condition);
            return this;
        }
        
        @Override
        protected LootItemCondition create(final List<LootItemCondition> conditions) {
            return new AllOfCondition(conditions);
        }
    }
}
