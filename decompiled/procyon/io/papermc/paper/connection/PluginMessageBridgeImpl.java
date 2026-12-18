// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.connection;

import java.util.Set;
import org.bukkit.event.player.PlayerUnregisterChannelEvent;
import org.bukkit.event.Event;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerRegisterChannelEvent;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.plugin.messaging.StandardMessenger;
import com.google.common.base.Preconditions;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface PluginMessageBridgeImpl
{
    public static final boolean DISABLE_CHANNEL_LIMIT = System.getProperty("paper.disableChannelLimit") != null;
    
    default boolean addChannel(String channel) {
        Preconditions.checkState(PluginMessageBridgeImpl.DISABLE_CHANNEL_LIMIT || this.channels().size() < 128, (Object)"Cannot register channel. Too many channels registered!");
        channel = StandardMessenger.validateAndCorrectChannel(channel);
        if (this.channels().add(channel)) {
            if (this instanceof final CraftPlayer player) {
                Bukkit.getPluginManager().callEvent(new PlayerRegisterChannelEvent(player, channel));
            }
            return true;
        }
        return false;
    }
    
    default boolean removeChannel(String channel) {
        channel = StandardMessenger.validateAndCorrectChannel(channel);
        if (this.channels().remove(channel)) {
            if (this instanceof final CraftPlayer player) {
                Bukkit.getPluginManager().callEvent(new PlayerUnregisterChannelEvent(player, channel));
            }
            return true;
        }
        return false;
    }
    
    Set<String> channels();
}
