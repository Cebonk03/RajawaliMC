// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.core.Vec3i;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.phys.Vec3;
import java.util.function.Supplier;
import net.minecraft.core.Direction;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public class ParticleUtils
{
    public static void spawnParticlesOnBlockFaces(final Level level, final BlockPos pos, final ParticleOptions options, final IntProvider count) {
        for (final Direction direction : Direction.VALUES) {
            spawnParticlesOnBlockFace(level, pos, options, count, direction, () -> getRandomSpeedRanges(level.random), 0.55);
        }
    }
    
    public static void spawnParticlesOnBlockFace(final Level level, final BlockPos pos, final ParticleOptions options, final IntProvider count, final Direction direction, final Supplier<Vec3> speedSupplier, final double spread) {
        for (int i = count.sample(level.random), i2 = 0; i2 < i; ++i2) {
            spawnParticleOnFace(level, pos, direction, options, speedSupplier.get(), spread);
        }
    }
    
    private static Vec3 getRandomSpeedRanges(final RandomSource random) {
        return new Vec3(Mth.nextDouble(random, -0.5, 0.5), Mth.nextDouble(random, -0.5, 0.5), Mth.nextDouble(random, -0.5, 0.5));
    }
    
    public static void spawnParticlesAlongAxis(final Direction.Axis axis, final Level level, final BlockPos pos, final double spread, final ParticleOptions options, final UniformInt count) {
        final Vec3 vec3 = Vec3.atCenterOf(pos);
        final boolean flag = axis == Direction.Axis.X;
        final boolean flag2 = axis == Direction.Axis.Y;
        final boolean flag3 = axis == Direction.Axis.Z;
        for (int i = count.sample(level.random), i2 = 0; i2 < i; ++i2) {
            final double d = vec3.x + Mth.nextDouble(level.random, -1.0, 1.0) * (flag ? 0.5 : spread);
            final double d2 = vec3.y + Mth.nextDouble(level.random, -1.0, 1.0) * (flag2 ? 0.5 : spread);
            final double d3 = vec3.z + Mth.nextDouble(level.random, -1.0, 1.0) * (flag3 ? 0.5 : spread);
            final double d4 = flag ? Mth.nextDouble(level.random, -1.0, 1.0) : 0.0;
            final double d5 = flag2 ? Mth.nextDouble(level.random, -1.0, 1.0) : 0.0;
            final double d6 = flag3 ? Mth.nextDouble(level.random, -1.0, 1.0) : 0.0;
            level.addParticle(options, d, d2, d3, d4, d5, d6);
        }
    }
    
    public static void spawnParticleOnFace(final Level level, final BlockPos pos, final Direction direction, final ParticleOptions options, final Vec3 speed, final double spread) {
        final Vec3 vec3 = Vec3.atCenterOf(pos);
        final int stepX = direction.getStepX();
        final int stepY = direction.getStepY();
        final int stepZ = direction.getStepZ();
        final double d = vec3.x + ((stepX == 0) ? Mth.nextDouble(level.random, -0.5, 0.5) : (stepX * spread));
        final double d2 = vec3.y + ((stepY == 0) ? Mth.nextDouble(level.random, -0.5, 0.5) : (stepY * spread));
        final double d3 = vec3.z + ((stepZ == 0) ? Mth.nextDouble(level.random, -0.5, 0.5) : (stepZ * spread));
        final double d4 = (stepX == 0) ? speed.x() : 0.0;
        final double d5 = (stepY == 0) ? speed.y() : 0.0;
        final double d6 = (stepZ == 0) ? speed.z() : 0.0;
        level.addParticle(options, d, d2, d3, d4, d5, d6);
    }
    
    public static void spawnParticleBelow(final Level level, final BlockPos pos, final RandomSource random, final ParticleOptions options) {
        final double d = pos.getX() + random.nextDouble();
        final double d2 = pos.getY() - 0.05;
        final double d3 = pos.getZ() + random.nextDouble();
        level.addParticle(options, d, d2, d3, 0.0, 0.0, 0.0);
    }
    
    public static void spawnParticleInBlock(final LevelAccessor level, final BlockPos pos, final int count, final ParticleOptions options) {
        final double d = 0.5;
        final BlockState blockState = level.getBlockState(pos);
        final double d2 = blockState.isAir() ? 1.0 : blockState.getShape(level, pos).max(Direction.Axis.Y);
        spawnParticles(level, pos, count, 0.5, d2, true, options);
    }
    
    public static void spawnParticles(final LevelAccessor level, final BlockPos pos, final int count, final double xzSpread, final double ySpread, final boolean allowInAir, final ParticleOptions options) {
        final RandomSource random = level.getRandom();
        for (int i = 0; i < count; ++i) {
            final double d = random.nextGaussian() * 0.02;
            final double d2 = random.nextGaussian() * 0.02;
            final double d3 = random.nextGaussian() * 0.02;
            final double d4 = 0.5 - xzSpread;
            final double d5 = pos.getX() + d4 + random.nextDouble() * xzSpread * 2.0;
            final double d6 = pos.getY() + random.nextDouble() * ySpread;
            final double d7 = pos.getZ() + d4 + random.nextDouble() * xzSpread * 2.0;
            if (allowInAir || !level.getBlockState(BlockPos.containing(d5, d6, d7).below()).isAir()) {
                level.addParticle(options, d5, d6, d7, d, d2, d3);
            }
        }
    }
    
    public static void spawnSmashAttackParticles(final LevelAccessor level, final BlockPos pos, final int power) {
        final Vec3 vec3 = pos.getCenter().add(0.0, 0.5, 0.0);
        final BlockParticleOption blockParticleOption = new BlockParticleOption(ParticleTypes.DUST_PILLAR, level.getBlockState(pos));
        for (int i = 0; i < power / 3.0f; ++i) {
            final double d = vec3.x + level.getRandom().nextGaussian() / 2.0;
            final double d2 = vec3.y;
            final double d3 = vec3.z + level.getRandom().nextGaussian() / 2.0;
            final double d4 = level.getRandom().nextGaussian() * 0.20000000298023224;
            final double d5 = level.getRandom().nextGaussian() * 0.20000000298023224;
            final double d6 = level.getRandom().nextGaussian() * 0.20000000298023224;
            level.addParticle(blockParticleOption, d, d2, d3, d4, d5, d6);
        }
        for (int i = 0; i < power / 1.5f; ++i) {
            final double d = vec3.x + 3.5 * Math.cos(i) + level.getRandom().nextGaussian() / 2.0;
            final double d2 = vec3.y;
            final double d3 = vec3.z + 3.5 * Math.sin(i) + level.getRandom().nextGaussian() / 2.0;
            final double d4 = level.getRandom().nextGaussian() * 0.05000000074505806;
            final double d5 = level.getRandom().nextGaussian() * 0.05000000074505806;
            final double d6 = level.getRandom().nextGaussian() * 0.05000000074505806;
            level.addParticle(blockParticleOption, d, d2, d3, d4, d5, d6);
        }
    }
}
