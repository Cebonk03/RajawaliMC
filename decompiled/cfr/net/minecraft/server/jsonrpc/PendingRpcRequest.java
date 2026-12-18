/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.jsonrpc;

import com.google.gson.JsonElement;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.Holder;
import net.minecraft.server.jsonrpc.OutgoingRpcMethod;

public record PendingRpcRequest<Result>(Holder.Reference<? extends OutgoingRpcMethod<?, ? extends Result>> method, CompletableFuture<Result> resultFuture, long timeoutTime) {
    private static transient /* synthetic */ String azRsxNPHIY = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public void accept(JsonElement result) {
        try {
            Result object = this.method.value().decodeResult(result);
            this.resultFuture.complete(Objects.requireNonNull(object));
        }
        catch (Exception var3) {
            this.resultFuture.completeExceptionally(var3);
        }
    }

    public boolean timedOut(long time) {
        return time > this.timeoutTime;
    }
}

