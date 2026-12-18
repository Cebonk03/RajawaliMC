// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.conversations;

import org.jetbrains.annotations.NotNull;
import org.bukkit.plugin.Plugin;
import org.bukkit.ChatColor;

@Deprecated(forRemoval = true)
public class PluginNameConversationPrefix implements ConversationPrefix
{
    protected String separator;
    protected ChatColor prefixColor;
    protected Plugin plugin;
    private String cachedPrefix;
    
    public PluginNameConversationPrefix(@NotNull final Plugin plugin) {
        this(plugin, " > ", ChatColor.LIGHT_PURPLE);
    }
    
    public PluginNameConversationPrefix(@NotNull final Plugin plugin, @NotNull final String separator, @NotNull final ChatColor prefixColor) {
        this.separator = separator;
        this.prefixColor = prefixColor;
        this.plugin = plugin;
        this.cachedPrefix = String.valueOf(prefixColor) + plugin.getDescription().getName() + separator + String.valueOf(ChatColor.WHITE);
    }
    
    @NotNull
    @Override
    public String getPrefix(@NotNull final ConversationContext context) {
        return this.cachedPrefix;
    }
}
