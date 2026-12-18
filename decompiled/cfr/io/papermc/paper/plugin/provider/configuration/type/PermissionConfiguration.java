/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.provider.configuration.type;

import java.util.List;
import org.bukkit.permissions.Permission;
import org.bukkit.permissions.PermissionDefault;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;

@ConfigSerializable
public record PermissionConfiguration(PermissionDefault defaultPerm, List<Permission> permissions) {
    private static transient /* synthetic */ String XZjDWWvYau = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
}

