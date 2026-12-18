// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.jsonrpc;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.core.Holder;
import net.minecraft.server.jsonrpc.api.Schema;
import net.minecraft.server.jsonrpc.api.ResultInfo;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import net.minecraft.server.jsonrpc.api.ParamInfo;
import com.google.gson.JsonElement;
import net.minecraft.server.jsonrpc.api.MethodInfo;

public interface OutgoingRpcMethod<Params, Result>
{
    public static final String NOTIFICATION_PREFIX = "notification/";
    
    MethodInfo<Params, Result> info();
    
    Attributes attributes();
    
    default JsonElement encodeParams(final Params params) {
        return null;
    }
    
    default Result decodeResult(final JsonElement result) {
        return null;
    }
    
    default OutgoingRpcMethodBuilder<Void, Void> notification() {
        return new OutgoingRpcMethodBuilder<Void, Void>(ParmeterlessNotification::new);
    }
    
    default <Params> OutgoingRpcMethodBuilder<Params, Void> notificationWithParams() {
        return new OutgoingRpcMethodBuilder<Params, Void>(Notification::new);
    }
    
    default <Result> OutgoingRpcMethodBuilder<Void, Result> request() {
        return new OutgoingRpcMethodBuilder<Void, Result>(ParameterlessMethod::new);
    }
    
    default <Params, Result> OutgoingRpcMethodBuilder<Params, Result> requestWithParams() {
        return new OutgoingRpcMethodBuilder<Params, Result>(Method::new);
    }
    
    record Attributes(boolean discoverable) {}
    
    record Method<Params, Result>(MethodInfo<Params, Result> info, Attributes attributes) implements OutgoingRpcMethod<Params, Result> {
        @Override
        public JsonElement encodeParams(final Params params) {
            if (this.info.params().isEmpty()) {
                throw new IllegalStateException("Method defined as having no parameters");
            }
            return (JsonElement)this.info.params().get().schema().codec().encodeStart(JsonOps.INSTANCE, params).getOrThrow();
        }
        
        @Override
        public Result decodeResult(final JsonElement result) {
            if (this.info.result().isEmpty()) {
                throw new IllegalStateException("Method defined as having no result");
            }
            return (Result)this.info.result().get().schema().codec().parse(JsonOps.INSTANCE, result).getOrThrow();
        }
    }
    
    record Notification<Params>(MethodInfo<Params, Void> info, Attributes attributes) implements OutgoingRpcMethod<Params, Void> {
        @Override
        public JsonElement encodeParams(final Params params) {
            if (this.info.params().isEmpty()) {
                throw new IllegalStateException("Method defined as having no parameters");
            }
            return (JsonElement)this.info.params().get().schema().codec().encodeStart(JsonOps.INSTANCE, params).getOrThrow();
        }
    }
    
    public static class OutgoingRpcMethodBuilder<Params, Result>
    {
        public static final Attributes DEFAULT_ATTRIBUTES;
        private final Factory<Params, Result> method;
        private String description;
        private ParamInfo<Params> paramInfo;
        private ResultInfo<Result> resultInfo;
        
        public OutgoingRpcMethodBuilder(final Factory<Params, Result> method) {
            this.description = "";
            this.method = method;
        }
        
        public OutgoingRpcMethodBuilder<Params, Result> description(final String description) {
            this.description = description;
            return this;
        }
        
        public OutgoingRpcMethodBuilder<Params, Result> response(final String name, final Schema<Result> schema) {
            this.resultInfo = new ResultInfo<Result>(name, schema);
            return this;
        }
        
        public OutgoingRpcMethodBuilder<Params, Result> param(final String name, final Schema<Params> schema) {
            this.paramInfo = new ParamInfo<Params>(name, schema);
            return this;
        }
        
        private OutgoingRpcMethod<Params, Result> build() {
            final MethodInfo<Params, Result> methodInfo = new MethodInfo<Params, Result>(this.description, this.paramInfo, this.resultInfo);
            return this.method.create(methodInfo, OutgoingRpcMethodBuilder.DEFAULT_ATTRIBUTES);
        }
        
        public Holder.Reference<OutgoingRpcMethod<Params, Result>> register(final String namespace) {
            return this.register(Identifier.withDefaultNamespace("notification/" + namespace));
        }
        
        private Holder.Reference<OutgoingRpcMethod<Params, Result>> register(final Identifier id) {
            return Registry.registerForHolder(BuiltInRegistries.OUTGOING_RPC_METHOD, id, this.build());
        }
        
        static {
            DEFAULT_ATTRIBUTES = new Attributes(true);
        }
    }
    
    record ParameterlessMethod<Result>(MethodInfo<Void, Result> info, Attributes attributes) implements OutgoingRpcMethod<Void, Result> {
        @Override
        public Result decodeResult(final JsonElement result) {
            if (this.info.result().isEmpty()) {
                throw new IllegalStateException("Method defined as having no result");
            }
            return (Result)this.info.result().get().schema().codec().parse(JsonOps.INSTANCE, result).getOrThrow();
        }
    }
    
    record ParmeterlessNotification(MethodInfo<Void, Void> info, Attributes attributes) implements OutgoingRpcMethod<Void, Void> {}
    
    @FunctionalInterface
    public interface Factory<Params, Result>
    {
        OutgoingRpcMethod<Params, Result> create(final MethodInfo<Params, Result> p0, final Attributes p1);
    }
}
