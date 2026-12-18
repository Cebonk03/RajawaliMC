// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.conversations;

import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.plugin.Plugin;

@Deprecated(forRemoval = true)
public abstract class PlayerNamePrompt extends ValidatingPrompt
{
    private Plugin plugin;
    
    public PlayerNamePrompt(@NotNull final Plugin plugin) {
        this.plugin = plugin;
    }
    
    @Override
    protected boolean isInputValid(@NotNull final ConversationContext context, @NotNull final String input) {
        return this.plugin.getServer().getPlayer(input) != null;
    }
    
    @Nullable
    @Override
    protected Prompt acceptValidatedInput(@NotNull final ConversationContext context, @NotNull final String input) {
        return this.acceptValidatedInput(context, this.plugin.getServer().getPlayer(input));
    }
    
    @Nullable
    protected abstract Prompt acceptValidatedInput(@NotNull final ConversationContext p0, @NotNull final Player p1);
}
