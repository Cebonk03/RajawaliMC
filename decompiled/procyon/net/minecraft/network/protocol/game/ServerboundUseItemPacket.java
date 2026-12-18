// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.InteractionHand;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ServerboundUseItemPacket implements Packet<ServerGamePacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ServerboundUseItemPacket> STREAM_CODEC;
    private final InteractionHand hand;
    private final int sequence;
    private final float yRot;
    private final float xRot;
    public long timestamp;
    
    public ServerboundUseItemPacket(final InteractionHand hand, final int sequence, final float yRot, final float xRot) {
        this.hand = hand;
        this.sequence = sequence;
        this.yRot = yRot;
        this.xRot = xRot;
    }
    
    private ServerboundUseItemPacket(final FriendlyByteBuf buffer) {
        this.timestamp = System.currentTimeMillis();
        this.hand = buffer.readEnum(InteractionHand.class);
        this.sequence = buffer.readVarInt();
        this.yRot = buffer.readFloat();
        this.xRot = buffer.readFloat();
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeEnum(this.hand);
        buffer.writeVarInt(this.sequence);
        buffer.writeFloat(this.yRot);
        buffer.writeFloat(this.xRot);
    }
    
    @Override
    public PacketType<ServerboundUseItemPacket> type() {
        return GamePacketTypes.SERVERBOUND_USE_ITEM;
    }
    
    @Override
    public void handle(final ServerGamePacketListener handler) {
        handler.handleUseItem(this);
    }
    
    public InteractionHand getHand() {
        return this.hand;
    }
    
    public int getSequence() {
        return this.sequence;
    }
    
    public float getYRot() {
        return this.yRot;
    }
    
    public float getXRot() {
        return this.xRot;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ServerboundUseItemPacket::write, ServerboundUseItemPacket::new);
    }
}
