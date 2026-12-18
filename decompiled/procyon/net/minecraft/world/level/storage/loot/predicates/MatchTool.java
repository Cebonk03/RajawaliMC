// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.predicates;

import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.util.context.ContextKey;
import java.util.Set;
import com.mojang.serialization.MapCodec;
import net.minecraft.advancements.criterion.ItemPredicate;
import java.util.Optional;

record MatchTool(Optional<ItemPredicate> predicate) implements LootItemCondition {
    public static final MapCodec<MatchTool> CODEC;
    
    @Override
    public LootItemConditionType getType() {
        return LootItemConditions.MATCH_TOOL;
    }
    
    @Override
    public Set<ContextKey<?>> getReferencedContextParams() {
        return (Set<ContextKey<?>>)Set.of(LootContextParams.TOOL);
    }
    
    @Override
    public boolean test(final LootContext context) {
        final ItemStack itemStack = context.getOptionalParameter(LootContextParams.TOOL);
        return itemStack != null && (this.predicate.isEmpty() || this.predicate.get().test(itemStack));
    }
    
    public static Builder toolMatches(final ItemPredicate.Builder toolPredicateBuilder) {
        return () -> new MatchTool(Optional.of(toolPredicateBuilder.build()));
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(ItemPredicate.CODEC.optionalFieldOf("predicate").forGetter(MatchTool::predicate)).apply(instance, MatchTool::new));
    }
}
