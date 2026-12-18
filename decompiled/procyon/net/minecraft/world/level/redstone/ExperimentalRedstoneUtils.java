// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.redstone;

import io.papermc.paper.configuration.WorldConfiguration;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

public class ExperimentalRedstoneUtils
{
    public static Orientation initialOrientation(final Level level, final Direction front, final Direction up) {
        if (level.enabledFeatures().contains(FeatureFlags.REDSTONE_EXPERIMENTS)) {
            Orientation orientation = Orientation.random(level.random).withSideBias(Orientation.SideBias.LEFT);
            if (up != null) {
                orientation = orientation.withUp(up);
            }
            if (front != null) {
                orientation = orientation.withFront(front);
            }
            else if (level.paperConfig().misc.redstoneImplementation == WorldConfiguration.Misc.RedstoneImplementation.ALTERNATE_CURRENT) {
                orientation = orientation.withFront(Direction.WEST);
            }
            return orientation;
        }
        return null;
    }
    
    public static Orientation withFront(final Orientation orientation, final Direction direction) {
        return (orientation == null) ? null : orientation.withFront(direction);
    }
}
