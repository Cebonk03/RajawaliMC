// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.functions;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.Products;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntries;
import net.minecraft.world.level.storage.loot.ContainerComponentManipulators;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntry;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.loot.LootTable;
import java.util.Objects;
import java.util.stream.Stream;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.item.ItemStack;
import java.util.Collection;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import java.util.List;
import net.minecraft.world.level.storage.loot.ContainerComponentManipulator;
import com.mojang.serialization.MapCodec;

public class SetContainerContents extends LootItemConditionalFunction
{
    public static final MapCodec<SetContainerContents> CODEC;
    private final ContainerComponentManipulator<?> component;
    private final List<LootPoolEntryContainer> entries;
    
    SetContainerContents(final List<LootItemCondition> predicates, final ContainerComponentManipulator<?> component, final List<LootPoolEntryContainer> entries) {
        super(predicates);
        this.component = component;
        this.entries = List.copyOf((Collection<? extends LootPoolEntryContainer>)entries);
    }
    
    @Override
    public LootItemFunctionType<SetContainerContents> getType() {
        return LootItemFunctions.SET_CONTENTS;
    }
    
    public ItemStack run(final ItemStack stack, final LootContext context) {
        if (stack.isEmpty()) {
            return stack;
        }
        final Stream.Builder<ItemStack> builder = Stream.builder();
        this.entries.forEach(lootPoolEntryContainer -> lootPoolEntryContainer.expand(context, lootPoolEntry -> {
            context.getLevel();
            Objects.requireNonNull(builder);
            final ServerLevel level;
            lootPoolEntry.createItemStack(LootTable.createStackSplitter(level, builder::add), context);
        }));
        this.component.setContents(stack, builder.build());
        return stack;
    }
    
    @Override
    public void validate(final ValidationContext context) {
        super.validate(context);
        for (int i = 0; i < this.entries.size(); ++i) {
            this.entries.get(i).validate(context.forChild(new ProblemReporter.IndexedFieldPathElement("entries", i)));
        }
    }
    
    public static Builder setContents(final ContainerComponentManipulator<?> component) {
        return new Builder(component);
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> LootItemConditionalFunction.commonFields((RecordCodecBuilder.Instance<LootItemConditionalFunction>)instance).and((Products.P2<RecordCodecBuilder.Mu<LootItemConditionalFunction>, ContainerComponentManipulator, List>)instance.group(ContainerComponentManipulators.CODEC.fieldOf("component").forGetter(setContainerContents -> setContainerContents.component), LootPoolEntries.CODEC.listOf().fieldOf("entries").forGetter(setContainerContents -> setContainerContents.entries))).apply(instance, SetContainerContents::new));
    }
    
    public static class Builder extends LootItemConditionalFunction.Builder<Builder>
    {
        private final ImmutableList.Builder<LootPoolEntryContainer> entries;
        private final ContainerComponentManipulator<?> component;
        
        public Builder(final ContainerComponentManipulator<?> component) {
            this.entries = ImmutableList.builder();
            this.component = component;
        }
        
        @Override
        protected Builder getThis() {
            return this;
        }
        
        public Builder withEntry(final LootPoolEntryContainer.Builder<?> lootEntryBuilder) {
            this.entries.add(lootEntryBuilder.build());
            return this;
        }
        
        @Override
        public LootItemFunction build() {
            return new SetContainerContents(this.getConditions(), this.component, this.entries.build());
        }
    }
}
