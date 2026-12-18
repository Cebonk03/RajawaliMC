// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.jsonrpc;

import java.util.Objects;
import com.google.gson.JsonElement;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.Holder;

record PendingRpcRequest<Result>(Holder.Reference<? extends OutgoingRpcMethod<?, ? extends Result>> method, CompletableFuture<Result> resultFuture, long timeoutTime) {
    public void accept(final JsonElement result) {
        try {
            final Result object = ((OutgoingRpcMethod)this.method.value()).decodeResult(result);
            this.resultFuture.complete(Objects.requireNonNull(object));
        }
        catch (final Exception var3) {
            this.resultFuture.completeExceptionally(var3);
        }
    }
    
    public boolean timedOut(final long time) {
        return time > this.timeoutTime;
    }
}
