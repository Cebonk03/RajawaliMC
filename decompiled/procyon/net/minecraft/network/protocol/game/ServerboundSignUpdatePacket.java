// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ServerboundSignUpdatePacket implements Packet<ServerGamePacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ServerboundSignUpdatePacket> STREAM_CODEC;
    private static final int MAX_STRING_LENGTH = 384;
    private final BlockPos pos;
    private final String[] lines;
    private final boolean isFrontText;
    
    public ServerboundSignUpdatePacket(final BlockPos pos, final boolean isFrontText, final String line1, final String line2, final String line3, final String line4) {
        this.pos = pos;
        this.isFrontText = isFrontText;
        this.lines = new String[] { line1, line2, line3, line4 };
    }
    
    private ServerboundSignUpdatePacket(final FriendlyByteBuf buffer) {
        this.pos = buffer.readBlockPos();
        this.isFrontText = buffer.readBoolean();
        this.lines = new String[4];
        for (int i = 0; i < 4; ++i) {
            this.lines[i] = buffer.readUtf(384);
        }
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeBlockPos(this.pos);
        buffer.writeBoolean(this.isFrontText);
        for (int i = 0; i < 4; ++i) {
            buffer.writeUtf(this.lines[i]);
        }
    }
    
    @Override
    public PacketType<ServerboundSignUpdatePacket> type() {
        return GamePacketTypes.SERVERBOUND_SIGN_UPDATE;
    }
    
    @Override
    public void handle(final ServerGamePacketListener handler) {
        handler.handleSignUpdate(this);
    }
    
    public BlockPos getPos() {
        return this.pos;
    }
    
    public boolean isFrontText() {
        return this.isFrontText;
    }
    
    public String[] getLines() {
        return this.lines;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ServerboundSignUpdatePacket::write, ServerboundSignUpdatePacket::new);
    }
}
