// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ServerboundLockDifficultyPacket implements Packet<ServerGamePacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ServerboundLockDifficultyPacket> STREAM_CODEC;
    private final boolean locked;
    
    public ServerboundLockDifficultyPacket(final boolean locked) {
        this.locked = locked;
    }
    
    private ServerboundLockDifficultyPacket(final FriendlyByteBuf buffer) {
        this.locked = buffer.readBoolean();
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeBoolean(this.locked);
    }
    
    @Override
    public PacketType<ServerboundLockDifficultyPacket> type() {
        return GamePacketTypes.SERVERBOUND_LOCK_DIFFICULTY;
    }
    
    @Override
    public void handle(final ServerGamePacketListener handler) {
        handler.handleLockDifficulty(this);
    }
    
    public boolean isLocked() {
        return this.locked;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ServerboundLockDifficultyPacket::write, ServerboundLockDifficultyPacket::new);
    }
}
