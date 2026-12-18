// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.serialization.codecs;

import java.util.Collection;
import java.util.ArrayList;
import java.util.stream.Stream;
import com.mojang.datafixers.util.Unit;
import java.util.function.Consumer;
import java.util.Objects;
import com.mojang.serialization.Lifecycle;
import com.mojang.datafixers.util.Pair;
import java.util.Iterator;
import com.mojang.serialization.ListBuilder;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.DataResult;
import java.util.List;
import com.mojang.serialization.Codec;

record ListCodec<E>(Codec<E> elementCodec, int minSize, int maxSize) implements Codec<List<E>> {
    private <R> DataResult<R> createTooShortError(final int size) {
        return DataResult.error(() -> "List is too short: " + size + ", expected range [" + this.minSize + "-" + this.maxSize);
    }
    
    private <R> DataResult<R> createTooLongError(final int size) {
        return DataResult.error(() -> "List is too long: " + size + ", expected range [" + this.minSize + "-" + this.maxSize);
    }
    
    @Override
    public <T> DataResult<T> encode(final List<E> input, final DynamicOps<T> ops, final T prefix) {
        if (input.size() < this.minSize) {
            return this.createTooShortError(input.size());
        }
        if (input.size() > this.maxSize) {
            return this.createTooLongError(input.size());
        }
        final ListBuilder<T> builder = ops.listBuilder();
        for (final E element : input) {
            builder.add(this.elementCodec.encodeStart(ops, element));
        }
        return builder.build(prefix);
    }
    
    @Override
    public <T> DataResult<Pair<List<E>, T>> decode(final DynamicOps<T> ops, final T input) {
        return ops.getList(input).setLifecycle(Lifecycle.stable()).flatMap(stream -> {
            final DecoderState obj;
            final DecoderState<Object> decoder = obj = new DecoderState(ops);
            Objects.requireNonNull(obj);
            stream.accept(obj::accept);
            return decoder.build();
        });
    }
    
    @Override
    public String toString() {
        return "ListCodec[" + String.valueOf(this.elementCodec);
    }
    
    private class DecoderState<T>
    {
        private static final DataResult<Unit> INITIAL_RESULT;
        private final DynamicOps<T> ops;
        private final List<E> elements;
        private final Stream.Builder<T> failed;
        private DataResult<Unit> result;
        private int totalCount;
        
        private DecoderState(final DynamicOps<T> ops) {
            this.elements = new ArrayList<E>();
            this.failed = Stream.builder();
            this.result = DecoderState.INITIAL_RESULT;
            this.ops = ops;
        }
        
        public void accept(final T value) {
            ++this.totalCount;
            if (this.elements.size() >= ListCodec.this.maxSize) {
                this.failed.add(value);
                return;
            }
            final DataResult<Pair<E, T>> elementResult = ListCodec.this.elementCodec.decode(this.ops, value);
            elementResult.error().ifPresent(error -> this.failed.add((T)value));
            elementResult.resultOrPartial().ifPresent(pair -> this.elements.add(pair.getFirst()));
            this.result = this.result.apply2stable((result, element) -> result, (DataResult<Pair>)elementResult);
        }
        
        public DataResult<Pair<List<E>, T>> build() {
            if (this.elements.size() < ListCodec.this.minSize) {
                return ListCodec.this.createTooShortError(this.elements.size());
            }
            final T errors = this.ops.createList(this.failed.build());
            final Pair<List<E>, T> pair = Pair.of(List.copyOf((Collection<? extends E>)this.elements), errors);
            if (this.totalCount > ListCodec.this.maxSize) {
                this.result = ListCodec.this.createTooLongError(this.totalCount);
            }
            return this.result.map(ignored -> pair).setPartial(pair);
        }
        
        static {
            INITIAL_RESULT = DataResult.success(Unit.INSTANCE, Lifecycle.stable());
        }
    }
}
