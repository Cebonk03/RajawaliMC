// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.plugin.messaging;

import org.jetbrains.annotations.NotNull;
import org.bukkit.plugin.Plugin;

public final class PluginMessageListenerRegistration
{
    private final Messenger messenger;
    private final Plugin plugin;
    private final String channel;
    private final PluginMessageListener listener;
    
    public PluginMessageListenerRegistration(@NotNull final Messenger messenger, @NotNull final Plugin plugin, @NotNull final String channel, @NotNull final PluginMessageListener listener) {
        if (messenger == null) {
            throw new IllegalArgumentException("Messenger cannot be null!");
        }
        if (plugin == null) {
            throw new IllegalArgumentException("Plugin cannot be null!");
        }
        if (channel == null) {
            throw new IllegalArgumentException("Channel cannot be null!");
        }
        if (listener == null) {
            throw new IllegalArgumentException("Listener cannot be null!");
        }
        this.messenger = messenger;
        this.plugin = plugin;
        this.channel = channel;
        this.listener = listener;
    }
    
    @NotNull
    public String getChannel() {
        return this.channel;
    }
    
    @NotNull
    public PluginMessageListener getListener() {
        return this.listener;
    }
    
    @NotNull
    public Plugin getPlugin() {
        return this.plugin;
    }
    
    public boolean isValid() {
        return this.messenger.isRegistrationValid(this);
    }
    
    @Override
    public boolean equals(final Object obj) {
        if (obj == null) {
            return false;
        }
        if (this.getClass() != obj.getClass()) {
            return false;
        }
        final PluginMessageListenerRegistration other = (PluginMessageListenerRegistration)obj;
        return (this.messenger == other.messenger || this.messenger.equals(other.messenger)) && (this.plugin == other.plugin || this.plugin.equals(other.plugin)) && this.channel.equals(other.channel) && (this.listener == other.listener || this.listener.equals(other.listener));
    }
    
    @Override
    public int hashCode() {
        int hash = 7;
        hash = 53 * hash + this.messenger.hashCode();
        hash = 53 * hash + this.plugin.hashCode();
        hash = 53 * hash + this.channel.hashCode();
        hash = 53 * hash + this.listener.hashCode();
        return hash;
    }
}
