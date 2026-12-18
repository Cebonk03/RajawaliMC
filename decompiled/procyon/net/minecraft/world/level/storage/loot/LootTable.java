// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot;

import com.google.common.collect.ImmutableList;
import net.minecraft.world.level.storage.loot.functions.FunctionUserBuilder;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.util.Util;
import java.util.Collection;
import net.minecraft.util.Mth;
import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import org.bukkit.event.world.LootGenerateEvent;
import java.util.stream.Collector;
import java.util.function.Function;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.Container;
import net.minecraft.util.ProblemReporter;
import java.util.Objects;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.util.RandomSource;
import java.util.Iterator;
import java.util.function.Consumer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctions;
import org.bukkit.craftbukkit.CraftLootTable;
import net.minecraft.world.item.ItemStack;
import java.util.function.BiFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import java.util.List;
import net.minecraft.resources.Identifier;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.util.context.ContextKeySet;
import net.minecraft.resources.ResourceKey;
import com.mojang.serialization.Codec;
import org.slf4j.Logger;

public class LootTable
{
    private static final Logger LOGGER;
    public static final Codec<ResourceKey<LootTable>> KEY_CODEC;
    public static final ContextKeySet DEFAULT_PARAM_SET;
    public static final long RANDOMIZE_SEED = 0L;
    public static final Codec<LootTable> DIRECT_CODEC;
    public static final Codec<Holder<LootTable>> CODEC;
    public static final LootTable EMPTY;
    private final ContextKeySet paramSet;
    private final Optional<Identifier> randomSequence;
    private final List<LootPool> pools;
    private final List<LootItemFunction> functions;
    private final BiFunction<ItemStack, LootContext, ItemStack> compositeFunction;
    public CraftLootTable craftLootTable;
    
    LootTable(final ContextKeySet paramSet, final Optional<Identifier> randomSequence, final List<LootPool> pools, final List<LootItemFunction> functions) {
        this.paramSet = paramSet;
        this.randomSequence = randomSequence;
        this.pools = pools;
        this.functions = functions;
        this.compositeFunction = LootItemFunctions.compose(functions);
    }
    
    public static Consumer<ItemStack> createStackSplitter(final ServerLevel level, final Consumer<ItemStack> output) {
        final boolean skipSplitter = level != null && !level.paperConfig().fixes.splitOverstackedLoot;
        return itemStack -> {
            if (itemStack.isItemEnabled(level.enabledFeatures())) {
                if (skipSplitter || itemStack.getCount() < itemStack.getMaxStackSize()) {
                    output.accept(itemStack);
                }
                else {
                    int count = itemStack.getCount();
                    while (count > 0) {
                        final ItemStack itemStack2 = itemStack.copyWithCount(Math.min(itemStack.getMaxStackSize(), count));
                        count -= itemStack2.getCount();
                        output.accept(itemStack2);
                    }
                }
            }
        };
    }
    
    public void getRandomItemsRaw(final LootParams params, final Consumer<ItemStack> output) {
        this.getRandomItemsRaw(new LootContext.Builder(params).create(this.randomSequence), output);
    }
    
    public void getRandomItemsRaw(final LootContext context, final Consumer<ItemStack> output) {
        final LootContext.VisitedEntry<?> visitedEntry = LootContext.createVisitedEntry(this);
        if (context.pushVisitedElement(visitedEntry)) {
            final Consumer<ItemStack> consumer = LootItemFunction.decorate(this.compositeFunction, output, context);
            for (final LootPool lootPool : this.pools) {
                lootPool.addRandomItems(consumer, context);
            }
            context.popVisitedElement(visitedEntry);
        }
        else {
            LootTable.LOGGER.warn("Detected infinite loop in loot tables");
        }
    }
    
    public void getRandomItems(final LootParams params, final long seed, final Consumer<ItemStack> output) {
        this.getRandomItemsRaw(new LootContext.Builder(params).withOptionalRandomSeed(seed).create(this.randomSequence), createStackSplitter(params.getLevel(), output));
    }
    
    public void getRandomItems(final LootParams params, final Consumer<ItemStack> output) {
        this.getRandomItemsRaw(params, createStackSplitter(params.getLevel(), output));
    }
    
    public void getRandomItems(final LootContext contextData, final Consumer<ItemStack> output) {
        this.getRandomItemsRaw(contextData, createStackSplitter(contextData.getLevel(), output));
    }
    
    public ObjectArrayList<ItemStack> getRandomItems(final LootParams params, final RandomSource random) {
        return this.getRandomItems(new LootContext.Builder(params).withOptionalRandomSource(random).create(this.randomSequence));
    }
    
    public ObjectArrayList<ItemStack> getRandomItems(final LootParams params, final long seed) {
        return this.getRandomItems(new LootContext.Builder(params).withOptionalRandomSeed(seed).create(this.randomSequence));
    }
    
    public ObjectArrayList<ItemStack> getRandomItems(final LootParams params) {
        return this.getRandomItems(new LootContext.Builder(params).create(this.randomSequence));
    }
    
    private ObjectArrayList<ItemStack> getRandomItems(final LootContext context) {
        final ObjectArrayList obj;
        final ObjectArrayList<ItemStack> list = obj = new ObjectArrayList();
        Objects.requireNonNull(obj);
        this.getRandomItems(context, (Consumer<ItemStack>)obj::add);
        return list;
    }
    
    public ContextKeySet getParamSet() {
        return this.paramSet;
    }
    
    public void validate(final ValidationContext validator) {
        for (int i = 0; i < this.pools.size(); ++i) {
            this.pools.get(i).validate(validator.forChild(new ProblemReporter.IndexedFieldPathElement("pools", i)));
        }
        for (int i = 0; i < this.functions.size(); ++i) {
            this.functions.get(i).validate(validator.forChild(new ProblemReporter.IndexedFieldPathElement("functions", i)));
        }
    }
    
    public void fill(final Container container, final LootParams params, final long seed) {
        this.fill(container, params, (seed == 0L) ? null : RandomSource.create(seed), false);
    }
    
    public void fill(final Container container, final LootParams params, final RandomSource randomSource, final boolean plugin) {
        final LootContext lootContext = new LootContext.Builder(params).withOptionalRandomSource(randomSource).create(this.randomSequence);
        ObjectArrayList<ItemStack> randomItems = this.getRandomItems(lootContext);
        final RandomSource random = lootContext.getRandom();
        final LootGenerateEvent event = CraftEventFactory.callLootGenerateEvent(container, this, lootContext, randomItems, plugin);
        if (event.isCancelled()) {
            return;
        }
        randomItems = event.getLoot().stream().map((Function<? super Object, ?>)CraftItemStack::asNMSCopy).collect((Collector<? super Object, ?, ObjectArrayList<ItemStack>>)ObjectArrayList.toList());
        final List<Integer> availableSlots = this.getAvailableSlots(container, random);
        this.shuffleAndSplitItems(randomItems, availableSlots.size(), random);
        for (final ItemStack itemStack : randomItems) {
            if (availableSlots.isEmpty()) {
                LootTable.LOGGER.warn("Tried to over-fill a container");
                return;
            }
            if (itemStack.isEmpty()) {
                container.setItem(availableSlots.remove(availableSlots.size() - 1), ItemStack.EMPTY);
            }
            else {
                container.setItem(availableSlots.remove(availableSlots.size() - 1), itemStack);
            }
        }
    }
    
    private void shuffleAndSplitItems(final ObjectArrayList<ItemStack> stacks, final int emptySlotsCount, final RandomSource random) {
        final List<ItemStack> list = (List<ItemStack>)Lists.newArrayList();
        final Iterator<ItemStack> iterator = (Iterator<ItemStack>)stacks.iterator();
        while (iterator.hasNext()) {
            final ItemStack itemStack = iterator.next();
            if (itemStack.isEmpty()) {
                iterator.remove();
            }
            else {
                if (itemStack.getCount() <= 1) {
                    continue;
                }
                list.add(itemStack);
                iterator.remove();
            }
        }
        while (emptySlotsCount - stacks.size() - list.size() > 0 && !list.isEmpty()) {
            final ItemStack itemStack2 = list.remove(Mth.nextInt(random, 0, list.size() - 1));
            final int randomInt = Mth.nextInt(random, 1, itemStack2.getCount() / 2);
            final ItemStack itemStack3 = itemStack2.split(randomInt);
            if (itemStack2.getCount() > 1 && random.nextBoolean()) {
                list.add(itemStack2);
            }
            else {
                stacks.add(itemStack2);
            }
            if (itemStack3.getCount() > 1 && random.nextBoolean()) {
                list.add(itemStack3);
            }
            else {
                stacks.add(itemStack3);
            }
        }
        stacks.addAll((Collection<?>)list);
        Util.shuffle(stacks, random);
    }
    
    private List<Integer> getAvailableSlots(final Container inventory, final RandomSource random) {
        final ObjectArrayList<Integer> list = new ObjectArrayList<Integer>();
        for (int i = 0; i < inventory.getContainerSize(); ++i) {
            if (inventory.getItem(i).isEmpty()) {
                list.add(i);
            }
        }
        Util.shuffle(list, random);
        return list;
    }
    
    public static Builder lootTable() {
        return new Builder();
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        KEY_CODEC = ResourceKey.codec((ResourceKey<? extends Registry<LootTable>>)Registries.LOOT_TABLE);
        DEFAULT_PARAM_SET = LootContextParamSets.ALL_PARAMS;
        DIRECT_CODEC = Codec.lazyInitialized(() -> RecordCodecBuilder.create(instance -> instance.group(LootContextParamSets.CODEC.lenientOptionalFieldOf("type", LootTable.DEFAULT_PARAM_SET).forGetter(lootTable -> lootTable.paramSet), Identifier.CODEC.optionalFieldOf("random_sequence").forGetter(lootTable -> lootTable.randomSequence), LootPool.CODEC.listOf().optionalFieldOf("pools", List.of()).forGetter(lootTable -> lootTable.pools), LootItemFunctions.ROOT_CODEC.listOf().optionalFieldOf("functions", List.of()).forGetter(lootTable -> lootTable.functions)).apply(instance, LootTable::new)));
        CODEC = RegistryFileCodec.create(Registries.LOOT_TABLE, LootTable.DIRECT_CODEC);
        EMPTY = new LootTable(LootContextParamSets.EMPTY, Optional.empty(), List.of(), List.of());
    }
    
    public static class Builder implements FunctionUserBuilder<Builder>
    {
        private final ImmutableList.Builder<LootPool> pools;
        private final ImmutableList.Builder<LootItemFunction> functions;
        private ContextKeySet paramSet;
        private Optional<Identifier> randomSequence;
        
        public Builder() {
            this.pools = ImmutableList.builder();
            this.functions = ImmutableList.builder();
            this.paramSet = LootTable.DEFAULT_PARAM_SET;
            this.randomSequence = Optional.empty();
        }
        
        public Builder withPool(final LootPool.Builder lootPool) {
            this.pools.add(lootPool.build());
            return this;
        }
        
        public Builder setParamSet(final ContextKeySet paramSet) {
            this.paramSet = paramSet;
            return this;
        }
        
        public Builder setRandomSequence(final Identifier randomSequence) {
            this.randomSequence = Optional.of(randomSequence);
            return this;
        }
        
        @Override
        public Builder apply(final LootItemFunction.Builder functionBuilder) {
            this.functions.add(functionBuilder.build());
            return this;
        }
        
        @Override
        public Builder unwrap() {
            return this;
        }
        
        public LootTable build() {
            return new LootTable(this.paramSet, this.randomSequence, this.pools.build(), this.functions.build());
        }
    }
}
