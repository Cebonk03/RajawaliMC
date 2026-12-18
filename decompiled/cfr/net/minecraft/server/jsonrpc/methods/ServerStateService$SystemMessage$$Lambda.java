/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.jsonrpc.methods;

import com.mojang.datafixers.util.Function3;
import java.util.Optional;
import net.minecraft.server.jsonrpc.methods.Message;
import net.minecraft.server.jsonrpc.methods.ServerStateService;

final class ServerStateService$SystemMessage$$Lambda
implements Function3 {
    private static transient /* synthetic */ String hcSuUtPQYa = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ServerStateService$SystemMessage$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new ServerStateService.SystemMessage((Message)object, (Boolean)object2, (Optional)object3);
    }
}

