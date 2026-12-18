// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.predicates;

import com.google.common.collect.ImmutableList;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.loot.ValidationContext;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.MapCodec;
import java.util.function.Function;
import net.minecraft.world.level.storage.loot.LootContext;
import java.util.function.Predicate;
import java.util.List;

public abstract class CompositeLootItemCondition implements LootItemCondition
{
    protected final List<LootItemCondition> terms;
    private final Predicate<LootContext> composedPredicate;
    
    protected CompositeLootItemCondition(final List<LootItemCondition> terms, final Predicate<LootContext> composedPredicate) {
        this.terms = terms;
        this.composedPredicate = composedPredicate;
    }
    
    protected static <T extends CompositeLootItemCondition> MapCodec<T> createCodec(final Function<List<LootItemCondition>, T> factory) {
        return RecordCodecBuilder.mapCodec(instance -> instance.group(LootItemCondition.DIRECT_CODEC.listOf().fieldOf("terms").forGetter(compositeLootItemCondition -> compositeLootItemCondition.terms)).apply(instance, factory));
    }
    
    protected static <T extends CompositeLootItemCondition> Codec<T> createInlineCodec(final Function<List<LootItemCondition>, T> factory) {
        return LootItemCondition.DIRECT_CODEC.listOf().xmap((Function<? super List<LootItemCondition>, ? extends T>)factory, compositeLootItemCondition -> compositeLootItemCondition.terms);
    }
    
    @Override
    public final boolean test(final LootContext context) {
        return this.composedPredicate.test(context);
    }
    
    @Override
    public void validate(final ValidationContext context) {
        super.validate(context);
        for (int i = 0; i < this.terms.size(); ++i) {
            this.terms.get(i).validate(context.forChild(new ProblemReporter.IndexedFieldPathElement("terms", i)));
        }
    }
    
    public abstract static class Builder implements LootItemCondition.Builder
    {
        private final ImmutableList.Builder<LootItemCondition> terms;
        
        protected Builder(final LootItemCondition.Builder... conditions) {
            this.terms = ImmutableList.builder();
            for (final LootItemCondition.Builder builder : conditions) {
                this.terms.add(builder.build());
            }
        }
        
        public void addTerm(final LootItemCondition.Builder condition) {
            this.terms.add(condition.build());
        }
        
        @Override
        public LootItemCondition build() {
            return this.create(this.terms.build());
        }
        
        protected abstract LootItemCondition create(final List<LootItemCondition> p0);
    }
}
