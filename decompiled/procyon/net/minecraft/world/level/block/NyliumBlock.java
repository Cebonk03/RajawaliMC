// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.core.Holder;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.data.worldgen.features.NetherFeatures;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.util.RandomSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.lighting.LightEngine;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import com.mojang.serialization.MapCodec;

public class NyliumBlock extends Block implements BonemealableBlock
{
    public static final MapCodec<NyliumBlock> CODEC;
    
    public MapCodec<NyliumBlock> codec() {
        return NyliumBlock.CODEC;
    }
    
    protected NyliumBlock(final Properties properties) {
        super(properties);
    }
    
    private static boolean canBeNylium(final BlockState state, final LevelReader level, final BlockPos pos) {
        final BlockPos blockPos = pos.above();
        final BlockState blockState = level.getBlockState(blockPos);
        final int lightBlockInto = LightEngine.getLightBlockInto(state, blockState, Direction.UP, blockState.getLightBlock());
        return lightBlockInto < 15;
    }
    
    @Override
    protected void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (!canBeNylium(state, level, pos)) {
            if (CraftEventFactory.callBlockFadeEvent(level, pos, Blocks.NETHERRACK.defaultBlockState()).isCancelled()) {
                return;
            }
            level.setBlockAndUpdate(pos, Blocks.NETHERRACK.defaultBlockState());
        }
    }
    
    @Override
    public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state) {
        return level.getBlockState(pos.above()).isAir();
    }
    
    @Override
    public boolean isBonemealSuccess(final Level level, final RandomSource random, final BlockPos pos, final BlockState state) {
        return true;
    }
    
    @Override
    public void performBonemeal(final ServerLevel level, final RandomSource random, final BlockPos pos, final BlockState state) {
        final BlockState blockState = level.getBlockState(pos);
        final BlockPos blockPos = pos.above();
        final ChunkGenerator generator = level.getChunkSource().getGenerator();
        final Registry<ConfiguredFeature<?, ?>> registry = level.registryAccess().lookupOrThrow((ResourceKey<? extends Registry<? extends ConfiguredFeature<?, ?>>>)Registries.CONFIGURED_FEATURE);
        if (blockState.is(Blocks.CRIMSON_NYLIUM)) {
            this.place(registry, NetherFeatures.CRIMSON_FOREST_VEGETATION_BONEMEAL, level, generator, random, blockPos);
        }
        else if (blockState.is(Blocks.WARPED_NYLIUM)) {
            this.place(registry, NetherFeatures.WARPED_FOREST_VEGETATION_BONEMEAL, level, generator, random, blockPos);
            this.place(registry, NetherFeatures.NETHER_SPROUTS_BONEMEAL, level, generator, random, blockPos);
            if (random.nextInt(8) == 0) {
                this.place(registry, NetherFeatures.TWISTING_VINES_BONEMEAL, level, generator, random, blockPos);
            }
        }
    }
    
    private void place(final Registry<ConfiguredFeature<?, ?>> featureRegistry, final ResourceKey<ConfiguredFeature<?, ?>> featureKey, final ServerLevel level, final ChunkGenerator chunkGenerator, final RandomSource random, final BlockPos pos) {
        featureRegistry.get(featureKey).ifPresent(configuredFeature -> configuredFeature.value().place(level, chunkGenerator, random, pos));
    }
    
    @Override
    public Type getType() {
        return Type.NEIGHBOR_SPREADER;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(NyliumBlock::new);
    }
}
