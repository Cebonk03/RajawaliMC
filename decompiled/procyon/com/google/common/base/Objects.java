// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.base;

import com.google.common.annotations.GwtCompatible;

@GwtCompatible
public final class Objects extends ExtraObjectsMethodsForWeb
{
    public static boolean equal(final Object a, final Object b) {
        return java.util.Objects.equals(a, b);
    }
    
    public static int hashCode(final Object... objects) {
        return java.util.Objects.hash(objects);
    }
    
    private Objects() {
    }
}
