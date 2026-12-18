// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.jsonrpc.dataprovider;

import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import com.google.gson.JsonElement;
import net.minecraft.server.jsonrpc.methods.DiscoveryService;
import net.minecraft.server.jsonrpc.api.Schema;
import java.util.concurrent.CompletableFuture;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.PackOutput;
import java.nio.file.Path;
import net.minecraft.data.DataProvider;

public class JsonRpcApiSchema implements DataProvider
{
    private final Path path;
    
    public JsonRpcApiSchema(final PackOutput output) {
        this.path = output.getOutputFolder(PackOutput.Target.REPORTS).resolve("json-rpc-api-schema.json");
    }
    
    @Override
    public CompletableFuture<?> run(final CachedOutput output) {
        final DiscoveryService.DiscoverResponse discoverResponse = DiscoveryService.discover(Schema.getSchemaRegistry());
        return DataProvider.saveStable(output, DiscoveryService.DiscoverResponse.CODEC.codec().encodeStart((DynamicOps<JsonElement>)JsonOps.INSTANCE, discoverResponse).getOrThrow(), this.path);
    }
    
    @Override
    public String getName() {
        return "Json RPC API schema";
    }
}
