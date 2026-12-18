// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.memory;

import net.minecraft.world.entity.ai.behavior.EntityTracker;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.Position;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.ai.behavior.BlockPosTracker;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.behavior.PositionTracker;

public class WalkTarget
{
    private final PositionTracker target;
    private final float speedModifier;
    private final int closeEnoughDist;
    
    public WalkTarget(final BlockPos pos, final float speedModifier, final int closeEnoughDist) {
        this(new BlockPosTracker(pos), speedModifier, closeEnoughDist);
    }
    
    public WalkTarget(final Vec3 vectorPos, final float speedModifier, final int closeEnoughDist) {
        this(new BlockPosTracker(BlockPos.containing(vectorPos)), speedModifier, closeEnoughDist);
    }
    
    public WalkTarget(final Entity targetEntity, final float speedModifier, final int closeEnoughDist) {
        this(new EntityTracker(targetEntity, false), speedModifier, closeEnoughDist);
    }
    
    public WalkTarget(final PositionTracker target, final float speedModifier, final int closeEnoughDist) {
        this.target = target;
        this.speedModifier = speedModifier;
        this.closeEnoughDist = closeEnoughDist;
    }
    
    public PositionTracker getTarget() {
        return this.target;
    }
    
    public float getSpeedModifier() {
        return this.speedModifier;
    }
    
    public int getCloseEnoughDist() {
        return this.closeEnoughDist;
    }
}
