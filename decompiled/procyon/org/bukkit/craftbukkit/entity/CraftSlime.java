// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Slime;

public class CraftSlime extends CraftMob implements Slime, CraftEnemy
{
    public CraftSlime(final CraftServer server, final net.minecraft.world.entity.monster.Slime entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.monster.Slime getHandle() {
        return (net.minecraft.world.entity.monster.Slime)super.entity;
    }
    
    @Override
    public int getSize() {
        return this.getHandle().getSize();
    }
    
    @Override
    public void setSize(final int size) {
        this.getHandle().setSize(size, this.getHandle().isAlive());
    }
    
    @Override
    public boolean canWander() {
        return this.getHandle().canWander();
    }
    
    @Override
    public void setWander(final boolean canWander) {
        this.getHandle().setWander(canWander);
    }
}
