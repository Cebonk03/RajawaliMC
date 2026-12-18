// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.permissions;

import java.util.logging.Level;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.plugin.PluginManager;
import java.util.Locale;
import java.util.Iterator;
import org.bukkit.Bukkit;
import java.util.Set;
import com.google.common.base.Preconditions;
import java.util.LinkedHashMap;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import java.util.Map;

public class Permission
{
    public static final PermissionDefault DEFAULT_PERMISSION;
    private final String name;
    private final Map<String, Boolean> children;
    private PermissionDefault defaultValue;
    private String description;
    
    public Permission(@NotNull final String name) {
        this(name, null, null, null);
    }
    
    public Permission(@NotNull final String name, @Nullable final String description) {
        this(name, description, null, null);
    }
    
    public Permission(@NotNull final String name, @Nullable final PermissionDefault defaultValue) {
        this(name, null, defaultValue, null);
    }
    
    public Permission(@NotNull final String name, @Nullable final String description, @Nullable final PermissionDefault defaultValue) {
        this(name, description, defaultValue, null);
    }
    
    public Permission(@NotNull final String name, @Nullable final Map<String, Boolean> children) {
        this(name, null, null, children);
    }
    
    public Permission(@NotNull final String name, @Nullable final String description, @Nullable final Map<String, Boolean> children) {
        this(name, description, null, children);
    }
    
    public Permission(@NotNull final String name, @Nullable final PermissionDefault defaultValue, @Nullable final Map<String, Boolean> children) {
        this(name, null, defaultValue, children);
    }
    
    public Permission(@NotNull final String name, @Nullable final String description, @Nullable final PermissionDefault defaultValue, @Nullable final Map<String, Boolean> children) {
        this.children = new LinkedHashMap<String, Boolean>();
        this.defaultValue = Permission.DEFAULT_PERMISSION;
        Preconditions.checkArgument(name != null, (Object)"Name cannot be null");
        this.name = name;
        this.description = ((description == null) ? "" : description);
        if (defaultValue != null) {
            this.defaultValue = defaultValue;
        }
        if (children != null) {
            this.children.putAll(children);
        }
    }
    
    @NotNull
    public String getName() {
        return this.name;
    }
    
    @NotNull
    public Map<String, Boolean> getChildren() {
        return this.children;
    }
    
    @NotNull
    public PermissionDefault getDefault() {
        return this.defaultValue;
    }
    
    public void setDefault(@NotNull final PermissionDefault value) {
        if (this.defaultValue == null) {
            throw new IllegalArgumentException("Default value cannot be null");
        }
        this.defaultValue = value;
        this.recalculatePermissibles();
    }
    
    @NotNull
    public String getDescription() {
        return this.description;
    }
    
    public void setDescription(@Nullable final String value) {
        if (value == null) {
            this.description = "";
        }
        else {
            this.description = value;
        }
    }
    
    @NotNull
    public Set<Permissible> getPermissibles() {
        return Bukkit.getServer().getPluginManager().getPermissionSubscriptions(this.name);
    }
    
    public void recalculatePermissibles() {
        final Set<Permissible> perms = this.getPermissibles();
        Bukkit.getServer().getPluginManager().recalculatePermissionDefaults(this);
        for (final Permissible p : perms) {
            p.recalculatePermissions();
        }
    }
    
    @NotNull
    public Permission addParent(@NotNull final String name, final boolean value) {
        final PluginManager pm = Bukkit.getServer().getPluginManager();
        final String lname = name.toLowerCase(Locale.ROOT);
        Permission perm = pm.getPermission(lname);
        if (perm == null) {
            perm = new Permission(lname);
            pm.addPermission(perm);
        }
        this.addParent(perm, value);
        return perm;
    }
    
    public void addParent(@NotNull final Permission perm, final boolean value) {
        perm.getChildren().put(this.getName(), value);
        perm.recalculatePermissibles();
    }
    
    @NotNull
    public static List<Permission> loadPermissions(@NotNull final Map<?, ?> data, @NotNull final String error, @Nullable final PermissionDefault def) {
        final List<Permission> result = new ArrayList<Permission>();
        for (final Map.Entry<?, ?> entry : data.entrySet()) {
            try {
                result.add(loadPermission(entry.getKey().toString(), (Map<?, ?>)entry.getValue(), def, result));
            }
            catch (final Throwable ex) {
                Bukkit.getServer().getLogger().log(Level.SEVERE, String.format(error, entry.getKey()), ex);
            }
        }
        return result;
    }
    
    @NotNull
    public static Permission loadPermission(@NotNull final String name, @NotNull final Map<String, Object> data) {
        return loadPermission(name, data, Permission.DEFAULT_PERMISSION, null);
    }
    
    @NotNull
    public static Permission loadPermission(@NotNull final String name, @NotNull final Map<?, ?> data, @Nullable PermissionDefault def, @Nullable final List<Permission> output) {
        Preconditions.checkArgument(name != null, (Object)"Name cannot be null");
        Preconditions.checkArgument(data != null, (Object)"Data cannot be null");
        String desc = null;
        Map<String, Boolean> children = null;
        if (data.get("default") != null) {
            final PermissionDefault value = PermissionDefault.getByName(data.get("default").toString());
            if (value == null) {
                throw new IllegalArgumentException("'default' key contained unknown value");
            }
            def = value;
        }
        if (data.get("children") != null) {
            final Object childrenNode = data.get("children");
            if (childrenNode instanceof Iterable) {
                children = new LinkedHashMap<String, Boolean>();
                for (final Object child : (Iterable)childrenNode) {
                    if (child != null) {
                        children.put(child.toString(), Boolean.TRUE);
                    }
                }
            }
            else {
                if (!(childrenNode instanceof Map)) {
                    throw new IllegalArgumentException("'children' key is of wrong type");
                }
                children = extractChildren((Map<?, ?>)childrenNode, name, def, output);
            }
        }
        if (data.get("description") != null) {
            desc = data.get("description").toString();
        }
        return new Permission(name, desc, def, children);
    }
    
    @NotNull
    private static Map<String, Boolean> extractChildren(@NotNull final Map<?, ?> input, @NotNull final String name, @Nullable final PermissionDefault def, @Nullable final List<Permission> output) {
        final Map<String, Boolean> children = new LinkedHashMap<String, Boolean>();
        for (final Map.Entry<?, ?> entry : input.entrySet()) {
            if (!(entry.getValue() instanceof Boolean)) {
                if (entry.getValue() instanceof Map) {
                    try {
                        final Permission perm = loadPermission(entry.getKey().toString(), (Map<?, ?>)entry.getValue(), def, output);
                        children.put(perm.getName(), Boolean.TRUE);
                        if (output == null) {
                            continue;
                        }
                        output.add(perm);
                        continue;
                    }
                    catch (final Throwable ex) {
                        throw new IllegalArgumentException("Permission node '" + entry.getKey().toString() + "' in child of " + name + " is invalid", ex);
                    }
                }
                throw new IllegalArgumentException("Child '" + entry.getKey().toString() + "' contains invalid value");
            }
            children.put(entry.getKey().toString(), (Boolean)entry.getValue());
        }
        return children;
    }
    
    static {
        DEFAULT_PERMISSION = PermissionDefault.OP;
    }
}
