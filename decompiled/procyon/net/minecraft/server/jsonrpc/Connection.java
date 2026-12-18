// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.jsonrpc;

import com.mojang.logging.LogUtils;
import net.minecraft.server.jsonrpc.methods.RemoteRpcErrorException;
import java.util.Optional;
import java.util.concurrent.CompletionException;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.jsonrpc.methods.MethodNotFoundJsonRpcException;
import net.minecraft.server.jsonrpc.methods.InvalidRequestJsonRpcException;
import net.minecraft.server.jsonrpc.methods.EncodeJsonRpcException;
import net.minecraft.server.jsonrpc.methods.InvalidParameterJsonRpcException;
import net.minecraft.util.GsonHelper;
import com.google.common.annotations.VisibleForTesting;
import com.google.gson.JsonNull;
import org.jetbrains.annotations.Contract;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.Holder;
import java.util.stream.Stream;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.Objects;
import com.google.gson.JsonArray;
import java.util.List;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.timeout.ReadTimeoutException;
import net.minecraft.util.Util;
import it.unimi.dsi.fastutil.ints.Int2ObjectMaps;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.server.jsonrpc.internalapi.MinecraftApi;
import io.netty.channel.Channel;
import net.minecraft.server.jsonrpc.methods.ClientInfo;
import java.util.concurrent.atomic.AtomicInteger;
import org.slf4j.Logger;
import com.google.gson.JsonElement;
import io.netty.channel.SimpleChannelInboundHandler;

public class Connection extends SimpleChannelInboundHandler<JsonElement>
{
    private static final Logger LOGGER;
    private static final AtomicInteger CONNECTION_ID_COUNTER;
    private final JsonRpcLogger jsonRpcLogger;
    private final ClientInfo clientInfo;
    private final ManagementServer managementServer;
    private final Channel channel;
    private final MinecraftApi minecraftApi;
    private final AtomicInteger transactionId;
    private final Int2ObjectMap<PendingRpcRequest<?>> pendingRequests;
    
    public Connection(final Channel channel, final ManagementServer managementServer, final MinecraftApi minecraftApi, final JsonRpcLogger jsonRpcLogger) {
        this.transactionId = new AtomicInteger();
        this.pendingRequests = Int2ObjectMaps.synchronize(new Int2ObjectOpenHashMap<PendingRpcRequest<?>>());
        this.clientInfo = ClientInfo.of(Connection.CONNECTION_ID_COUNTER.incrementAndGet());
        this.managementServer = managementServer;
        this.minecraftApi = minecraftApi;
        this.channel = channel;
        this.jsonRpcLogger = jsonRpcLogger;
    }
    
    public void tick() {
        final long millis = Util.getMillis();
        this.pendingRequests.int2ObjectEntrySet().removeIf(entry -> {
            final boolean flag = ((PendingRpcRequest)entry.getValue()).timedOut(millis);
            if (flag) {
                ((PendingRpcRequest)entry.getValue()).resultFuture().completeExceptionally((Throwable)new ReadTimeoutException("RPC method " + String.valueOf(((PendingRpcRequest)entry.getValue()).method().key().identifier()) + " timed out waiting for response"));
            }
            return flag;
        });
    }
    
    @Override
    public void channelActive(final ChannelHandlerContext ctx) throws Exception {
        this.jsonRpcLogger.log(this.clientInfo, "Management connection opened for {}", this.channel.remoteAddress());
        super.channelActive(ctx);
        this.managementServer.onConnected(this);
    }
    
    @Override
    public void channelInactive(final ChannelHandlerContext ctx) throws Exception {
        this.jsonRpcLogger.log(this.clientInfo, "Management connection closed for {}", this.channel.remoteAddress());
        super.channelInactive(ctx);
        this.managementServer.onDisconnected(this);
    }
    
    @Override
    public void exceptionCaught(final ChannelHandlerContext ctx, final Throwable exception) throws Exception {
        if (exception.getCause() instanceof JsonParseException) {
            this.channel.writeAndFlush(JsonRPCErrors.PARSE_ERROR.createWithUnknownId(exception.getMessage()));
        }
        else {
            super.exceptionCaught(ctx, exception);
            this.channel.close().awaitUninterruptibly();
        }
    }
    
    @Override
    protected void channelRead0(final ChannelHandlerContext ctx, final JsonElement element) {
        if (element.isJsonObject()) {
            final JsonObject jsonObject = this.handleJsonObject(element.getAsJsonObject());
            if (jsonObject != null) {
                this.channel.writeAndFlush(jsonObject);
            }
        }
        else if (element.isJsonArray()) {
            this.channel.writeAndFlush(this.handleBatchRequest(element.getAsJsonArray().asList()));
        }
        else {
            this.channel.writeAndFlush(JsonRPCErrors.INVALID_REQUEST.createWithUnknownId(null));
        }
    }
    
    private JsonArray handleBatchRequest(final List<JsonElement> requests) {
        final JsonArray jsonArray = new JsonArray();
        final Stream<Object> filter = requests.stream().map(jsonElement -> this.handleJsonObject(jsonElement.getAsJsonObject())).filter(Objects::nonNull);
        final JsonArray obj = jsonArray;
        Objects.requireNonNull(obj);
        filter.forEach((Consumer<? super Object>)obj::add);
        return jsonArray;
    }
    
    public void sendNotification(final Holder.Reference<? extends OutgoingRpcMethod<Void, ?>> method) {
        this.sendRequest((Holder.Reference<? extends OutgoingRpcMethod<Object, ?>>)method, (Object)null, false);
    }
    
    public <Params> void sendNotification(final Holder.Reference<? extends OutgoingRpcMethod<Params, ?>> method, final Params params) {
        this.sendRequest(method, params, false);
    }
    
    public <Result> CompletableFuture<Result> sendRequest(final Holder.Reference<? extends OutgoingRpcMethod<Void, Result>> method) {
        return this.sendRequest((Holder.Reference<? extends OutgoingRpcMethod<Object, ? extends Result>>)method, (Object)null, true);
    }
    
    public <Params, Result> CompletableFuture<Result> sendRequest(final Holder.Reference<? extends OutgoingRpcMethod<Params, Result>> method, final Params params) {
        return this.sendRequest((Holder.Reference<? extends OutgoingRpcMethod<Params, ? extends Result>>)method, params, true);
    }
    
    @Contract("_,_,false->null;_,_,true->!null")
    private <Params, Result> CompletableFuture<Result> sendRequest(final Holder.Reference<? extends OutgoingRpcMethod<Params, ? extends Result>> method, final Params params, final boolean expectResponse) {
        final List<JsonElement> list = (params != null) ? List.of((JsonElement)Objects.requireNonNull((E)((OutgoingRpcMethod)method.value()).encodeParams(params))) : List.of();
        if (expectResponse) {
            final CompletableFuture<Result> completableFuture = new CompletableFuture<Result>();
            final int i = this.transactionId.incrementAndGet();
            final long l = Util.timeSource.get(TimeUnit.MILLISECONDS);
            this.pendingRequests.put(i, new PendingRpcRequest<Object>(method, (CompletableFuture<Object>)completableFuture, l + 5000L));
            this.channel.writeAndFlush(JsonRPCUtils.createRequest(i, method.key().identifier(), list));
            return completableFuture;
        }
        this.channel.writeAndFlush(JsonRPCUtils.createRequest(null, method.key().identifier(), list));
        return null;
    }
    
    @VisibleForTesting
    JsonObject handleJsonObject(final JsonObject json) {
        try {
            final JsonElement requestId = JsonRPCUtils.getRequestId(json);
            final String methodName = JsonRPCUtils.getMethodName(json);
            final JsonElement result = JsonRPCUtils.getResult(json);
            final JsonElement params = JsonRPCUtils.getParams(json);
            final JsonObject error = JsonRPCUtils.getError(json);
            if (methodName != null && result == null && error == null) {
                return (requestId != null && !isValidRequestId(requestId)) ? JsonRPCErrors.INVALID_REQUEST.createWithUnknownId("Invalid request id - only String, Number and NULL supported") : this.handleIncomingRequest(requestId, methodName, params);
            }
            if (methodName == null && result != null && error == null && requestId != null) {
                if (isValidResponseId(requestId)) {
                    this.handleRequestResponse(requestId.getAsInt(), result);
                }
                else {
                    Connection.LOGGER.warn("Received respose {} with id {} we did not request", result, requestId);
                }
                return null;
            }
            return (methodName == null && result == null && error != null) ? this.handleError(requestId, error) : JsonRPCErrors.INVALID_REQUEST.createWithoutData(Objects.requireNonNullElse(requestId, JsonNull.INSTANCE));
        }
        catch (final Exception var7) {
            Connection.LOGGER.error("Error while handling rpc request", var7);
            return JsonRPCErrors.INTERNAL_ERROR.createWithUnknownId("Unknown error handling request - check server logs for stack trace");
        }
    }
    
    private static boolean isValidRequestId(final JsonElement requestId) {
        return requestId.isJsonNull() || GsonHelper.isNumberValue(requestId) || GsonHelper.isStringValue(requestId);
    }
    
    private static boolean isValidResponseId(final JsonElement responseId) {
        return GsonHelper.isNumberValue(responseId);
    }
    
    private JsonObject handleIncomingRequest(final JsonElement requestId, final String method, final JsonElement params) {
        final boolean flag = requestId != null;
        try {
            final JsonElement jsonElement = this.dispatchIncomingRequest(method, params);
            return (jsonElement != null && flag) ? JsonRPCUtils.createSuccessResult(requestId, jsonElement) : null;
        }
        catch (final InvalidParameterJsonRpcException var6) {
            Connection.LOGGER.debug("Invalid parameter invocation {}: {}, {}", method, params, var6.getMessage());
            return flag ? JsonRPCErrors.INVALID_PARAMS.create(requestId, var6.getMessage()) : null;
        }
        catch (final EncodeJsonRpcException var7) {
            Connection.LOGGER.error("Failed to encode json rpc response {}: {}", method, var7.getMessage());
            return flag ? JsonRPCErrors.INTERNAL_ERROR.create(requestId, var7.getMessage()) : null;
        }
        catch (final InvalidRequestJsonRpcException var8) {
            return flag ? JsonRPCErrors.INVALID_REQUEST.create(requestId, var8.getMessage()) : null;
        }
        catch (final MethodNotFoundJsonRpcException var9) {
            return flag ? JsonRPCErrors.METHOD_NOT_FOUND.create(requestId, var9.getMessage()) : null;
        }
        catch (final Exception var10) {
            Connection.LOGGER.error("Error while dispatching rpc method {}", method, var10);
            return flag ? JsonRPCErrors.INTERNAL_ERROR.createWithoutData(requestId) : null;
        }
    }
    
    public JsonElement dispatchIncomingRequest(final String method, final JsonElement requestId) {
        final Identifier identifier = Identifier.tryParse(method);
        if (identifier == null) {
            throw new InvalidRequestJsonRpcException("Failed to parse method value: " + method);
        }
        final Optional<IncomingRpcMethod<?, ?>> optional = BuiltInRegistries.INCOMING_RPC_METHOD.getOptional(identifier);
        if (optional.isEmpty()) {
            throw new MethodNotFoundJsonRpcException("Method not found: " + method);
        }
        if (optional.get().attributes().runOnMainThread()) {
            try {
                return this.minecraftApi.submit(() -> optional.get().apply(this.minecraftApi, requestId, this.clientInfo)).join();
            }
            catch (final CompletionException var8) {
                final Throwable cause = var8.getCause();
                if (cause instanceof final RuntimeException runtimeException) {
                    throw runtimeException;
                }
                throw var8;
            }
        }
        return optional.get().apply(this.minecraftApi, requestId, this.clientInfo);
    }
    
    private void handleRequestResponse(final int id, final JsonElement result) {
        final PendingRpcRequest<?> pendingRpcRequest = this.pendingRequests.remove(id);
        if (pendingRpcRequest == null) {
            Connection.LOGGER.warn("Received unknown response (id: {}): {}", (Object)id, result);
        }
        else {
            pendingRpcRequest.accept(result);
        }
    }
    
    private JsonObject handleError(final JsonElement requestId, final JsonObject error) {
        if (requestId != null && isValidResponseId(requestId)) {
            final PendingRpcRequest<?> pendingRpcRequest = this.pendingRequests.remove(requestId.getAsInt());
            if (pendingRpcRequest != null) {
                pendingRpcRequest.resultFuture().completeExceptionally(new RemoteRpcErrorException(requestId, error));
            }
        }
        Connection.LOGGER.error("Received error (id: {}): {}", requestId, error);
        return null;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        CONNECTION_ID_COUNTER = new AtomicInteger(0);
    }
}
