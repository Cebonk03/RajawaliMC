// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.info;

import net.minecraft.core.Holder;
import java.util.concurrent.CompletionStage;
import net.minecraft.resources.RegistryOps;
import com.google.common.collect.UnmodifiableIterator;
import java.util.Iterator;
import net.minecraft.world.level.block.state.StateDefinition;
import java.nio.file.Path;
import net.minecraft.world.level.block.BlockTypes;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.util.Util;
import com.google.gson.JsonArray;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import com.google.gson.JsonElement;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import com.google.gson.JsonObject;
import net.minecraft.data.CachedOutput;
import net.minecraft.core.HolderLookup;
import java.util.concurrent.CompletableFuture;
import net.minecraft.data.PackOutput;
import net.minecraft.data.DataProvider;

public class BlockListReport implements DataProvider
{
    private final PackOutput output;
    private final CompletableFuture<HolderLookup.Provider> registries;
    
    public BlockListReport(final PackOutput output, final CompletableFuture<HolderLookup.Provider> registries) {
        this.output = output;
        this.registries = registries;
    }
    
    @Override
    public CompletableFuture<?> run(final CachedOutput output) {
        final Path path = this.output.getOutputFolder(PackOutput.Target.REPORTS).resolve("blocks.json");
        return this.registries.thenCompose(provider -> {
            final JsonObject jsonObject = new JsonObject();
            final RegistryOps<JsonElement> registryOps = provider.createSerializationContext((DynamicOps<JsonElement>)JsonOps.INSTANCE);
            provider.lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.BLOCK).listElements().forEach(reference -> {
                final JsonObject jsonObject2 = new JsonObject();
                final StateDefinition<Block, BlockState> stateDefinition = reference.value().getStateDefinition();
                if (!stateDefinition.getProperties().isEmpty()) {
                    final JsonObject jsonObject3 = new JsonObject();
                    stateDefinition.getProperties().iterator();
                    final Iterator iterator;
                    while (iterator.hasNext()) {
                        final Property<?> property = iterator.next();
                        final JsonArray jsonArray = new JsonArray();
                        property.getPossibleValues().iterator();
                        final Iterator iterator2;
                        while (iterator2.hasNext()) {
                            final Comparable<?> comparable = iterator2.next();
                            jsonArray.add(Util.getPropertyName(property, comparable));
                        }
                        jsonObject3.add(property.getName(), jsonArray);
                    }
                    jsonObject2.add("properties", jsonObject3);
                }
                final JsonArray jsonArray2 = new JsonArray();
                stateDefinition.getPossibleStates().iterator();
                final UnmodifiableIterator unmodifiableIterator;
                while (unmodifiableIterator.hasNext()) {
                    final BlockState blockState = (BlockState)unmodifiableIterator.next();
                    final JsonObject jsonObject4 = new JsonObject();
                    final JsonObject jsonObject5 = new JsonObject();
                    stateDefinition.getProperties().iterator();
                    final Iterator iterator3;
                    while (iterator3.hasNext()) {
                        final Property<?> property2 = iterator3.next();
                        jsonObject5.addProperty(property2.getName(), Util.getPropertyName(property2, blockState.getValue(property2)));
                    }
                    if (!jsonObject5.isEmpty()) {
                        jsonObject4.add("properties", jsonObject5);
                    }
                    jsonObject4.addProperty("id", Block.getId(blockState));
                    if (blockState == reference.value().defaultBlockState()) {
                        jsonObject4.addProperty("default", true);
                    }
                    jsonArray2.add(jsonObject4);
                }
                jsonObject2.add("states", jsonArray2);
                final String registeredName = reference.getRegisteredName();
                final JsonElement jsonElement = BlockTypes.CODEC.codec().encodeStart((DynamicOps<JsonElement>)registryOps, reference.value()).getOrThrow(string -> new AssertionError("Failed to serialize block " + registeredName + " (is type registered in BlockTypes?): " + string));
                jsonObject2.add("definition", jsonElement);
                jsonObject.add(registeredName, jsonObject2);
                return;
            });
            return DataProvider.saveStable(output, jsonObject, path);
        });
    }
    
    @Override
    public final String getName() {
        return "Block List";
    }
}
