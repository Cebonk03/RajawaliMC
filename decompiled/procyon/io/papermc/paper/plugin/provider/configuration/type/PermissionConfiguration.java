// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.provider.configuration.type;

import org.bukkit.permissions.Permission;
import java.util.List;
import org.bukkit.permissions.PermissionDefault;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;

@ConfigSerializable
record PermissionConfiguration(PermissionDefault defaultPerm, List<Permission> permissions) {}
