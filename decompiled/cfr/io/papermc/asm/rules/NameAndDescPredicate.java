/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.asm.rules;

@FunctionalInterface
public interface NameAndDescPredicate {
    public boolean test(String var1, String var2);

    default public NameAndDescPredicate and(NameAndDescPredicate other) {
        return (name, desc) -> this.test(name, desc) && other.test(name, desc);
    }

    default public NameAndDescPredicate or(NameAndDescPredicate other) {
        return (name, desc) -> this.test(name, desc) || other.test(name, desc);
    }
}

