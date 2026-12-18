// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.configuration;

import net.kyori.adventure.key.KeyPattern;
import java.util.Locale;
import org.bukkit.permissions.PermissionDefault;
import org.bukkit.permissions.Permission;
import java.util.List;
import org.bukkit.plugin.PluginLoadOrder;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;
import net.kyori.adventure.key.Namespaced;

@NullMarked
@ApiStatus.NonExtendable
public interface PluginMeta extends Namespaced
{
    String getName();
    
    default String getDisplayName() {
        return this.getName() + " v" + this.getVersion();
    }
    
    String getMainClass();
    
    PluginLoadOrder getLoadOrder();
    
    String getVersion();
    
    String getLoggerPrefix();
    
    List<String> getPluginDependencies();
    
    List<String> getPluginSoftDependencies();
    
    List<String> getLoadBeforePlugins();
    
    List<String> getProvidedPlugins();
    
    List<String> getAuthors();
    
    List<String> getContributors();
    
    String getDescription();
    
    String getWebsite();
    
    List<Permission> getPermissions();
    
    PermissionDefault getPermissionDefault();
    
    String getAPIVersion();
    
    @KeyPattern.Namespace
    default String namespace() {
        return this.getName().toLowerCase(Locale.ROOT);
    }
}
