// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.manager;

import java.util.LinkedHashSet;
import java.util.LinkedHashMap;
import java.util.HashMap;
import org.bukkit.permissions.Permissible;
import java.util.Set;
import org.bukkit.permissions.Permission;
import java.util.Map;

class NormalPaperPermissionManager extends PaperPermissionManager
{
    private final Map<String, Permission> permissions;
    private final Map<Boolean, Set<Permission>> defaultPerms;
    private final Map<String, Map<Permissible, Boolean>> permSubs;
    private final Map<Boolean, Map<Permissible, Boolean>> defSubs;
    
    public NormalPaperPermissionManager() {
        this.permissions = new HashMap<String, Permission>();
        this.defaultPerms = new LinkedHashMap<Boolean, Set<Permission>>();
        this.permSubs = new HashMap<String, Map<Permissible, Boolean>>();
        this.defSubs = new HashMap<Boolean, Map<Permissible, Boolean>>();
        this.defaultPerms().put(true, new LinkedHashSet<Permission>());
        this.defaultPerms().put(false, new LinkedHashSet<Permission>());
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
