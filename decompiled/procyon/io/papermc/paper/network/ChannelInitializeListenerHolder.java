// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.network;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Iterator;
import io.netty.channel.Channel;
import net.kyori.adventure.key.Key;
import java.util.Map;

public final class ChannelInitializeListenerHolder
{
    private static final Map<Key, ChannelInitializeListener> LISTENERS;
    private static final Map<Key, ChannelInitializeListener> IMMUTABLE_VIEW;
    
    private ChannelInitializeListenerHolder() {
    }
    
    public static boolean hasListener(final Key key) {
        return ChannelInitializeListenerHolder.LISTENERS.containsKey(key);
    }
    
    public static void addListener(final Key key, final ChannelInitializeListener listener) {
        ChannelInitializeListenerHolder.LISTENERS.put(key, listener);
    }
    
    public static ChannelInitializeListener removeListener(final Key key) {
        return ChannelInitializeListenerHolder.LISTENERS.remove(key);
    }
    
    public static Map<Key, ChannelInitializeListener> getListeners() {
        return ChannelInitializeListenerHolder.IMMUTABLE_VIEW;
    }
    
    public static void callListeners(final Channel channel) {
        for (final ChannelInitializeListener listener : ChannelInitializeListenerHolder.LISTENERS.values()) {
            listener.afterInitChannel(channel);
        }
    }
    
    static {
        LISTENERS = new LinkedHashMap<Key, ChannelInitializeListener>();
        IMMUTABLE_VIEW = Collections.unmodifiableMap((Map<? extends Key, ? extends ChannelInitializeListener>)ChannelInitializeListenerHolder.LISTENERS);
    }
}
