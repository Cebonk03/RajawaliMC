/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.legacy.reroute;

import org.jetbrains.annotations.Nullable;
import org.objectweb.asm.Type;

public record RerouteArgument(Type type, Type sourceType, boolean injectPluginName, boolean injectPluginVersion, @Nullable String injectCompatibility) {
    private static transient /* synthetic */ String BACjWtDftC = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public int instruction() {
        if (this.injectPluginName() || this.injectPluginVersion() || this.injectCompatibility() != null) {
            throw new IllegalStateException(String.format("Cannot get instruction for plugin name / version argument / compatibility: %s", this));
        }
        return this.type.getOpcode(21);
    }
}

