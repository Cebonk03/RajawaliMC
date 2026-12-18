// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.authlib.yggdrasil;

import java.util.List;
import java.util.Collection;
import java.util.function.Supplier;

public interface ServicesKeySet
{
    public static final ServicesKeySet EMPTY = type -> List.of();
    
    default ServicesKeySet lazy(final Supplier<ServicesKeySet> supplier) {
        return type -> supplier.get().keys(type);
    }
    
    Collection<ServicesKeyInfo> keys(final ServicesKeyType p0);
}
