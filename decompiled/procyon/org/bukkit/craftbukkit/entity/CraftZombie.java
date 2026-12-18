// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.monster.Enemy;
import com.google.common.base.Preconditions;
import org.bukkit.entity.Villager;
import net.minecraft.world.entity.monster.zombie.ZombieVillager;
import net.minecraft.world.entity.monster.Monster;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Zombie;

public class CraftZombie extends CraftMonster implements Zombie
{
    public CraftZombie(final CraftServer server, final net.minecraft.world.entity.monster.zombie.Zombie entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.monster.zombie.Zombie getHandle() {
        return (net.minecraft.world.entity.monster.zombie.Zombie)super.entity;
    }
    
    @Override
    public boolean isBaby() {
        return this.getHandle().isBaby();
    }
    
    @Override
    public void setBaby(final boolean flag) {
        this.getHandle().setBaby(flag);
    }
    
    @Override
    public boolean isVillager() {
        return this.getHandle() instanceof ZombieVillager;
    }
    
    @Override
    public void setVillager(final boolean flag) {
        throw new UnsupportedOperationException("Not supported.");
    }
    
    @Override
    public void setVillagerProfession(final Villager.Profession profession) {
        throw new UnsupportedOperationException("Not supported.");
    }
    
    @Override
    public Villager.Profession getVillagerProfession() {
        return null;
    }
    
    @Override
    public boolean isConverting() {
        return this.getHandle().isUnderWaterConverting();
    }
    
    @Override
    public int getConversionTime() {
        Preconditions.checkState(this.isConverting(), (Object)"Entity not converting");
        return this.getHandle().conversionTime;
    }
    
    @Override
    public void setConversionTime(final int time) {
        if (time < 0) {
            this.getHandle().conversionTime = -1;
            this.getHandle().getEntityData().set(net.minecraft.world.entity.monster.zombie.Zombie.DATA_DROWNED_CONVERSION_ID, false);
        }
        else {
            this.getHandle().startUnderWaterConversion(time);
        }
    }
    
    @Override
    public int getAge() {
        return this.getHandle().isBaby() ? -1 : 0;
    }
    
    @Override
    public void setAge(final int i) {
        this.getHandle().setBaby(i < 0);
    }
    
    @Override
    public void setAgeLock(final boolean b) {
    }
    
    @Override
    public boolean isDrowning() {
        return this.getHandle().isUnderWaterConverting();
    }
    
    @Override
    public void startDrowning(final int drownedConversionTime) {
        this.getHandle().startUnderWaterConversion(drownedConversionTime);
    }
    
    @Override
    public void stopDrowning() {
        this.getHandle().stopDrowning();
    }
    
    @Override
    public boolean shouldBurnInDay() {
        return this.getHandle().isSunSensitive();
    }
    
    @Override
    public boolean isArmsRaised() {
        return this.getHandle().isAggressive();
    }
    
    @Override
    public void setArmsRaised(final boolean raised) {
        this.getHandle().setAggressive(raised);
    }
    
    @Override
    public void setShouldBurnInDay(final boolean shouldBurnInDay) {
        this.getHandle().setShouldBurnInDay(shouldBurnInDay);
    }
    
    @Override
    public boolean supportsBreakingDoors() {
        return true;
    }
    
    @Override
    public boolean getAgeLock() {
        return false;
    }
    
    @Override
    public void setBaby() {
        this.getHandle().setBaby(true);
    }
    
    @Override
    public void setAdult() {
        this.getHandle().setBaby(false);
    }
    
    @Override
    public boolean isAdult() {
        return !this.getHandle().isBaby();
    }
    
    @Override
    public boolean canBreed() {
        return false;
    }
    
    @Override
    public void setBreed(final boolean b) {
    }
    
    @Override
    public boolean canBreakDoors() {
        return this.getHandle().canBreakDoors();
    }
    
    @Override
    public void setCanBreakDoors(final boolean flag) {
        this.getHandle().setCanBreakDoors(flag);
    }
}
