// 
// Decompiled by Procyon v0.6.0
// 

package com.google.gson.internal;

import java.lang.reflect.AccessibleObject;
import java.util.Iterator;
import com.google.gson.ReflectionAccessFilter;
import java.util.List;

public class ReflectionAccessFilterHelper
{
    private ReflectionAccessFilterHelper() {
    }
    
    public static boolean isJavaType(final Class<?> c) {
        return isJavaType(c.getName());
    }
    
    private static boolean isJavaType(final String className) {
        return className.startsWith("java.") || className.startsWith("javax.");
    }
    
    public static boolean isAndroidType(final Class<?> c) {
        return isAndroidType(c.getName());
    }
    
    private static boolean isAndroidType(final String className) {
        return className.startsWith("android.") || className.startsWith("androidx.") || isJavaType(className);
    }
    
    public static boolean isAnyPlatformType(final Class<?> c) {
        final String className = c.getName();
        return isAndroidType(className) || className.startsWith("kotlin.") || className.startsWith("kotlinx.") || className.startsWith("scala.");
    }
    
    public static ReflectionAccessFilter.FilterResult getFilterResult(final List<ReflectionAccessFilter> reflectionFilters, final Class<?> c) {
        for (final ReflectionAccessFilter filter : reflectionFilters) {
            final ReflectionAccessFilter.FilterResult result = filter.check((Class)c);
            if (result != ReflectionAccessFilter.FilterResult.INDECISIVE) {
                return result;
            }
        }
        return ReflectionAccessFilter.FilterResult.ALLOW;
    }
    
    public static boolean canAccess(final AccessibleObject accessibleObject, final Object object) {
        return ReflectionAccessFilterHelper.AccessChecker.INSTANCE.canAccess(accessibleObject, object);
    }
}
