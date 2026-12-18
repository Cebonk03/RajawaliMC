// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.goal;

import net.minecraft.world.entity.Mob;

public class OpenDoorGoal extends DoorInteractGoal
{
    private final boolean closeDoor;
    private int forgetTime;
    
    public OpenDoorGoal(final Mob mob, final boolean closeDoor) {
        super(mob);
        super.mob = mob;
        this.closeDoor = closeDoor;
    }
    
    @Override
    public boolean canContinueToUse() {
        return this.closeDoor && this.forgetTime > 0 && super.canContinueToUse();
    }
    
    @Override
    public void start() {
        this.forgetTime = 20;
        this.setOpen(true);
    }
    
    @Override
    public void stop() {
        this.setOpen(false);
    }
    
    @Override
    public void tick() {
        --this.forgetTime;
        super.tick();
    }
}
