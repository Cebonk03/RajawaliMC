// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import net.minecraft.world.level.block.state.StateHolder;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import com.google.common.collect.Lists;
import net.minecraft.util.Util;
import java.util.stream.IntStream;
import com.mojang.datafixers.util.Function5;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.SectionPos;
import net.minecraft.world.phys.AABB;
import com.google.common.cache.CacheLoader;
import java.util.concurrent.TimeUnit;
import com.google.common.cache.CacheBuilder;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LevelWriter;
import net.minecraft.world.level.block.Blocks;
import java.util.Iterator;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import com.mojang.serialization.Codec;
import java.util.List;
import com.google.common.cache.LoadingCache;
import net.minecraft.world.level.levelgen.feature.configurations.SpikeConfiguration;

public class SpikeFeature extends Feature<SpikeConfiguration>
{
    public static final int NUMBER_OF_SPIKES = 10;
    private static final int SPIKE_DISTANCE = 42;
    private static final LoadingCache<Long, List<EndSpike>> SPIKE_CACHE;
    
    public SpikeFeature(final Codec<SpikeConfiguration> codec) {
        super(codec);
    }
    
    public static List<EndSpike> getSpikesForLevel(final WorldGenLevel level) {
        final RandomSource randomSource = RandomSource.create(level.getSeed());
        final long l = randomSource.nextLong() & 0xFFFFL;
        return SpikeFeature.SPIKE_CACHE.getUnchecked(l);
    }
    
    @Override
    public boolean place(final FeaturePlaceContext<SpikeConfiguration> context) {
        final SpikeConfiguration spikeConfiguration = context.config();
        final WorldGenLevel worldGenLevel = context.level();
        final RandomSource randomSource = context.random();
        final BlockPos blockPos = context.origin();
        List<EndSpike> spikes = spikeConfiguration.getSpikes();
        if (spikes.isEmpty()) {
            spikes = getSpikesForLevel(worldGenLevel);
        }
        for (final EndSpike endSpike : spikes) {
            if (endSpike.isCenterWithinChunk(blockPos)) {
                this.placeSpike(worldGenLevel, randomSource, spikeConfiguration, endSpike);
            }
        }
        return true;
    }
    
    private void placeSpike(final ServerLevelAccessor level, final RandomSource random, final SpikeConfiguration config, final EndSpike spike) {
        final int radius = spike.getRadius();
        for (final BlockPos blockPos : BlockPos.betweenClosed(new BlockPos(spike.getCenterX() - radius, level.getMinY(), spike.getCenterZ() - radius), new BlockPos(spike.getCenterX() + radius, spike.getHeight() + 10, spike.getCenterZ() + radius))) {
            if (blockPos.distToLowCornerSqr(spike.getCenterX(), blockPos.getY(), spike.getCenterZ()) <= radius * radius + 1 && blockPos.getY() < spike.getHeight()) {
                this.setBlock(level, blockPos, Blocks.OBSIDIAN.defaultBlockState());
            }
            else {
                if (blockPos.getY() <= 65) {
                    continue;
                }
                this.setBlock(level, blockPos, Blocks.AIR.defaultBlockState());
            }
        }
        if (spike.isGuarded()) {
            final int i = -2;
            final int i2 = 2;
            final int i3 = 3;
            final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
            for (int i4 = -2; i4 <= 2; ++i4) {
                for (int i5 = -2; i5 <= 2; ++i5) {
                    for (int i6 = 0; i6 <= 3; ++i6) {
                        final boolean flag = Mth.abs(i4) == 2;
                        final boolean flag2 = Mth.abs(i5) == 2;
                        final boolean flag3 = i6 == 3;
                        if (flag || flag2 || flag3) {
                            final boolean flag4 = i4 == -2 || i4 == 2 || flag3;
                            final boolean flag5 = i5 == -2 || i5 == 2 || flag3;
                            final BlockState blockState = ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.IRON_BARS.defaultBlockState()).setValue((Property<Comparable>)CrossCollisionBlock.NORTH, flag4 && i5 != -2)).setValue((Property<Comparable>)CrossCollisionBlock.SOUTH, flag4 && i5 != 2)).setValue((Property<Comparable>)CrossCollisionBlock.WEST, flag5 && i4 != -2)).setValue((Property<Comparable>)CrossCollisionBlock.EAST, flag5 && i4 != 2);
                            this.setBlock(level, mutableBlockPos.set(spike.getCenterX() + i4, spike.getHeight() + i6, spike.getCenterZ() + i5), blockState);
                        }
                    }
                }
            }
        }
        final EndCrystal endCrystal = EntityType.END_CRYSTAL.create(level.getLevel(), EntitySpawnReason.STRUCTURE);
        if (endCrystal != null) {
            endCrystal.setBeamTarget(config.getCrystalBeamTarget());
            endCrystal.setInvulnerable(config.isCrystalInvulnerable());
            endCrystal.snapTo(spike.getCenterX() + 0.5, spike.getHeight() + 1, spike.getCenterZ() + 0.5, random.nextFloat() * 360.0f, 0.0f);
            endCrystal.generatedByDragonFight = true;
            level.addFreshEntity(endCrystal);
            final BlockPos blockPosx = endCrystal.blockPosition();
            this.setBlock(level, blockPosx.below(), Blocks.BEDROCK.defaultBlockState());
            this.setBlock(level, blockPosx, BaseFireBlock.getState(level, blockPosx));
        }
    }
    
    static {
        SPIKE_CACHE = CacheBuilder.newBuilder().expireAfterWrite(5L, TimeUnit.MINUTES).build((CacheLoader<? super Long, List<EndSpike>>)new SpikeCacheLoader());
    }
    
    public static class EndSpike
    {
        public static final Codec<EndSpike> CODEC;
        private final int centerX;
        private final int centerZ;
        private final int radius;
        private final int height;
        private final boolean guarded;
        private final AABB topBoundingBox;
        
        public EndSpike(final int centerX, final int centerZ, final int radius, final int height, final boolean guarded) {
            this.centerX = centerX;
            this.centerZ = centerZ;
            this.radius = radius;
            this.height = height;
            this.guarded = guarded;
            this.topBoundingBox = new AABB(centerX - radius, -2032.0, centerZ - radius, centerX + radius, 2031.0, centerZ + radius);
        }
        
        public boolean isCenterWithinChunk(final BlockPos pos) {
            return SectionPos.blockToSectionCoord(pos.getX()) == SectionPos.blockToSectionCoord(this.centerX) && SectionPos.blockToSectionCoord(pos.getZ()) == SectionPos.blockToSectionCoord(this.centerZ);
        }
        
        public int getCenterX() {
            return this.centerX;
        }
        
        public int getCenterZ() {
            return this.centerZ;
        }
        
        public int getRadius() {
            return this.radius;
        }
        
        public int getHeight() {
            return this.height;
        }
        
        public boolean isGuarded() {
            return this.guarded;
        }
        
        public AABB getTopBoundingBox() {
            return this.topBoundingBox;
        }
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.INT.fieldOf("centerX").orElse(0).forGetter(endSpike -> endSpike.centerX), Codec.INT.fieldOf("centerZ").orElse(0).forGetter(endSpike -> endSpike.centerZ), Codec.INT.fieldOf("radius").orElse(0).forGetter(endSpike -> endSpike.radius), Codec.INT.fieldOf("height").orElse(0).forGetter(endSpike -> endSpike.height), Codec.BOOL.fieldOf("guarded").orElse(false).forGetter(endSpike -> endSpike.guarded)).apply(instance, EndSpike::new));
        }
    }
    
    static class SpikeCacheLoader extends CacheLoader<Long, List<EndSpike>>
    {
        @Override
        public List<EndSpike> load(final Long _long) {
            final IntArrayList list = Util.toShuffledList(IntStream.range(0, 10), RandomSource.create(_long));
            final List<EndSpike> list2 = (List<EndSpike>)Lists.newArrayList();
            for (int i = 0; i < 10; ++i) {
                final int floor = Mth.floor(42.0 * Math.cos(2.0 * (-3.141592653589793 + 0.3141592653589793 * i)));
                final int floor2 = Mth.floor(42.0 * Math.sin(2.0 * (-3.141592653589793 + 0.3141592653589793 * i)));
                final int i2 = list.get(i);
                final int i3 = 2 + i2 / 3;
                final int i4 = 76 + i2 * 3;
                final boolean flag = i2 == 1 || i2 == 2;
                list2.add(new EndSpike(floor, floor2, i3, i4, flag));
            }
            return list2;
        }
    }
}
