// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ServerboundUseItemOnPacket implements Packet<ServerGamePacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ServerboundUseItemOnPacket> STREAM_CODEC;
    private final BlockHitResult blockHit;
    private final InteractionHand hand;
    private final int sequence;
    public long timestamp;
    
    public ServerboundUseItemOnPacket(final InteractionHand hand, final BlockHitResult blockHit, final int sequence) {
        this.hand = hand;
        this.blockHit = blockHit;
        this.sequence = sequence;
    }
    
    private ServerboundUseItemOnPacket(final FriendlyByteBuf buffer) {
        this.timestamp = System.currentTimeMillis();
        this.hand = buffer.readEnum(InteractionHand.class);
        this.blockHit = buffer.readBlockHitResult();
        this.sequence = buffer.readVarInt();
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeEnum(this.hand);
        buffer.writeBlockHitResult(this.blockHit);
        buffer.writeVarInt(this.sequence);
    }
    
    @Override
    public PacketType<ServerboundUseItemOnPacket> type() {
        return GamePacketTypes.SERVERBOUND_USE_ITEM_ON;
    }
    
    @Override
    public void handle(final ServerGamePacketListener handler) {
        handler.handleUseItemOn(this);
    }
    
    public InteractionHand getHand() {
        return this.hand;
    }
    
    public BlockHitResult getHitResult() {
        return this.blockHit;
    }
    
    public int getSequence() {
        return this.sequence;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ServerboundUseItemOnPacket::write, ServerboundUseItemOnPacket::new);
    }
}
