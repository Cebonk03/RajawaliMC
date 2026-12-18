// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.util;

import java.util.Collection;
import java.util.Collections;
import java.util.ArrayDeque;
import java.util.Deque;
import java.security.Permission;

final class PrivateSecurityManagerStackTraceUtil
{
    private static final PrivateSecurityManager SECURITY_MANAGER;
    
    private static boolean isCapable(final PrivateSecurityManager candidate) {
        if (candidate == null) {
            return false;
        }
        try {
            final Class<?>[] result = candidate.getClassContext();
            return result != null && result.length != 0;
        }
        catch (final Exception ignored) {
            return false;
        }
    }
    
    private static PrivateSecurityManager createPrivateSecurityManager() {
        PrivateSecurityManager psm;
        try {
            final SecurityManager sm = System.getSecurityManager();
            if (sm != null) {
                sm.checkPermission(new RuntimePermission("createSecurityManager"));
            }
            psm = new PrivateSecurityManager(null);
        }
        catch (final SecurityException ignored) {
            psm = null;
        }
        return psm;
    }
    
    private PrivateSecurityManagerStackTraceUtil() {
    }
    
    static boolean isEnabled() {
        return PrivateSecurityManagerStackTraceUtil.SECURITY_MANAGER != null;
    }
    
    static Deque<Class<?>> getCurrentStackTrace() {
        final Class<?>[] array = PrivateSecurityManagerStackTraceUtil.SECURITY_MANAGER.getClassContext();
        final Deque<Class<?>> classes = new ArrayDeque<Class<?>>(array.length);
        Collections.addAll(classes, array);
        return classes;
    }
    
    static {
        final PrivateSecurityManager candidate = createPrivateSecurityManager();
        if (isCapable(candidate)) {
            SECURITY_MANAGER = candidate;
        }
        else {
            SECURITY_MANAGER = null;
        }
    }
    
    private static final class PrivateSecurityManager extends SecurityManager
    {
        @Override
        protected Class<?>[] getClassContext() {
            return super.getClassContext();
        }
    }
}
