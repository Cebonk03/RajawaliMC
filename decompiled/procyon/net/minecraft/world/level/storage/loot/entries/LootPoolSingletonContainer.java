// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.entries;

import io.papermc.paper.configuration.GlobalConfiguration;
import com.google.common.collect.ImmutableList;
import net.minecraft.world.level.storage.loot.functions.FunctionUserBuilder;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.loot.ValidationContext;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.Products;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctions;
import java.util.function.Consumer;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.item.ItemStack;
import java.util.function.BiFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import java.util.List;

public abstract class LootPoolSingletonContainer extends LootPoolEntryContainer
{
    public static final int DEFAULT_WEIGHT = 1;
    public static final int DEFAULT_QUALITY = 0;
    protected final int weight;
    protected final int quality;
    protected final List<LootItemFunction> functions;
    final BiFunction<ItemStack, LootContext, ItemStack> compositeFunction;
    private final LootPoolEntry entry;
    private Float lastLuck;
    private int lastWeight;
    
    protected LootPoolSingletonContainer(final int weight, final int quality, final List<LootItemCondition> conditions, final List<LootItemFunction> functions) {
        super(conditions);
        this.entry = new EntryBase() {
            @Override
            public void createItemStack(final Consumer<ItemStack> stackConsumer, final LootContext lootContext) {
                LootPoolSingletonContainer.this.createItemStack(LootItemFunction.decorate(LootPoolSingletonContainer.this.compositeFunction, stackConsumer, lootContext), lootContext);
            }
        };
        this.weight = weight;
        this.quality = quality;
        this.functions = functions;
        this.compositeFunction = LootItemFunctions.compose(functions);
    }
    
    protected static <T extends LootPoolSingletonContainer> Products.P4<RecordCodecBuilder.Mu<T>, Integer, Integer, List<LootItemCondition>, List<LootItemFunction>> singletonFields(final RecordCodecBuilder.Instance<T> instance) {
        return instance.group((App<RecordCodecBuilder.Mu<T>, Integer>)Codec.INT.optionalFieldOf("weight", 1).forGetter(container -> container.weight), (App<RecordCodecBuilder.Mu<T>, Integer>)Codec.INT.optionalFieldOf("quality", 0).forGetter(lootPoolSingletonContainer -> lootPoolSingletonContainer.quality)).and(LootPoolEntryContainer.commonFields(instance).t1()).and((App<RecordCodecBuilder.Mu<T>, List<LootItemFunction>>)LootItemFunctions.ROOT_CODEC.listOf().optionalFieldOf("functions", List.of()).forGetter(container -> container.functions));
    }
    
    @Override
    public void validate(final ValidationContext validationContext) {
        super.validate(validationContext);
        for (int i = 0; i < this.functions.size(); ++i) {
            this.functions.get(i).validate(validationContext.forChild(new ProblemReporter.IndexedFieldPathElement("functions", i)));
        }
    }
    
    protected abstract void createItemStack(final Consumer<ItemStack> p0, final LootContext p1);
    
    @Override
    public boolean expand(final LootContext lootContext, final Consumer<LootPoolEntry> entryConsumer) {
        if (this.canRun(lootContext)) {
            entryConsumer.accept(this.entry);
            return true;
        }
        return false;
    }
    
    public static Builder<?> simpleBuilder(final EntryConstructor entryBuilder) {
        return new DummyBuilder(entryBuilder);
    }
    
    public abstract static class Builder<T extends Builder<T>> extends LootPoolEntryContainer.Builder<T> implements FunctionUserBuilder<T>
    {
        protected int weight;
        protected int quality;
        private final ImmutableList.Builder<LootItemFunction> functions;
        
        public Builder() {
            this.weight = 1;
            this.quality = 0;
            this.functions = ImmutableList.builder();
        }
        
        @Override
        public T apply(final LootItemFunction.Builder functionBuilder) {
            this.functions.add(functionBuilder.build());
            return this.getThis();
        }
        
        protected List<LootItemFunction> getFunctions() {
            return this.functions.build();
        }
        
        public T setWeight(final int weight) {
            this.weight = weight;
            return this.getThis();
        }
        
        public T setQuality(final int quality) {
            this.quality = quality;
            return this.getThis();
        }
    }
    
    static class DummyBuilder extends Builder<DummyBuilder>
    {
        private final EntryConstructor constructor;
        
        public DummyBuilder(final EntryConstructor constructor) {
            this.constructor = constructor;
        }
        
        @Override
        protected DummyBuilder getThis() {
            return this;
        }
        
        @Override
        public LootPoolEntryContainer build() {
            return this.constructor.build(super.weight, super.quality, this.getConditions(), this.getFunctions());
        }
    }
    
    protected abstract class EntryBase implements LootPoolEntry
    {
        @Override
        public int getWeight(final float luck) {
            if (LootPoolSingletonContainer.this.lastLuck != null && LootPoolSingletonContainer.this.lastLuck == luck) {
                return LootPoolSingletonContainer.this.lastWeight;
            }
            final float qualityModifer = LootPoolSingletonContainer.this.quality * luck;
            double baseWeight = LootPoolSingletonContainer.this.weight + qualityModifer;
            if (GlobalConfiguration.get().misc.useAlternativeLuckFormula) {
                final int weightBoost = 100;
                baseWeight *= 100.0;
                final double impacted = baseWeight * ((baseWeight - 100.0) / 100.0 / 100.0);
                final float luckModifier = Math.min(100.0f, luck * 10.0f) / 100.0f;
                baseWeight = Math.ceil(baseWeight - impacted * luckModifier);
            }
            LootPoolSingletonContainer.this.lastLuck = luck;
            return LootPoolSingletonContainer.this.lastWeight = (int)Math.max(Math.floor(baseWeight), 0.0);
        }
    }
    
    @FunctionalInterface
    protected interface EntryConstructor
    {
        LootPoolSingletonContainer build(final int p0, final int p1, final List<LootItemCondition> p2, final List<LootItemFunction> p3);
    }
}
