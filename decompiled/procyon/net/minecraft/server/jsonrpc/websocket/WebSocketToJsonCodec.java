// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.jsonrpc.websocket;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import java.util.List;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import io.netty.handler.codec.MessageToMessageDecoder;

public class WebSocketToJsonCodec extends MessageToMessageDecoder<TextWebSocketFrame>
{
    @Override
    protected void decode(final ChannelHandlerContext ctx, final TextWebSocketFrame message, final List<Object> out) {
        final JsonElement jsonElement = JsonParser.parseString(message.text());
        out.add(jsonElement);
    }
}
