// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity;

import com.universeprojects.util.collection.lists.SmallConsumerArrayList;
import net.minecraft.core.BlockPos;
import java.util.function.Consumer;

public interface InsideBlockEffectApplier
{
    public static final InsideBlockEffectApplier NOOP = new InsideBlockEffectApplier() {
        @Override
        public void apply(final InsideBlockEffectType type) {
        }
        
        @Override
        public void runBefore(final InsideBlockEffectType type, final Consumer<Entity> effect) {
        }
        
        @Override
        public void runAfter(final InsideBlockEffectType type, final Consumer<Entity> effect) {
        }
    };
    
    void apply(final InsideBlockEffectType p0);
    
    void runBefore(final InsideBlockEffectType p0, final Consumer<Entity> p1);
    
    void runAfter(final InsideBlockEffectType p0, final Consumer<Entity> p1);
    
    public static class StepBasedCollector implements InsideBlockEffectApplier
    {
        private static final InsideBlockEffectType[] APPLY_ORDER;
        private static final int APPLY_ORDER_LENGTH;
        private static final int NO_STEP = -1;
        private int flags;
        private final StepEffectList[] stepEffectLists;
        private Consumer<Entity>[] finalEffects;
        private int finalEffectsSize;
        private int globalEffectCount;
        private int lastStep;
        private BlockPos currentBlockPos;
        
        public StepBasedCollector() {
            this.flags = 0;
            this.stepEffectLists = new StepEffectList[StepBasedCollector.APPLY_ORDER_LENGTH];
            for (int itr = 0; itr < StepBasedCollector.APPLY_ORDER_LENGTH; ++itr) {
                this.stepEffectLists[itr] = new StepEffectList();
            }
            this.finalEffects = new Consumer[256];
            this.finalEffectsSize = 0;
            this.globalEffectCount = StepBasedCollector.APPLY_ORDER_LENGTH;
            this.lastStep = -1;
            this.currentBlockPos = null;
        }
        
        public void advanceStep(final int step, final BlockPos pos) {
            this.currentBlockPos = pos;
            if (this.lastStep != step) {
                this.lastStep = step;
                this.flushStep();
            }
        }
        
        public void applyAndClear(final Entity entity) {
            this.flushStep();
            for (int itr = 0; itr < this.finalEffectsSize; ++itr) {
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
            final int flags = this.flags;
            if (flags == 0) {
                return;
            }
            final int newLen = this.finalEffectsSize + this.globalEffectCount;
            if (this.finalEffects.length <= newLen) {
                this.grow(newLen);
            }
            final Consumer<Entity>[] finalArr = this.finalEffects;
            final StepEffectList[] stepEffectListArr = this.stepEffectLists;
            int out = this.finalEffectsSize;
            for (int itr = 0, len = stepEffectListArr.length; itr < len; ++itr) {
                if ((1 << itr & flags) != 0x0) {
                    final StepEffectList stepEffectList = stepEffectListArr[itr];
                    final SmallConsumerArrayList before = stepEffectList.beforeEffectsInStep;
                    final int beforeSize = before.size;
                    if (beforeSize > 0) {
                        final Consumer<Entity>[] source = before.a;
                        for (int beforeItr = 0; beforeItr < beforeSize; ++beforeItr) {
                            finalArr[out++] = source[beforeItr];
                            source[beforeItr] = null;
                        }
                        before.size = 0;
                        this.globalEffectCount -= beforeSize;
                    }
                    final Consumer<Entity> effect = stepEffectList.effectsInStep;
                    if (effect != null) {
                        stepEffectList.effectsInStep = null;
                        finalArr[out++] = effect;
                    }
                    final SmallConsumerArrayList after = stepEffectList.afterEffectsInStep;
                    final int afterSize = after.size;
                    if (afterSize > 0) {
                        final Consumer<Entity>[] source2 = after.a;
                        for (int afterItr = 0; afterItr < afterSize; ++afterItr) {
                            finalArr[out++] = source2[afterItr];
                            source2[afterItr] = null;
                        }
                        after.size = 0;
                        this.globalEffectCount -= afterSize;
                    }
                }
            }
            this.finalEffectsSize = out;
            this.flags = 0;
        }
        
        private void grow(final int newLen) {
            final Consumer<Entity>[] copy = new Consumer[Integer.highestOneBit(newLen - 1) << 1];
            System.arraycopy(this.finalEffects, 0, copy, 0, this.finalEffectsSize);
            this.finalEffects = copy;
        }
        
        @Override
        public void apply(final InsideBlockEffectType type) {
            final int ordinal = type.ordinal;
            this.stepEffectLists[ordinal].effectsInStep = this.recorded(type);
            this.flags |= 1 << ordinal;
        }
        
        @Override
        public void runBefore(final InsideBlockEffectType type, final Consumer<Entity> effect) {
            final int ordinal = type.ordinal;
            this.stepEffectLists[ordinal].beforeEffectsInStep.add(effect);
            this.flags |= 1 << ordinal;
            ++this.globalEffectCount;
        }
        
        @Override
        public void runAfter(final InsideBlockEffectType type, final Consumer<Entity> effect) {
            final int ordinal = type.ordinal;
            this.stepEffectLists[ordinal].afterEffectsInStep.add(effect);
            this.flags |= 1 << ordinal;
            ++this.globalEffectCount;
        }
        
        private Consumer<Entity> recorded(final InsideBlockEffectType type) {
            return new RecordedEffect(this.currentBlockPos.immutable(), type.effect());
        }
        
        static {
            APPLY_ORDER = InsideBlockEffectType.values();
            APPLY_ORDER_LENGTH = StepBasedCollector.APPLY_ORDER.length;
        }
        
        private static final class StepEffectList
        {
            Consumer<Entity> effectsInStep;
            final SmallConsumerArrayList beforeEffectsInStep;
            final SmallConsumerArrayList afterEffectsInStep;
            
            private StepEffectList() {
                this.beforeEffectsInStep = new SmallConsumerArrayList();
                this.afterEffectsInStep = new SmallConsumerArrayList();
            }
        }
        
        record RecordedEffect(BlockPos blockPos, InsideBlockEffectType.Applier applier) implements Consumer<Entity> {
            @Override
            public void accept(final Entity entity) {
                this.applier.affect(entity, this.blockPos);
            }
        }
    }
}
