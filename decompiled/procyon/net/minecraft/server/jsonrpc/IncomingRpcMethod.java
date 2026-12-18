// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.jsonrpc;

import com.google.gson.JsonArray;
import net.minecraft.server.jsonrpc.methods.EncodeJsonRpcException;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import java.util.Locale;
import net.minecraft.server.jsonrpc.methods.InvalidParameterJsonRpcException;
import net.minecraft.resources.Identifier;
import net.minecraft.core.Registry;
import net.minecraft.server.jsonrpc.api.Schema;
import net.minecraft.server.jsonrpc.api.ResultInfo;
import net.minecraft.server.jsonrpc.api.ParamInfo;
import java.util.function.Function;
import net.minecraft.server.jsonrpc.methods.ClientInfo;
import com.google.gson.JsonElement;
import net.minecraft.server.jsonrpc.internalapi.MinecraftApi;
import net.minecraft.server.jsonrpc.api.MethodInfo;

public interface IncomingRpcMethod<Params, Result>
{
    MethodInfo<Params, Result> info();
    
    Attributes attributes();
    
    JsonElement apply(final MinecraftApi p0, final JsonElement p1, final ClientInfo p2);
    
    default <Result> IncomingRpcMethodBuilder<Void, Result> method(final ParameterlessRpcMethodFunction<Result> parameterlessFunction) {
        return new IncomingRpcMethodBuilder<Void, Result>(parameterlessFunction);
    }
    
    default <Params, Result> IncomingRpcMethodBuilder<Params, Result> method(final RpcMethodFunction<Params, Result> parameterFunction) {
        return new IncomingRpcMethodBuilder<Params, Result>(parameterFunction);
    }
    
    default <Result> IncomingRpcMethodBuilder<Void, Result> method(final Function<MinecraftApi, Result> parameterlessFunction) {
        return new IncomingRpcMethodBuilder<Void, Result>(parameterlessFunction);
    }
    
    record Attributes(boolean runOnMainThread, boolean discoverable) {}
    
    public static class IncomingRpcMethodBuilder<Params, Result>
    {
        private String description;
        private ParamInfo<Params> paramInfo;
        private ResultInfo<Result> resultInfo;
        private boolean discoverable;
        private boolean runOnMainThread;
        private ParameterlessRpcMethodFunction<Result> parameterlessFunction;
        private RpcMethodFunction<Params, Result> parameterFunction;
        
        public IncomingRpcMethodBuilder(final ParameterlessRpcMethodFunction<Result> parameterlessFunction) {
            this.description = "";
            this.discoverable = true;
            this.runOnMainThread = true;
            this.parameterlessFunction = parameterlessFunction;
        }
        
        public IncomingRpcMethodBuilder(final RpcMethodFunction<Params, Result> parameterFunction) {
            this.description = "";
            this.discoverable = true;
            this.runOnMainThread = true;
            this.parameterFunction = parameterFunction;
        }
        
        public IncomingRpcMethodBuilder(final Function<MinecraftApi, Result> parameterlessFunction) {
            this.description = "";
            this.discoverable = true;
            this.runOnMainThread = true;
            this.parameterlessFunction = (ParameterlessRpcMethodFunction<Result>)((api, client) -> parameterlessFunction.apply(api));
        }
        
        public IncomingRpcMethodBuilder<Params, Result> description(final String description) {
            this.description = description;
            return this;
        }
        
        public IncomingRpcMethodBuilder<Params, Result> response(final String name, final Schema<Result> schema) {
            this.resultInfo = new ResultInfo<Result>(name, schema.info());
            return this;
        }
        
        public IncomingRpcMethodBuilder<Params, Result> param(final String name, final Schema<Params> schema) {
            this.paramInfo = new ParamInfo<Params>(name, schema.info());
            return this;
        }
        
        public IncomingRpcMethodBuilder<Params, Result> undiscoverable() {
            this.discoverable = false;
            return this;
        }
        
        public IncomingRpcMethodBuilder<Params, Result> notOnMainThread() {
            this.runOnMainThread = false;
            return this;
        }
        
        public IncomingRpcMethod<Params, Result> build() {
            if (this.resultInfo == null) {
                throw new IllegalStateException("No response defined");
            }
            final Attributes attributes = new Attributes(this.runOnMainThread, this.discoverable);
            final MethodInfo<Params, Result> methodInfo = new MethodInfo<Params, Result>(this.description, this.paramInfo, this.resultInfo);
            if (this.parameterlessFunction != null) {
                return new ParameterlessMethod<Params, Result>(methodInfo, attributes, this.parameterlessFunction);
            }
            if (this.parameterFunction == null) {
                throw new IllegalStateException("No method defined");
            }
            if (this.paramInfo == null) {
                throw new IllegalStateException("No param schema defined");
            }
            return new Method<Params, Result>(methodInfo, attributes, this.parameterFunction);
        }
        
        public IncomingRpcMethod<?, ?> register(final Registry<IncomingRpcMethod<?, ?>> registry, final String namespace) {
            return this.register(registry, Identifier.withDefaultNamespace(namespace));
        }
        
        private IncomingRpcMethod<?, ?> register(final Registry<IncomingRpcMethod<?, ?>> registry, final Identifier id) {
            return Registry.register(registry, id, this.build());
        }
    }
    
    record Method<Params, Result>(MethodInfo<Params, Result> info, Attributes attributes, RpcMethodFunction<Params, Result> function) implements IncomingRpcMethod<Params, Result> {
        @Override
        public JsonElement apply(final MinecraftApi api, final JsonElement params, final ClientInfo client) {
            if (params == null || (!params.isJsonArray() && !params.isJsonObject())) {
                throw new InvalidParameterJsonRpcException("Expected params as array or named");
            }
            if (this.info.params().isEmpty()) {
                throw new IllegalArgumentException("Method defined as having parameters without describing them");
            }
            JsonElement jsonElement2;
            if (params.isJsonObject()) {
                final String string = this.info.params().get().name();
                final JsonElement jsonElement = params.getAsJsonObject().get(string);
                if (jsonElement == null) {
                    throw new InvalidParameterJsonRpcException(String.format(Locale.ROOT, "Params passed by-name, but expected param [%s] does not exist", string));
                }
                jsonElement2 = jsonElement;
            }
            else {
                final JsonArray asJsonArray = params.getAsJsonArray();
                if (asJsonArray.isEmpty() || asJsonArray.size() > 1) {
                    throw new InvalidParameterJsonRpcException("Expected exactly one element in the params array");
                }
                jsonElement2 = asJsonArray.get(0);
            }
            final Params orThrow = (Params)this.info.params().get().schema().codec().parse(JsonOps.INSTANCE, jsonElement2).getOrThrow(InvalidParameterJsonRpcException::new);
            final Result object = this.function.apply(api, orThrow, client);
            if (this.info.result().isEmpty()) {
                throw new IllegalStateException("No result codec defined");
            }
            return (JsonElement)this.info.result().get().schema().codec().encodeStart(JsonOps.INSTANCE, object).getOrThrow(EncodeJsonRpcException::new);
        }
    }
    
    record ParameterlessMethod<Params, Result>(MethodInfo<Params, Result> info, Attributes attributes, ParameterlessRpcMethodFunction<Result> supplier) implements IncomingRpcMethod<Params, Result> {
        @Override
        public JsonElement apply(final MinecraftApi api, final JsonElement params, final ClientInfo client) {
            if (params != null && (!params.isJsonArray() || !params.getAsJsonArray().isEmpty())) {
                throw new InvalidParameterJsonRpcException("Expected no params, or an empty array");
            }
            if (this.info.params().isPresent()) {
                throw new IllegalArgumentException("Parameterless method unexpectedly has parameter description");
            }
            final Result object = this.supplier.apply(api, client);
            if (this.info.result().isEmpty()) {
                throw new IllegalStateException("No result codec defined");
            }
            return (JsonElement)this.info.result().get().schema().codec().encodeStart(JsonOps.INSTANCE, object).getOrThrow(InvalidParameterJsonRpcException::new);
        }
    }
    
    @FunctionalInterface
    public interface ParameterlessRpcMethodFunction<Result>
    {
        Result apply(final MinecraftApi p0, final ClientInfo p1);
    }
    
    @FunctionalInterface
    public interface RpcMethodFunction<Params, Result>
    {
        Result apply(final MinecraftApi p0, final Params p1, final ClientInfo p2);
    }
}
