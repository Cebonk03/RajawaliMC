// 
// Decompiled by Procyon v0.6.0
// 

package io.netty.util.concurrent;

import java.util.concurrent.Executor;

public interface ThreadAwareExecutor extends Executor
{
    boolean isExecutorThread(final Thread p0);
}
