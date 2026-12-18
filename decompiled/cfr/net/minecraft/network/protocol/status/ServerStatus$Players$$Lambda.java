/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.network.protocol.status;

import com.mojang.datafixers.util.Function3;
import java.util.List;
import net.minecraft.network.protocol.status.ServerStatus;

final class ServerStatus$Players$$Lambda
implements Function3 {
    private static transient /* synthetic */ String LeqHAFLtds = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ServerStatus$Players$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new ServerStatus.Players((Integer)object, (Integer)object2, (List)object3);
    }
}

