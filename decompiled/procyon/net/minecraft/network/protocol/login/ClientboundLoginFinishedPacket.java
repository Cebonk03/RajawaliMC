// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.login;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.authlib.GameProfile;
import net.minecraft.network.protocol.Packet;

record ClientboundLoginFinishedPacket(GameProfile gameProfile) implements Packet<ClientLoginPacketListener> {
    public static final StreamCodec<ByteBuf, ClientboundLoginFinishedPacket> STREAM_CODEC;
    
    @Override
    public PacketType<ClientboundLoginFinishedPacket> type() {
        return LoginPacketTypes.CLIENTBOUND_LOGIN_FINISHED;
    }
    
    @Override
    public void handle(final ClientLoginPacketListener handler) {
        handler.handleLoginFinished(this);
    }
    
    @Override
    public boolean isTerminal() {
        return true;
    }
    
    static {
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super ByteBuf, GameProfile>)ByteBufCodecs.GAME_PROFILE, ClientboundLoginFinishedPacket::gameProfile, ClientboundLoginFinishedPacket::new);
    }
}
