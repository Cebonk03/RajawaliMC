/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.level;

import java.util.function.Function;
import net.minecraft.network.protocol.game.ClientboundBossEventPacket;
import net.minecraft.world.BossEvent;

final class ServerBossEvent$$Lambda
implements Function {
    private static transient /* synthetic */ String bdDSAsyjnK = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ServerBossEvent$$Lambda() {
    }

    public Object apply(Object object) {
        return ClientboundBossEventPacket.createUpdatePropertiesPacket((BossEvent)object);
    }
}

