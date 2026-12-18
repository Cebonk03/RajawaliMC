// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol;

import java.util.List;
import io.netty.channel.ChannelFuture;
import javax.annotation.Nullable;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.codec.StreamCodec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamDecoder;
import net.minecraft.network.codec.StreamMemberEncoder;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketListener;

public interface Packet<T extends PacketListener>
{
    PacketType<? extends Packet<T>> type();
    
    void handle(final T p0);
    
    default boolean hasLargePacketFallback() {
        return false;
    }
    
    default boolean packetTooLarge(final Connection manager) {
        return false;
    }
    
    default boolean isSkippable() {
        return false;
    }
    
    default boolean isTerminal() {
        return false;
    }
    
    default <B extends ByteBuf, T extends Packet<?>> StreamCodec<B, T> codec(final StreamMemberEncoder<B, T> encoder, final StreamDecoder<B, T> decoder) {
        return StreamCodec.ofMember(encoder, decoder);
    }
    
    default void onPacketDispatch(@Nullable final ServerPlayer player) {
    }
    
    default void onPacketDispatchFinish(@Nullable final ServerPlayer player, @Nullable final ChannelFuture future) {
    }
    
    default boolean hasFinishListener() {
        return false;
    }
    
    default boolean isReady() {
        return true;
    }
    
    @Nullable
    default List<Packet<?>> getExtraPackets() {
        return null;
    }
}
