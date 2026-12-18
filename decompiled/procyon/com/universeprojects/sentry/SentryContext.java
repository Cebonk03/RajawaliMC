// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.sentry;

import org.bukkit.command.Command;
import java.lang.reflect.Modifier;
import java.util.TreeMap;
import java.util.Map;
import java.lang.reflect.Field;
import org.bukkit.event.player.PlayerEvent;
import org.bukkit.plugin.RegisteredListener;
import org.bukkit.event.Event;
import org.bukkit.entity.Player;
import org.bukkit.command.CommandSender;
import org.apache.logging.log4j.ThreadContext;
import org.jetbrains.annotations.Nullable;
import org.bukkit.plugin.Plugin;
import com.google.gson.Gson;

public class SentryContext
{
    private static final Gson GSON;
    
    public static void setPluginContext(@Nullable final Plugin plugin) {
        if (plugin != null) {
            ThreadContext.put("pufferfishsentry_pluginname", plugin.getName());
            ThreadContext.put("pufferfishsentry_pluginversion", plugin.getDescription().getVersion());
        }
    }
    
    public static void removePluginContext() {
        ThreadContext.remove("pufferfishsentry_pluginname");
        ThreadContext.remove("pufferfishsentry_pluginversion");
    }
    
    public static void setSenderContext(@Nullable final CommandSender sender) {
        if (sender != null) {
            ThreadContext.put("pufferfishsentry_playername", sender.getName());
            if (sender instanceof final Player player) {
                ThreadContext.put("pufferfishsentry_playerid", player.getUniqueId().toString());
            }
        }
    }
    
    public static void removeSenderContext() {
        ThreadContext.remove("pufferfishsentry_playername");
        ThreadContext.remove("pufferfishsentry_playerid");
    }
    
    public static void setEventContext(final Event event, final RegisteredListener registration) {
        setPluginContext(registration.getPlugin());
        try {
            Player player = null;
            if (event instanceof final PlayerEvent playerEvent) {
                player = playerEvent.getPlayer();
            }
            else {
                final Class<? extends Event> eventClass = event.getClass();
                Field playerField = null;
                for (final Field field : eventClass.getDeclaredFields()) {
                    if (field.getType().equals(Player.class)) {
                        playerField = field;
                        break;
                    }
                }
                if (playerField != null) {
                    playerField.setAccessible(true);
                    player = (Player)playerField.get(event);
                }
            }
            if (player != null) {
                setSenderContext(player);
            }
        }
        catch (final Exception ex) {}
        ThreadContext.put("pufferfishsentry_eventdata", SentryContext.GSON.toJson(serializeFields(event)));
    }
    
    public static void removeEventContext() {
        removePluginContext();
        removeSenderContext();
        ThreadContext.remove("pufferfishsentry_eventdata");
    }
    
    private static Map<String, String> serializeFields(final Object object) {
        final Map<String, String> fields = new TreeMap<String, String>();
        fields.put("_class", object.getClass().getName());
        for (final Field declaredField : object.getClass().getDeclaredFields()) {
            try {
                if (!Modifier.isStatic(declaredField.getModifiers())) {
                    final String fieldName = declaredField.getName();
                    if (!fieldName.equals("handlers")) {
                        declaredField.setAccessible(true);
                        final Object value = declaredField.get(object);
                        if (value != null) {
                            fields.put(fieldName, value.toString());
                        }
                        else {
                            fields.put(fieldName, "<null>");
                        }
                    }
                }
            }
            catch (final Exception ex) {}
        }
        return fields;
    }
    
    static {
        GSON = new Gson();
    }
    
    public static class State
    {
        private Plugin plugin;
        private Command command;
        private String commandLine;
        private Event event;
        private RegisteredListener registeredListener;
        
        public Plugin getPlugin() {
            return this.plugin;
        }
        
        public void setPlugin(final Plugin plugin) {
            this.plugin = plugin;
        }
        
        public Command getCommand() {
            return this.command;
        }
        
        public void setCommand(final Command command) {
            this.command = command;
        }
        
        public String getCommandLine() {
            return this.commandLine;
        }
        
        public void setCommandLine(final String commandLine) {
            this.commandLine = commandLine;
        }
        
        public Event getEvent() {
            return this.event;
        }
        
        public void setEvent(final Event event) {
            this.event = event;
        }
        
        public RegisteredListener getRegisteredListener() {
            return this.registeredListener;
        }
        
        public void setRegisteredListener(final RegisteredListener registeredListener) {
            this.registeredListener = registeredListener;
        }
    }
}
