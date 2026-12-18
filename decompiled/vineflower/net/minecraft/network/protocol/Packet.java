package net.minecraft.network.protocol;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelFuture;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketListener;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.codec.StreamDecoder;
import net.minecraft.network.codec.StreamMemberEncoder;
import net.minecraft.server.level.ServerPlayer;

public interface Packet<T extends PacketListener> {
   PacketType<? extends Packet<T>> type();

   void handle(T var1);

   default boolean hasLargePacketFallback() {
      return false;
   }

   default boolean packetTooLarge(Connection manager) {
      return false;
   }

   default boolean isSkippable() {
      return false;
   }

   default boolean isTerminal() {
      return false;
   }

   static <B extends ByteBuf, T extends Packet<?>> StreamCodec<B, T> codec(StreamMemberEncoder<B, T> encoder, StreamDecoder<B, T> decoder) {
      return StreamCodec.ofMember(encoder, decoder);
   }

   default void onPacketDispatch(@Nullable ServerPlayer player) {
   }

   default void onPacketDispatchFinish(@Nullable ServerPlayer player, @Nullable ChannelFuture future) {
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
