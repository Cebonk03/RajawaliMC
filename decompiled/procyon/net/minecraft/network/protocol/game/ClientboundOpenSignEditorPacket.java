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

public class ClientboundOpenSignEditorPacket implements Packet<ClientGamePacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ClientboundOpenSignEditorPacket> STREAM_CODEC;
    private final BlockPos pos;
    private final boolean isFrontText;
    
    public ClientboundOpenSignEditorPacket(final BlockPos pos, final boolean isFrontText) {
        this.pos = pos;
        this.isFrontText = isFrontText;
    }
    
    private ClientboundOpenSignEditorPacket(final FriendlyByteBuf buffer) {
        this.pos = buffer.readBlockPos();
        this.isFrontText = buffer.readBoolean();
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeBlockPos(this.pos);
        buffer.writeBoolean(this.isFrontText);
    }
    
    @Override
    public PacketType<ClientboundOpenSignEditorPacket> type() {
        return GamePacketTypes.CLIENTBOUND_OPEN_SIGN_EDITOR;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleOpenSignEditor(this);
    }
    
    public BlockPos getPos() {
        return this.pos;
    }
    
    public boolean isFrontText() {
        return this.isFrontText;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundOpenSignEditorPacket::write, ClientboundOpenSignEditorPacket::new);
    }
}
