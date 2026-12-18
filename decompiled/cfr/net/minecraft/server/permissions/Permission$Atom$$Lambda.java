/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.permissions;

import java.util.function.Function;
import net.minecraft.resources.Identifier;
import net.minecraft.server.permissions.Permission;

final class Permission$Atom$$Lambda
implements Function {
    private static transient /* synthetic */ String SsbMCsOvyX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Permission$Atom$$Lambda() {
    }

    public Object apply(Object object) {
        return new Permission.Atom((Identifier)object);
    }
}

