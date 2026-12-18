// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.commons.lang3.tuple;

import java.util.Objects;
import java.util.Map;

public class ImmutablePair<L, R> extends Pair<L, R>
{
    public static final ImmutablePair<?, ?>[] EMPTY_ARRAY;
    private static final ImmutablePair NULL;
    private static final long serialVersionUID = 4954918890077093841L;
    public final L left;
    public final R right;
    
    public static <L, R> ImmutablePair<L, R>[] emptyArray() {
        return (ImmutablePair<L, R>[])ImmutablePair.EMPTY_ARRAY;
    }
    
    public static <L, R> Pair<L, R> left(final L left) {
        return (Pair<L, R>)of(left, (Object)null);
    }
    
    public static <L, R> ImmutablePair<L, R> nullPair() {
        return ImmutablePair.NULL;
    }
    
    public static <L, R> ImmutablePair<L, R> of(final L left, final R right) {
        return (left != null || right != null) ? new ImmutablePair<L, R>(left, right) : nullPair();
    }
    
    public static <L, R> ImmutablePair<L, R> of(final Map.Entry<L, R> pair) {
        return (pair != null) ? new ImmutablePair<L, R>(pair.getKey(), pair.getValue()) : nullPair();
    }
    
    public static <L, R> ImmutablePair<L, R> ofNonNull(final L left, final R right) {
        return (ImmutablePair<L, R>)of((Object)Objects.requireNonNull((L)left, "left"), (Object)Objects.requireNonNull((R)right, "right"));
    }
    
    public static <L, R> Pair<L, R> right(final R right) {
        return (Pair<L, R>)of((Object)null, right);
    }
    
    public ImmutablePair(final L left, final R right) {
        this.left = left;
        this.right = right;
    }
    
    @Override
    public L getLeft() {
        return this.left;
    }
    
    @Override
    public R getRight() {
        return this.right;
    }
    
    @Override
    public R setValue(final R value) {
        throw new UnsupportedOperationException();
    }
    
    static {
        EMPTY_ARRAY = new ImmutablePair[0];
        NULL = new ImmutablePair(null, null);
    }
}
