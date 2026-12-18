// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.network;

import com.mojang.logging.LogUtils;
import io.netty.buffer.ByteBufAllocator;
import io.netty.util.concurrent.Future;
import io.netty.util.concurrent.GenericFutureListener;
import io.netty.channel.ChannelFutureListener;
import com.destroystokyo.paper.network.PaperNetworkClient;
import javax.annotation.Nullable;
import java.nio.charset.StandardCharsets;
import com.destroystokyo.paper.event.server.PaperServerListPingEvent;
import java.net.SocketAddress;
import io.netty.channel.ChannelHandler;
import java.util.Locale;
import com.destroystokyo.paper.network.PaperLegacyStatusClient;
import java.net.InetSocketAddress;
import net.minecraft.server.MinecraftServer;
import io.netty.channel.ChannelHandlerContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.server.ServerInfo;
import org.slf4j.Logger;
import io.netty.channel.ChannelInboundHandlerAdapter;

public class LegacyQueryHandler extends ChannelInboundHandlerAdapter
{
    private static final Logger LOGGER;
    private final ServerInfo server;
    private ByteBuf buf;
    
    public LegacyQueryHandler(final ServerInfo server) {
        this.server = server;
    }
    
    @Override
    public void channelRead(final ChannelHandlerContext ctx, final Object message) {
        final ByteBuf byteBuf = (ByteBuf)message;
        if (this.buf != null) {
            try {
                this.readLegacy1_6(ctx, byteBuf);
            }
            finally {
                byteBuf.release();
            }
            return;
        }
        byteBuf.markReaderIndex();
        boolean flag = true;
        try {
            if (byteBuf.readUnsignedByte() != 254) {
                return;
            }
            final SocketAddress socketAddress = ctx.channel().remoteAddress();
            final int i = byteBuf.readableBytes();
            String string = null;
            if (i == 0) {
                LegacyQueryHandler.LOGGER.debug("Ping: (<1.3.x) from {}", MinecraftServer.getServer().logIPs() ? socketAddress : "<ip address withheld>");
                final PaperServerListPingEvent event = PaperLegacyStatusClient.processRequest(MinecraftServer.getServer(), (InetSocketAddress)socketAddress, 39, null);
                if (event == null) {
                    ctx.close();
                    byteBuf.release();
                    flag = false;
                    return;
                }
                string = String.format(Locale.ROOT, "%s§%d§%d", PaperLegacyStatusClient.getUnformattedMotd(event), event.getNumPlayers(), event.getMaxPlayers());
                sendFlushAndClose(ctx, createLegacyDisconnectPacket(ctx.alloc(), string));
            }
            else {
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
                }
                else {
                    LegacyQueryHandler.LOGGER.debug("Ping: (1.4-1.5.x) from {}", MinecraftServer.getServer().logIPs() ? socketAddress : "<ip address withheld>");
                }
                if (string == null) {
                    final PaperServerListPingEvent event = PaperLegacyStatusClient.processRequest(MinecraftServer.getServer(), (InetSocketAddress)socketAddress, 127, null);
                    if (event == null) {
                        ctx.close();
                        byteBuf.release();
                        flag = false;
                        return;
                    }
                    string = String.format(Locale.ROOT, "§1\u0000%d\u0000%s\u0000%s\u0000%d\u0000%d", event.getProtocolVersion(), this.server.getServerVersion(), event.getMotd(), event.getNumPlayers(), event.getMaxPlayers());
                }
                sendFlushAndClose(ctx, createLegacyDisconnectPacket(ctx.alloc(), string));
            }
            byteBuf.release();
            flag = false;
        }
        catch (final RuntimeException ex) {}
        finally {
            if (flag) {
                byteBuf.resetReaderIndex();
                ctx.channel().pipeline().remove(this);
                ctx.fireChannelRead(message);
            }
        }
    }
    
    private static boolean readCustomPayloadPacket(final ByteBuf buffer) {
        final short unsignedByte = buffer.readUnsignedByte();
        if (unsignedByte != 250) {
            return false;
        }
        final String legacyString = LegacyProtocolUtils.readLegacyString(buffer);
        if (!"MC|PingHost".equals(legacyString)) {
            return false;
        }
        final int unsignedShort = buffer.readUnsignedShort();
        if (buffer.readableBytes() != unsignedShort) {
            return false;
        }
        final short unsignedByte2 = buffer.readUnsignedByte();
        if (unsignedByte2 < 73) {
            return false;
        }
        final String legacyString2 = LegacyProtocolUtils.readLegacyString(buffer);
        final int _int = buffer.readInt();
        return _int <= 65535;
    }
    
    private static String createVersion0Response(final ServerInfo server) {
        return String.format(Locale.ROOT, "%s§%d§%d", server.getMotd(), server.getPlayerCount(), server.getMaxPlayers());
    }
    
    private static String createVersion1Response(final ServerInfo server) {
        return String.format(Locale.ROOT, "§1\u0000%d\u0000%s\u0000%s\u0000%d\u0000%d", 127, server.getServerVersion(), server.getMotd(), server.getPlayerCount(), server.getMaxPlayers());
    }
    
    @Nullable
    private static String readLegacyString(final ByteBuf buf) {
        final int size = buf.readShort() * 2;
        if (!buf.isReadable(size)) {
            return null;
        }
        final String result = buf.toString(buf.readerIndex(), size, StandardCharsets.UTF_16BE);
        buf.skipBytes(size);
        return result;
    }
    
    @Nullable
    private String readLegacy1_6(final ChannelHandlerContext ctx, final ByteBuf part) {
        ByteBuf buf = this.buf;
        if (buf == null) {
            buf = (this.buf = ctx.alloc().buffer());
            buf.markReaderIndex();
        }
        else {
            buf.resetReaderIndex();
        }
        buf.writeBytes(part);
        if (!buf.isReadable(11)) {
            return null;
        }
        final String string = readLegacyString(buf);
        if (string == null) {
            return null;
        }
        if (!string.equals("MC|PingHost")) {
            this.removeHandler(ctx);
            return null;
        }
        if (!buf.isReadable(2) || !buf.isReadable(buf.readShort())) {
            return null;
        }
        final int protocolVersion = buf.readByte();
        final String host = readLegacyString(buf);
        if (host == null) {
            this.removeHandler(ctx);
            return null;
        }
        final int port = buf.readInt();
        if (buf.isReadable()) {
            this.removeHandler(ctx);
            return null;
        }
        buf.release();
        this.buf = null;
        LegacyQueryHandler.LOGGER.debug("Ping: (1.6) from {}", MinecraftServer.getServer().logIPs() ? ctx.channel().remoteAddress() : "<ip address withheld>");
        final MinecraftServer server = MinecraftServer.getServer();
        final InetSocketAddress virtualHost = PaperNetworkClient.prepareVirtualHost(host, port);
        final PaperServerListPingEvent event = PaperLegacyStatusClient.processRequest(server, (InetSocketAddress)ctx.channel().remoteAddress(), protocolVersion, virtualHost);
        if (event == null) {
            ctx.close();
            return null;
        }
        final String response = String.format("§1\u0000%d\u0000%s\u0000%s\u0000%d\u0000%d", event.getProtocolVersion(), event.getVersion(), PaperLegacyStatusClient.getMotd(event), event.getNumPlayers(), event.getMaxPlayers());
        return response;
    }
    
    private void removeHandler(final ChannelHandlerContext ctx) {
        final ByteBuf buf = this.buf;
        this.buf = null;
        buf.resetReaderIndex();
        ctx.pipeline().remove(this);
        ctx.fireChannelRead((Object)buf);
    }
    
    @Override
    public void handlerRemoved(final ChannelHandlerContext ctx) {
        if (this.buf != null) {
            this.buf.release();
            this.buf = null;
        }
    }
    
    private static void sendFlushAndClose(final ChannelHandlerContext ctx, final ByteBuf buffer) {
        ctx.pipeline().firstContext().writeAndFlush(buffer).addListener((GenericFutureListener<? extends Future<? super Void>>)ChannelFutureListener.CLOSE);
    }
    
    private static ByteBuf createLegacyDisconnectPacket(final ByteBufAllocator bufferAllocator, final String reason) {
        final ByteBuf byteBuf = bufferAllocator.buffer();
        byteBuf.writeByte(255);
        LegacyProtocolUtils.writeLegacyString(byteBuf, reason);
        return byteBuf;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
