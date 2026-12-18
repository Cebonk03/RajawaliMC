// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ServerboundRenameItemPacket implements Packet<ServerGamePacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ServerboundRenameItemPacket> STREAM_CODEC;
    private final String name;
    
    public ServerboundRenameItemPacket(final String name) {
        this.name = name;
    }
    
    private ServerboundRenameItemPacket(final FriendlyByteBuf buffer) {
        this.name = buffer.readUtf();
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeUtf(this.name);
    }
    
    @Override
    public PacketType<ServerboundRenameItemPacket> type() {
        return GamePacketTypes.SERVERBOUND_RENAME_ITEM;
    }
    
    @Override
    public void handle(final ServerGamePacketListener handler) {
        handler.handleRenameItem(this);
    }
    
    public String getName() {
        return this.name;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ServerboundRenameItemPacket::write, ServerboundRenameItemPacket::new);
    }
}
