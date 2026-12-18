// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.RandomSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.lighting.LightEngine;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;

public abstract class SpreadingSnowyDirtBlock extends SnowyDirtBlock
{
    protected SpreadingSnowyDirtBlock(final Properties properties) {
        super(properties);
    }
    
    private static boolean canBeGrass(final BlockState state, final LevelReader level, final BlockPos pos) {
        return canBeGrass(level.getChunk(pos), state, level, pos);
    }
    
    private static boolean canBeGrassFaster(final BlockState state, final BlockState blockState) {
        if (blockState.is(Blocks.SNOW) && blockState.getValue((Property<Integer>)SnowLayerBlock.LAYERS) == 1) {
            return true;
        }
        if (blockState.getFluidState().getAmount() == 8) {
            return false;
        }
        final int lightBlockInto = LightEngine.getLightBlockInto(state, blockState, Direction.UP, blockState.getLightBlock());
        return lightBlockInto < 15;
    }
    
    private static boolean canBeGrass(final ChunkAccess chunk, final BlockState state, final LevelReader level, final BlockPos pos) {
        final BlockPos blockPos = pos.above();
        final BlockState blockState = chunk.getBlockState(blockPos);
        if (blockState.is(Blocks.SNOW) && blockState.getValue((Property<Integer>)SnowLayerBlock.LAYERS) == 1) {
            return true;
        }
        if (blockState.getFluidState().getAmount() == 8) {
            return false;
        }
        final int lightBlockInto = LightEngine.getLightBlockInto(state, blockState, Direction.UP, blockState.getLightBlock());
        return lightBlockInto < 15;
    }
    
    @Override
    protected abstract MapCodec<? extends SpreadingSnowyDirtBlock> codec();
    
    private static boolean canPropagate(final BlockState state, final LevelReader level, final BlockPos pos) {
        return canPropagate(level.getChunk(pos), state, level, pos);
    }
    
    private static boolean canPropagate(final ChunkAccess chunk, final BlockState state, final LevelReader level, final BlockPos pos) {
        final BlockPos blockPos = pos.above();
        final BlockState iblockdata1 = chunk.getBlockState(blockPos);
        return canBeGrassFaster(state, iblockdata1) && !iblockdata1.getFluidState().is(FluidTags.WATER);
    }
    
    @Override
    protected void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (this instanceof GrassBlock && level.paperConfig().tickRates.grassSpread != 1 && (level.paperConfig().tickRates.grassSpread < 1 || (MinecraftServer.currentTick + pos.hashCode()) % level.paperConfig().tickRates.grassSpread != 0)) {
            return;
        }
        final ChunkAccess cachedBlockChunk = level.getChunkIfLoaded(pos.getX() >> 4, pos.getZ() >> 4);
        if (cachedBlockChunk == null) {
            return;
        }
        if (!canBeGrass(cachedBlockChunk, state, level, pos)) {
            if (CraftEventFactory.callBlockFadeEvent(level, pos, Blocks.DIRT.defaultBlockState()).isCancelled()) {
                return;
            }
            level.setBlockAndUpdate(pos, Blocks.DIRT.defaultBlockState());
        }
        else if (UniverseConfig.disableGrassLightChecks || level.getMaxLocalRawBrightness(pos.above()) >= 9) {
            final BlockState blockState = this.defaultBlockState();
            for (int i = 0; i < 4; ++i) {
                final BlockPos blockPos = pos.offset(random.nextInt(3) - 1, random.nextInt(5) - 3, random.nextInt(3) - 1);
                if (pos.getX() != blockPos.getX() || pos.getY() != blockPos.getY() || pos.getZ() != blockPos.getZ()) {
                    ChunkAccess access;
                    if (cachedBlockChunk.locX == blockPos.getX() >> 4 && cachedBlockChunk.locZ == blockPos.getZ() >> 4) {
                        access = cachedBlockChunk;
                    }
                    else {
                        access = level.getChunkIfLoaded(blockPos);
                        if (access == null) {
                            continue;
                        }
                    }
                    if (access.getBlockState(blockPos).is(Blocks.DIRT) && canPropagate(access, blockState, level, blockPos)) {
                        CraftEventFactory.handleBlockSpreadEvent(level, pos, blockPos, ((StateHolder<O, BlockState>)blockState).setValue((Property<Comparable>)SnowyDirtBlock.SNOWY, SnowyDirtBlock.isSnowySetting(access.getBlockState(blockPos.above()))), 3);
                    }
                }
            }
        }
    }
}
