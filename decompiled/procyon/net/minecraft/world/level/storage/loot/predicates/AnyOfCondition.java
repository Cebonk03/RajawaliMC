// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.predicates;

import net.minecraft.world.level.storage.loot.LootContext;
import java.util.function.Predicate;
import net.minecraft.util.Util;
import java.util.List;
import com.mojang.serialization.MapCodec;

public class AnyOfCondition extends CompositeLootItemCondition
{
    public static final MapCodec<AnyOfCondition> CODEC;
    
    AnyOfCondition(final List<LootItemCondition> conditions) {
        super(conditions, Util.anyOf((List<? extends Predicate<? super LootContext>>)conditions));
    }
    
    @Override
    public LootItemConditionType getType() {
        return LootItemConditions.ANY_OF;
    }
    
    public static Builder anyOf(final LootItemCondition.Builder... conditions) {
        return new Builder(conditions);
    }
    
    static {
        CODEC = CompositeLootItemCondition.createCodec(AnyOfCondition::new);
    }
    
    public static class Builder extends CompositeLootItemCondition.Builder
    {
        public Builder(final LootItemCondition.Builder... conditions) {
            super(conditions);
        }
        
        @Override
        public Builder or(final LootItemCondition.Builder condition) {
            this.addTerm(condition);
            return this;
        }
        
        @Override
        protected LootItemCondition create(final List<LootItemCondition> conditions) {
            return new AnyOfCondition(conditions);
        }
    }
}
