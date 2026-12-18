/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.util;

import com.sun.security.auth.module.NTSystem;
import com.sun.security.auth.module.UnixSystem;
import java.awt.Color;
import java.util.Set;
import org.apache.commons.lang3.SystemUtils;

public class ServerEnvironment {
    private static final boolean RUNNING_AS_ROOT_OR_ADMIN = SystemUtils.IS_OS_WINDOWS ? Set.of(new NTSystem().getGroupIDs()).contains("S-1-16-12288") : new UnixSystem().getUid() == 0L;
    private static final String WINDOWS_HIGH_INTEGRITY_LEVEL = "S-1-16-12288";
    private static transient /* synthetic */ String mbQjEeSXkb = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static boolean userIsRootOrAdmin() {
        return RUNNING_AS_ROOT_OR_ADMIN;
    }

    public static String awtDependencyCheck() {
        try {
            new Color(0);
        }
        catch (UnsatisfiedLinkError e) {
            return e.getClass().getName() + ": " + e.getMessage();
        }
        return null;
    }
}

