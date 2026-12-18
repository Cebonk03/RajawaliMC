/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.manager;

import io.papermc.paper.plugin.manager.PaperPermissionManager;
import java.util.Map;
import java.util.Set;
import org.bukkit.permissions.Permissible;
import org.bukkit.permissions.Permission;
import org.bukkit.plugin.SimplePluginManager;

class StupidSPMPermissionManagerWrapper
extends PaperPermissionManager {
    private final SimplePluginManager simplePluginManager;
    private static transient /* synthetic */ String iTcCvDeJSZ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public StupidSPMPermissionManagerWrapper(SimplePluginManager simplePluginManager) {
        this.simplePluginManager = simplePluginManager;
    }

    @Override
    public Map<String, Permission> permissions() {
        return this.simplePluginManager.permissions;
    }

    @Override
    public Map<Boolean, Set<Permission>> defaultPerms() {
        return this.simplePluginManager.defaultPerms;
    }

    @Override
    public Map<String, Map<Permissible, Boolean>> permSubs() {
        return this.simplePluginManager.permSubs;
    }

    @Override
    public Map<Boolean, Map<Permissible, Boolean>> defSubs() {
        return this.simplePluginManager.defSubs;
    }
}

