/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.permissions;

import java.util.function.Function;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionLevel;

final class Permission$HasCommandLevel$$Lambda
implements Function {
    private static transient /* synthetic */ String oLCNxcoCFt = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Permission$HasCommandLevel$$Lambda() {
    }

    public Object apply(Object object) {
        return new Permission.HasCommandLevel((PermissionLevel)object);
    }
}

