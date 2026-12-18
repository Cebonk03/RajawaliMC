// 
// Decompiled by Procyon v0.6.0
// 

package io.netty.channel;

import io.netty.util.concurrent.EventExecutor;
import io.netty.util.concurrent.Future;

public interface IoEventLoop extends EventLoop, IoEventLoopGroup
{
    default IoEventLoop next() {
        return this;
    }
    
    Future<IoRegistration> register(final IoHandle p0);
    
    boolean isCompatible(final Class<? extends IoHandle> p0);
    
    boolean isIoType(final Class<? extends IoHandler> p0);
}
