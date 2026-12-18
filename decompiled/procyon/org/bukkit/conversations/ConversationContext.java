// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.conversations;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.bukkit.plugin.Plugin;
import java.util.Map;

@Deprecated(forRemoval = true)
public class ConversationContext
{
    private final Conversable forWhom;
    private final Map<Object, Object> sessionData;
    private final Plugin plugin;
    
    public ConversationContext(@Nullable final Plugin plugin, @NotNull final Conversable forWhom, @NotNull final Map<Object, Object> initialSessionData) {
        this.plugin = plugin;
        this.forWhom = forWhom;
        this.sessionData = initialSessionData;
    }
    
    @Nullable
    public Plugin getPlugin() {
        return this.plugin;
    }
    
    @NotNull
    public Conversable getForWhom() {
        return this.forWhom;
    }
    
    @NotNull
    public Map<Object, Object> getAllSessionData() {
        return this.sessionData;
    }
    
    @Nullable
    public Object getSessionData(@NotNull final Object key) {
        return this.sessionData.get(key);
    }
    
    public void setSessionData(@NotNull final Object key, @Nullable final Object value) {
        this.sessionData.put(key, value);
    }
}
