// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.legacy.fieldrename;

import java.util.Iterator;
import java.util.TreeMap;
import java.util.HashMap;
import java.util.NavigableMap;
import java.util.Map;
import java.util.Locale;
import org.bukkit.craftbukkit.util.ApiVersion;
import org.bukkit.NamespacedKey;

record FieldRenameData(RenameData<String> renameData, RenameData<NamespacedKey> keyRenameData) {
    public String getReplacement(final ApiVersion apiVersion, String from) {
        if (from == null) {
            return null;
        }
        from = from.toUpperCase(Locale.ROOT);
        return this.renameData.getReplacement(apiVersion, from);
    }
    
    public NamespacedKey getReplacement(final NamespacedKey from, final ApiVersion apiVersion) {
        if (from == null) {
            return null;
        }
        return this.keyRenameData.getReplacement(apiVersion, from);
    }
    
    public static class Builder
    {
        private final Map<String, String> data;
        private final NavigableMap<ApiVersion, Map<String, String>> versionData;
        private final Map<NamespacedKey, NamespacedKey> keyData;
        private final NavigableMap<ApiVersion, Map<NamespacedKey, NamespacedKey>> versionKeyData;
        private ApiVersion currentVersion;
        private boolean keyRename;
        
        public Builder() {
            this.data = new HashMap<String, String>();
            this.versionData = new TreeMap<ApiVersion, Map<String, String>>();
            this.keyData = new HashMap<NamespacedKey, NamespacedKey>();
            this.versionKeyData = new TreeMap<ApiVersion, Map<NamespacedKey, NamespacedKey>>();
            this.keyRename = false;
        }
        
        public static Builder newBuilder() {
            return new Builder();
        }
        
        public Builder forVersionsBefore(final ApiVersion apiVersion) {
            this.currentVersion = apiVersion;
            this.keyRename = false;
            return this;
        }
        
        public Builder forAllVersions() {
            this.currentVersion = null;
            this.keyRename = false;
            return this;
        }
        
        public Builder withKeyRename() {
            this.keyRename = true;
            return this;
        }
        
        public Builder change(final String from, final String to) {
            if (this.currentVersion != null) {
                this.versionData.computeIfAbsent(this.currentVersion, d -> new HashMap()).put(from.replace('.', '_'), to);
            }
            else {
                this.data.put(from.replace('.', '_'), to);
            }
            if (this.keyRename) {
                final NamespacedKey fromKey = NamespacedKey.minecraft(from.toLowerCase(Locale.ROOT));
                final NamespacedKey toKey = NamespacedKey.minecraft(to.toLowerCase(Locale.ROOT));
                if (this.currentVersion != null) {
                    this.versionKeyData.computeIfAbsent(this.currentVersion, d -> new HashMap()).put(fromKey, toKey);
                }
                else {
                    this.keyData.put(fromKey, toKey);
                }
            }
            return this;
        }
        
        public FieldRenameData build() {
            return new FieldRenameData(new RenameData<String>(this.versionData, this.data), new RenameData<NamespacedKey>(this.versionKeyData, this.keyData));
        }
    }
    
    record RenameData<T>(NavigableMap<ApiVersion, Map<T, T>> versionData, Map<T, T> data) {
        public T getReplacement(final ApiVersion apiVersion, T from) {
            from = this.data.getOrDefault(from, from);
            for (final Map.Entry<ApiVersion, Map<T, T>> entry : this.versionData.entrySet()) {
                if (apiVersion.isNewerThanOrSameAs(entry.getKey())) {
                    continue;
                }
                from = (T)entry.getValue().getOrDefault((Object)from, (Object)from);
            }
            return from;
        }
    }
}
