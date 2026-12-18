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
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.entity.monster.illager.AbstractIllager;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Vindicator;

public class CraftVindicator extends CraftIllager implements Vindicator
{
    public CraftVindicator(final CraftServer server, final net.minecraft.world.entity.monster.illager.Vindicator entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.monster.illager.Vindicator getHandle() {
        return (net.minecraft.world.entity.monster.illager.Vindicator)super.entity;
    }
    
    @Override
    public boolean isJohnny() {
        return this.getHandle().isJohnny;
    }
    
    @Override
    public void setJohnny(final boolean johnny) {
        this.getHandle().isJohnny = johnny;
    }
}
