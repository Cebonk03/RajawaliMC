/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.network.protocol.game;

import com.mojang.datafixers.util.Function3;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;

final class ClientboundSetTimePacket$$Lambda
implements Function3 {
    private static transient /* synthetic */ String xJlLaDxHol = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ClientboundSetTimePacket$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new ClientboundSetTimePacket((Long)object, (Long)object2, (Boolean)object3);
    }
}

