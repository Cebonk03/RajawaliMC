// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.carver;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.SharedConstants;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.WorldGenerationContext;
import net.minecraft.core.Vec3i;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.ChunkPos;
import org.apache.commons.lang3.mutable.MutableBoolean;
import net.minecraft.util.Mth;
import net.minecraft.world.level.chunk.CarvingMask;
import net.minecraft.world.level.levelgen.Aquifer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.Holder;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import java.util.function.Function;
import com.google.common.collect.ImmutableSet;
import net.minecraft.world.level.material.Fluids;
import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.material.Fluid;
import java.util.Set;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.block.state.BlockState;

public abstract class WorldCarver<C extends CarverConfiguration>
{
    public static final WorldCarver<CaveCarverConfiguration> CAVE;
    public static final WorldCarver<CaveCarverConfiguration> NETHER_CAVE;
    public static final WorldCarver<CanyonCarverConfiguration> CANYON;
    protected static final BlockState AIR;
    protected static final BlockState CAVE_AIR;
    protected static final FluidState WATER;
    protected static final FluidState LAVA;
    protected Set<Fluid> liquids;
    private final MapCodec<ConfiguredWorldCarver<C>> configuredCodec;
    
    private static <C extends CarverConfiguration, F extends WorldCarver<C>> F register(final String key, final F carver) {
        return Registry.register(BuiltInRegistries.CARVER, key, carver);
    }
    
    public WorldCarver(final Codec<C> codec) {
        this.liquids = (Set<Fluid>)ImmutableSet.of(Fluids.WATER);
        this.configuredCodec = codec.fieldOf("config").xmap((Function<? super C, ? extends ConfiguredWorldCarver<C>>)this::configured, (Function<? super ConfiguredWorldCarver<C>, ? extends C>)ConfiguredWorldCarver::config);
    }
    
    public ConfiguredWorldCarver<C> configured(final C config) {
        return new ConfiguredWorldCarver<C>(this, config);
    }
    
    public MapCodec<ConfiguredWorldCarver<C>> configuredCodec() {
        return this.configuredCodec;
    }
    
    public int getRange() {
        return 4;
    }
    
    protected boolean carveEllipsoid(final CarvingContext context, final C config, final ChunkAccess chunk, final Function<BlockPos, Holder<Biome>> biomeAccessor, final Aquifer aquifer, final double x, final double y, final double z, final double horizontalRadius, final double verticalRadius, final CarvingMask carvingMask, final CarveSkipChecker skipChecker) {
        final ChunkPos pos = chunk.getPos();
        final double d = pos.getMiddleBlockX();
        final double d2 = pos.getMiddleBlockZ();
        final double d3 = 16.0 + horizontalRadius * 2.0;
        if (Math.abs(x - d) <= d3 && Math.abs(z - d2) <= d3) {
            final int minBlockX = pos.getMinBlockX();
            final int minBlockZ = pos.getMinBlockZ();
            final int max = Math.max(Mth.floor(x - horizontalRadius) - minBlockX - 1, 0);
            final int min = Math.min(Mth.floor(x + horizontalRadius) - minBlockX, 15);
            final int max2 = Math.max(Mth.floor(y - verticalRadius) - 1, context.getMinGenY() + 1);
            final int i = chunk.isUpgrading() ? 0 : 7;
            final int min2 = Math.min(Mth.floor(y + verticalRadius) + 1, context.getMinGenY() + context.getGenDepth() - 1 - i);
            final int max3 = Math.max(Mth.floor(z - horizontalRadius) - minBlockZ - 1, 0);
            final int min3 = Math.min(Mth.floor(z + horizontalRadius) - minBlockZ, 15);
            boolean flag = false;
            final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
            final BlockPos.MutableBlockPos mutableBlockPos2 = new BlockPos.MutableBlockPos();
            for (int i2 = max; i2 <= min; ++i2) {
                final int blockX = pos.getBlockX(i2);
                final double d4 = (blockX + 0.5 - x) / horizontalRadius;
                for (int i3 = max3; i3 <= min3; ++i3) {
                    final int blockZ = pos.getBlockZ(i3);
                    final double d5 = (blockZ + 0.5 - z) / horizontalRadius;
                    if (d4 * d4 + d5 * d5 < 1.0) {
                        final MutableBoolean mutableBoolean = new MutableBoolean(false);
                        for (int i4 = min2; i4 > max2; --i4) {
                            final double d6 = (i4 - 0.5 - y) / verticalRadius;
                            if (!skipChecker.shouldSkip(context, d4, d6, d5, i4) && (!carvingMask.get(i2, i4, i3) || isDebugEnabled(config))) {
                                carvingMask.set(i2, i4, i3);
                                mutableBlockPos.set(blockX, i4, blockZ);
                                flag |= this.carveBlock(context, config, chunk, biomeAccessor, carvingMask, mutableBlockPos, mutableBlockPos2, aquifer, mutableBoolean);
                            }
                        }
                    }
                }
            }
            return flag;
        }
        return false;
    }
    
    protected boolean carveBlock(final CarvingContext context, final C config, final ChunkAccess chunk, final Function<BlockPos, Holder<Biome>> biomeGetter, final CarvingMask carvingMask, final BlockPos.MutableBlockPos pos, final BlockPos.MutableBlockPos checkPos, final Aquifer aquifer, final MutableBoolean reachedSurface) {
        final BlockState blockState = chunk.getBlockState(pos);
        if (blockState.is(Blocks.GRASS_BLOCK) || blockState.is(Blocks.MYCELIUM)) {
            reachedSurface.setTrue();
        }
        if (!this.canReplaceBlock(config, blockState) && !isDebugEnabled(config)) {
            return false;
        }
        final BlockState carveState = this.getCarveState(context, config, pos, aquifer);
        if (carveState == null) {
            return false;
        }
        chunk.setBlockState(pos, carveState);
        if (aquifer.shouldScheduleFluidUpdate() && !carveState.getFluidState().isEmpty()) {
            chunk.markPosForPostprocessing(pos);
        }
        if (reachedSurface.isTrue()) {
            checkPos.setWithOffset(pos, Direction.DOWN);
            if (chunk.getBlockState(checkPos).is(Blocks.DIRT)) {
                context.topMaterial(biomeGetter, chunk, checkPos, !carveState.getFluidState().isEmpty()).ifPresent(blockState1 -> {
                    chunk.setBlockState(checkPos, blockState1);
                    if (!blockState1.getFluidState().isEmpty()) {
                        chunk.markPosForPostprocessing(checkPos);
                    }
                    return;
                });
            }
        }
        return true;
    }
    
    private BlockState getCarveState(final CarvingContext context, final C config, final BlockPos pos, final Aquifer aquifer) {
        if (pos.getY() <= config.lavaLevel.resolveY(context)) {
            return WorldCarver.LAVA.createLegacyBlock();
        }
        final BlockState blockState = aquifer.computeSubstance(new DensityFunction.SinglePointContext(pos.getX(), pos.getY(), pos.getZ()), 0.0);
        if (blockState == null) {
            return isDebugEnabled(config) ? config.debugSettings.getBarrierState() : null;
        }
        return isDebugEnabled(config) ? getDebugState(config, blockState) : blockState;
    }
    
    private static BlockState getDebugState(final CarverConfiguration config, final BlockState state) {
        if (state.is(Blocks.AIR)) {
            return config.debugSettings.getAirState();
        }
        if (state.is(Blocks.WATER)) {
            final BlockState waterState = config.debugSettings.getWaterState();
            return waterState.hasProperty(BlockStateProperties.WATERLOGGED) ? ((StateHolder<O, BlockState>)waterState).setValue((Property<Comparable>)BlockStateProperties.WATERLOGGED, true) : waterState;
        }
        return state.is(Blocks.LAVA) ? config.debugSettings.getLavaState() : state;
    }
    
    public abstract boolean carve(final CarvingContext p0, final C p1, final ChunkAccess p2, final Function<BlockPos, Holder<Biome>> p3, final RandomSource p4, final Aquifer p5, final ChunkPos p6, final CarvingMask p7);
    
    public abstract boolean isStartChunk(final C p0, final RandomSource p1);
    
    protected boolean canReplaceBlock(final C config, final BlockState state) {
        return state.is(config.replaceable);
    }
    
    protected static boolean canReach(final ChunkPos chunkPos, final double x, final double z, final int branchIndex, final int branchCount, final float width) {
        final double d = chunkPos.getMiddleBlockX();
        final double d2 = chunkPos.getMiddleBlockZ();
        final double d3 = x - d;
        final double d4 = z - d2;
        final double d5 = branchCount - branchIndex;
        final double d6 = width + 2.0f + 16.0f;
        return d3 * d3 + d4 * d4 - d5 * d5 <= d6 * d6;
    }
    
    private static boolean isDebugEnabled(final CarverConfiguration config) {
        return SharedConstants.DEBUG_CARVERS || config.debugSettings.isDebugMode();
    }
    
    static {
        CAVE = register("cave", new CaveWorldCarver(CaveCarverConfiguration.CODEC));
        NETHER_CAVE = register("nether_cave", new NetherWorldCarver(CaveCarverConfiguration.CODEC));
        CANYON = register("canyon", new CanyonWorldCarver(CanyonCarverConfiguration.CODEC));
        AIR = Blocks.AIR.defaultBlockState();
        CAVE_AIR = Blocks.CAVE_AIR.defaultBlockState();
        WATER = Fluids.WATER.defaultFluidState();
        LAVA = Fluids.LAVA.defaultFluidState();
    }
    
    public interface CarveSkipChecker
    {
        boolean shouldSkip(final CarvingContext p0, final double p1, final double p2, final double p3, final int p4);
    }
}
