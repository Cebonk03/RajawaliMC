// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.chunk;

import net.minecraft.world.level.ChunkPos;
import javax.annotation.Nullable;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.IdMap;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.Holder;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.block.state.BlockState;

record PalettedContainerFactory(Strategy<BlockState> blockStatesStrategy, BlockState defaultBlockState, Codec<PalettedContainer<BlockState>> blockStatesContainerCodec, Strategy<Holder<Biome>> biomeStrategy, Holder<Biome> defaultBiome, Codec<PalettedContainerRO<Holder<Biome>>> biomeContainerCodec, Codec<PalettedContainer<Holder<Biome>>> biomeContainerRWCodec) {
    public static PalettedContainerFactory create(final RegistryAccess registryAccess) {
        final Strategy<BlockState> strategy = Strategy.createForBlockStates(Block.BLOCK_STATE_REGISTRY);
        final BlockState blockState = Blocks.AIR.defaultBlockState();
        final Registry<Biome> registry = registryAccess.lookupOrThrow((ResourceKey<? extends Registry<? extends Biome>>)Registries.BIOME);
        final Strategy<Holder<Biome>> strategy2 = Strategy.createForBiomes(registry.asHolderIdMap());
        final Holder.Reference<Biome> orThrow = registry.getOrThrow(Biomes.PLAINS);
        return new PalettedContainerFactory(strategy, blockState, PalettedContainer.codecRW(BlockState.CODEC, strategy, blockState, null), strategy2, orThrow, PalettedContainer.codecRO(registry.holderByNameCodec(), strategy2, orThrow), PalettedContainer.codecRW(registry.holderByNameCodec(), strategy2, orThrow, null));
    }
    
    public PalettedContainer<BlockState> createForBlockStates() {
        return new PalettedContainer<BlockState>(this.defaultBlockState, this.blockStatesStrategy, null);
    }
    
    public PalettedContainer<BlockState> createForBlockStates(@Nullable final Level level, final ChunkPos chunkPos, final int chunkSectionY) {
        BlockState[] states = null;
        if (level != null && level.chunkPacketBlockController != null) {
            states = level.chunkPacketBlockController.getPresetBlockStates(level, chunkPos, chunkSectionY);
        }
        return new PalettedContainer<BlockState>(this.defaultBlockState, this.blockStatesStrategy, states);
    }
    
    public PalettedContainer<Holder<Biome>> createForBiomes() {
        return new PalettedContainer<Holder<Biome>>(this.defaultBiome, this.biomeStrategy, null);
    }
}
