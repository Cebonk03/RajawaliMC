// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec2;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.OptionalInt;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.BlockHitResult;

public interface SelectableSlotContainer
{
    int getRows();
    
    int getColumns();
    
    default OptionalInt getHitSlot(final BlockHitResult hitResult, final Direction direction) {
        return getRelativeHitCoordinatesForBlockFace(hitResult, direction).map(vec2 -> {
            final int section = getSection(1.0f - vec2.y, this.getRows());
            final int section2 = getSection(vec2.x, this.getColumns());
            return OptionalInt.of(section2 + section * this.getColumns());
        }).orElseGet(OptionalInt::empty);
    }
    
    default Optional<Vec2> getRelativeHitCoordinatesForBlockFace(final BlockHitResult hitResult, final Direction direction) {
        final Direction direction2 = hitResult.getDirection();
        if (direction != direction2) {
            return Optional.empty();
        }
        final BlockPos blockPos = hitResult.getBlockPos().relative(direction2);
        final Vec3 vec3 = hitResult.getLocation().subtract(blockPos.getX(), blockPos.getY(), blockPos.getZ());
        final double x = vec3.x();
        final double y = vec3.y();
        final double z = vec3.z();
        return switch (direction2) {
            default -> throw new MatchException(null, null);
            case NORTH -> Optional.of(new Vec2((float)(1.0 - x), (float)y));
            case SOUTH -> Optional.of(new Vec2((float)x, (float)y));
            case WEST -> Optional.of(new Vec2((float)z, (float)y));
            case EAST -> Optional.of(new Vec2((float)(1.0 - z), (float)y));
            case DOWN,  UP -> Optional.empty();
        };
    }
    
    default int getSection(final float x, final int columns) {
        final float f = x * 16.0f;
        final float f2 = 16.0f / columns;
        return Mth.clamp(Mth.floor(f / f2), 0, columns - 1);
    }
}
