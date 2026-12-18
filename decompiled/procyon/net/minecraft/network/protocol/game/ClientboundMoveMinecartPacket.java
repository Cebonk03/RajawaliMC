// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.PacketListener;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.vehicle.minecart.NewMinecartBehavior;
import java.util.List;
import net.minecraft.network.protocol.Packet;

record ClientboundMoveMinecartPacket(int entityId, List<NewMinecartBehavior.MinecartStep> lerpSteps) implements Packet<ClientGamePacketListener> {
    public static final StreamCodec<FriendlyByteBuf, ClientboundMoveMinecartPacket> STREAM_CODEC;
    
    @Override
    public PacketType<ClientboundMoveMinecartPacket> type() {
        return GamePacketTypes.CLIENTBOUND_MOVE_MINECART_ALONG_TRACK;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleMinecartAlongTrack(this);
    }
    
    public Entity getEntity(final Level level) {
        return level.getEntity(this.entityId);
    }
    
    static {
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super FriendlyByteBuf, Integer>)ByteBufCodecs.VAR_INT, ClientboundMoveMinecartPacket::entityId, (StreamCodec<? super FriendlyByteBuf, List>)NewMinecartBehavior.MinecartStep.STREAM_CODEC.apply((StreamCodec.CodecOperation<ByteBuf, NewMinecartBehavior.MinecartStep, T2>)ByteBufCodecs.list()), ClientboundMoveMinecartPacket::lerpSteps, ClientboundMoveMinecartPacket::new);
    }
}
