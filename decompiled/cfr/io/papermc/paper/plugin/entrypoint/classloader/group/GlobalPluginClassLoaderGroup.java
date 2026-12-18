/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.entrypoint.classloader.group;

import io.papermc.paper.plugin.entrypoint.classloader.group.SimpleListPluginClassLoaderGroup;
import io.papermc.paper.plugin.provider.classloader.ClassLoaderAccess;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public class GlobalPluginClassLoaderGroup
extends SimpleListPluginClassLoaderGroup {
    private static transient /* synthetic */ String VwOdJDZTzm = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public ClassLoaderAccess getAccess() {
        return v -> true;
    }

    @Override
    public String toString() {
        return "GLOBAL:" + super.toString();
    }
}

