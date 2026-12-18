/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.predicates;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public abstract class CompositeLootItemCondition
implements LootItemCondition {
    protected final List<LootItemCondition> terms;
    private final Predicate<LootContext> composedPredicate;

    protected CompositeLootItemCondition(List<LootItemCondition> terms, Predicate<LootContext> composedPredicate) {
        this.terms = terms;
        this.composedPredicate = composedPredicate;
    }

    protected static <T extends CompositeLootItemCondition> MapCodec<T> createCodec(Function<List<LootItemCondition>, T> factory) {
        return RecordCodecBuilder.mapCodec(instance -> instance.group(((MapCodec)LootItemCondition.DIRECT_CODEC.listOf().fieldOf("terms")).forGetter(compositeLootItemCondition -> compositeLootItemCondition.terms)).apply((Applicative<CompositeLootItemCondition, ?>)instance, factory));
    }

    protected static <T extends CompositeLootItemCondition> Codec<T> createInlineCodec(Function<List<LootItemCondition>, T> factory) {
        return LootItemCondition.DIRECT_CODEC.listOf().xmap(factory, compositeLootItemCondition -> compositeLootItemCondition.terms);
    }

    @Override
    public final boolean test(LootContext context) {
        return this.composedPredicate.test(context);
    }

    @Override
    public void validate(ValidationContext context) {
        LootItemCondition.super.validate(context);
        for (int i = 0; i < this.terms.size(); ++i) {
            this.terms.get(i).validate(context.forChild(new ProblemReporter.IndexedFieldPathElement("terms", i)));
        }
    }

    public static abstract class Builder
    implements LootItemCondition.Builder {
        private final ImmutableList.Builder<LootItemCondition> terms = ImmutableList.builder();

        protected Builder(LootItemCondition.Builder ... conditions) {
            for (LootItemCondition.Builder builder : conditions) {
                this.terms.add((Object)builder.build());
            }
        }

        public void addTerm(LootItemCondition.Builder condition) {
            this.terms.add((Object)condition.build());
        }

        @Override
        public LootItemCondition build() {
            return this.create((List<LootItemCondition>)((Object)this.terms.build()));
        }

        protected abstract LootItemCondition create(List<LootItemCondition> var1);
    }
}

