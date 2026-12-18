// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether;

import java.util.function.Supplier;

public interface SessionData
{
    void set(final Object p0, final Object p1);
    
    boolean set(final Object p0, final Object p1, final Object p2);
    
    Object get(final Object p0);
    
    Object computeIfAbsent(final Object p0, final Supplier<Object> p1);
}
