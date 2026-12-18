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
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.Location;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.WanderingTrader;

public class CraftWanderingTrader extends CraftAbstractVillager implements WanderingTrader
{
    public CraftWanderingTrader(final CraftServer server, final net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader getHandle() {
        return (net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader)super.entity;
    }
    
    @Override
    public int getDespawnDelay() {
        return this.getHandle().getDespawnDelay();
    }
    
    @Override
    public void setDespawnDelay(final int despawnDelay) {
        this.getHandle().setDespawnDelay(despawnDelay);
    }
    
    @Override
    public void setCanDrinkPotion(final boolean bool) {
        this.getHandle().canDrinkPotion = bool;
    }
    
    @Override
    public boolean canDrinkPotion() {
        return this.getHandle().canDrinkPotion;
    }
    
    @Override
    public void setCanDrinkMilk(final boolean bool) {
        this.getHandle().canDrinkMilk = bool;
    }
    
    @Override
    public boolean canDrinkMilk() {
        return this.getHandle().canDrinkMilk;
    }
    
    @Override
    public Location getWanderingTowards() {
        final BlockPos pos = this.getHandle().getWanderTarget();
        if (pos == null) {
            return null;
        }
        return CraftLocation.toBukkit(pos, this.getHandle().level());
    }
    
    @Override
    public void setWanderingTowards(final Location location) {
        BlockPos pos = null;
        if (location != null) {
            pos = CraftLocation.toBlockPosition(location);
        }
        this.getHandle().setWanderTarget(pos);
    }
}
