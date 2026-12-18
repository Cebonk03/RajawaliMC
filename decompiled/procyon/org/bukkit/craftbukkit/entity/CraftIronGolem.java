// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.animal.golem.AbstractGolem;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.IronGolem;

public class CraftIronGolem extends CraftGolem implements IronGolem
{
    public CraftIronGolem(final CraftServer server, final net.minecraft.world.entity.animal.golem.IronGolem entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.animal.golem.IronGolem getHandle() {
        return (net.minecraft.world.entity.animal.golem.IronGolem)super.entity;
    }
    
    @Override
    public boolean isPlayerCreated() {
        return this.getHandle().isPlayerCreated();
    }
    
    @Override
    public void setPlayerCreated(final boolean playerCreated) {
        this.getHandle().setPlayerCreated(playerCreated);
    }
}
