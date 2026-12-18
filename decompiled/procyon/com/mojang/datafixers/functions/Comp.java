// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.datafixers.functions;

import com.mojang.serialization.DynamicOps;
import java.util.List;
import java.util.Collection;
import java.util.Collections;
import java.util.ArrayList;
import java.util.Optional;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.Arrays;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.types.Func;
import com.mojang.datafixers.types.Type;
import java.util.function.Function;

final class Comp<A, B> extends PointFree<Function<A, B>>
{
    protected final PointFree<? extends Function<?, ?>>[] functions;
    private final Type<Function<A, B>> type;
    
    protected Comp(final PointFree<? extends Function<?, ?>>... functions) {
        this.functions = functions;
        final PointFree<? extends Function<?, ?>> first = functions[0];
        final PointFree<? extends Function<?, ?>> last = functions[functions.length - 1];
        this.type = DSL.func(((Func)last.type()).first(), ((Func)first.type()).second());
    }
    
    protected Comp(final PointFree<? extends Function<?, ?>>[] functions, final Type<Function<A, B>> type) {
        this.functions = functions;
        this.type = type;
    }
    
    @Override
    public Type<Function<A, B>> type() {
        return this.type;
    }
    
    @Override
    public String toString(final int level) {
        final String content = Arrays.stream(this.functions).map(function -> function.toString(level + 1)).collect((Collector<? super Object, ?, String>)Collectors.joining("\n" + PointFree.indent(level + 1) + "\u25e6\n" + PointFree.indent(level + 1)));
        return "(\n" + PointFree.indent(level + 1) + content + "\n" + PointFree.indent(level);
    }
    
    public Optional<? extends PointFree<Function<A, B>>> all(final PointFreeRule rule) {
        final List<PointFree<? extends Function<?, ?>>> newFunctions = new ArrayList<PointFree<? extends Function<?, ?>>>(this.functions.length);
        boolean rewritten = false;
        for (final PointFree<? extends Function<?, ?>> function : this.functions) {
            final PointFree<? extends Function<?, ?>> rewrite = rule.rewriteOrNop(function);
            if (rewrite != function) {
                rewritten = true;
                if (rewrite instanceof final Comp comp2) {
                    final Comp<?, ?> comp = comp2;
                    Collections.addAll(newFunctions, comp.functions);
                }
                else {
                    newFunctions.add(rewrite);
                }
            }
            else {
                newFunctions.add(function);
            }
        }
        return Optional.of(rewritten ? new Comp(newFunctions.toArray(PointFree[]::new), (Type<Function<Object, Object>>)this.type) : this);
    }
    
    public Optional<? extends PointFree<Function<A, B>>> one(final PointFreeRule rule) {
        int i = 0;
        while (i < this.functions.length) {
            final PointFree<? extends Function<?, ?>> function = this.functions[i];
            final Optional<? extends PointFree<? extends Function<?, ?>>> rewrite = rule.rewrite(function);
            if (rewrite.isPresent()) {
                final PointFree<? extends Function<?, ?>> value = (PointFree<? extends Function<?, ?>>)rewrite.get();
                if (value instanceof Comp) {
                    final Comp<?, ?> comp = (Comp<?, ?>)value;
                    final PointFree<? extends Function<?, ?>>[] newFunctions = new PointFree[this.functions.length - 1 + comp.functions.length];
                    System.arraycopy(this.functions, 0, newFunctions, 0, i);
                    System.arraycopy(comp.functions, 0, newFunctions, i, comp.functions.length);
                    System.arraycopy(this.functions, i + 1, newFunctions, i + comp.functions.length, this.functions.length - i - 1);
                    return Optional.of(new Comp(newFunctions, this.type));
                }
                final PointFree<? extends Function<?, ?>>[] newFunctions = Arrays.copyOf(this.functions, this.functions.length);
                newFunctions[i] = (PointFree)rewrite.get();
                return Optional.of(new Comp(newFunctions, this.type));
            }
            else {
                ++i;
            }
        }
        return Optional.empty();
    }
    
    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || this.getClass() != o.getClass()) {
            return false;
        }
        final Comp<?, ?> comp = (Comp<?, ?>)o;
        return Arrays.equals(this.functions, comp.functions);
    }
    
    @Override
    public int hashCode() {
        return Arrays.hashCode(this.functions);
    }
    
    @Override
    public Function<DynamicOps<?>, Function<A, B>> eval() {
        return (Function<DynamicOps<?>, Function<A, B>>)(ops -> input -> {
            Object value = input;
            for (int i = this.functions.length - 1; i >= 0; --i) {
                final PointFree<? extends Function<?, ?>> f = this.functions[i];
                value = applyUnchecked((Function<Object, Object>)f.evalCached().apply(ops), value);
            }
            return value;
        });
    }
    
    private static <A, B> B applyUnchecked(final Function<A, B> function, final Object input) {
        return function.apply((A)input);
    }
}
