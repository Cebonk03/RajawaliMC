// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.arguments.coordinates;

import net.minecraft.core.Position;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraft.commands.CommandSourceStack;

public interface Coordinates
{
    Vec3 getPosition(final CommandSourceStack p0);
    
    Vec2 getRotation(final CommandSourceStack p0);
    
    default BlockPos getBlockPos(final CommandSourceStack source) {
        return BlockPos.containing(this.getPosition(source));
    }
    
    boolean isXRelative();
    
    boolean isYRelative();
    
    boolean isZRelative();
}
