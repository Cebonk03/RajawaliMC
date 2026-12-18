// 
// Decompiled by Procyon v0.6.0
// 

package net.neoforged.art.api;

import java.util.function.Consumer;
import net.neoforged.art.internal.RenamerBuilder;
import java.io.File;
import java.io.Closeable;

public interface Renamer extends Closeable
{
    void run(final File p0, final File p1);
    
    default Builder builder() {
        return new RenamerBuilder();
    }
    
    public interface Builder
    {
        Builder lib(final File p0);
        
        Builder map(final File p0);
        
        Builder addClassProvider(final ClassProvider p0);
        
        Builder withJvmClasspath();
        
        Builder add(final Transformer p0);
        
        Builder add(final Transformer.Factory p0);
        
        Builder threads(final int p0);
        
        Builder logger(final Consumer<String> p0);
        
        Builder debug(final Consumer<String> p0);
        
        Builder setCollectAbstractParams(final boolean p0);
        
        Renamer build();
    }
}
