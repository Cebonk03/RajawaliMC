// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.jsonrpc.websocket;

import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import java.util.List;
import io.netty.channel.ChannelHandlerContext;
import com.google.gson.JsonElement;
import io.netty.handler.codec.MessageToMessageEncoder;

public class JsonToWebSocketEncoder extends MessageToMessageEncoder<JsonElement>
{
    @Override
    protected void encode(final ChannelHandlerContext ctx, final JsonElement message, final List<Object> out) {
        out.add(new TextWebSocketFrame(message.toString()));
    }
}
