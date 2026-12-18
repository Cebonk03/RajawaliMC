// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.metadata;

import java.util.Iterator;
import java.util.Collections;
import java.util.Collection;
import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;
import com.google.common.base.Preconditions;
import org.jetbrains.annotations.NotNull;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.plugin.Plugin;
import java.util.Map;

@Deprecated
public abstract class MetadataStoreBase<T>
{
    private Map<String, Map<Plugin, MetadataValue>> metadataMap;
    
    public MetadataStoreBase() {
        this.metadataMap = new ConcurrentHashMap<String, Map<Plugin, MetadataValue>>();
    }
    
    public synchronized void setMetadata(@NotNull final T subject, @NotNull final String metadataKey, @NotNull final MetadataValue newMetadataValue) {
        Preconditions.checkArgument(newMetadataValue != null, (Object)"Value cannot be null");
        final Plugin owningPlugin = newMetadataValue.getOwningPlugin();
        Preconditions.checkArgument(owningPlugin != null, (Object)"Plugin cannot be null");
        final String key = this.disambiguate(subject, metadataKey);
        Map<Plugin, MetadataValue> entry = this.metadataMap.get(key);
        if (entry == null) {
            entry = new WeakHashMap<Plugin, MetadataValue>(1);
            this.metadataMap.put(key, entry);
        }
        synchronized (entry) {
            entry.put(owningPlugin, newMetadataValue);
        }
    }
    
    @NotNull
    public List<MetadataValue> getMetadata(@NotNull final T subject, @NotNull final String metadataKey) {
        final String key = this.disambiguate(subject, metadataKey);
        final Map<Plugin, MetadataValue> entry = this.metadataMap.get(key);
        if (entry != null) {
            final Collection<MetadataValue> values = entry.values();
            return Collections.unmodifiableList((List<? extends MetadataValue>)new ArrayList<MetadataValue>(values));
        }
        return Collections.emptyList();
    }
    
    public boolean hasMetadata(@NotNull final T subject, @NotNull final String metadataKey) {
        final String key = this.disambiguate(subject, metadataKey);
        return this.metadataMap.containsKey(key);
    }
    
    public void removeMetadata(@NotNull final T subject, @NotNull final String metadataKey, @NotNull final Plugin owningPlugin) {
        Preconditions.checkArgument(owningPlugin != null, (Object)"Plugin cannot be null");
        final String key = this.disambiguate(subject, metadataKey);
        final Map<Plugin, MetadataValue> entry = this.metadataMap.get(key);
        if (entry == null) {
            return;
        }
        synchronized (entry) {
            entry.remove(owningPlugin);
            if (entry.isEmpty()) {
                this.metadataMap.remove(key);
            }
        }
    }
    
    public void invalidateAll(@NotNull final Plugin owningPlugin) {
        Preconditions.checkArgument(owningPlugin != null, (Object)"Plugin cannot be null");
        for (final Map<Plugin, MetadataValue> values : this.metadataMap.values()) {
            if (values.containsKey(owningPlugin)) {
                values.get(owningPlugin).invalidate();
            }
        }
    }
    
    public void removeAll(@NotNull final Plugin owningPlugin) {
        Preconditions.checkNotNull(owningPlugin, (Object)"Plugin cannot be null");
        final Iterator<Map<Plugin, MetadataValue>> iterator = this.metadataMap.values().iterator();
        while (iterator.hasNext()) {
            final Map<Plugin, MetadataValue> values = iterator.next();
            if (values.containsKey(owningPlugin)) {
                values.remove(owningPlugin);
            }
            if (values.isEmpty()) {
                iterator.remove();
            }
        }
    }
    
    @NotNull
    protected abstract String disambiguate(@NotNull final T p0, @NotNull final String p1);
}
