// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.lib.bytesocks;

public interface BytesocksClient
{
    default BytesocksClient create(final String host, final String userAgent) {
        return new BytesocksClientImpl(host, userAgent, true);
    }
    
    default BytesocksClient createInsecure(final String host, final String userAgent) {
        return new BytesocksClientImpl(host, userAgent, false);
    }
    
    Socket createAndConnect(final Listener p0) throws Exception;
    
    Socket connect(final String p0, final Listener p1) throws Exception;
    
    public interface Listener
    {
        default void onOpen() {
        }
        
        default void onError(final Throwable error) {
        }
        
        default void onText(final String data) {
        }
        
        default void onClose(final int statusCode, final String reason) {
        }
    }
    
    public interface Socket
    {
        String channelId();
        
        boolean isOpen();
        
        void send(final String p0);
        
        void close(final int p0, final String p1);
        
        void closeGracefully(final int p0, final String p1);
    }
}
