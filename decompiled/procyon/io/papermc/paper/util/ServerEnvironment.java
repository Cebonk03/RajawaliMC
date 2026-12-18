// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.util;

import com.sun.security.auth.module.UnixSystem;
import java.util.Set;
import com.sun.security.auth.module.NTSystem;
import org.apache.commons.lang3.SystemUtils;
import java.awt.Color;

public class ServerEnvironment
{
    private static final boolean RUNNING_AS_ROOT_OR_ADMIN;
    private static final String WINDOWS_HIGH_INTEGRITY_LEVEL = "S-1-16-12288";
    
    public static boolean userIsRootOrAdmin() {
        return ServerEnvironment.RUNNING_AS_ROOT_OR_ADMIN;
    }
    
    public static String awtDependencyCheck() {
        try {
            new Color(0);
        }
        catch (final UnsatisfiedLinkError e) {
            return e.getClass().getName() + ": " + e.getMessage();
        }
        return null;
    }
    
    static {
        if (SystemUtils.IS_OS_WINDOWS) {
            RUNNING_AS_ROOT_OR_ADMIN = Set.of(new NTSystem().getGroupIDs()).contains("S-1-16-12288");
        }
        else {
            RUNNING_AS_ROOT_OR_ADMIN = (new UnixSystem().getUid() == 0L);
        }
    }
}
