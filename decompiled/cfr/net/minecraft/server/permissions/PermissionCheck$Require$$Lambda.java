/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.permissions;

import java.util.function.Function;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionCheck;

final class PermissionCheck$Require$$Lambda
implements Function {
    private static transient /* synthetic */ String LRxjjrQXiB = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PermissionCheck$Require$$Lambda() {
    }

    public Object apply(Object object) {
        return new PermissionCheck.Require((Permission)object);
    }
}

