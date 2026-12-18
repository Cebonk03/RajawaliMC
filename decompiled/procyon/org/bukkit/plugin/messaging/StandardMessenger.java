// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.plugin.messaging;

import org.apache.commons.lang3.StringUtils;
import java.util.Locale;
import io.papermc.paper.connection.PlayerGameConnection;
import io.papermc.paper.connection.PlayerConnection;
import java.util.logging.Level;
import org.bukkit.entity.Player;
import java.util.Iterator;
import java.util.Collection;
import com.google.common.collect.ImmutableSet;
import java.util.HashSet;
import org.jetbrains.annotations.NotNull;
import java.util.HashMap;
import org.bukkit.plugin.Plugin;
import java.util.Set;
import java.util.Map;

public class StandardMessenger implements Messenger
{
    private final Map<String, Set<PluginMessageListenerRegistration>> incomingByChannel;
    private final Map<Plugin, Set<PluginMessageListenerRegistration>> incomingByPlugin;
    private final Map<String, Set<Plugin>> outgoingByChannel;
    private final Map<Plugin, Set<String>> outgoingByPlugin;
    private final Object incomingLock;
    private final Object outgoingLock;
    
    public StandardMessenger() {
        this.incomingByChannel = new HashMap<String, Set<PluginMessageListenerRegistration>>();
        this.incomingByPlugin = new HashMap<Plugin, Set<PluginMessageListenerRegistration>>();
        this.outgoingByChannel = new HashMap<String, Set<Plugin>>();
        this.outgoingByPlugin = new HashMap<Plugin, Set<String>>();
        this.incomingLock = new Object();
        this.outgoingLock = new Object();
    }
    
    private void addToOutgoing(@NotNull final Plugin plugin, @NotNull final String channel) {
        synchronized (this.outgoingLock) {
            Set<Plugin> plugins = this.outgoingByChannel.get(channel);
            Set<String> channels = this.outgoingByPlugin.get(plugin);
            if (plugins == null) {
                plugins = new HashSet<Plugin>();
                this.outgoingByChannel.put(channel, plugins);
            }
            if (channels == null) {
                channels = new HashSet<String>();
                this.outgoingByPlugin.put(plugin, channels);
            }
            plugins.add(plugin);
            channels.add(channel);
        }
    }
    
    private void removeFromOutgoing(@NotNull final Plugin plugin, @NotNull final String channel) {
        synchronized (this.outgoingLock) {
            final Set<Plugin> plugins = this.outgoingByChannel.get(channel);
            final Set<String> channels = this.outgoingByPlugin.get(plugin);
            if (plugins != null) {
                plugins.remove(plugin);
                if (plugins.isEmpty()) {
                    this.outgoingByChannel.remove(channel);
                }
            }
            if (channels != null) {
                channels.remove(channel);
                if (channels.isEmpty()) {
                    this.outgoingByChannel.remove(channel);
                }
            }
        }
    }
    
    private void removeFromOutgoing(@NotNull final Plugin plugin) {
        synchronized (this.outgoingLock) {
            final Set<String> channels = this.outgoingByPlugin.get(plugin);
            if (channels != null) {
                final String[] toRemove = channels.toArray(new String[channels.size()]);
                this.outgoingByPlugin.remove(plugin);
                for (final String channel : toRemove) {
                    this.removeFromOutgoing(plugin, channel);
                }
            }
        }
    }
    
    private void addToIncoming(@NotNull final PluginMessageListenerRegistration registration) {
        synchronized (this.incomingLock) {
            Set<PluginMessageListenerRegistration> registrations = this.incomingByChannel.get(registration.getChannel());
            if (registrations == null) {
                registrations = new HashSet<PluginMessageListenerRegistration>();
                this.incomingByChannel.put(registration.getChannel(), registrations);
            }
            else if (registrations.contains(registration)) {
                throw new IllegalArgumentException("This registration already exists");
            }
            registrations.add(registration);
            registrations = this.incomingByPlugin.get(registration.getPlugin());
            if (registrations == null) {
                registrations = new HashSet<PluginMessageListenerRegistration>();
                this.incomingByPlugin.put(registration.getPlugin(), registrations);
            }
            else if (registrations.contains(registration)) {
                throw new IllegalArgumentException("This registration already exists");
            }
            registrations.add(registration);
        }
    }
    
    private void removeFromIncoming(@NotNull final PluginMessageListenerRegistration registration) {
        synchronized (this.incomingLock) {
            Set<PluginMessageListenerRegistration> registrations = this.incomingByChannel.get(registration.getChannel());
            if (registrations != null) {
                registrations.remove(registration);
                if (registrations.isEmpty()) {
                    this.incomingByChannel.remove(registration.getChannel());
                }
            }
            registrations = this.incomingByPlugin.get(registration.getPlugin());
            if (registrations != null) {
                registrations.remove(registration);
                if (registrations.isEmpty()) {
                    this.incomingByPlugin.remove(registration.getPlugin());
                }
            }
        }
    }
    
    private void removeFromIncoming(@NotNull final Plugin plugin, @NotNull final String channel) {
        synchronized (this.incomingLock) {
            final Set<PluginMessageListenerRegistration> registrations = this.incomingByPlugin.get(plugin);
            if (registrations != null) {
                final PluginMessageListenerRegistration[] array;
                final PluginMessageListenerRegistration[] toRemove = array = registrations.toArray(new PluginMessageListenerRegistration[registrations.size()]);
                for (final PluginMessageListenerRegistration registration : array) {
                    if (registration.getChannel().equals(channel)) {
                        this.removeFromIncoming(registration);
                    }
                }
            }
        }
    }
    
    private void removeFromIncoming(@NotNull final Plugin plugin) {
        synchronized (this.incomingLock) {
            final Set<PluginMessageListenerRegistration> registrations = this.incomingByPlugin.get(plugin);
            if (registrations != null) {
                final PluginMessageListenerRegistration[] toRemove = registrations.toArray(new PluginMessageListenerRegistration[registrations.size()]);
                this.incomingByPlugin.remove(plugin);
                for (final PluginMessageListenerRegistration registration : toRemove) {
                    this.removeFromIncoming(registration);
                }
            }
        }
    }
    
    @Override
    public boolean isReservedChannel(@NotNull String channel) {
        channel = validateAndCorrectChannel(channel);
        return channel.equals("minecraft:register") || channel.equals("minecraft:unregister");
    }
    
    @Override
    public void registerOutgoingPluginChannel(@NotNull final Plugin plugin, @NotNull String channel) {
        if (plugin == null) {
            throw new IllegalArgumentException("Plugin cannot be null");
        }
        channel = validateAndCorrectChannel(channel);
        if (this.isReservedChannel(channel)) {
            throw new ReservedChannelException(channel);
        }
        this.addToOutgoing(plugin, channel);
    }
    
    @Override
    public void unregisterOutgoingPluginChannel(@NotNull final Plugin plugin, @NotNull String channel) {
        if (plugin == null) {
            throw new IllegalArgumentException("Plugin cannot be null");
        }
        channel = validateAndCorrectChannel(channel);
        this.removeFromOutgoing(plugin, channel);
    }
    
    @Override
    public void unregisterOutgoingPluginChannel(@NotNull final Plugin plugin) {
        if (plugin == null) {
            throw new IllegalArgumentException("Plugin cannot be null");
        }
        this.removeFromOutgoing(plugin);
    }
    
    @NotNull
    @Override
    public PluginMessageListenerRegistration registerIncomingPluginChannel(@NotNull final Plugin plugin, @NotNull String channel, @NotNull final PluginMessageListener listener) {
        if (plugin == null) {
            throw new IllegalArgumentException("Plugin cannot be null");
        }
        channel = validateAndCorrectChannel(channel);
        if (this.isReservedChannel(channel)) {
            throw new ReservedChannelException(channel);
        }
        if (listener == null) {
            throw new IllegalArgumentException("Listener cannot be null");
        }
        final PluginMessageListenerRegistration result = new PluginMessageListenerRegistration(this, plugin, channel, listener);
        this.addToIncoming(result);
        return result;
    }
    
    @Override
    public void unregisterIncomingPluginChannel(@NotNull final Plugin plugin, @NotNull String channel, @NotNull final PluginMessageListener listener) {
        if (plugin == null) {
            throw new IllegalArgumentException("Plugin cannot be null");
        }
        if (listener == null) {
            throw new IllegalArgumentException("Listener cannot be null");
        }
        channel = validateAndCorrectChannel(channel);
        this.removeFromIncoming(new PluginMessageListenerRegistration(this, plugin, channel, listener));
    }
    
    @Override
    public void unregisterIncomingPluginChannel(@NotNull final Plugin plugin, @NotNull String channel) {
        if (plugin == null) {
            throw new IllegalArgumentException("Plugin cannot be null");
        }
        channel = validateAndCorrectChannel(channel);
        this.removeFromIncoming(plugin, channel);
    }
    
    @Override
    public void unregisterIncomingPluginChannel(@NotNull final Plugin plugin) {
        if (plugin == null) {
            throw new IllegalArgumentException("Plugin cannot be null");
        }
        this.removeFromIncoming(plugin);
    }
    
    @NotNull
    @Override
    public Set<String> getOutgoingChannels() {
        synchronized (this.outgoingLock) {
            final Set<String> keys = this.outgoingByChannel.keySet();
            return (Set<String>)ImmutableSet.copyOf((Collection<?>)keys);
        }
    }
    
    @NotNull
    @Override
    public Set<String> getOutgoingChannels(@NotNull final Plugin plugin) {
        if (plugin == null) {
            throw new IllegalArgumentException("Plugin cannot be null");
        }
        synchronized (this.outgoingLock) {
            final Set<String> channels = this.outgoingByPlugin.get(plugin);
            if (channels != null) {
                return (Set<String>)ImmutableSet.copyOf((Collection<?>)channels);
            }
            return (Set<String>)ImmutableSet.of();
        }
    }
    
    @NotNull
    @Override
    public Set<String> getIncomingChannels() {
        synchronized (this.incomingLock) {
            final Set<String> keys = this.incomingByChannel.keySet();
            return (Set<String>)ImmutableSet.copyOf((Collection<?>)keys);
        }
    }
    
    @NotNull
    @Override
    public Set<String> getIncomingChannels(@NotNull final Plugin plugin) {
        if (plugin == null) {
            throw new IllegalArgumentException("Plugin cannot be null");
        }
        synchronized (this.incomingLock) {
            final Set<PluginMessageListenerRegistration> registrations = this.incomingByPlugin.get(plugin);
            if (registrations != null) {
                final ImmutableSet.Builder<String> builder = ImmutableSet.builder();
                for (final PluginMessageListenerRegistration registration : registrations) {
                    builder.add(registration.getChannel());
                }
                return builder.build();
            }
            return (Set<String>)ImmutableSet.of();
        }
    }
    
    @NotNull
    @Override
    public Set<PluginMessageListenerRegistration> getIncomingChannelRegistrations(@NotNull final Plugin plugin) {
        if (plugin == null) {
            throw new IllegalArgumentException("Plugin cannot be null");
        }
        synchronized (this.incomingLock) {
            final Set<PluginMessageListenerRegistration> registrations = this.incomingByPlugin.get(plugin);
            if (registrations != null) {
                return (Set<PluginMessageListenerRegistration>)ImmutableSet.copyOf((Collection<?>)registrations);
            }
            return (Set<PluginMessageListenerRegistration>)ImmutableSet.of();
        }
    }
    
    @NotNull
    @Override
    public Set<PluginMessageListenerRegistration> getIncomingChannelRegistrations(@NotNull String channel) {
        channel = validateAndCorrectChannel(channel);
        synchronized (this.incomingLock) {
            final Set<PluginMessageListenerRegistration> registrations = this.incomingByChannel.get(channel);
            if (registrations != null) {
                return (Set<PluginMessageListenerRegistration>)ImmutableSet.copyOf((Collection<?>)registrations);
            }
            return (Set<PluginMessageListenerRegistration>)ImmutableSet.of();
        }
    }
    
    @NotNull
    @Override
    public Set<PluginMessageListenerRegistration> getIncomingChannelRegistrations(@NotNull final Plugin plugin, @NotNull String channel) {
        if (plugin == null) {
            throw new IllegalArgumentException("Plugin cannot be null");
        }
        channel = validateAndCorrectChannel(channel);
        synchronized (this.incomingLock) {
            final Set<PluginMessageListenerRegistration> registrations = this.incomingByPlugin.get(plugin);
            if (registrations != null) {
                final ImmutableSet.Builder<PluginMessageListenerRegistration> builder = ImmutableSet.builder();
                for (final PluginMessageListenerRegistration registration : registrations) {
                    if (registration.getChannel().equals(channel)) {
                        builder.add(registration);
                    }
                }
                return builder.build();
            }
            return (Set<PluginMessageListenerRegistration>)ImmutableSet.of();
        }
    }
    
    @Override
    public boolean isRegistrationValid(@NotNull final PluginMessageListenerRegistration registration) {
        if (registration == null) {
            throw new IllegalArgumentException("Registration cannot be null");
        }
        synchronized (this.incomingLock) {
            final Set<PluginMessageListenerRegistration> registrations = this.incomingByPlugin.get(registration.getPlugin());
            return registrations != null && registrations.contains(registration);
        }
    }
    
    @Override
    public boolean isIncomingChannelRegistered(@NotNull final Plugin plugin, @NotNull String channel) {
        if (plugin == null) {
            throw new IllegalArgumentException("Plugin cannot be null");
        }
        channel = validateAndCorrectChannel(channel);
        synchronized (this.incomingLock) {
            final Set<PluginMessageListenerRegistration> registrations = this.incomingByPlugin.get(plugin);
            if (registrations != null) {
                for (final PluginMessageListenerRegistration registration : registrations) {
                    if (registration.getChannel().equals(channel)) {
                        return true;
                    }
                }
            }
            return false;
        }
    }
    
    @Override
    public boolean isOutgoingChannelRegistered(@NotNull final Plugin plugin, @NotNull String channel) {
        if (plugin == null) {
            throw new IllegalArgumentException("Plugin cannot be null");
        }
        channel = validateAndCorrectChannel(channel);
        synchronized (this.outgoingLock) {
            final Set<String> channels = this.outgoingByPlugin.get(plugin);
            return channels != null && channels.contains(channel);
        }
    }
    
    @Deprecated
    @Override
    public void dispatchIncomingMessage(@NotNull final Player source, @NotNull String channel, final byte[] message) {
        if (source == null) {
            throw new IllegalArgumentException("Player source cannot be null");
        }
        if (message == null) {
            throw new IllegalArgumentException("Message cannot be null");
        }
        channel = validateAndCorrectChannel(channel);
        final Set<PluginMessageListenerRegistration> registrations = this.getIncomingChannelRegistrations(channel);
        for (final PluginMessageListenerRegistration registration : registrations) {
            try {
                registration.getListener().onPluginMessageReceived(channel, source, message);
            }
            catch (final Throwable t) {
                registration.getPlugin().getLogger().log(Level.WARNING, String.format("Plugin %s generated an exception whilst handling plugin message", registration.getPlugin().getDescription().getFullName()), t);
            }
        }
    }
    
    @Override
    public void dispatchIncomingMessage(@NotNull final PlayerConnection source, @NotNull String channel, final byte[] message) {
        if (source == null) {
            throw new IllegalArgumentException("Player source cannot be null");
        }
        if (message == null) {
            throw new IllegalArgumentException("Message cannot be null");
        }
        channel = validateAndCorrectChannel(channel);
        final Set<PluginMessageListenerRegistration> registrations = this.getIncomingChannelRegistrations(channel);
        for (final PluginMessageListenerRegistration registration : registrations) {
            try {
                registration.getListener().onPluginMessageReceived(channel, source, message);
                if (!(source instanceof PlayerGameConnection)) {
                    continue;
                }
                final PlayerGameConnection gameConnection = (PlayerGameConnection)source;
                registration.getListener().onPluginMessageReceived(channel, gameConnection.getPlayer(), message);
            }
            catch (final Throwable t) {
                registration.getPlugin().getLogger().log(Level.WARNING, String.format("Plugin %s generated an exception whilst handling plugin message", registration.getPlugin().getDescription().getFullName()), t);
            }
        }
    }
    
    @Deprecated(since = "1.13")
    public static void validateChannel(@NotNull final String channel) {
        validateAndCorrectChannel(channel);
    }
    
    @Deprecated(since = "1.13")
    @NotNull
    public static String validateAndCorrectChannel(@NotNull final String channel) {
        if (channel == null) {
            throw new IllegalArgumentException("Channel cannot be null");
        }
        if (channel.equals("BungeeCord")) {
            return "bungeecord:main";
        }
        if (channel.equals("bungeecord:main")) {
            return "BungeeCord";
        }
        if (channel.length() > Messenger.MAX_CHANNEL_SIZE) {
            throw new ChannelNameTooLongException(channel.length(), shortened(channel));
        }
        if (channel.indexOf(58) == -1) {
            throw new IllegalArgumentException("Channel must contain : separator (attempted to use " + shortened(channel));
        }
        if (!channel.toLowerCase(Locale.ROOT).equals(channel)) {
            throw new IllegalArgumentException("Channel must be entirely lowercase (attempted to use " + shortened(channel));
        }
        return channel;
    }
    
    private static String shortened(String channel) {
        channel = StringUtils.normalizeSpace(channel);
        return (channel.length() > 32) ? (channel.substring(0, 32) + "...") : channel;
    }
    
    public static void validatePluginMessage(@NotNull final Messenger messenger, @NotNull final Plugin source, @NotNull final String channel, final byte[] message) {
        if (messenger == null) {
            throw new IllegalArgumentException("Messenger cannot be null");
        }
        if (source == null) {
            throw new IllegalArgumentException("Plugin source cannot be null");
        }
        if (!source.isEnabled()) {
            throw new IllegalArgumentException("Plugin must be enabled to send messages");
        }
        if (message == null) {
            throw new IllegalArgumentException("Message cannot be null");
        }
        if (!messenger.isOutgoingChannelRegistered(source, channel)) {
            throw new ChannelNotRegisteredException(channel);
        }
        if (message.length > 1048576) {
            throw new MessageTooLargeException(message);
        }
        validateChannel(channel);
    }
}
