// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit;

import java.util.Arrays;
import io.papermc.paper.persistence.PersistentDataContainerView;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.chunk.storage.SerializableChunkData;
import com.mojang.serialization.DynamicOps;
import net.minecraft.nbt.NbtOps;
import org.bukkit.entity.Player;
import org.bukkit.generator.structure.Structure;
import org.bukkit.generator.structure.GeneratedStructure;
import org.bukkit.persistence.PersistentDataContainer;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.chunk.PalettedContainerRO;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.LightLayer;
import org.bukkit.ChunkSnapshot;
import net.minecraft.core.Holder;
import org.bukkit.craftbukkit.block.CraftBiome;
import org.bukkit.block.Biome;
import net.minecraft.world.level.chunk.LevelChunkSection;
import com.google.common.base.Predicates;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import org.bukkit.block.data.BlockData;
import org.bukkit.plugin.Plugin;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import java.util.List;
import java.util.ArrayList;
import com.google.common.base.Preconditions;
import java.util.Collection;
import java.util.function.Predicate;
import java.util.Iterator;
import com.universeprojects.config.UniverseConfig;
import io.papermc.paper.FeatureHooks;
import org.bukkit.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.core.BlockPos;
import org.bukkit.block.Block;
import net.minecraft.world.level.chunk.ImposterProtoChunk;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import org.bukkit.World;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.server.level.ServerLevel;
import org.bukkit.Chunk;

public class CraftChunk implements Chunk
{
    private final ServerLevel level;
    private final int x;
    private final int z;
    private static final PalettedContainer<BlockState> emptyBlockIDs;
    private static final byte[] FULL_LIGHT;
    private static final byte[] EMPTY_LIGHT;
    
    public CraftChunk(final LevelChunk chunk) {
        this.level = chunk.level;
        this.x = chunk.getPos().x;
        this.z = chunk.getPos().z;
    }
    
    public CraftChunk(final ServerLevel level, final int x, final int z) {
        this.level = level;
        this.x = x;
        this.z = z;
    }
    
    @Override
    public World getWorld() {
        return this.level.getWorld();
    }
    
    public CraftWorld getCraftWorld() {
        return (CraftWorld)this.getWorld();
    }
    
    public ChunkAccess getHandle(final ChunkStatus chunkStatus) {
        final LevelChunk full = this.level.getChunkIfLoaded(this.x, this.z);
        if (full != null) {
            return full;
        }
        final ChunkAccess chunkAccess = this.level.getChunk(this.x, this.z, chunkStatus);
        if (chunkAccess instanceof final ImposterProtoChunk extension) {
            return extension.getWrapped();
        }
        return chunkAccess;
    }
    
    @Override
    public int getX() {
        return this.x;
    }
    
    @Override
    public int getZ() {
        return this.z;
    }
    
    @Override
    public String toString() {
        return "CraftChunk{x=" + this.getX() + "z=" + this.getZ();
    }
    
    @Override
    public Block getBlock(final int x, final int y, final int z) {
        validateChunkCoordinates(this.level.getMinY(), this.level.getMaxY(), x, y, z);
        return CraftBlock.at(this.level, new BlockPos(this.x << 4 | x, y, this.z << 4 | z));
    }
    
    @Override
    public boolean isEntitiesLoaded() {
        return this.getCraftWorld().getHandle().areEntitiesLoaded(ChunkPos.asLong(this.x, this.z));
    }
    
    @Override
    public Entity[] getEntities() {
        return FeatureHooks.getChunkEntities(this.level, this.x, this.z);
    }
    
    @Override
    public org.bukkit.block.BlockState[] getTileEntities() {
        return this.getTileEntities(!UniverseConfig.disableBlockSnapshotCreation);
    }
    
    @Override
    public org.bukkit.block.BlockState[] getTileEntities(final boolean useSnapshot) {
        if (!this.isLoaded()) {
            this.getWorld().getChunkAt(this.x, this.z);
        }
        int index = 0;
        final ChunkAccess chunk = this.getHandle(ChunkStatus.FULL);
        final org.bukkit.block.BlockState[] states = new org.bukkit.block.BlockState[chunk.blockEntities.size()];
        for (final BlockPos pos : chunk.blockEntities.keySet()) {
            states[index++] = CraftBlock.at(this.level, pos).getState(useSnapshot);
        }
        return states;
    }
    
    @Override
    public Collection<org.bukkit.block.BlockState> getTileEntities(final Predicate<? super Block> blockPredicate, final boolean useSnapshot) {
        Preconditions.checkArgument(blockPredicate != null, (Object)"blockPredicate cannot be null");
        if (!this.isLoaded()) {
            this.getWorld().getChunkAt(this.x, this.z);
        }
        final ChunkAccess chunk = this.getHandle(ChunkStatus.FULL);
        final List<org.bukkit.block.BlockState> states = new ArrayList<org.bukkit.block.BlockState>();
        for (final BlockPos pos : chunk.blockEntities.keySet()) {
            final Block block = CraftBlock.at(this.level, pos);
            if (blockPredicate.test(block)) {
                states.add(block.getState(useSnapshot));
            }
        }
        return states;
    }
    
    @Override
    public boolean isGenerated() {
        final ChunkAccess chunk = this.getHandle(ChunkStatus.EMPTY);
        return chunk.getPersistedStatus().isOrAfter(ChunkStatus.FULL);
    }
    
    @Override
    public boolean isLoaded() {
        return this.getWorld().isChunkLoaded(this);
    }
    
    @Override
    public boolean load() {
        return this.getWorld().loadChunk(this.getX(), this.getZ(), true);
    }
    
    @Override
    public boolean load(final boolean generate) {
        return this.getWorld().loadChunk(this.getX(), this.getZ(), generate);
    }
    
    @Override
    public boolean unload() {
        return this.getWorld().unloadChunk(this.getX(), this.getZ());
    }
    
    @Override
    public boolean isSlimeChunk() {
        return this.level.paperConfig().entities.spawning.allChunksAreSlimeChunks || WorldgenRandom.seedSlimeChunk(this.getX(), this.getZ(), this.getWorld().getSeed(), this.level.spigotConfig.slimeSeed).nextInt(10) == 0;
    }
    
    @Override
    public boolean unload(final boolean save) {
        return this.getWorld().unloadChunk(this.getX(), this.getZ(), save);
    }
    
    @Override
    public boolean isForceLoaded() {
        return this.getWorld().isChunkForceLoaded(this.getX(), this.getZ());
    }
    
    @Override
    public void setForceLoaded(final boolean forced) {
        this.getWorld().setChunkForceLoaded(this.getX(), this.getZ(), forced);
    }
    
    @Override
    public boolean addPluginChunkTicket(final Plugin plugin) {
        return this.getWorld().addPluginChunkTicket(this.getX(), this.getZ(), plugin);
    }
    
    @Override
    public boolean removePluginChunkTicket(final Plugin plugin) {
        return this.getWorld().removePluginChunkTicket(this.getX(), this.getZ(), plugin);
    }
    
    @Override
    public Collection<Plugin> getPluginChunkTickets() {
        return this.getWorld().getPluginChunkTickets(this.getX(), this.getZ());
    }
    
    @Override
    public long getInhabitedTime() {
        return this.getHandle(ChunkStatus.EMPTY).getInhabitedTime();
    }
    
    @Override
    public void setInhabitedTime(final long ticks) {
        Preconditions.checkArgument(ticks >= 0L, (Object)"ticks cannot be negative");
        this.getHandle(ChunkStatus.STRUCTURE_STARTS).setInhabitedTime(ticks);
    }
    
    @Override
    public boolean contains(final BlockData block) {
        Preconditions.checkArgument(block != null, (Object)"Block cannot be null");
        final Predicate<BlockState> filter = Predicates.equalTo(((CraftBlockData)block).getState());
        for (final LevelChunkSection section : this.getHandle(ChunkStatus.FULL).getSections()) {
            if (section != null && section.getStates().maybeHas(filter)) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public boolean contains(final Biome biome) {
        Preconditions.checkArgument(biome != null, (Object)"Biome cannot be null");
        final ChunkAccess chunk = this.getHandle(ChunkStatus.BIOMES);
        final Predicate<Holder<net.minecraft.world.level.biome.Biome>> filter = Predicates.equalTo(CraftBiome.bukkitToMinecraftHolder(biome));
        for (final LevelChunkSection section : chunk.getSections()) {
            if (section != null && section.getBiomes().maybeHas(filter)) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public ChunkSnapshot getChunkSnapshot(final boolean includeMaxBlockY, final boolean includeBiome, final boolean includeBiomeTempRain, final boolean includeLightData) {
        final ChunkAccess chunk = this.getHandle(ChunkStatus.FULL);
        final LevelChunkSection[] cs = chunk.getSections();
        final PalettedContainer[] sectionBlockIDs = new PalettedContainer[cs.length];
        final byte[][] sectionSkyLights = (byte[][])(includeLightData ? new byte[cs.length][] : null);
        final byte[][] sectionEmitLights = (byte[][])(includeLightData ? new byte[cs.length][] : null);
        final boolean[] sectionEmpty = new boolean[cs.length];
        final PalettedContainerRO<Holder<net.minecraft.world.level.biome.Biome>>[] biome = (PalettedContainerRO<Holder<net.minecraft.world.level.biome.Biome>>[])((includeBiome || includeBiomeTempRain) ? new PalettedContainer[cs.length] : null);
        for (int i = 0; i < cs.length; ++i) {
            if (!(sectionEmpty[i] = cs[i].hasOnlyAir())) {
                sectionBlockIDs[i] = cs[i].getStates().copy();
            }
            else {
                sectionBlockIDs[i] = CraftChunk.emptyBlockIDs;
            }
            if (includeLightData) {
                final LevelLightEngine lightEngine = this.level.getLightEngine();
                final DataLayer skyLightArray = lightEngine.getLayerListener(LightLayer.SKY).getDataLayerData(SectionPos.of(this.x, chunk.getSectionYFromSectionIndex(i), this.z));
                if (skyLightArray == null) {
                    sectionSkyLights[i] = (this.level.dimensionType().hasSkyLight() ? CraftChunk.FULL_LIGHT : CraftChunk.EMPTY_LIGHT);
                }
                else {
                    sectionSkyLights[i] = new byte[2048];
                    System.arraycopy(skyLightArray.getData(), 0, sectionSkyLights[i], 0, 2048);
                }
                final DataLayer emitLightArray = lightEngine.getLayerListener(LightLayer.BLOCK).getDataLayerData(SectionPos.of(this.x, chunk.getSectionYFromSectionIndex(i), this.z));
                if (emitLightArray == null) {
                    sectionEmitLights[i] = CraftChunk.EMPTY_LIGHT;
                }
                else {
                    sectionEmitLights[i] = new byte[2048];
                    System.arraycopy(emitLightArray.getData(), 0, sectionEmitLights[i], 0, 2048);
                }
            }
            if (biome != null) {
                biome[i] = cs[i].getBiomes().copy();
            }
        }
        Heightmap heightmap = null;
        if (includeMaxBlockY) {
            heightmap = new Heightmap(chunk, Heightmap.Types.MOTION_BLOCKING);
            heightmap.setRawData(chunk, Heightmap.Types.MOTION_BLOCKING, chunk.heightmaps.get(Heightmap.Types.MOTION_BLOCKING).getRawData());
        }
        final World world = this.getWorld();
        return new CraftChunkSnapshot(this.getX(), this.getZ(), chunk.getMinY(), chunk.getMaxY(), world.getSeaLevel(), world.getName(), world.getFullTime(), sectionBlockIDs, sectionSkyLights, sectionEmitLights, sectionEmpty, heightmap, biome);
    }
    
    @Override
    public PersistentDataContainer getPersistentDataContainer() {
        return this.getHandle(ChunkStatus.STRUCTURE_STARTS).persistentDataContainer;
    }
    
    @Override
    public LoadLevel getLoadLevel() {
        final LevelChunk chunk = this.level.getChunkIfLoaded(this.getX(), this.getZ());
        if (chunk == null) {
            return LoadLevel.UNLOADED;
        }
        return LoadLevel.values()[chunk.getFullStatus().ordinal()];
    }
    
    @Override
    public Collection<GeneratedStructure> getStructures() {
        return this.getCraftWorld().getStructures(this.getX(), this.getZ());
    }
    
    @Override
    public Collection<GeneratedStructure> getStructures(final Structure structure) {
        return this.getCraftWorld().getStructures(this.getX(), this.getZ(), structure);
    }
    
    @Override
    public Collection<Player> getPlayersSeeingChunk() {
        return this.getWorld().getPlayersSeeingChunk(this);
    }
    
    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || this.getClass() != o.getClass()) {
            return false;
        }
        final CraftChunk that = (CraftChunk)o;
        return this.x == that.x && this.z == that.z && this.level.equals(that.level);
    }
    
    @Override
    public int hashCode() {
        int result = this.level.hashCode();
        result = 31 * result + this.x;
        result = 31 * result + this.z;
        return result;
    }
    
    public static ChunkSnapshot getEmptyChunkSnapshot(final int x, final int z, final CraftWorld world, final boolean includeBiome, final boolean includeBiomeTempRain) {
        final ChunkAccess actual = world.getHandle().getChunk(x, z, (includeBiome || includeBiomeTempRain) ? ChunkStatus.BIOMES : ChunkStatus.EMPTY);
        final int hSection = actual.getSectionsCount();
        final PalettedContainer[] blockIDs = new PalettedContainer[hSection];
        final byte[][] skyLight = new byte[hSection][];
        final byte[][] emitLight = new byte[hSection][];
        final boolean[] empty = new boolean[hSection];
        final PalettedContainer<Holder<net.minecraft.world.level.biome.Biome>>[] biome = (PalettedContainer<Holder<net.minecraft.world.level.biome.Biome>>[])((includeBiome || includeBiomeTempRain) ? new PalettedContainer[hSection] : null);
        final Codec<PalettedContainerRO<Holder<net.minecraft.world.level.biome.Biome>>> biomeCodec = world.getHandle().palettedContainerFactory().biomeContainerCodec();
        for (int i = 0; i < hSection; ++i) {
            blockIDs[i] = CraftChunk.emptyBlockIDs;
            skyLight[i] = (world.getHandle().dimensionType().hasSkyLight() ? CraftChunk.FULL_LIGHT : CraftChunk.EMPTY_LIGHT);
            emitLight[i] = CraftChunk.EMPTY_LIGHT;
            empty[i] = true;
            if (biome != null) {
                biome[i] = biomeCodec.parse((DynamicOps<Object>)NbtOps.INSTANCE, biomeCodec.encodeStart((DynamicOps<T>)NbtOps.INSTANCE, actual.getSection(i).getBiomes()).getOrThrow()).getOrThrow(SerializableChunkData.ChunkReadException::new);
            }
        }
        return new CraftChunkSnapshot(x, z, world.getMinHeight(), world.getMaxY(), world.getSeaLevel(), world.getName(), world.getFullTime(), blockIDs, skyLight, emitLight, empty, new Heightmap(actual, Heightmap.Types.MOTION_BLOCKING), biome);
    }
    
    static void validateChunkCoordinates(final int minY, final int maxY, final int x, final int y, final int z) {
        Preconditions.checkArgument(0 <= x && x <= 15, "x out of range (expected 0-15, got %s)", x);
        Preconditions.checkArgument(minY <= y && y <= maxY, "y out of range (expected %s-%s, got %s)", (Object)minY, maxY, y);
        Preconditions.checkArgument(0 <= z && z <= 15, "z out of range (expected 0-15, got %s)", z);
    }
    
    static {
        emptyBlockIDs = FeatureHooks.emptyPalettedBlockContainer();
        FULL_LIGHT = new byte[2048];
        EMPTY_LIGHT = new byte[2048];
        Arrays.fill(CraftChunk.FULL_LIGHT, (byte)(-1));
    }
}
