// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.util;

import net.minecraft.core.Vec3i;
import java.util.function.ToDoubleFunction;
import java.util.Objects;
import net.minecraft.world.phys.Vec3;
import java.util.function.Supplier;
import net.minecraft.world.entity.PathfinderMob;
import com.google.common.annotations.VisibleForTesting;
import net.minecraft.core.Direction;
import java.util.function.Predicate;
import net.minecraft.util.Mth;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;

public class RandomPos
{
    private static final int RANDOM_POS_ATTEMPTS = 10;
    
    public static BlockPos generateRandomDirection(final RandomSource random, final int horizontalDistance, final int verticalDistance) {
        final int i = random.nextInt(2 * horizontalDistance + 1) - horizontalDistance;
        final int i2 = random.nextInt(2 * verticalDistance + 1) - verticalDistance;
        final int i3 = random.nextInt(2 * horizontalDistance + 1) - horizontalDistance;
        return new BlockPos(i, i2, i3);
    }
    
    public static BlockPos generateRandomDirectionWithinRadians(final RandomSource random, final double minDistance, final double maxDistance, final int yRange, final int y, final double x, final double z, final double maxAngleDelta) {
        final double d = Mth.atan2(z, x) - 1.5707963705062866;
        final double d2 = d + (2.0f * random.nextFloat() - 1.0f) * maxAngleDelta;
        final double d3 = Mth.lerp(Math.sqrt(random.nextDouble()), minDistance, maxDistance) * Mth.SQRT_OF_TWO;
        final double d4 = -d3 * Math.sin(d2);
        final double d5 = d3 * Math.cos(d2);
        if (Math.abs(d4) <= maxDistance && Math.abs(d5) <= maxDistance) {
            final int i = random.nextInt(2 * yRange + 1) - yRange + y;
            return BlockPos.containing(d4, i, d5);
        }
        return null;
    }
    
    @VisibleForTesting
    public static BlockPos moveUpOutOfSolid(final BlockPos pos, final int maxY, final Predicate<BlockPos> posPredicate) {
        if (!posPredicate.test(pos)) {
            return pos;
        }
        final BlockPos.MutableBlockPos mutableBlockPos = pos.mutable().move(Direction.UP);
        while (mutableBlockPos.getY() <= maxY && posPredicate.test(mutableBlockPos)) {
            mutableBlockPos.move(Direction.UP);
        }
        return mutableBlockPos.immutable();
    }
    
    @VisibleForTesting
    public static BlockPos moveUpToAboveSolid(final BlockPos pos, final int aboveSolidAmount, final int maxY, final Predicate<BlockPos> posPredicate) {
        if (aboveSolidAmount < 0) {
            throw new IllegalArgumentException("aboveSolidAmount was " + aboveSolidAmount + ", expected >= 0");
        }
        if (!posPredicate.test(pos)) {
            return pos;
        }
        final BlockPos.MutableBlockPos mutableBlockPos = pos.mutable().move(Direction.UP);
        while (mutableBlockPos.getY() <= maxY && posPredicate.test(mutableBlockPos)) {
            mutableBlockPos.move(Direction.UP);
        }
        final int y = mutableBlockPos.getY();
        while (mutableBlockPos.getY() <= maxY && mutableBlockPos.getY() - y < aboveSolidAmount) {
            mutableBlockPos.move(Direction.UP);
            if (posPredicate.test(mutableBlockPos)) {
                mutableBlockPos.move(Direction.DOWN);
                break;
            }
        }
        return mutableBlockPos.immutable();
    }
    
    public static Vec3 generateRandomPos(final PathfinderMob mob, final Supplier<BlockPos> posSupplier) {
        Objects.requireNonNull(mob);
        return generateRandomPos(posSupplier, mob::getWalkTargetValue);
    }
    
    public static Vec3 generateRandomPos(final Supplier<BlockPos> posSupplier, final ToDoubleFunction<BlockPos> toDoubleFunction) {
        double d = Double.NEGATIVE_INFINITY;
        BlockPos blockPos = null;
        for (int i = 0; i < 10; ++i) {
            final BlockPos blockPos2 = posSupplier.get();
            if (blockPos2 != null) {
                final double d2 = toDoubleFunction.applyAsDouble(blockPos2);
                if (d2 > d) {
                    d = d2;
                    blockPos = blockPos2;
                }
            }
        }
        return (blockPos != null) ? Vec3.atBottomCenterOf(blockPos) : null;
    }
    
    public static BlockPos generateRandomPosTowardDirection(final PathfinderMob mob, final double range, final RandomSource random, final BlockPos pos) {
        double d = pos.getX();
        double d2 = pos.getZ();
        if (mob.hasHome() && range > 1.0) {
            final BlockPos homePosition = mob.getHomePosition();
            if (mob.getX() > homePosition.getX()) {
                d -= random.nextDouble() * range / 2.0;
            }
            else {
                d += random.nextDouble() * range / 2.0;
            }
            if (mob.getZ() > homePosition.getZ()) {
                d2 -= random.nextDouble() * range / 2.0;
            }
            else {
                d2 += random.nextDouble() * range / 2.0;
            }
        }
        return BlockPos.containing(d + mob.getX(), pos.getY() + mob.getY(), d2 + mob.getZ());
    }
}
