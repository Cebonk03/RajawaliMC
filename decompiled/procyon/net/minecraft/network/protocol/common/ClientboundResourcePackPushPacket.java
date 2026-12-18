// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.common;

import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.chat.Component;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.network.protocol.Packet;

record ClientboundResourcePackPushPacket(UUID id, String url, String hash, boolean required, Optional<Component> prompt) implements Packet<ClientCommonPacketListener> {
    public static final int MAX_HASH_LENGTH = 40;
    public static final StreamCodec<ByteBuf, ClientboundResourcePackPushPacket> STREAM_CODEC;
    
    public ClientboundResourcePackPushPacket {
        if (hash.length() > 40) {
            throw new IllegalArgumentException("Hash is too long (max 40, was " + hash.length());
        }
    }
    
    @Override
    public PacketType<ClientboundResourcePackPushPacket> type() {
        return CommonPacketTypes.CLIENTBOUND_RESOURCE_PACK_PUSH;
    }
    
    @Override
    public void handle(final ClientCommonPacketListener handler) {
        handler.handleResourcePackPush(this);
    }
    
    static {
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super ByteBuf, UUID>)UUIDUtil.STREAM_CODEC, ClientboundResourcePackPushPacket::id, (StreamCodec<? super ByteBuf, String>)ByteBufCodecs.STRING_UTF8, ClientboundResourcePackPushPacket::url, (StreamCodec<? super ByteBuf, String>)ByteBufCodecs.stringUtf8(40), ClientboundResourcePackPushPacket::hash, (StreamCodec<? super ByteBuf, Boolean>)ByteBufCodecs.BOOL, ClientboundResourcePackPushPacket::required, (StreamCodec<? super ByteBuf, Optional>)ComponentSerialization.TRUSTED_CONTEXT_FREE_STREAM_CODEC.apply(ByteBufCodecs::optional), ClientboundResourcePackPushPacket::prompt, ClientboundResourcePackPushPacket::new);
    }
}
