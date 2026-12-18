// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft;

import java.util.Objects;

@FunctionalInterface
public interface CharPredicate
{
    boolean test(final char p0);
    
    default CharPredicate and(final CharPredicate predicate) {
        Objects.requireNonNull(predicate);
        return value -> this.test(value) && predicate.test(value);
    }
    
    default CharPredicate negate() {
        return value -> !this.test(value);
    }
    
    default CharPredicate or(final CharPredicate predicate) {
        Objects.requireNonNull(predicate);
        return value -> this.test(value) || predicate.test(value);
    }
}
