// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.common;

import java.util.function.Function;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.dialog.Dialog;
import net.minecraft.core.Holder;
import net.minecraft.network.protocol.Packet;

record ClientboundShowDialogPacket(Holder<Dialog> dialog) implements Packet<ClientCommonPacketListener> {
    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundShowDialogPacket> STREAM_CODEC;
    public static final StreamCodec<ByteBuf, ClientboundShowDialogPacket> CONTEXT_FREE_STREAM_CODEC;
    
    @Override
    public PacketType<ClientboundShowDialogPacket> type() {
        return CommonPacketTypes.CLIENTBOUND_SHOW_DIALOG;
    }
    
    @Override
    public void handle(final ClientCommonPacketListener handler) {
        handler.handleShowDialog(this);
    }
    
    static {
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, Holder<Dialog>>)Dialog.STREAM_CODEC, ClientboundShowDialogPacket::dialog, ClientboundShowDialogPacket::new);
        CONTEXT_FREE_STREAM_CODEC = StreamCodec.composite((StreamCodec<? super ByteBuf, Holder>)Dialog.CONTEXT_FREE_STREAM_CODEC.map((Function<? super Dialog, ? extends Holder>)Holder::direct, (Function<? super Holder, ? extends Dialog>)Holder::value), ClientboundShowDialogPacket::dialog, ClientboundShowDialogPacket::new);
    }
}
