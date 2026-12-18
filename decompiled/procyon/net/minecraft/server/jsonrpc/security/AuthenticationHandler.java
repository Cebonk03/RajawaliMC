// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.jsonrpc.security;

import io.netty.util.concurrent.Future;
import io.netty.handler.codec.http.DefaultFullHttpResponse;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.http.HttpVersion;
import java.net.InetSocketAddress;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import io.netty.handler.codec.http.HttpHeaderNames;
import io.netty.handler.codec.http.HttpResponseStatus;
import io.netty.handler.codec.http.HttpResponse;
import io.netty.channel.ChannelPromise;
import io.netty.handler.codec.http.HttpRequest;
import io.netty.channel.ChannelHandlerContext;
import com.google.common.collect.Sets;
import com.mojang.logging.LogUtils;
import java.util.Set;
import io.netty.util.AttributeKey;
import org.slf4j.Logger;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelDuplexHandler;

@ChannelHandler.Sharable
public class AuthenticationHandler extends ChannelDuplexHandler
{
    private final Logger LOGGER;
    private static final AttributeKey<Boolean> AUTHENTICATED_KEY;
    private static final AttributeKey<Boolean> ATTR_WEBSOCKET_ALLOWED;
    private static final String SUBPROTOCOL_VALUE = "minecraft-v1";
    private static final String SUBPROTOCOL_HEADER_PREFIX = "minecraft-v1,";
    public static final String BEARER_PREFIX = "Bearer ";
    private final SecurityConfig securityConfig;
    private final Set<String> allowedOrigins;
    
    public AuthenticationHandler(final SecurityConfig securityConfig, final String allowedOrigins) {
        this.LOGGER = LogUtils.getLogger();
        this.securityConfig = securityConfig;
        this.allowedOrigins = Sets.newHashSet(allowedOrigins.split(","));
    }
    
    @Override
    public void channelRead(final ChannelHandlerContext ctx, final Object msg) throws Exception {
        final String clientIp = this.getClientIp(ctx);
        if (msg instanceof final HttpRequest httpRequest) {
            final SecurityCheckResult securityCheckResult = this.performSecurityChecks(httpRequest);
            if (!securityCheckResult.isAllowed()) {
                this.LOGGER.debug("Authentication rejected for connection with ip {}: {}", clientIp, securityCheckResult.getReason());
                ctx.channel().attr(AuthenticationHandler.AUTHENTICATED_KEY).set(false);
                this.sendUnauthorizedResponse(ctx, securityCheckResult.getReason());
                return;
            }
            ctx.channel().attr(AuthenticationHandler.AUTHENTICATED_KEY).set(true);
            if (securityCheckResult.isTokenSentInSecWebsocketProtocol()) {
                ctx.channel().attr(AuthenticationHandler.ATTR_WEBSOCKET_ALLOWED).set(Boolean.TRUE);
            }
        }
        final Boolean _boolean = ctx.channel().attr(AuthenticationHandler.AUTHENTICATED_KEY).get();
        if (Boolean.TRUE.equals(_boolean)) {
            super.channelRead(ctx, msg);
        }
        else {
            this.LOGGER.debug("Dropping unauthenticated connection with ip {}", clientIp);
            ctx.close();
        }
    }
    
    @Override
    public void write(final ChannelHandlerContext ctx, final Object msg, final ChannelPromise promise) throws Exception {
        if (msg instanceof final HttpResponse httpResponse) {
            if (httpResponse.status().code() == HttpResponseStatus.SWITCHING_PROTOCOLS.code() && ctx.channel().attr(AuthenticationHandler.ATTR_WEBSOCKET_ALLOWED).get() != null && ctx.channel().attr(AuthenticationHandler.ATTR_WEBSOCKET_ALLOWED).get().equals(Boolean.TRUE)) {
                httpResponse.headers().set((CharSequence)HttpHeaderNames.SEC_WEBSOCKET_PROTOCOL, (Object)"minecraft-v1");
            }
        }
        super.write(ctx, msg, promise);
    }
    
    private SecurityCheckResult performSecurityChecks(final HttpRequest request) {
        final String string = this.parseTokenInAuthorizationHeader(request);
        if (string != null) {
            return this.isValidApiKey(string) ? SecurityCheckResult.allowed() : SecurityCheckResult.denied("Invalid API key");
        }
        final String string2 = this.parseTokenInSecWebsocketProtocolHeader(request);
        if (string2 == null) {
            return SecurityCheckResult.denied("Missing API key");
        }
        if (!this.isAllowedOriginHeader(request)) {
            return SecurityCheckResult.denied("Origin Not Allowed");
        }
        return this.isValidApiKey(string2) ? SecurityCheckResult.allowed(true) : SecurityCheckResult.denied("Invalid API key");
    }
    
    private boolean isAllowedOriginHeader(final HttpRequest request) {
        final String string = request.headers().get((CharSequence)HttpHeaderNames.ORIGIN);
        return string != null && !string.isEmpty() && this.allowedOrigins.contains(string);
    }
    
    private String parseTokenInAuthorizationHeader(final HttpRequest request) {
        final String string = request.headers().get((CharSequence)HttpHeaderNames.AUTHORIZATION);
        return (string != null && string.startsWith("Bearer ")) ? string.substring("Bearer ".length()).trim() : null;
    }
    
    private String parseTokenInSecWebsocketProtocolHeader(final HttpRequest request) {
        final String string = request.headers().get((CharSequence)HttpHeaderNames.SEC_WEBSOCKET_PROTOCOL);
        return (string != null && string.startsWith("minecraft-v1,")) ? string.substring("minecraft-v1,".length()).trim() : null;
    }
    
    public boolean isValidApiKey(final String key) {
        if (key.isEmpty()) {
            return false;
        }
        final byte[] bytes = key.getBytes(StandardCharsets.UTF_8);
        final byte[] bytes2 = this.securityConfig.secretKey().getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(bytes, bytes2);
    }
    
    private String getClientIp(final ChannelHandlerContext ctx) {
        final InetSocketAddress inetSocketAddress = (InetSocketAddress)ctx.channel().remoteAddress();
        return inetSocketAddress.getAddress().getHostAddress();
    }
    
    private void sendUnauthorizedResponse(final ChannelHandlerContext ctx, final String message) {
        final String string = "{\"error\":\"Unauthorized\",\"message\":\"" + message + "\"}";
        final byte[] bytes = string.getBytes(StandardCharsets.UTF_8);
        final DefaultFullHttpResponse defaultFullHttpResponse = new DefaultFullHttpResponse(HttpVersion.HTTP_1_1, HttpResponseStatus.UNAUTHORIZED, Unpooled.wrappedBuffer(bytes));
        defaultFullHttpResponse.headers().set((CharSequence)HttpHeaderNames.CONTENT_TYPE, (Object)"application/json");
        defaultFullHttpResponse.headers().set((CharSequence)HttpHeaderNames.CONTENT_LENGTH, (Object)bytes.length);
        defaultFullHttpResponse.headers().set((CharSequence)HttpHeaderNames.CONNECTION, (Object)"close");
        ctx.writeAndFlush(defaultFullHttpResponse).addListener(future -> ctx.close());
    }
    
    static {
        AUTHENTICATED_KEY = AttributeKey.valueOf("authenticated");
        ATTR_WEBSOCKET_ALLOWED = AttributeKey.valueOf("websocket_auth_allowed");
    }
    
    static class SecurityCheckResult
    {
        private final boolean allowed;
        private final String reason;
        private final boolean tokenSentInSecWebsocketProtocol;
        
        private SecurityCheckResult(final boolean allowed, final String reason, final boolean tokenSentInSecWebsocketProtocol) {
            this.allowed = allowed;
            this.reason = reason;
            this.tokenSentInSecWebsocketProtocol = tokenSentInSecWebsocketProtocol;
        }
        
        public static SecurityCheckResult allowed() {
            return new SecurityCheckResult(true, null, false);
        }
        
        public static SecurityCheckResult allowed(final boolean tokenSentInSecWebsocketProtocol) {
            return new SecurityCheckResult(true, null, tokenSentInSecWebsocketProtocol);
        }
        
        public static SecurityCheckResult denied(final String reason) {
            return new SecurityCheckResult(false, reason, false);
        }
        
        public boolean isAllowed() {
            return this.allowed;
        }
        
        public String getReason() {
            return this.reason;
        }
        
        public boolean isTokenSentInSecWebsocketProtocol() {
            return this.tokenSentInSecWebsocketProtocol;
        }
    }
}
