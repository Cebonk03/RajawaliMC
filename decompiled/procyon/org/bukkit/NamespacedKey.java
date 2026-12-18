// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit;

import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus;
import java.util.UUID;
import java.util.Arrays;
import java.nio.charset.StandardCharsets;
import java.util.OptionalInt;
import java.util.Locale;
import org.bukkit.plugin.Plugin;
import com.google.common.base.Preconditions;
import org.jetbrains.annotations.NotNull;
import com.destroystokyo.paper.Namespaced;
import net.kyori.adventure.key.Key;

public final class NamespacedKey implements Key, Namespaced
{
    public static final String MINECRAFT = "minecraft";
    public static final String BUKKIT = "bukkit";
    private final String namespace;
    private final String key;
    
    public NamespacedKey(@NotNull final String namespace, @NotNull final String key) {
        Preconditions.checkArgument(namespace != null, (Object)"Namespace cannot be null");
        Preconditions.checkArgument(key != null, (Object)"Key cannot be null");
        this.namespace = namespace;
        this.key = key;
        this.validate();
    }
    
    public NamespacedKey(@NotNull final Plugin plugin, @NotNull final String key) {
        Preconditions.checkArgument(plugin != null, (Object)"Plugin cannot be null");
        Preconditions.checkArgument(key != null, (Object)"Key cannot be null");
        this.namespace = plugin.namespace();
        this.key = key.toLowerCase(Locale.ROOT);
        this.validate();
    }
    
    private void validate() {
        Preconditions.checkArgument(this.namespace.length() + 1 + this.key.length() <= 32767, (Object)"NamespacedKey must be less than 32768 characters");
        checkError("[a-z0-9_-.]", "namespace", this.namespace, Key.checkNamespace(this.namespace));
        checkError("[a-z0-9_-./]", "key", this.key, Key.checkValue(this.key));
    }
    
    private static void checkError(final String pattern, final String name, final String value, final OptionalInt index) {
        index.ifPresent(indexValue -> {
            final char character = value.charAt(indexValue);
            new IllegalArgumentException(String.format("Non %s character in %s '%s' at index %d ('%s', bytes: %s)", pattern, name, value, indexValue, character, Arrays.toString(String.valueOf(character).getBytes(StandardCharsets.UTF_8))));
            throw;
        });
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
        int result = this.namespace.hashCode();
        result = 31 * result + this.key.hashCode();
        return result;
    }
    
    @Override
    public boolean equals(final Object obj) {
        if (obj == null) {
            return false;
        }
        if (obj instanceof final Key key) {
            return this.namespace.equals(key.namespace()) && this.key.equals(key.value());
        }
        return false;
    }
    
    @Override
    public String toString() {
        return this.namespace + ":" + this.key;
    }
    
    @Deprecated(since = "1.20.5")
    @ApiStatus.Internal
    @NotNull
    public static NamespacedKey randomKey() {
        return new NamespacedKey("bukkit", UUID.randomUUID().toString());
    }
    
    @NotNull
    public static NamespacedKey minecraft(@NotNull final String key) {
        return new NamespacedKey("minecraft", key);
    }
    
    @Nullable
    public static NamespacedKey fromString(@NotNull final String string, @Nullable final Plugin defaultNamespace) {
        Preconditions.checkArgument(string != null, (Object)"Input string must not be null");
        if (string.isEmpty() || string.length() > 32767) {
            return null;
        }
        final String[] components = string.split(":", 3);
        if (components.length > 2) {
            return null;
        }
        final String key = (components.length == 2) ? components[1] : "";
        if (components.length == 1) {
            final String value = components[0];
            if (value.isEmpty() || !Key.parseableValue(value)) {
                return null;
            }
            return (defaultNamespace != null) ? new NamespacedKey(defaultNamespace, value) : minecraft(value);
        }
        else {
            if (components.length == 2 && !Key.parseableValue(key)) {
                return null;
            }
            final String namespace = components[0];
            if (namespace.isEmpty()) {
                return (defaultNamespace != null) ? new NamespacedKey(defaultNamespace, key) : minecraft(key);
            }
            if (!Key.parseableNamespace(namespace)) {
                return null;
            }
            return new NamespacedKey(namespace, key);
        }
    }
    
    @Nullable
    public static NamespacedKey fromString(@NotNull final String key) {
        return fromString(key, null);
    }
    
    @NotNull
    @Override
    public String namespace() {
        return this.getNamespace();
    }
    
    @NotNull
    @Override
    public String value() {
        return this.getKey();
    }
    
    @NotNull
    @Override
    public String asString() {
        return this.toString();
    }
}
