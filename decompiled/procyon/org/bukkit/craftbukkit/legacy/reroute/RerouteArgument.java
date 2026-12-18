// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.legacy.reroute;

import org.jetbrains.annotations.Nullable;
import org.objectweb.asm.Type;

record RerouteArgument(Type type, Type sourceType, boolean injectPluginName, boolean injectPluginVersion, @Nullable String injectCompatibility) {
    public int instruction() {
        if (this.injectPluginName() || this.injectPluginVersion() || this.injectCompatibility() != null) {
            throw new IllegalStateException(String.format("Cannot get instruction for plugin name / version argument / compatibility: %s", this));
        }
        return this.type.getOpcode(21);
    }
    
    @Nullable
    public String injectCompatibility() {
        return this.injectCompatibility;
    }
}
