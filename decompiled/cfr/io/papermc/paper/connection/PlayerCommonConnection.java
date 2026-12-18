/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.connection;

import com.destroystokyo.paper.ClientOption;
import io.papermc.paper.connection.ReadablePlayerCookieConnection;
import io.papermc.paper.connection.WritablePlayerCookieConnection;
import java.util.Map;
import org.bukkit.ServerLinks;
import org.bukkit.plugin.messaging.PluginMessageRecipient;

public interface PlayerCommonConnection
extends WritablePlayerCookieConnection,
ReadablePlayerCookieConnection,
PluginMessageRecipient {
    public void sendReportDetails(Map<String, String> var1);

    public void sendLinks(ServerLinks var1);

    public void transfer(String var1, int var2);

    public <T> T getClientOption(ClientOption<T> var1);
}

