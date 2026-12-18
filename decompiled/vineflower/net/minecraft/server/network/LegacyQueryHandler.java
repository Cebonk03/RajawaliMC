package net.minecraft.server.network;

import com.destroystokyo.paper.event.server.PaperServerListPingEvent;
import com.destroystokyo.paper.network.PaperLegacyStatusClient;
import com.destroystokyo.paper.network.PaperNetworkClient;
import com.mojang.logging.LogUtils;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufAllocator;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerInfo;
import org.slf4j.Logger;

public class LegacyQueryHandler extends ChannelInboundHandlerAdapter {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final ServerInfo server;
   private ByteBuf buf;

   public LegacyQueryHandler(ServerInfo server) {
      this.server = server;
   }

   @Override
   public void channelRead(ChannelHandlerContext ctx, Object message) {
      ByteBuf byteBuf = (ByteBuf)message;
      if (this.buf != null) {
         try {
            this.readLegacy1_6(ctx, byteBuf);
         } finally {
            byteBuf.release();
         }
      } else {
         byteBuf.markReaderIndex();
         boolean flag = true;

         try {
            try {
               if (byteBuf.readUnsignedByte() != 254) {
                  return;
               }

               SocketAddress socketAddress = ctx.channel().remoteAddress();
               int i = byteBuf.readableBytes();
               String string = null;
               if (i == 0) {
                  LOGGER.debug("Ping: (<1.3.x) from {}", MinecraftServer.getServer().logIPs() ? socketAddress : "<ip address withheld>");
                  PaperServerListPingEvent event = PaperLegacyStatusClient.processRequest(
                     MinecraftServer.getServer(), (InetSocketAddress)socketAddress, 39, null
                  );
                  if (event == null) {
                     ctx.close();
                     byteBuf.release();
                     flag = false;
                     return;
                  }

                  string = String.format(
                     Locale.ROOT, "%s§%d§%d", PaperLegacyStatusClient.getUnformattedMotd(event), event.getNumPlayers(), event.getMaxPlayers()
                  );
                  sendFlushAndClose(ctx, createLegacyDisconnectPacket(ctx.alloc(), string));
               } else {
                  if (byteBuf.readUnsignedByte() != 1) {
                     return;
                  }

                  if (byteBuf.isReadable()) {
                     if (byteBuf.readUnsignedByte() != 250) {
                        string = this.readLegacy1_6(ctx, byteBuf);
                        if (string == null) {
                           return;
                        }
                     }
                  } else {
                     LOGGER.debug("Ping: (1.4-1.5.x) from {}", MinecraftServer.getServer().logIPs() ? socketAddress : "<ip address withheld>");
                  }

                  if (string == null) {
                     PaperServerListPingEvent event = PaperLegacyStatusClient.processRequest(
                        MinecraftServer.getServer(), (InetSocketAddress)socketAddress, 127, null
                     );
                     if (event == null) {
                        ctx.close();
                        byteBuf.release();
                        flag = false;
                        return;
                     }

                     string = String.format(
                        Locale.ROOT,
                        "§1\u0000%d\u0000%s\u0000%s\u0000%d\u0000%d",
                        event.getProtocolVersion(),
                        this.server.getServerVersion(),
                        event.getMotd(),
                        event.getNumPlayers(),
                        event.getMaxPlayers()
                     );
                  }

                  sendFlushAndClose(ctx, createLegacyDisconnectPacket(ctx.alloc(), string));
               }

               byteBuf.release();
               flag = false;
            } catch (RuntimeException var17) {
            }
         } finally {
            if (flag) {
               byteBuf.resetReaderIndex();
               ctx.channel().pipeline().remove(this);
               ctx.fireChannelRead(message);
            }
         }
      }
   }

   private static boolean readCustomPayloadPacket(ByteBuf buffer) {
      short unsignedByte = buffer.readUnsignedByte();
      if (unsignedByte != 250) {
         return false;
      }

      String legacyString = LegacyProtocolUtils.readLegacyString(buffer);
      if (!"MC|PingHost".equals(legacyString)) {
         return false;
      }

      int unsignedShort = buffer.readUnsignedShort();
      if (buffer.readableBytes() != unsignedShort) {
         return false;
      }

      short unsignedByte1 = buffer.readUnsignedByte();
      if (unsignedByte1 < 73) {
         return false;
      }

      String legacyString1 = LegacyProtocolUtils.readLegacyString(buffer);
      int _int = buffer.readInt();
      return _int <= 65535;
   }

   private static String createVersion0Response(ServerInfo server) {
      return String.format(Locale.ROOT, "%s§%d§%d", server.getMotd(), server.getPlayerCount(), server.getMaxPlayers());
   }

   private static String createVersion1Response(ServerInfo server) {
      return String.format(
         Locale.ROOT,
         "§1\u0000%d\u0000%s\u0000%s\u0000%d\u0000%d",
         127,
         server.getServerVersion(),
         server.getMotd(),
         server.getPlayerCount(),
         server.getMaxPlayers()
      );
   }

   @Nullable
   private static String readLegacyString(ByteBuf buf) {
      int size = buf.readShort() * 2;
      if (!buf.isReadable(size)) {
         return null;
      }

      String result = buf.toString(buf.readerIndex(), size, StandardCharsets.UTF_16BE);
      buf.skipBytes(size);
      return result;
   }

   @Nullable
   private String readLegacy1_6(ChannelHandlerContext ctx, ByteBuf part) {
      ByteBuf buf = this.buf;
      if (buf == null) {
         this.buf = buf = ctx.alloc().buffer();
         buf.markReaderIndex();
      } else {
         buf.resetReaderIndex();
      }

      buf.writeBytes(part);
      if (!buf.isReadable(11)) {
         return null;
      }

      String string = readLegacyString(buf);
      if (string == null) {
         return null;
      }

      if (!string.equals("MC|PingHost")) {
         this.removeHandler(ctx);
         return null;
      }

      if (buf.isReadable(2) && buf.isReadable(buf.readShort())) {
         int protocolVersion = buf.readByte();
         String host = readLegacyString(buf);
         if (host == null) {
            this.removeHandler(ctx);
            return null;
         } else {
            int port = buf.readInt();
            if (buf.isReadable()) {
               this.removeHandler(ctx);
               return null;
            } else {
               buf.release();
               this.buf = null;
               LOGGER.debug("Ping: (1.6) from {}", MinecraftServer.getServer().logIPs() ? ctx.channel().remoteAddress() : "<ip address withheld>");
               MinecraftServer server = MinecraftServer.getServer();
               InetSocketAddress virtualHost = PaperNetworkClient.prepareVirtualHost(host, port);
               PaperServerListPingEvent event = PaperLegacyStatusClient.processRequest(
                  server, (InetSocketAddress)ctx.channel().remoteAddress(), protocolVersion, virtualHost
               );
               if (event == null) {
                  ctx.close();
                  return null;
               } else {
                  return String.format(
                     "§1\u0000%d\u0000%s\u0000%s\u0000%d\u0000%d",
                     event.getProtocolVersion(),
                     event.getVersion(),
                     PaperLegacyStatusClient.getMotd(event),
                     event.getNumPlayers(),
                     event.getMaxPlayers()
                  );
               }
            }
         }
      } else {
         return null;
      }
   }

   private void removeHandler(ChannelHandlerContext ctx) {
      ByteBuf buf = this.buf;
      this.buf = null;
      buf.resetReaderIndex();
      ctx.pipeline().remove(this);
      ctx.fireChannelRead(buf);
   }

   @Override
   public void handlerRemoved(ChannelHandlerContext ctx) {
      if (this.buf != null) {
         this.buf.release();
         this.buf = null;
      }
   }

   private static void sendFlushAndClose(ChannelHandlerContext ctx, ByteBuf buffer) {
      ctx.pipeline().firstContext().writeAndFlush(buffer).addListener(ChannelFutureListener.CLOSE);
   }

   private static ByteBuf createLegacyDisconnectPacket(ByteBufAllocator bufferAllocator, String reason) {
      ByteBuf byteBuf = bufferAllocator.buffer();
      byteBuf.writeByte(255);
      LegacyProtocolUtils.writeLegacyString(byteBuf, reason);
      return byteBuf;
   }
}
