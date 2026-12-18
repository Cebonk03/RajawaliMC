// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry;

import io.papermc.paper.registry.data.util.Conversions;

public interface PaperRegistryBuilder<M, T> extends RegistryBuilder<T>
{
    M build();
    
    @FunctionalInterface
    public interface Filler<M, T, B extends PaperRegistryBuilder<M, T>>
    {
        B fill(final Conversions p0, final M p1);
        
        default B create(final Conversions conversions) {
            return this.fill(conversions, null);
        }
    }
}
