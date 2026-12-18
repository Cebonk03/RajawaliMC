/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft;

import java.util.Objects;

@FunctionalInterface
public interface CharPredicate {
    public boolean test(char var1);

    default public CharPredicate and(CharPredicate predicate) {
        Objects.requireNonNull(predicate);
        return value -> this.test(value) && predicate.test(value);
    }

    default public CharPredicate negate() {
        return value -> !this.test(value);
    }

    default public CharPredicate or(CharPredicate predicate) {
        Objects.requireNonNull(predicate);
        return value -> this.test(value) || predicate.test(value);
    }
}

