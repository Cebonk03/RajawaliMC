// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.legacy.reroute;

import org.jetbrains.annotations.Nullable;
import java.util.List;
import org.objectweb.asm.Type;

record RerouteMethodData(String methodKey, Type sourceDesc, Type sourceOwner, String sourceName, boolean staticReroute, Type targetType, String targetOwner, String targetName, List<RerouteArgument> arguments, RerouteReturn rerouteReturn, boolean isInBukkit, @Nullable RequirePluginVersionData requiredPluginVersion) {
    @Nullable
    public RequirePluginVersionData requiredPluginVersion() {
        return this.requiredPluginVersion;
    }
}
