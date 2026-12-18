// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.login;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.chat.ComponentSerialization;
import java.util.Locale;
import io.netty.buffer.ByteBuf;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.google.gson.JsonElement;
import net.minecraft.resources.RegistryOps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;

record ClientboundLoginDisconnectPacket(Component reason) implements Packet<ClientLoginPacketListener> {
    private static final RegistryOps<JsonElement> OPS;
    public static final StreamCodec<FriendlyByteBuf, ClientboundLoginDisconnectPacket> STREAM_CODEC;
    
    @Override
    public PacketType<ClientboundLoginDisconnectPacket> type() {
        return LoginPacketTypes.CLIENTBOUND_LOGIN_DISCONNECT;
    }
    
    @Override
    public void handle(final ClientLoginPacketListener handler) {
        handler.handleDisconnect(this);
    }
    
    static {
        OPS = RegistryAccess.EMPTY.createSerializationContext((DynamicOps<JsonElement>)JsonOps.INSTANCE);
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super FriendlyByteBuf, Component>)new StreamCodec<FriendlyByteBuf, Component>() {
            private static final StreamCodec<ByteBuf, JsonElement> LENIENT_JSON;
            
            @Override
            public Component decode(final FriendlyByteBuf buffer) {
                final Locale bufLocale = buffer.adventure$locale;
                return ClientboundLoginDisconnectPacket$1.LENIENT_JSON.apply(ByteBufCodecs.fromCodec(ClientboundLoginDisconnectPacket.OPS, ComponentSerialization.localizedCodec((bufLocale == null) ? Locale.US : bufLocale))).decode(buffer);
            }
            
            @Override
            public void encode(final FriendlyByteBuf buffer, final Component value) {
                final Locale bufLocale = buffer.adventure$locale;
                ClientboundLoginDisconnectPacket$1.LENIENT_JSON.apply(ByteBufCodecs.fromCodec(ClientboundLoginDisconnectPacket.OPS, ComponentSerialization.localizedCodec((bufLocale == null) ? Locale.US : bufLocale))).encode(buffer, value);
            }
            
            static {
                LENIENT_JSON = ByteBufCodecs.lenientJson(262144);
            }
        }, ClientboundLoginDisconnectPacket::reason, ClientboundLoginDisconnectPacket::new);
    }
}
