/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.jsonrpc.methods;

import com.mojang.datafixers.util.Function5;
import java.util.Optional;
import net.minecraft.server.jsonrpc.methods.IpBanlistService;

final class IpBanlistService$IncomingIpBanDto$$Lambda
implements Function5 {
    private static transient /* synthetic */ String EnnWyyaUQv = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private IpBanlistService$IncomingIpBanDto$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4, Object object5) {
        return new IpBanlistService.IncomingIpBanDto((Optional)object, (Optional)object2, (Optional)object3, (Optional)object4, (Optional)object5);
    }
}

