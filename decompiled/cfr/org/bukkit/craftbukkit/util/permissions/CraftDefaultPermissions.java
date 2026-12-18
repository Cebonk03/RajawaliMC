/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.util.permissions;

import org.bukkit.craftbukkit.util.permissions.CommandPermissions;
import org.bukkit.permissions.Permission;
import org.bukkit.permissions.PermissionDefault;
import org.bukkit.util.permissions.DefaultPermissions;

public final class CraftDefaultPermissions {
    private static final String ROOT = "minecraft";
    private static transient /* synthetic */ String GJSwyncALI = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private CraftDefaultPermissions() {
    }

    public static void registerCorePermissions() {
        Permission parent = DefaultPermissions.registerPermission(ROOT, "Gives the user the ability to use all vanilla utilities and commands");
        CommandPermissions.registerPermissions(parent);
        DefaultPermissions.registerPermission("minecraft.nbt.place", "Gives the user the ability to place restricted blocks with NBT in creative", PermissionDefault.OP, parent);
        DefaultPermissions.registerPermission("minecraft.nbt.copy", "Gives the user the ability to copy NBT in creative", PermissionDefault.TRUE, parent);
        DefaultPermissions.registerPermission("minecraft.debugstick", "Gives the user the ability to use the debug stick in creative", PermissionDefault.OP, parent);
        DefaultPermissions.registerPermission("minecraft.debugstick.always", "Gives the user the ability to use the debug stick in all game modes", PermissionDefault.FALSE);
        DefaultPermissions.registerPermission("minecraft.commandblock", "Gives the user the ability to use command blocks.", PermissionDefault.OP, parent);
        parent.recalculatePermissibles();
    }
}

