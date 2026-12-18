// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.AgeableMob;
import net.kyori.adventure.util.TriState;
import com.google.common.base.Preconditions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.Location;
import net.minecraft.world.entity.animal.Animal;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Bee;

public class CraftBee extends CraftAnimals implements Bee
{
    public CraftBee(final CraftServer server, final net.minecraft.world.entity.animal.bee.Bee entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.animal.bee.Bee getHandle() {
        return (net.minecraft.world.entity.animal.bee.Bee)super.entity;
    }
    
    @Override
    public Location getHive() {
        final BlockPos hive = this.getHandle().getHivePos();
        return (hive == null) ? null : CraftLocation.toBukkit(hive, this.getWorld());
    }
    
    @Override
    public void setHive(final Location location) {
        Preconditions.checkArgument(location == null || this.getWorld().equals(location.getWorld()), (Object)"Hive must be in same world");
        this.getHandle().hivePos = ((location == null) ? null : CraftLocation.toBlockPosition(location));
    }
    
    @Override
    public Location getFlower() {
        final BlockPos flower = this.getHandle().getSavedFlowerPos();
        return (flower == null) ? null : CraftLocation.toBukkit(flower, this.getWorld());
    }
    
    @Override
    public void setFlower(final Location location) {
        Preconditions.checkArgument(location == null || this.getWorld().equals(location.getWorld()), (Object)"Flower must be in same world");
        this.getHandle().setSavedFlowerPos((location == null) ? null : CraftLocation.toBlockPosition(location));
    }
    
    @Override
    public boolean hasNectar() {
        return this.getHandle().hasNectar();
    }
    
    @Override
    public void setHasNectar(final boolean nectar) {
        this.getHandle().setHasNectar(nectar);
    }
    
    @Override
    public boolean hasStung() {
        return this.getHandle().hasStung();
    }
    
    @Override
    public void setHasStung(final boolean stung) {
        this.getHandle().setHasStung(stung);
    }
    
    @Override
    public int getAnger() {
        return (int)Math.max(this.getHandle().getPersistentAngerEndTime() - this.getHandle().level().getGameTime(), 0L);
    }
    
    @Override
    public void setAnger(final int anger) {
        this.getHandle().setTimeToRemainAngry(anger);
    }
    
    @Override
    public int getCannotEnterHiveTicks() {
        return this.getHandle().stayOutOfHiveCountdown;
    }
    
    @Override
    public void setCannotEnterHiveTicks(final int ticks) {
        this.getHandle().setStayOutOfHiveCountdown(ticks);
    }
    
    @Override
    public void setRollingOverride(final TriState rolling) {
        this.getHandle().rollingOverride = rolling;
        this.getHandle().setRolling(this.getHandle().isRolling());
    }
    
    @Override
    public boolean isRolling() {
        return this.getRollingOverride().toBooleanOrElse(this.getHandle().isRolling());
    }
    
    @Override
    public TriState getRollingOverride() {
        return this.getHandle().rollingOverride;
    }
    
    @Override
    public void setCropsGrownSincePollination(final int crops) {
        this.getHandle().numCropsGrownSincePollination = crops;
    }
    
    @Override
    public int getCropsGrownSincePollination() {
        return this.getHandle().numCropsGrownSincePollination;
    }
    
    @Override
    public void setTicksSincePollination(final int ticks) {
        this.getHandle().ticksWithoutNectarSinceExitingHive = ticks;
    }
    
    @Override
    public int getTicksSincePollination() {
        return this.getHandle().ticksWithoutNectarSinceExitingHive;
    }
    
    @Override
    public void setTimeSinceSting(final int time) {
        Preconditions.checkArgument(time >= 0, (Object)"Time since sting cannot be negative");
        this.getHandle().timeSinceSting = time;
    }
    
    @Override
    public int getTimeSinceSting() {
        return this.getHandle().timeSinceSting;
    }
}
