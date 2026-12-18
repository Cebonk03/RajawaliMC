// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.common;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.nbt.Tag;
import java.util.Optional;
import net.minecraft.resources.Identifier;
import net.minecraft.network.protocol.Packet;

record ServerboundCustomClickActionPacket(Identifier id, Optional<Tag> payload) implements Packet<ServerCommonPacketListener> {
    private static final StreamCodec<ByteBuf, Optional<Tag>> UNTRUSTED_TAG_CODEC;
    public static final StreamCodec<ByteBuf, ServerboundCustomClickActionPacket> STREAM_CODEC;
    
    @Override
    public PacketType<ServerboundCustomClickActionPacket> type() {
        return CommonPacketTypes.SERVERBOUND_CUSTOM_CLICK_ACTION;
    }
    
    @Override
    public void handle(final ServerCommonPacketListener handler) {
        handler.handleCustomClickAction(this);
    }
    
    static {
        UNTRUSTED_TAG_CODEC = ByteBufCodecs.optionalTagCodec(() -> new NbtAccounter(32768L, 16)).apply(ByteBufCodecs.lengthPrefixed(65536));
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super ByteBuf, Identifier>)Identifier.STREAM_CODEC, ServerboundCustomClickActionPacket::id, (StreamCodec<? super ByteBuf, Optional<Tag>>)ServerboundCustomClickActionPacket.UNTRUSTED_TAG_CODEC, ServerboundCustomClickActionPacket::payload, ServerboundCustomClickActionPacket::new);
    }
}
