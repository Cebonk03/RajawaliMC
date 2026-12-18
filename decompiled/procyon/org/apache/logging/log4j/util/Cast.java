// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.util;

@InternalApi
public final class Cast
{
    public static <T> T cast(final Object o) {
        if (o == null) {
            return null;
        }
        final T t = (T)o;
        return t;
    }
    
    private Cast() {
    }
}
