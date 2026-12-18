/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.jsonrpc.methods;

import com.mojang.datafixers.util.Function3;
import java.util.List;
import net.minecraft.network.protocol.status.ServerStatus;
import net.minecraft.server.jsonrpc.methods.ServerStateService;

final class ServerStateService$ServerState$$Lambda
implements Function3 {
    private static transient /* synthetic */ String hZQbMvuZTX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ServerStateService$ServerState$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new ServerStateService.ServerState((Boolean)object, (List)object2, (ServerStatus.Version)object3);
    }
}

