// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.goal;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.craftbukkit.entity.CraftHumanEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import java.util.EnumSet;
import net.minecraft.world.entity.animal.equine.AbstractHorse;

public class RunAroundLikeCrazyGoal extends Goal
{
    private final AbstractHorse horse;
    private final double speedModifier;
    private double posX;
    private double posY;
    private double posZ;
    
    public RunAroundLikeCrazyGoal(final AbstractHorse horse, final double speedModifier) {
        this.horse = horse;
        this.speedModifier = speedModifier;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }
    
    @Override
    public boolean canUse() {
        if (this.horse.isMobControlled() || this.horse.isTamed() || !this.horse.isVehicle()) {
            return false;
        }
        final Vec3 pos = DefaultRandomPos.getPos(this.horse, 5, 4);
        if (pos == null) {
            return false;
        }
        this.posX = pos.x;
        this.posY = pos.y;
        this.posZ = pos.z;
        return true;
    }
    
    @Override
    public void start() {
        this.horse.getNavigation().moveTo(this.posX, this.posY, this.posZ, this.speedModifier);
    }
    
    @Override
    public boolean canContinueToUse() {
        return !this.horse.isTamed() && !this.horse.getNavigation().isDone() && this.horse.isVehicle();
    }
    
    @Override
    public void tick() {
        if (!this.horse.isTamed() && this.horse.getRandom().nextInt(this.adjustedTickDelay(50)) == 0) {
            final Entity firstPassenger = this.horse.getFirstPassenger();
            if (firstPassenger == null) {
                return;
            }
            if (firstPassenger instanceof final Player player) {
                final int temper = this.horse.getTemper();
                final int maxTemper = this.horse.getMaxTemper();
                if (maxTemper > 0 && this.horse.getRandom().nextInt(maxTemper) < temper && !CraftEventFactory.callEntityTameEvent(this.horse, ((CraftHumanEntity)this.horse.getBukkitEntity().getPassenger()).getHandle()).isCancelled()) {
                    this.horse.tameWithName(player);
                    return;
                }
                this.horse.modifyTemper(5);
            }
            this.horse.ejectPassengers();
            this.horse.makeMad();
            this.horse.level().broadcastEntityEvent(this.horse, (byte)6);
        }
    }
}
