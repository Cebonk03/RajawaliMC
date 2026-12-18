/*
 * Decompiled with CFR 0.152.
 */
package com.google.common.collect;

import com.google.common.collect.CollectSpliterators;
import java.util.Comparator;
import java.util.Spliterator;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;
import org.jspecify.annotations.Nullable;

final class CollectSpliterators$1WithCharacteristics$$Lambda
implements IntConsumer {
    private final Consumer arg$1;
    private final IntFunction arg$2;
    private static transient /* synthetic */ String BOfmvkxedF = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private CollectSpliterators$1WithCharacteristics$$Lambda(Consumer consumer, IntFunction intFunction) {
        this.arg$1 = consumer;
        this.arg$2 = intFunction;
    }

    @Override
    public void accept(int n) {
        final class WithCharacteristics
        implements Spliterator<T> {
            private final Spliterator.OfInt delegate;
            final /* synthetic */ IntFunction val$function;
            final /* synthetic */ int val$extraCharacteristics;
            final /* synthetic */ Comparator val$comparator;
            private static transient /* synthetic */ String GNBDrqWBuN = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            WithCharacteristics(Spliterator.OfInt delegate) {
                this.val$function = intFunction;
                this.val$extraCharacteristics = n;
                this.val$comparator = comparator;
                this.delegate = delegate;
            }

            public boolean tryAdvance(Consumer<? super T> action) {
                return this.delegate.tryAdvance((int i) -> action.accept((T)this.val$function.apply(i)));
            }

            public void forEachRemaining(Consumer<? super T> action) {
                this.delegate.forEachRemaining((int i) -> action.accept((T)this.val$function.apply(i)));
            }

            public @Nullable Spliterator<T> trySplit() {
                Spliterator.OfInt split = this.delegate.trySplit();
                return split == null ? null : new WithCharacteristics(split);
            }

            public long estimateSize() {
                return this.delegate.estimateSize();
            }

            public int characteristics() {
                return 0x4050 | this.val$extraCharacteristics;
            }

            public @Nullable Comparator<? super T> getComparator() {
                if (this.hasCharacteristics(4)) {
                    return this.val$comparator;
                }
                throw new IllegalStateException();
            }
        }
        WithCharacteristics.lambda$forEachRemaining$0(this.arg$1, this.arg$2, n);
    }
}

