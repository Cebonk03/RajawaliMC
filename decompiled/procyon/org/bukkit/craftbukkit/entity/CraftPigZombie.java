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
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.monster.zombie.ZombifiedPiglin;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.PigZombie;

public class CraftPigZombie extends CraftZombie implements PigZombie
{
    public CraftPigZombie(final CraftServer server, final ZombifiedPiglin entity) {
        super(server, entity);
    }
    
    @Override
    public ZombifiedPiglin getHandle() {
        return (ZombifiedPiglin)super.entity;
    }
    
    @Override
    public int getAnger() {
        return (int)Math.max(this.getHandle().getPersistentAngerEndTime() - this.getHandle().level().getGameTime(), 0L);
    }
    
    @Override
    public void setAnger(final int level) {
        this.getHandle().setTimeToRemainAngry(level);
    }
    
    @Override
    public void setAngry(final boolean angry) {
        this.setAnger(angry ? 400 : 0);
    }
    
    @Override
    public boolean isAngry() {
        return this.getAnger() > 0;
    }
    
    @Override
    public boolean isConverting() {
        return false;
    }
    
    @Override
    public int getConversionTime() {
        throw new UnsupportedOperationException("Not supported by this Entity.");
    }
    
    @Override
    public void setConversionTime(final int time) {
        throw new UnsupportedOperationException("Not supported by this Entity.");
    }
}
