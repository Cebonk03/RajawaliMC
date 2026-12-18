/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.legacy.reroute;

import org.objectweb.asm.Type;

public record RerouteReturn(Type type) {
    private static transient /* synthetic */ String mwQhMbkBjS = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public int instruction() {
        return this.type.getOpcode(172);
    }
}

