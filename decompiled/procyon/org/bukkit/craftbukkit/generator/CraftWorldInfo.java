// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.generator;

import io.papermc.paper.world.flag.PaperFeatureFlagProviderImpl;
import org.bukkit.FeatureFlag;
import java.util.Set;
import java.util.List;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.Holder;
import org.bukkit.craftbukkit.block.CraftBiome;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.minecraft.core.HolderGetter;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import org.bukkit.generator.BiomeProvider;
import org.bukkit.craftbukkit.util.WorldUUID;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.PrimaryLevelData;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.flag.FeatureFlagSet;
import org.bukkit.World;
import java.util.UUID;
import org.bukkit.generator.WorldInfo;

public class CraftWorldInfo implements WorldInfo
{
    private final String name;
    private final UUID uuid;
    private final World.Environment environment;
    private final long seed;
    private final int minHeight;
    private final int maxHeight;
    private final FeatureFlagSet enabledFeatures;
    private final ChunkGenerator vanillaChunkGenerator;
    private final RegistryAccess.Frozen registryAccess;
    
    public CraftWorldInfo(final PrimaryLevelData worldDataServer, final LevelStorageSource.LevelStorageAccess session, final World.Environment environment, final DimensionType dimensionManager, final ChunkGenerator chunkGenerator, final RegistryAccess.Frozen registryAccess) {
        this.registryAccess = registryAccess;
        this.vanillaChunkGenerator = chunkGenerator;
        this.name = worldDataServer.getLevelName();
        this.uuid = WorldUUID.getOrCreate(session.levelDirectory.path().toFile());
        this.environment = environment;
        this.seed = worldDataServer.worldGenOptions().seed();
        this.minHeight = dimensionManager.minY();
        this.maxHeight = dimensionManager.minY() + dimensionManager.height();
        this.enabledFeatures = worldDataServer.enabledFeatures();
    }
    
    @Override
    public String getName() {
        return this.name;
    }
    
    @Override
    public UUID getUID() {
        return this.uuid;
    }
    
    @Override
    public World.Environment getEnvironment() {
        return this.environment;
    }
    
    @Override
    public long getSeed() {
        return this.seed;
    }
    
    @Override
    public int getMinHeight() {
        return this.minHeight;
    }
    
    @Override
    public int getMaxHeight() {
        return this.maxHeight;
    }
    
    @Override
    public BiomeProvider vanillaBiomeProvider() {
        final ChunkGenerator vanillaChunkGenerator = this.vanillaChunkGenerator;
        RandomState randomState;
        if (vanillaChunkGenerator instanceof final NoiseBasedChunkGenerator noiseBasedChunkGenerator) {
            randomState = RandomState.create(noiseBasedChunkGenerator.generatorSettings().value(), (HolderGetter<NormalNoise.NoiseParameters>)this.registryAccess.lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.NOISE), this.getSeed());
        }
        else {
            randomState = RandomState.create(NoiseGeneratorSettings.dummy(), (HolderGetter<NormalNoise.NoiseParameters>)this.registryAccess.lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.NOISE), this.getSeed());
        }
        final List<org.bukkit.block.Biome> possibleBiomes = this.vanillaChunkGenerator.getBiomeSource().possibleBiomes().stream().map(biome -> CraftBiome.minecraftHolderToBukkit(biome)).toList();
        return new BiomeProvider() {
            @Override
            public org.bukkit.block.Biome getBiome(final WorldInfo worldInfo, final int x, final int y, final int z) {
                return CraftBiome.minecraftHolderToBukkit(CraftWorldInfo.this.vanillaChunkGenerator.getBiomeSource().getNoiseBiome(x >> 2, y >> 2, z >> 2, randomState.sampler()));
            }
            
            @Override
            public List<org.bukkit.block.Biome> getBiomes(final WorldInfo worldInfo) {
                return possibleBiomes;
            }
        };
    }
    
    @Override
    public Set<FeatureFlag> getFeatureFlags() {
        return PaperFeatureFlagProviderImpl.fromNms(this.enabledFeatures);
    }
}
