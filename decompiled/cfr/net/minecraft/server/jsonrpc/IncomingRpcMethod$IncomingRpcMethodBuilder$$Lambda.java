/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.jsonrpc;

import java.util.function.Function;
import net.minecraft.server.jsonrpc.IncomingRpcMethod;
import net.minecraft.server.jsonrpc.internalapi.MinecraftApi;
import net.minecraft.server.jsonrpc.methods.ClientInfo;

final class IncomingRpcMethod$IncomingRpcMethodBuilder$$Lambda
implements IncomingRpcMethod.ParameterlessRpcMethodFunction {
    private final Function arg$1;
    private static transient /* synthetic */ String igOoXtJwSZ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private IncomingRpcMethod$IncomingRpcMethodBuilder$$Lambda(Function function) {
        this.arg$1 = function;
    }

    public Object apply(MinecraftApi minecraftApi, ClientInfo clientInfo) {
        return IncomingRpcMethod.IncomingRpcMethodBuilder.lambda$new$0(this.arg$1, minecraftApi, clientInfo);
    }
}

