/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.permissions;

import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionSet;

final class PermissionSet$$Lambda
implements PermissionSet {
    private static transient /* synthetic */ String QcKkhecLZu = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PermissionSet$$Lambda() {
    }

    @Override
    public boolean hasPermission(Permission permission) {
        return PermissionSet.lambda$static$1(permission);
    }
}

