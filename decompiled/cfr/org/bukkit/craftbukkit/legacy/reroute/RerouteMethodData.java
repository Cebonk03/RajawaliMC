/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.legacy.reroute;

import java.util.List;
import org.bukkit.craftbukkit.legacy.reroute.RequirePluginVersionData;
import org.bukkit.craftbukkit.legacy.reroute.RerouteArgument;
import org.bukkit.craftbukkit.legacy.reroute.RerouteReturn;
import org.jetbrains.annotations.Nullable;
import org.objectweb.asm.Type;

public record RerouteMethodData(String methodKey, Type sourceDesc, Type sourceOwner, String sourceName, boolean staticReroute, Type targetType, String targetOwner, String targetName, List<RerouteArgument> arguments, RerouteReturn rerouteReturn, boolean isInBukkit, @Nullable RequirePluginVersionData requiredPluginVersion) {
    private static transient /* synthetic */ String tZcoXcHrtU = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
}

