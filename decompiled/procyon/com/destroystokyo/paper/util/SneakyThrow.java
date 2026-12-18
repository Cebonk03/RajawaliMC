// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.util;

import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Internal
public final class SneakyThrow
{
    public static void sneaky(final Throwable exception) {
        throwSneaky(exception);
    }
    
    private static <T extends Throwable> void throwSneaky(final Throwable exception) throws T, Throwable {
        throw exception;
    }
}
