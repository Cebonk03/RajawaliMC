/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.network.protocol.game;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamDecoder;
import net.minecraft.network.protocol.game.ClientboundBossEventPacket;

final class ClientboundBossEventPacket$$Lambda
implements StreamDecoder {
    private static transient /* synthetic */ String tmndsBdLUb = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ClientboundBossEventPacket$$Lambda() {
    }

    public Object decode(Object object) {
        return new ClientboundBossEventPacket((RegistryFriendlyByteBuf)object);
    }
}

