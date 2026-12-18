// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.permissions;

import java.util.HashMap;
import org.jetbrains.annotations.Nullable;
import java.util.Locale;
import org.jetbrains.annotations.NotNull;
import java.util.Map;

public enum PermissionDefault
{
    TRUE(new String[] { "true" }), 
    FALSE(new String[] { "false" }), 
    OP(new String[] { "op", "isop", "operator", "isoperator", "admin", "isadmin" }), 
    NOT_OP(new String[] { "!op", "notop", "!operator", "notoperator", "!admin", "notadmin" });
    
    private final String[] names;
    private static final Map<String, PermissionDefault> lookup;
    
    private PermissionDefault(final String[] names) {
        this.names = names;
    }
    
    public boolean getValue(final boolean op) {
        switch (this.ordinal()) {
            case 0: {
                return true;
            }
            case 1: {
                return false;
            }
            case 2: {
                return op;
            }
            case 3: {
                return !op;
            }
            default: {
                return false;
            }
        }
    }
    
    @Nullable
    public static PermissionDefault getByName(@NotNull final String name) {
        return PermissionDefault.lookup.get(name.toLowerCase(Locale.ROOT).replaceAll("[^a-z!]", ""));
    }
    
    @Override
    public String toString() {
        return this.names[0];
    }
    
    static {
        lookup = new HashMap<String, PermissionDefault>();
        for (final PermissionDefault value : values()) {
            for (final String name : value.names) {
                PermissionDefault.lookup.put(name, value);
            }
        }
    }
}
