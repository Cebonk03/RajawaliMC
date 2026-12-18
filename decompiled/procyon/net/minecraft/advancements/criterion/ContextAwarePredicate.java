// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements.criterion;

import java.util.function.Function;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.util.Util;
import net.minecraft.world.level.storage.loot.LootContext;
import java.util.function.Predicate;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import java.util.List;
import com.mojang.serialization.Codec;

public class ContextAwarePredicate
{
    public static final Codec<ContextAwarePredicate> CODEC;
    private final List<LootItemCondition> conditions;
    private final Predicate<LootContext> compositePredicates;
    
    ContextAwarePredicate(final List<LootItemCondition> conditions) {
        this.conditions = conditions;
        this.compositePredicates = Util.allOf((List<? extends Predicate<? super LootContext>>)conditions);
    }
    
    public static ContextAwarePredicate create(final LootItemCondition... conditions) {
        return new ContextAwarePredicate(List.of(conditions));
    }
    
    public boolean matches(final LootContext context) {
        return this.compositePredicates.test(context);
    }
    
    public void validate(final ValidationContext context) {
        for (int i = 0; i < this.conditions.size(); ++i) {
            final LootItemCondition lootItemCondition = this.conditions.get(i);
            lootItemCondition.validate(context.forChild(new ProblemReporter.IndexedPathElement(i)));
        }
    }
    
    static {
        CODEC = LootItemCondition.DIRECT_CODEC.listOf().xmap((Function<? super List<LootItemCondition>, ? extends ContextAwarePredicate>)ContextAwarePredicate::new, contextAwarePredicate -> contextAwarePredicate.conditions);
    }
}
