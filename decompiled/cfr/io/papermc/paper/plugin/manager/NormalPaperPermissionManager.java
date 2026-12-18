/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.manager;

import io.papermc.paper.plugin.manager.PaperPermissionManager;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import org.bukkit.permissions.Permissible;
import org.bukkit.permissions.Permission;

class NormalPaperPermissionManager
extends PaperPermissionManager {
    private final Map<String, Permission> permissions = new HashMap<String, Permission>();
    private final Map<Boolean, Set<Permission>> defaultPerms = new LinkedHashMap<Boolean, Set<Permission>>();
    private final Map<String, Map<Permissible, Boolean>> permSubs = new HashMap<String, Map<Permissible, Boolean>>();
    private final Map<Boolean, Map<Permissible, Boolean>> defSubs = new HashMap<Boolean, Map<Permissible, Boolean>>();
    private static transient /* synthetic */ String kFJypopNqa = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public NormalPaperPermissionManager() {
        this.defaultPerms().put(true, new LinkedHashSet());
        this.defaultPerms().put(false, new LinkedHashSet());
    }

    @Override
    public Map<String, Permission> permissions() {
        return this.permissions;
    }

    @Override
    public Map<Boolean, Set<Permission>> defaultPerms() {
        return this.defaultPerms;
    }

    @Override
    public Map<String, Map<Permissible, Boolean>> permSubs() {
        return this.permSubs;
    }

    @Override
    public Map<Boolean, Map<Permissible, Boolean>> defSubs() {
        return this.defSubs;
    }
}

