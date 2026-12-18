// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.connection;

import com.destroystokyo.paper.ClientOption;
import org.bukkit.ServerLinks;
import java.util.Map;
import org.bukkit.plugin.messaging.PluginMessageRecipient;

public interface PlayerCommonConnection extends WritablePlayerCookieConnection, ReadablePlayerCookieConnection, PluginMessageRecipient
{
    void sendReportDetails(final Map<String, String> p0);
    
    void sendLinks(final ServerLinks p0);
    
    void transfer(final String p0, final int p1);
    
     <T> T getClientOption(final ClientOption<T> p0);
}
