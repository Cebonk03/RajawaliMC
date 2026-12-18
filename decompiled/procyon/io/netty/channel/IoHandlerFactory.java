// 
// Decompiled by Procyon v0.6.0
// 

package io.netty.channel;

import io.netty.util.concurrent.ThreadAwareExecutor;

public interface IoHandlerFactory
{
    IoHandler newHandler(final ThreadAwareExecutor p0);
    
    default boolean isChangingThreadSupported() {
        return false;
    }
}
