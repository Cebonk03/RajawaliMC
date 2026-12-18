// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.entries;

import com.google.common.collect.ImmutableList;
import net.minecraft.world.level.storage.loot.LootContext;
import java.util.stream.Stream;
import java.util.Objects;
import java.util.function.Function;
import java.util.Collection;
import net.minecraft.world.level.storage.loot.ValidationContext;
import java.util.Iterator;
import java.util.function.Consumer;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import java.util.List;
import net.minecraft.util.ProblemReporter;
import com.mojang.serialization.MapCodec;

public class AlternativesEntry extends CompositeEntryBase
{
    public static final MapCodec<AlternativesEntry> CODEC;
    public static final ProblemReporter.Problem UNREACHABLE_PROBLEM;
    
    AlternativesEntry(final List<LootPoolEntryContainer> children, final List<LootItemCondition> conditions) {
        super(children, conditions);
    }
    
    @Override
    public LootPoolEntryType getType() {
        return LootPoolEntries.ALTERNATIVES;
    }
    
    @Override
    protected ComposableEntryContainer compose(final List<? extends ComposableEntryContainer> children) {
        return switch (children.size()) {
            case 0 -> AlternativesEntry.ALWAYS_FALSE;
            case 1 -> (ComposableEntryContainer)children.get(0);
            case 2 -> ((ComposableEntryContainer)children.get(0)).or((ComposableEntryContainer)children.get(1));
            default -> (lootContext, entryConsumer) -> {
                children.iterator();
                final Iterator iterator;
                while (iterator.hasNext()) {
                    final ComposableEntryContainer composableEntryContainer2 = iterator.next();
                    if (composableEntryContainer2.expand(lootContext, entryConsumer)) {
                        return true;
                    }
                }
                return false;
            };
        };
    }
    
    @Override
    public void validate(final ValidationContext validationContext) {
        super.validate(validationContext);
        for (int i = 0; i < super.children.size() - 1; ++i) {
            if (super.children.get(i).conditions.isEmpty()) {
                validationContext.reportProblem(AlternativesEntry.UNREACHABLE_PROBLEM);
            }
        }
    }
    
    public static Builder alternatives(final LootPoolEntryContainer.Builder<?>... children) {
        return new Builder(children);
    }
    
    public static <E> Builder alternatives(final Collection<E> childrenSources, final Function<E, LootPoolEntryContainer.Builder<?>> toChildrenFunction) {
        final Stream<E> stream = childrenSources.stream();
        Objects.requireNonNull(toChildrenFunction);
        return new Builder((LootPoolEntryContainer.Builder<?>[])stream.map((Function<? super E, ?>)toChildrenFunction::apply).toArray(LootPoolEntryContainer.Builder[]::new));
    }
    
    static {
        CODEC = CompositeEntryBase.createCodec(AlternativesEntry::new);
        UNREACHABLE_PROBLEM = new ProblemReporter.Problem() {
            @Override
            public String description() {
                return "Unreachable entry!";
            }
        };
    }
    
    public static class Builder extends LootPoolEntryContainer.Builder<Builder>
    {
        private final ImmutableList.Builder<LootPoolEntryContainer> entries;
        
        public Builder(final LootPoolEntryContainer.Builder<?>... children) {
            this.entries = ImmutableList.builder();
            for (final LootPoolEntryContainer.Builder<?> builder : children) {
                this.entries.add(builder.build());
            }
        }
        
        @Override
        protected Builder getThis() {
            return this;
        }
        
        @Override
        public Builder otherwise(final LootPoolEntryContainer.Builder<?> childBuilder) {
            this.entries.add(childBuilder.build());
            return this;
        }
        
        @Override
        public LootPoolEntryContainer build() {
            return new AlternativesEntry(this.entries.build(), this.getConditions());
        }
    }
}
