/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.jsonrpc;

import net.minecraft.server.jsonrpc.OutgoingRpcMethod;
import net.minecraft.server.jsonrpc.api.MethodInfo;

final class OutgoingRpcMethod$$Lambda
implements OutgoingRpcMethod.Factory {
    private static transient /* synthetic */ String xvaNLxuoGa = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private OutgoingRpcMethod$$Lambda() {
    }

    public OutgoingRpcMethod create(MethodInfo methodInfo, OutgoingRpcMethod.Attributes attributes) {
        return new OutgoingRpcMethod.Notification(methodInfo, attributes);
    }
}

