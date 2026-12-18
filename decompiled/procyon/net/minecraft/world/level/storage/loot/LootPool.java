// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot;

import com.google.common.collect.ImmutableList;
import net.minecraft.world.level.storage.loot.predicates.ConditionUserBuilder;
import net.minecraft.world.level.storage.loot.functions.FunctionUserBuilder;
import com.mojang.datafixers.util.Function5;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.NumberProviders;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntries;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.Mth;
import java.util.Iterator;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntry;
import org.apache.commons.lang3.mutable.MutableInt;
import com.google.common.collect.Lists;
import java.util.function.Consumer;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctions;
import net.minecraft.util.Util;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import net.minecraft.world.item.ItemStack;
import java.util.function.BiFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import java.util.function.Predicate;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import java.util.List;
import com.mojang.serialization.Codec;

public class LootPool
{
    public static final Codec<LootPool> CODEC;
    private final List<LootPoolEntryContainer> entries;
    private final List<LootItemCondition> conditions;
    private final Predicate<LootContext> compositeCondition;
    private final List<LootItemFunction> functions;
    private final BiFunction<ItemStack, LootContext, ItemStack> compositeFunction;
    private final NumberProvider rolls;
    private final NumberProvider bonusRolls;
    
    LootPool(final List<LootPoolEntryContainer> entries, final List<LootItemCondition> conditions, final List<LootItemFunction> functions, final NumberProvider rolls, final NumberProvider bonusRolls) {
        this.entries = entries;
        this.conditions = conditions;
        this.compositeCondition = Util.allOf((List<? extends Predicate<? super LootContext>>)conditions);
        this.functions = functions;
        this.compositeFunction = LootItemFunctions.compose(functions);
        this.rolls = rolls;
        this.bonusRolls = bonusRolls;
    }
    
    private void addRandomItem(final Consumer<ItemStack> stackConsumer, final LootContext context) {
        final RandomSource random = context.getRandom();
        final List<LootPoolEntry> list = (List<LootPoolEntry>)Lists.newArrayList();
        final MutableInt mutableInt = new MutableInt();
        for (final LootPoolEntryContainer lootPoolEntryContainer : this.entries) {
            lootPoolEntryContainer.expand(context, lootPoolEntry1 -> {
                final int weight = lootPoolEntry1.getWeight(context.getLuck());
                if (weight > 0) {
                    list.add(lootPoolEntry1);
                    mutableInt.add(weight);
                }
                return;
            });
        }
        final int size = list.size();
        if (mutableInt.intValue() != 0 && size != 0) {
            if (size == 1) {
                list.get(0).createItemStack(stackConsumer, context);
            }
            else {
                int randomInt = random.nextInt(mutableInt.intValue());
                for (final LootPoolEntry lootPoolEntry : list) {
                    randomInt -= lootPoolEntry.getWeight(context.getLuck());
                    if (randomInt < 0) {
                        lootPoolEntry.createItemStack(stackConsumer, context);
                    }
                }
            }
        }
    }
    
    public void addRandomItems(final Consumer<ItemStack> stackConsumer, final LootContext lootContext) {
        if (this.compositeCondition.test(lootContext)) {
            final Consumer<ItemStack> consumer = LootItemFunction.decorate(this.compositeFunction, stackConsumer, lootContext);
            for (int i = this.rolls.getInt(lootContext) + Mth.floor(this.bonusRolls.getFloat(lootContext) * lootContext.getLuck()), i2 = 0; i2 < i; ++i2) {
                this.addRandomItem(consumer, lootContext);
            }
        }
    }
    
    public void validate(final ValidationContext context) {
        for (int i = 0; i < this.conditions.size(); ++i) {
            this.conditions.get(i).validate(context.forChild(new ProblemReporter.IndexedFieldPathElement("conditions", i)));
        }
        for (int i = 0; i < this.functions.size(); ++i) {
            this.functions.get(i).validate(context.forChild(new ProblemReporter.IndexedFieldPathElement("functions", i)));
        }
        for (int i = 0; i < this.entries.size(); ++i) {
            this.entries.get(i).validate(context.forChild(new ProblemReporter.IndexedFieldPathElement("entries", i)));
        }
        this.rolls.validate(context.forChild(new ProblemReporter.FieldPathElement("rolls")));
        this.bonusRolls.validate(context.forChild(new ProblemReporter.FieldPathElement("bonus_rolls")));
    }
    
    public static Builder lootPool() {
        return new Builder();
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(LootPoolEntries.CODEC.listOf().fieldOf("entries").forGetter(lootPool -> lootPool.entries), LootItemCondition.DIRECT_CODEC.listOf().optionalFieldOf("conditions", List.of()).forGetter(lootPool -> lootPool.conditions), LootItemFunctions.ROOT_CODEC.listOf().optionalFieldOf("functions", List.of()).forGetter(lootPool -> lootPool.functions), NumberProviders.CODEC.fieldOf("rolls").forGetter(lootPool -> lootPool.rolls), NumberProviders.CODEC.fieldOf("bonus_rolls").orElse(ConstantValue.exactly(0.0f)).forGetter(lootPool -> lootPool.bonusRolls)).apply(instance, LootPool::new));
    }
    
    public static class Builder implements FunctionUserBuilder<Builder>, ConditionUserBuilder<Builder>
    {
        private final ImmutableList.Builder<LootPoolEntryContainer> entries;
        private final ImmutableList.Builder<LootItemCondition> conditions;
        private final ImmutableList.Builder<LootItemFunction> functions;
        private NumberProvider rolls;
        private NumberProvider bonusRolls;
        
        public Builder() {
            this.entries = ImmutableList.builder();
            this.conditions = ImmutableList.builder();
            this.functions = ImmutableList.builder();
            this.rolls = ConstantValue.exactly(1.0f);
            this.bonusRolls = ConstantValue.exactly(0.0f);
        }
        
        public Builder setRolls(final NumberProvider rolls) {
            this.rolls = rolls;
            return this;
        }
        
        @Override
        public Builder unwrap() {
            return this;
        }
        
        public Builder setBonusRolls(final NumberProvider bonusRolls) {
            this.bonusRolls = bonusRolls;
            return this;
        }
        
        public Builder add(final LootPoolEntryContainer.Builder<?> entriesBuilder) {
            this.entries.add(entriesBuilder.build());
            return this;
        }
        
        @Override
        public Builder when(final LootItemCondition.Builder conditionBuilder) {
            this.conditions.add(conditionBuilder.build());
            return this;
        }
        
        @Override
        public Builder apply(final LootItemFunction.Builder functionBuilder) {
            this.functions.add(functionBuilder.build());
            return this;
        }
        
        public LootPool build() {
            return new LootPool(this.entries.build(), this.conditions.build(), this.functions.build(), this.rolls, this.bonusRolls);
        }
    }
}
