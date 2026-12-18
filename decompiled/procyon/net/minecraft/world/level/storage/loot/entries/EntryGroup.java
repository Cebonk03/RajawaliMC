// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.entries;

import com.google.common.collect.ImmutableList;
import net.minecraft.world.level.storage.loot.LootContext;
import java.util.Iterator;
import java.util.function.Consumer;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import java.util.List;
import com.mojang.serialization.MapCodec;

public class EntryGroup extends CompositeEntryBase
{
    public static final MapCodec<EntryGroup> CODEC;
    
    EntryGroup(final List<LootPoolEntryContainer> children, final List<LootItemCondition> conditions) {
        super(children, conditions);
    }
    
    @Override
    public LootPoolEntryType getType() {
        return LootPoolEntries.GROUP;
    }
    
    @Override
    protected ComposableEntryContainer compose(final List<? extends ComposableEntryContainer> children) {
        return switch (children.size()) {
            case 0 -> EntryGroup.ALWAYS_TRUE;
            case 1 -> (ComposableEntryContainer)children.get(0);
            case 2 -> {
                final ComposableEntryContainer composableEntryContainer = (ComposableEntryContainer)children.get(0);
                final ComposableEntryContainer composableEntryContainer2 = (ComposableEntryContainer)children.get(1);
                yield (lootContext, entryConsumer) -> {
                    composableEntryContainer.expand(lootContext, entryConsumer);
                    composableEntryContainer1.expand(lootContext, entryConsumer);
                    return true;
                };
            }
            default -> (lootContext, entryConsumer) -> {
                children.iterator();
                final Iterator iterator;
                while (iterator.hasNext()) {
                    final ComposableEntryContainer composableEntryContainer3 = iterator.next();
                    composableEntryContainer3.expand(lootContext, entryConsumer);
                }
                return true;
            };
        };
    }
    
    public static Builder list(final LootPoolEntryContainer.Builder<?>... children) {
        return new Builder(children);
    }
    
    static {
        CODEC = CompositeEntryBase.createCodec(EntryGroup::new);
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
        public Builder append(final LootPoolEntryContainer.Builder<?> childBuilder) {
            this.entries.add(childBuilder.build());
            return this;
        }
        
        @Override
        public LootPoolEntryContainer build() {
            return new EntryGroup(this.entries.build(), this.getConditions());
        }
    }
}
