// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.lib.bytesocks;

import me.lucko.spark.paper.lib.bytesocks.ws.handshake.ServerHandshake;
import java.util.Map;
import me.lucko.spark.paper.lib.bytesocks.ws.client.WebSocketClient;
import java.util.HashMap;
import java.io.IOException;
import java.net.URL;
import java.net.HttpURLConnection;
import java.net.URI;

class BytesocksClientImpl implements BytesocksClient
{
    private final String httpUrl;
    private final String wsUrl;
    private final String userAgent;
    
    BytesocksClientImpl(final String host, final String userAgent, final boolean secure) {
        this.httpUrl = (secure ? "https://" : "http://") + host + "/";
        this.wsUrl = (secure ? "wss://" : "ws://") + host + "/";
        this.userAgent = userAgent;
    }
    
    @Override
    public Socket createAndConnect(final Listener listener) throws Exception {
        final String channelId = this.create();
        return this.connect(channelId, listener);
    }
    
    private String create() throws IOException {
        final URL url = URI.create(this.httpUrl + "create").toURL();
        final HttpURLConnection connection = (HttpURLConnection)url.openConnection();
        try {
            connection.setRequestProperty("User-Agent", this.userAgent);
            connection.connect();
            if (connection.getResponseCode() != 201) {
                throw new RuntimeException("Request failed: " + connection.getResponseMessage());
            }
            final String channelId = connection.getHeaderField("Location");
            if (channelId == null) {
                throw new RuntimeException("Location header not returned: " + connection);
            }
            return channelId;
        }
        finally {
            connection.disconnect();
        }
    }
    
    @Override
    public Socket connect(final String channelId, final Listener listener) throws Exception {
        final URI url = URI.create(this.wsUrl + channelId);
        final Map<String, String> headers = new HashMap<String, String>();
        headers.put("User-Agent", this.userAgent);
        final WebSocketClient socket = new WebSocketClient(url, headers) {
            @Override
            public void onOpen(final ServerHandshake handshake) {
                listener.onOpen();
            }
            
            @Override
            public void onMessage(final String message) {
                listener.onText(message);
            }
            
            @Override
            public void onClose(final int code, final String reason, final boolean remote) {
                listener.onClose(code, reason);
            }
            
            @Override
            public void onError(final Exception ex) {
                listener.onError(ex);
            }
        };
        socket.setDaemon(true);
        socket.connectBlocking();
        return (Socket)new BytesocksClientImpl.SocketImpl(channelId, socket, (BytesocksClientImpl$1)null);
    }
}
