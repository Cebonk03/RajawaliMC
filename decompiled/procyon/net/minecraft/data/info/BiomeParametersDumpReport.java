// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.info;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import com.mojang.logging.LogUtils;
import java.util.List;
import java.util.concurrent.CompletionStage;
import net.minecraft.resources.Identifier;
import java.util.Optional;
import net.minecraft.resources.RegistryOps;
import com.mojang.serialization.Encoder;
import com.google.gson.JsonElement;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterList;
import java.util.ArrayList;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.biome.Climate;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.resources.ResourceKey;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.HolderLookup;
import java.util.concurrent.CompletableFuture;
import java.nio.file.Path;
import org.slf4j.Logger;
import net.minecraft.data.DataProvider;

public class BiomeParametersDumpReport implements DataProvider
{
    private static final Logger LOGGER;
    private final Path topPath;
    private final CompletableFuture<HolderLookup.Provider> registries;
    private static final MapCodec<ResourceKey<Biome>> ENTRY_CODEC;
    private static final Codec<Climate.ParameterList<ResourceKey<Biome>>> CODEC;
    
    public BiomeParametersDumpReport(final PackOutput output, final CompletableFuture<HolderLookup.Provider> registries) {
        this.topPath = output.getOutputFolder(PackOutput.Target.REPORTS).resolve("biome_parameters");
        this.registries = registries;
    }
    
    @Override
    public CompletableFuture<?> run(final CachedOutput output) {
        return this.registries.thenCompose(lookupProvider -> {
            final RegistryOps<Object> dynamicOps = lookupProvider.createSerializationContext((DynamicOps<Object>)JsonOps.INSTANCE);
            final ArrayList list = new ArrayList();
            MultiNoiseBiomeSourceParameterList.knownPresets().forEach((preset, parameters) -> list.add(dumpValue(this.createPath(preset.id()), output, dynamicOps, BiomeParametersDumpReport.CODEC, parameters)));
            return CompletableFuture.allOf((CompletableFuture<?>[])list.toArray(CompletableFuture[]::new));
        });
    }
    
    private static <E> CompletableFuture<?> dumpValue(final Path path, final CachedOutput output, final DynamicOps<JsonElement> ops, final Encoder<E> encoder, final E value) {
        final Optional<JsonElement> optional = encoder.encodeStart(ops, value).resultOrPartial(error -> BiomeParametersDumpReport.LOGGER.error("Couldn't serialize element {}: {}", path, error));
        return optional.isPresent() ? DataProvider.saveStable(output, optional.get(), path) : CompletableFuture.completedFuture((Object)null);
    }
    
    private Path createPath(final Identifier location) {
        return this.topPath.resolve(location.getNamespace()).resolve(location.getPath() + ".json");
    }
    
    @Override
    public final String getName() {
        return "Biome Parameters";
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        ENTRY_CODEC = ResourceKey.codec((ResourceKey<? extends Registry<Object>>)Registries.BIOME).fieldOf("biome");
        CODEC = Climate.ParameterList.codec(BiomeParametersDumpReport.ENTRY_CODEC).fieldOf("biomes").codec();
    }
}
