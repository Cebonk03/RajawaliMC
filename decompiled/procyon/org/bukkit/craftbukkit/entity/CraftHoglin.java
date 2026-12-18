// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.AgeableMob;
import com.google.common.base.Preconditions;
import net.minecraft.world.entity.animal.Animal;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Hoglin;

public class CraftHoglin extends CraftAnimals implements Hoglin, CraftEnemy
{
    public CraftHoglin(final CraftServer server, final net.minecraft.world.entity.monster.hoglin.Hoglin entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.monster.hoglin.Hoglin getHandle() {
        return (net.minecraft.world.entity.monster.hoglin.Hoglin)super.entity;
    }
    
    @Override
    public boolean isImmuneToZombification() {
        return this.getHandle().isImmuneToZombification();
    }
    
    @Override
    public void setImmuneToZombification(final boolean flag) {
        this.getHandle().setImmuneToZombification(flag);
    }
    
    @Override
    public boolean isAbleToBeHunted() {
        return this.getHandle().cannotBeHunted;
    }
    
    @Override
    public void setIsAbleToBeHunted(final boolean flag) {
        this.getHandle().cannotBeHunted = flag;
    }
    
    @Override
    public int getConversionTime() {
        Preconditions.checkState(this.isConverting(), (Object)"Entity not converting");
        return this.getHandle().timeInOverworld;
    }
    
    @Override
    public void setConversionTime(final int time) {
        if (time < 0) {
            this.getHandle().timeInOverworld = -1;
            this.getHandle().setImmuneToZombification(false);
        }
        else {
            this.getHandle().timeInOverworld = time;
        }
    }
    
    @Override
    public boolean isConverting() {
        return this.getHandle().isConverting();
    }
}
