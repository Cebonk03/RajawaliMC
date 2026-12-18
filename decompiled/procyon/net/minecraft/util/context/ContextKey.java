// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.context;

import net.minecraft.resources.Identifier;

public class ContextKey<T>
{
    private final Identifier name;
    public static int CONTEXT_KEY_COUNTER;
    public final int id;
    
    public ContextKey(final Identifier name) {
        this.id = ContextKey.CONTEXT_KEY_COUNTER++;
        this.name = name;
    }
    
    public static <T> ContextKey<T> vanilla(final String name) {
        return new ContextKey<T>(Identifier.withDefaultNamespace(name));
    }
    
    public Identifier name() {
        return this.name;
    }
    
    @Override
    public String toString() {
        return "<parameter " + String.valueOf(this.name);
    }
    
    static {
        ContextKey.CONTEXT_KEY_COUNTER = 0;
    }
}
