/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.configuration;

import java.util.List;
import java.util.Locale;
import net.kyori.adventure.key.KeyPattern;
import net.kyori.adventure.key.Namespaced;
import org.bukkit.permissions.Permission;
import org.bukkit.permissions.PermissionDefault;
import org.bukkit.plugin.PluginLoadOrder;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
@ApiStatus.NonExtendable
public interface PluginMeta
extends Namespaced {
    public String getName();

    default public String getDisplayName() {
        return this.getName() + " v" + this.getVersion();
    }

    public String getMainClass();

    public PluginLoadOrder getLoadOrder();

    public String getVersion();

    public @Nullable String getLoggerPrefix();

    public List<String> getPluginDependencies();

    public List<String> getPluginSoftDependencies();

    public List<String> getLoadBeforePlugins();

    public List<String> getProvidedPlugins();

    public List<String> getAuthors();

    public List<String> getContributors();

    public @Nullable String getDescription();

    public @Nullable String getWebsite();

    public List<Permission> getPermissions();

    public PermissionDefault getPermissionDefault();

    public @Nullable String getAPIVersion();

    @Override
    @KeyPattern.Namespace
    default public String namespace() {
        return this.getName().toLowerCase(Locale.ROOT);
    }
}

