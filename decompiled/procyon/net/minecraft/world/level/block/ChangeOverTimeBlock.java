// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import java.util.Iterator;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.Level;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import java.util.Optional;
import net.minecraft.world.level.block.state.BlockState;

public interface ChangeOverTimeBlock<T extends Enum<T>>
{
    public static final int SCAN_DISTANCE = 4;
    
    Optional<BlockState> getNext(final BlockState p0);
    
    float getChanceModifier();
    
    default void changeOverTime(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        final float f = 0.05688889f;
        if (random.nextFloat() < 0.05688889f) {
            this.getNextState(state, level, pos, random).ifPresent(blockState -> CraftEventFactory.handleBlockFormEvent(level, pos, blockState, 3));
        }
    }
    
    T getAge();
    
    default Optional<BlockState> getNextState(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        final int ordinal = this.getAge().ordinal();
        int i = 0;
        int i2 = 0;
        for (final BlockPos blockPos : BlockPos.withinManhattan(pos, 4, 4, 4)) {
            final int i3 = blockPos.distManhattan(pos);
            if (i3 > 4) {
                break;
            }
            if (blockPos.equals(pos)) {
                continue;
            }
            final Block block = level.getBlockState(blockPos).getBlock();
            if (!(block instanceof ChangeOverTimeBlock)) {
                continue;
            }
            final ChangeOverTimeBlock<?> changeOverTimeBlock = (ChangeOverTimeBlock<?>)block;
            final Enum<?> age = (Enum<?>)changeOverTimeBlock.getAge();
            if (this.getAge().getClass() != age.getClass()) {
                continue;
            }
            final int ordinal2 = age.ordinal();
            if (ordinal2 < ordinal) {
                return Optional.empty();
            }
            if (ordinal2 > ordinal) {
                ++i2;
            }
            else {
                ++i;
            }
        }
        final float f = (i2 + 1) / (float)(i2 + i + 1);
        final float f2 = f * f * this.getChanceModifier();
        return (random.nextFloat() < f2) ? this.getNext(state) : Optional.empty();
    }
}
