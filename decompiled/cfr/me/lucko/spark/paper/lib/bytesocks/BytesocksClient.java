/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper.lib.bytesocks;

import me.lucko.spark.paper.lib.bytesocks.BytesocksClientImpl;

public interface BytesocksClient {
    public static BytesocksClient create(String host, String userAgent) {
        return new BytesocksClientImpl(host, userAgent, true);
    }

    public static BytesocksClient createInsecure(String host, String userAgent) {
        return new BytesocksClientImpl(host, userAgent, false);
    }

    public Socket createAndConnect(Listener var1) throws Exception;

    public Socket connect(String var1, Listener var2) throws Exception;

    public static interface Listener {
        default public void onOpen() {
        }

        default public void onError(Throwable error) {
        }

        default public void onText(String data) {
        }

        default public void onClose(int statusCode, String reason) {
        }
    }

    public static interface Socket {
        public String channelId();

        public boolean isOpen();

        public void send(String var1);

        public void close(int var1, String var2);

        public void closeGracefully(int var1, String var2);
    }
}

