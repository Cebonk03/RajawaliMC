// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.collect;

import java.util.Map;
import java.util.Collection;
import com.google.common.annotations.J2ktIncompatible;
import com.google.common.annotations.GwtIncompatible;
import com.google.common.annotations.GwtCompatible;

@GwtCompatible
final class EmptyImmutableListMultimap extends ImmutableListMultimap<Object, Object>
{
    static final EmptyImmutableListMultimap INSTANCE;
    @GwtIncompatible
    @J2ktIncompatible
    private static final long serialVersionUID = 0L;
    
    private EmptyImmutableListMultimap() {
        super(ImmutableMap.of(), 0);
    }
    
    @Override
    public ImmutableMap<Object, Collection<Object>> asMap() {
        return super.asMap();
    }
    
    private Object readResolve() {
        return EmptyImmutableListMultimap.INSTANCE;
    }
    
    static {
        INSTANCE = new EmptyImmutableListMultimap();
    }
}
