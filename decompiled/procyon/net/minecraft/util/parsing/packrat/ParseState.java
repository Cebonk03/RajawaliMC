// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.parsing.packrat;

import java.util.Optional;

public interface ParseState<S>
{
    Scope scope();
    
    ErrorCollector<S> errorCollector();
    
    default <T> Optional<T> parseTopRule(final NamedRule<S, T> rule) {
        final T object = this.parse(rule);
        if (object != null) {
            this.errorCollector().finish(this.mark());
        }
        if (!this.scope().hasOnlySingleFrame()) {
            throw new IllegalStateException("Malformed scope: " + String.valueOf(this.scope()));
        }
        return Optional.ofNullable(object);
    }
    
     <T> T parse(final NamedRule<S, T> p0);
    
    S input();
    
    int mark();
    
    void restore(final int p0);
    
    Control acquireControl();
    
    void releaseControl();
    
    ParseState<S> silent();
}
