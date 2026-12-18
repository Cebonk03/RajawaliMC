// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.jsonrpc.internalapi;

import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

public interface MinecraftExecutorService
{
     <V> CompletableFuture<V> submit(final Supplier<V> p0);
    
    CompletableFuture<Void> submit(final Runnable p0);
}
