package net.minecraft.world.level.storage.loot.entries;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.Products;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.papermc.paper.configuration.GlobalConfiguration;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.functions.FunctionUserBuilder;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctions;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public abstract class LootPoolSingletonContainer extends LootPoolEntryContainer {
   public static final int DEFAULT_WEIGHT = 1;
   public static final int DEFAULT_QUALITY = 0;
   protected final int weight;
   protected final int quality;
   protected final List<LootItemFunction> functions;
   final BiFunction<ItemStack, LootContext, ItemStack> compositeFunction;
   private final LootPoolEntry entry = new LootPoolSingletonContainer.EntryBase() {
      @Override
      public void createItemStack(Consumer<ItemStack> stackConsumer, LootContext lootContext) {
         LootPoolSingletonContainer.this.createItemStack(
            LootItemFunction.decorate(LootPoolSingletonContainer.this.compositeFunction, stackConsumer, lootContext), lootContext
         );
      }
   };
   private Float lastLuck;
   private int lastWeight;

   protected LootPoolSingletonContainer(int weight, int quality, List<LootItemCondition> conditions, List<LootItemFunction> functions) {
      super(conditions);
      this.weight = weight;
      this.quality = quality;
      this.functions = functions;
      this.compositeFunction = LootItemFunctions.compose(functions);
   }

   protected static <T extends LootPoolSingletonContainer> Products.P4<RecordCodecBuilder.Mu<T>, Integer, Integer, List<LootItemCondition>, List<LootItemFunction>> singletonFields(
      RecordCodecBuilder.Instance<T> instance
   ) {
      return instance.group(
            Codec.INT.optionalFieldOf("weight", 1).forGetter(container -> container.weight),
            Codec.INT.optionalFieldOf("quality", 0).forGetter(lootPoolSingletonContainer -> lootPoolSingletonContainer.quality)
         )
         .and(commonFields(instance).t1())
         .and(LootItemFunctions.ROOT_CODEC.listOf().optionalFieldOf("functions", List.of()).forGetter(container -> container.functions));
   }

   @Override
   public void validate(ValidationContext validationContext) {
      super.validate(validationContext);

      for (int i = 0; i < this.functions.size(); i++) {
         this.functions.get(i).validate(validationContext.forChild(new ProblemReporter.IndexedFieldPathElement("functions", i)));
      }
   }

   protected abstract void createItemStack(Consumer<ItemStack> var1, LootContext var2);

   @Override
   public boolean expand(LootContext lootContext, Consumer<LootPoolEntry> entryConsumer) {
      if (this.canRun(lootContext)) {
         entryConsumer.accept(this.entry);
         return true;
      } else {
         return false;
      }
   }

   public static LootPoolSingletonContainer.Builder<?> simpleBuilder(LootPoolSingletonContainer.EntryConstructor entryBuilder) {
      return new LootPoolSingletonContainer.DummyBuilder(entryBuilder);
   }

   public abstract static class Builder<T extends LootPoolSingletonContainer.Builder<T>>
      extends LootPoolEntryContainer.Builder<T>
      implements FunctionUserBuilder<T> {
      protected int weight = 1;
      protected int quality = 0;
      private final ImmutableList.Builder<LootItemFunction> functions = ImmutableList.builder();

      public T apply(LootItemFunction.Builder functionBuilder) {
         this.functions.add(functionBuilder.build());
         return this.getThis();
      }

      protected List<LootItemFunction> getFunctions() {
         return this.functions.build();
      }

      public T setWeight(int weight) {
         this.weight = weight;
         return this.getThis();
      }

      public T setQuality(int quality) {
         this.quality = quality;
         return this.getThis();
      }
   }

   static class DummyBuilder extends LootPoolSingletonContainer.Builder<LootPoolSingletonContainer.DummyBuilder> {
      private final LootPoolSingletonContainer.EntryConstructor constructor;

      public DummyBuilder(LootPoolSingletonContainer.EntryConstructor constructor) {
         this.constructor = constructor;
      }

      protected LootPoolSingletonContainer.DummyBuilder getThis() {
         return this;
      }

      @Override
      public LootPoolEntryContainer build() {
         return this.constructor.build(super.weight, super.quality, this.getConditions(), this.getFunctions());
      }
   }

   protected abstract class EntryBase implements LootPoolEntry {
      @Override
      public int getWeight(float luck) {
         if (LootPoolSingletonContainer.this.lastLuck != null && LootPoolSingletonContainer.this.lastLuck == luck) {
            return LootPoolSingletonContainer.this.lastWeight;
         }

         float qualityModifer = LootPoolSingletonContainer.this.quality * luck;
         double baseWeight = LootPoolSingletonContainer.this.weight + qualityModifer;
         if (GlobalConfiguration.get().misc.useAlternativeLuckFormula) {
            int weightBoost = 100;
            baseWeight *= 100.0;
            double impacted = baseWeight * ((baseWeight - 100.0) / 100.0 / 100.0);
            float luckModifier = Math.min(100.0F, luck * 10.0F) / 100.0F;
            baseWeight = Math.ceil(baseWeight - impacted * luckModifier);
         }

         LootPoolSingletonContainer.this.lastLuck = luck;
         LootPoolSingletonContainer.this.lastWeight = (int)Math.max(Math.floor(baseWeight), 0.0);
         return LootPoolSingletonContainer.this.lastWeight;
      }
   }

   @FunctionalInterface
   protected interface EntryConstructor {
      LootPoolSingletonContainer build(int var1, int var2, List<LootItemCondition> var3, List<LootItemFunction> var4);
   }
}
