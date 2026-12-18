// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.datafixers.util;

import java.util.stream.Collectors;
import java.util.Map;
import java.util.stream.Collector;
import java.util.function.Function;
import java.util.Objects;
import com.mojang.datafixers.kinds.App;

public class Pair<F, S> implements App<Pair.Mu<S>, F>
{
    private final F first;
    private final S second;
    
    public static <F, S> Pair<F, S> unbox(final App<Pair.Mu<S>, F> box) {
        return (Pair)box;
    }
    
    public Pair(final F first, final S second) {
        this.first = first;
        this.second = second;
    }
    
    public F getFirst() {
        return this.first;
    }
    
    public S getSecond() {
        return this.second;
    }
    
    public Pair<S, F> swap() {
        return of(this.second, this.first);
    }
    
    @Override
    public String toString() {
        return "(" + String.valueOf(this.first) + ", " + String.valueOf(this.second);
    }
    
    @Override
    public boolean equals(final Object obj) {
        if (!(obj instanceof Pair)) {
            return false;
        }
        final Pair<?, ?> other = (Pair<?, ?>)obj;
        return Objects.equals(this.first, other.first) && Objects.equals(this.second, other.second);
    }
    
    @Override
    public int hashCode() {
        return com.google.common.base.Objects.hashCode(this.first, this.second);
    }
    
    public <F2> Pair<F2, S> mapFirst(final Function<? super F, ? extends F2> function) {
        return of((F2)function.apply(this.first), this.second);
    }
    
    public <S2> Pair<F, S2> mapSecond(final Function<? super S, ? extends S2> function) {
        return of(this.first, (S2)function.apply(this.second));
    }
    
    public static <F, S> Pair<F, S> of(final F first, final S second) {
        return new Pair<F, S>(first, second);
    }
    
    public static <F, S> Collector<Pair<F, S>, ?, Map<F, S>> toMap() {
        return Collectors.toMap((Function<? super Pair<F, S>, ? extends F>)Pair::getFirst, (Function<? super Pair<F, S>, ? extends S>)Pair::getSecond);
    }
}
