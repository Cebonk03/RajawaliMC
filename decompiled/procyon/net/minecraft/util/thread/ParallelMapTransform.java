// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.thread;

import net.minecraft.util.Mth;
import java.util.HashMap;
import net.minecraft.util.Util;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.BiFunction;
import java.util.Map;

public class ParallelMapTransform
{
    private static final int DEFAULT_TASKS_PER_THREAD = 16;
    
    public static <K, U, V> CompletableFuture<Map<K, V>> schedule(final Map<K, U> inputs, final BiFunction<K, U, V> operation, final int maxTasksPerBatch, final Executor executor) {
        final int size = inputs.size();
        if (size == 0) {
            return CompletableFuture.completedFuture(Map.of());
        }
        if (size == 1) {
            final Map.Entry<K, U> entry = inputs.entrySet().iterator().next();
            final K key = entry.getKey();
            final U value = entry.getValue();
            return CompletableFuture.supplyAsync(() -> {
                final Object object = operation.apply(key, value);
                return (object != null) ? Map.of(key, object) : Map.of();
            }, executor);
        }
        final SplitterBase<K, U, V> splitterBase = (SplitterBase<K, U, V>)((size <= maxTasksPerBatch) ? new SingleTaskSplitter<K, U, V>((BiFunction<Object, Object, Object>)operation, size) : new BatchedTaskSplitter<K, U, V>((BiFunction<Object, Object, Object>)operation, size, maxTasksPerBatch));
        return splitterBase.scheduleTasks(inputs, executor);
    }
    
    public static <K, U, V> CompletableFuture<Map<K, V>> schedule(final Map<K, U> inputs, final BiFunction<K, U, V> operation, final Executor executor) {
        final int i = Util.maxAllowedExecutorThreads() * 16;
        return schedule(inputs, operation, i, executor);
    }
    
    static class BatchedTaskSplitter<K, U, V> extends SplitterBase<K, U, V>
    {
        private final Map<K, V> result;
        private final int batchSize;
        private final int firstUndersizedBatchIndex;
        
        BatchedTaskSplitter(final BiFunction<K, U, V> operation, final int containerSize, final int numBatches) {
            super(operation, containerSize, numBatches);
            this.result = new HashMap<K, V>(containerSize);
            this.batchSize = Mth.positiveCeilDiv(containerSize, numBatches);
            final int i = this.batchSize * numBatches;
            final int i2 = i - containerSize;
            this.firstUndersizedBatchIndex = numBatches - i2;
            assert this.firstUndersizedBatchIndex > 0 && this.firstUndersizedBatchIndex <= numBatches;
        }
        
        @Override
        protected CompletableFuture<?> scheduleBatch(final Container<K, U, V> container, final int lastScheduledIndex, final int currentIndex, final Executor executor) {
            final int i = currentIndex - lastScheduledIndex;
            assert i == this.batchSize - 1;
            return CompletableFuture.runAsync(createTask(this.result, lastScheduledIndex, currentIndex, container), executor);
        }
        
        @Override
        protected int batchSize(final int batchIndex) {
            return (batchIndex < this.firstUndersizedBatchIndex) ? this.batchSize : (this.batchSize - 1);
        }
        
        private static <K, U, V> Runnable createTask(final Map<K, V> result, final int lastScheduledIndex, final int currentIndex, final Container<K, U, V> container) {
            return () -> {
                for (int i = lastScheduledIndex; i < currentIndex; ++i) {
                    container.applyOperation(i);
                }
                synchronized (result) {
                    for (int i2 = lastScheduledIndex; i2 < currentIndex; ++i2) {
                        container.copyOut(i2, result);
                    }
                }
            };
        }
        
        @Override
        protected CompletableFuture<Map<K, V>> scheduleFinalOperation(final CompletableFuture<?> future, final Container<K, U, V> container) {
            final Map<K, V> map = this.result;
            return future.thenApply(object -> map);
        }
    }
    
    record Container<K, U, V>(BiFunction<K, U, V> operation, Object[] keys, Object[] values) {
        public Container(final BiFunction<K, U, V> operation, final int size) {
            this(operation, new Object[size], new Object[size]);
        }
        
        public void put(final int index, final K key, final U value) {
            this.keys[index] = key;
            this.values[index] = value;
        }
        
        private K key(final int index) {
            return (K)this.keys[index];
        }
        
        private V output(final int index) {
            return (V)this.values[index];
        }
        
        private U input(final int index) {
            return (U)this.values[index];
        }
        
        public void applyOperation(final int index) {
            this.values[index] = this.operation.apply(this.key(index), this.input(index));
        }
        
        public void copyOut(final int index, final Map<K, V> outputMap) {
            final V object = this.output(index);
            if (object != null) {
                final K object2 = this.key(index);
                outputMap.put(object2, object);
            }
        }
        
        public int size() {
            return this.keys.length;
        }
    }
    
    static class SingleTaskSplitter<K, U, V> extends SplitterBase<K, U, V>
    {
        SingleTaskSplitter(final BiFunction<K, U, V> operation, final int size) {
            super(operation, size, size);
        }
        
        @Override
        protected int batchSize(final int batchIndex) {
            return 1;
        }
        
        @Override
        protected CompletableFuture<?> scheduleBatch(final Container<K, U, V> container, final int lastScheduledIndex, final int currentIndex, final Executor executor) {
            assert lastScheduledIndex + 1 == currentIndex;
            return CompletableFuture.runAsync(() -> container.applyOperation(lastScheduledIndex), executor);
        }
        
        @Override
        protected CompletableFuture<Map<K, V>> scheduleFinalOperation(final CompletableFuture<?> future, final Container<K, U, V> container) {
            return future.thenApply(object -> {
                final Map<K, V> map = new HashMap<K, V>(container.size());
                for (int i = 0; i < container.size(); ++i) {
                    container.copyOut(i, map);
                }
                return map;
            });
        }
    }
    
    abstract static class SplitterBase<K, U, V>
    {
        private int lastScheduledIndex;
        private int currentIndex;
        private final CompletableFuture<?>[] tasks;
        private int batchIndex;
        private final Container<K, U, V> container;
        
        SplitterBase(final BiFunction<K, U, V> operation, final int containerSize, final int numBatches) {
            this.container = new Container<K, U, V>(operation, containerSize);
            this.tasks = new CompletableFuture[numBatches];
        }
        
        private int pendingBatchSize() {
            return this.currentIndex - this.lastScheduledIndex;
        }
        
        public CompletableFuture<Map<K, V>> scheduleTasks(final Map<K, U> inputs, final Executor executor) {
            inputs.forEach((key, value) -> {
                this.container.put(this.currentIndex++, (K)key, (U)value);
                if (this.pendingBatchSize() == this.batchSize(this.batchIndex)) {
                    this.tasks[this.batchIndex++] = this.scheduleBatch(this.container, this.lastScheduledIndex, this.currentIndex, executor);
                    this.lastScheduledIndex = this.currentIndex;
                }
                return;
            });
            assert this.currentIndex == this.container.size();
            assert this.lastScheduledIndex == this.currentIndex;
            assert this.batchIndex == this.tasks.length;
            return this.scheduleFinalOperation(CompletableFuture.allOf(this.tasks), this.container);
        }
        
        protected abstract int batchSize(final int p0);
        
        protected abstract CompletableFuture<?> scheduleBatch(final Container<K, U, V> p0, final int p1, final int p2, final Executor p3);
        
        protected abstract CompletableFuture<Map<K, V>> scheduleFinalOperation(final CompletableFuture<?> p0, final Container<K, U, V> p1);
    }
}
