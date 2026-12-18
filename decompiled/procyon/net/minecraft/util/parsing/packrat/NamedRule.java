// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.parsing.packrat;

public interface NamedRule<S, T>
{
    Atom<T> name();
    
    Rule<S, T> value();
}
