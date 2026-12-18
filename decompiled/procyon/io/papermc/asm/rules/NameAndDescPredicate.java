// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.asm.rules;

@FunctionalInterface
public interface NameAndDescPredicate
{
    boolean test(final String name, final String desc);
    
    default NameAndDescPredicate and(final NameAndDescPredicate other) {
        return (name, desc) -> this.test(name, desc) && other.test(name, desc);
    }
    
    default NameAndDescPredicate or(final NameAndDescPredicate other) {
        return (name, desc) -> this.test(name, desc) || other.test(name, desc);
    }
}
