/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.network.protocol.handshake;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.protocol.handshake.ClientIntentionPacket;
import net.minecraft.network.protocol.handshake.ServerHandshakePacketListener;
import net.minecraft.resources.Identifier;

public class HandshakePacketTypes {
    public static final PacketType<ClientIntentionPacket> CLIENT_INTENTION = HandshakePacketTypes.createServerbound("intention");
    private static transient /* synthetic */ String PTFUbMxwSa = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private static <T extends Packet<ServerHandshakePacketListener>> PacketType<T> createServerbound(String name) {
        return new PacketType(PacketFlow.SERVERBOUND, Identifier.withDefaultNamespace(name));
    }
}

