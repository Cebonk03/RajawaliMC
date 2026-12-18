// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.manager;

import org.bukkit.permissions.Permissible;
import java.util.Set;
import org.bukkit.permissions.Permission;
import java.util.Map;
import org.bukkit.plugin.SimplePluginManager;

class StupidSPMPermissionManagerWrapper extends PaperPermissionManager
{
    private final SimplePluginManager simplePluginManager;
    
    public StupidSPMPermissionManagerWrapper(final SimplePluginManager simplePluginManager) {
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
