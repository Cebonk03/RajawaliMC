// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import java.util.Collection;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import java.util.Optional;
import java.util.List;
import net.minecraft.network.protocol.Packet;

record ServerboundEditBookPacket(int slot, List<String> pages, Optional<String> title) implements Packet<ServerGamePacketListener> {
    public static final StreamCodec<FriendlyByteBuf, ServerboundEditBookPacket> STREAM_CODEC;
    
    public ServerboundEditBookPacket {
        pages = List.copyOf((Collection<? extends String>)pages);
    }
    
    @Override
    public PacketType<ServerboundEditBookPacket> type() {
        return GamePacketTypes.SERVERBOUND_EDIT_BOOK;
    }
    
    @Override
    public void handle(final ServerGamePacketListener handler) {
        handler.handleEditBook(this);
    }
    
    static {
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super FriendlyByteBuf, Integer>)ByteBufCodecs.VAR_INT, ServerboundEditBookPacket::slot, (StreamCodec<? super FriendlyByteBuf, List>)ByteBufCodecs.stringUtf8(1024).apply((StreamCodec.CodecOperation<ByteBuf, String, T2>)ByteBufCodecs.list(100)), ServerboundEditBookPacket::pages, (StreamCodec<? super FriendlyByteBuf, Optional>)ByteBufCodecs.stringUtf8(32).apply(ByteBufCodecs::optional), ServerboundEditBookPacket::title, ServerboundEditBookPacket::new);
    }
}
