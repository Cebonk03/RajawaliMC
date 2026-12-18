package net.minecraft.world.entity;

import com.universeprojects.util.collection.lists.SmallConsumerArrayList;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;

public interface InsideBlockEffectApplier {
   InsideBlockEffectApplier NOOP = new InsideBlockEffectApplier() {
      @Override
      public void apply(InsideBlockEffectType type) {
      }

      @Override
      public void runBefore(InsideBlockEffectType type, Consumer<Entity> effect) {
      }

      @Override
      public void runAfter(InsideBlockEffectType type, Consumer<Entity> effect) {
      }
   };

   void apply(InsideBlockEffectType var1);

   void runBefore(InsideBlockEffectType var1, Consumer<Entity> var2);

   void runAfter(InsideBlockEffectType var1, Consumer<Entity> var2);

   class StepBasedCollector implements InsideBlockEffectApplier {
      private static final InsideBlockEffectType[] APPLY_ORDER = InsideBlockEffectType.values();
      private static final int APPLY_ORDER_LENGTH = APPLY_ORDER.length;
      private static final int NO_STEP = -1;
      private int flags = 0;
      private final InsideBlockEffectApplier.StepBasedCollector.StepEffectList[] stepEffectLists = new InsideBlockEffectApplier.StepBasedCollector.StepEffectList[APPLY_ORDER_LENGTH];
      private Consumer<Entity>[] finalEffects;
      private int finalEffectsSize;
      private int globalEffectCount;
      private int lastStep;
      private BlockPos currentBlockPos;

      public StepBasedCollector() {
         for (int itr = 0; itr < APPLY_ORDER_LENGTH; itr++) {
            this.stepEffectLists[itr] = new InsideBlockEffectApplier.StepBasedCollector.StepEffectList();
         }

         this.finalEffects = new Consumer[256];
         this.finalEffectsSize = 0;
         this.globalEffectCount = APPLY_ORDER_LENGTH;
         this.lastStep = -1;
         this.currentBlockPos = null;
      }

      public void advanceStep(int step, BlockPos pos) {
         this.currentBlockPos = pos;
         if (this.lastStep != step) {
            this.lastStep = step;
            this.flushStep();
         }
      }

      public void applyAndClear(Entity entity) {
         this.flushStep();

         for (int itr = 0; itr < this.finalEffectsSize; itr++) {
            if (!entity.isAlive()) {
               while (itr < this.finalEffectsSize) {
                  this.finalEffects[itr++] = null;
               }
               break;
            }

            this.finalEffects[itr].accept(entity);
            this.finalEffects[itr] = null;
         }

         this.finalEffectsSize = 0;
         this.lastStep = -1;
      }

      private void flushStep() {
         int flags = this.flags;
         if (flags != 0) {
            int newLen = this.finalEffectsSize + this.globalEffectCount;
            if (this.finalEffects.length <= newLen) {
               this.grow(newLen);
            }

            Consumer<Entity>[] finalArr = this.finalEffects;
            InsideBlockEffectApplier.StepBasedCollector.StepEffectList[] stepEffectListArr = this.stepEffectLists;
            int out = this.finalEffectsSize;
            int itr = 0;

            for (int len = stepEffectListArr.length; itr < len; itr++) {
               if ((1 << itr & flags) != 0) {
                  InsideBlockEffectApplier.StepBasedCollector.StepEffectList stepEffectList = stepEffectListArr[itr];
                  SmallConsumerArrayList before = stepEffectList.beforeEffectsInStep;
                  int beforeSize = before.size;
                  if (beforeSize > 0) {
                     Consumer<Entity>[] source = before.a;

                     for (int beforeItr = 0; beforeItr < beforeSize; beforeItr++) {
                        finalArr[out++] = source[beforeItr];
                        source[beforeItr] = null;
                     }

                     before.size = 0;
                     this.globalEffectCount -= beforeSize;
                  }

                  Consumer<Entity> effect = stepEffectList.effectsInStep;
                  if (effect != null) {
                     stepEffectList.effectsInStep = null;
                     finalArr[out++] = effect;
                  }

                  SmallConsumerArrayList after = stepEffectList.afterEffectsInStep;
                  int afterSize = after.size;
                  if (afterSize > 0) {
                     Consumer<Entity>[] source = after.a;

                     for (int afterItr = 0; afterItr < afterSize; afterItr++) {
                        finalArr[out++] = source[afterItr];
                        source[afterItr] = null;
                     }

                     after.size = 0;
                     this.globalEffectCount -= afterSize;
                  }
               }
            }

            this.finalEffectsSize = out;
            this.flags = 0;
         }
      }

      private void grow(int newLen) {
         Consumer<Entity>[] copy = new Consumer[Integer.highestOneBit(newLen - 1) << 1];
         System.arraycopy(this.finalEffects, 0, copy, 0, this.finalEffectsSize);
         this.finalEffects = copy;
      }

      @Override
      public void apply(InsideBlockEffectType type) {
         int ordinal = type.ordinal;
         this.stepEffectLists[ordinal].effectsInStep = this.recorded(type);
         this.flags |= 1 << ordinal;
      }

      @Override
      public void runBefore(InsideBlockEffectType type, Consumer<Entity> effect) {
         int ordinal = type.ordinal;
         this.stepEffectLists[ordinal].beforeEffectsInStep.add(effect);
         this.flags |= 1 << ordinal;
         this.globalEffectCount++;
      }

      @Override
      public void runAfter(InsideBlockEffectType type, Consumer<Entity> effect) {
         int ordinal = type.ordinal;
         this.stepEffectLists[ordinal].afterEffectsInStep.add(effect);
         this.flags |= 1 << ordinal;
         this.globalEffectCount++;
      }

      private Consumer<Entity> recorded(InsideBlockEffectType type) {
         return new InsideBlockEffectApplier.StepBasedCollector.RecordedEffect(this.currentBlockPos.immutable(), type.effect());
      }

      record RecordedEffect(BlockPos blockPos, InsideBlockEffectType.Applier applier) implements Consumer<Entity> {
         public void accept(Entity entity) {
            this.applier.affect(entity, this.blockPos);
         }
      }

      private static final class StepEffectList {
         Consumer<Entity> effectsInStep;
         final SmallConsumerArrayList beforeEffectsInStep = new SmallConsumerArrayList();
         final SmallConsumerArrayList afterEffectsInStep = new SmallConsumerArrayList();
      }
   }
}
