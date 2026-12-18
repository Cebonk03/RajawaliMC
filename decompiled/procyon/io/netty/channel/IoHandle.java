// 
// Decompiled by Procyon v0.6.0
// 

package io.netty.channel;

public interface IoHandle extends AutoCloseable
{
    void handle(final IoRegistration p0, final IoEvent p1);
    
    default void registered() {
    }
    
    default void unregistered() {
    }
    
    void close() throws Exception;
}
