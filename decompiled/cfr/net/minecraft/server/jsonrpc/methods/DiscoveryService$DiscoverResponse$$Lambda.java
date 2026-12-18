/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.jsonrpc.methods;

import com.mojang.datafixers.util.Function4;
import java.util.List;
import net.minecraft.server.jsonrpc.methods.DiscoveryService;

final class DiscoveryService$DiscoverResponse$$Lambda
implements Function4 {
    private static transient /* synthetic */ String SmZgKHkluV = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DiscoveryService$DiscoverResponse$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4) {
        return new DiscoveryService.DiscoverResponse((String)object, (DiscoveryService.DiscoverInfo)object2, (List)object3, (DiscoveryService.DiscoverComponents)object4);
    }
}

