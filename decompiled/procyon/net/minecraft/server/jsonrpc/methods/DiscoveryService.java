// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.jsonrpc.methods;

import com.mojang.datafixers.util.Function4;
import java.util.function.BiFunction;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Holder;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.server.jsonrpc.api.Schema;
import java.util.HashMap;
import net.minecraft.server.jsonrpc.OutgoingRpcMethod;
import net.minecraft.server.jsonrpc.IncomingRpcMethod;
import net.minecraft.server.jsonrpc.api.MethodInfo;
import java.util.ArrayList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.jsonrpc.api.SchemaComponent;
import java.util.List;

public class DiscoveryService
{
    public static DiscoverResponse discover(final List<SchemaComponent<?>> components) {
        final List<MethodInfo.Named<?, ?>> list = new ArrayList<MethodInfo.Named<?, ?>>(BuiltInRegistries.INCOMING_RPC_METHOD.size() + BuiltInRegistries.OUTGOING_RPC_METHOD.size());
        BuiltInRegistries.INCOMING_RPC_METHOD.listElements().forEach(reference -> {
            if (reference.value().attributes().discoverable()) {
                list.add(reference.value().info().named(reference.key().identifier()));
            }
            return;
        });
        BuiltInRegistries.OUTGOING_RPC_METHOD.listElements().forEach(reference -> {
            if (reference.value().attributes().discoverable()) {
                list.add(reference.value().info().named(reference.key().identifier()));
            }
            return;
        });
        final Map<String, Schema<?>> map = new HashMap<String, Schema<?>>();
        for (final SchemaComponent<?> schemaComponent : components) {
            map.put(schemaComponent.name(), schemaComponent.schema().info());
        }
        final DiscoverInfo discoverInfo = new DiscoverInfo("Minecraft Server JSON-RPC", "2.0.0");
        return new DiscoverResponse("1.3.2", discoverInfo, list, new DiscoverComponents(map));
    }
    
    record DiscoverComponents(Map<String, Schema<?>> schemas) {
        public static final MapCodec<DiscoverComponents> CODEC;
        
        private static MapCodec<DiscoverComponents> typedSchema() {
            return RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.unboundedMap(Codec.STRING, Schema.CODEC).fieldOf("schemas").forGetter(DiscoverComponents::schemas)).apply(instance, DiscoverComponents::new));
        }
        
        static {
            CODEC = typedSchema();
        }
    }
    
    record DiscoverInfo(String title, String version) {
        public static final MapCodec<DiscoverInfo> CODEC;
        
        static {
            CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.STRING.fieldOf("title").forGetter(DiscoverInfo::title), Codec.STRING.fieldOf("version").forGetter(DiscoverInfo::version)).apply(instance, DiscoverInfo::new));
        }
    }
    
    record DiscoverResponse(String jsonRpcProtocolVersion, DiscoverInfo discoverInfo, List<MethodInfo.Named<?, ?>> methods, DiscoverComponents components) {
        public static final MapCodec<DiscoverResponse> CODEC;
        
        static {
            CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.STRING.fieldOf("openrpc").forGetter(DiscoverResponse::jsonRpcProtocolVersion), DiscoverInfo.CODEC.codec().fieldOf("info").forGetter(DiscoverResponse::discoverInfo), Codec.list(MethodInfo.Named.CODEC).fieldOf("methods").forGetter(DiscoverResponse::methods), DiscoverComponents.CODEC.codec().fieldOf("components").forGetter(DiscoverResponse::components)).apply(instance, DiscoverResponse::new));
        }
    }
}
