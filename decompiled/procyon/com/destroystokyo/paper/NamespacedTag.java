// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper;

import org.jetbrains.annotations.ApiStatus;
import java.util.UUID;
import java.util.Locale;
import org.bukkit.plugin.Plugin;
import com.google.common.base.Preconditions;
import org.jetbrains.annotations.NotNull;
import java.util.regex.Pattern;

@Deprecated(forRemoval = true, since = "1.20.6")
public final class NamespacedTag implements Namespaced
{
    public static final String MINECRAFT = "minecraft";
    public static final String BUKKIT = "bukkit";
    private static final Pattern VALID_NAMESPACE;
    private static final Pattern VALID_KEY;
    private final String namespace;
    private final String key;
    
    @Deprecated
    public NamespacedTag(@NotNull final String namespace, @NotNull final String key) {
        Preconditions.checkArgument(namespace != null && NamespacedTag.VALID_NAMESPACE.matcher(namespace).matches(), "Invalid namespace. Must be [a-z0-9._-]: %s", namespace);
        Preconditions.checkArgument(key != null && NamespacedTag.VALID_KEY.matcher(key).matches(), "Invalid key. Must be [a-z0-9/._-]: %s", key);
        this.namespace = namespace;
        this.key = key;
        final String string = this.toString();
        Preconditions.checkArgument(string.length() < 256, "NamespacedTag must be less than 256 characters", string);
    }
    
    public NamespacedTag(@NotNull final Plugin plugin, @NotNull final String key) {
        Preconditions.checkArgument(plugin != null, (Object)"Plugin cannot be null");
        Preconditions.checkArgument(key != null, (Object)"Key cannot be null");
        this.namespace = plugin.getName().toLowerCase(Locale.ROOT);
        this.key = key.toLowerCase().toLowerCase(Locale.ROOT);
        Preconditions.checkArgument(NamespacedTag.VALID_NAMESPACE.matcher(this.namespace).matches(), "Invalid namespace. Must be [a-z0-9._-]: %s", this.namespace);
        Preconditions.checkArgument(NamespacedTag.VALID_KEY.matcher(this.key).matches(), "Invalid key. Must be [a-z0-9/._-]: %s", this.key);
        final String string = this.toString();
        Preconditions.checkArgument(string.length() < 256, "NamespacedTag must be less than 256 characters (%s)", string);
    }
    
    @NotNull
    @Override
    public String getNamespace() {
        return this.namespace;
    }
    
    @NotNull
    @Override
    public String getKey() {
        return this.key;
    }
    
    @Override
    public int hashCode() {
        int hash = 7;
        hash = 47 * hash + this.namespace.hashCode();
        hash = 47 * hash + this.key.hashCode();
        return hash;
    }
    
    @Override
    public boolean equals(final Object obj) {
        if (obj == null) {
            return false;
        }
        if (this.getClass() != obj.getClass()) {
            return false;
        }
        final NamespacedTag other = (NamespacedTag)obj;
        return this.namespace.equals(other.namespace) && this.key.equals(other.key);
    }
    
    @Override
    public String toString() {
        return "#" + this.namespace + ":" + this.key;
    }
    
    @Deprecated
    @ApiStatus.Internal
    public static NamespacedTag randomKey() {
        return new NamespacedTag("bukkit", UUID.randomUUID().toString());
    }
    
    @NotNull
    public static NamespacedTag minecraft(@NotNull final String key) {
        return new NamespacedTag("minecraft", key);
    }
    
    static {
        VALID_NAMESPACE = Pattern.compile("[a-z0-9._-]+");
        VALID_KEY = Pattern.compile("[a-z0-9/._-]+");
    }
}
