// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.plugin.messaging;

import java.util.Set;
import org.jetbrains.annotations.NotNull;
import org.bukkit.plugin.Plugin;

public interface PluginMessageRecipient
{
    void sendPluginMessage(@NotNull final Plugin p0, @NotNull final String p1, final byte[] p2);
    
    @NotNull
    Set<String> getListeningPluginChannels();
}
