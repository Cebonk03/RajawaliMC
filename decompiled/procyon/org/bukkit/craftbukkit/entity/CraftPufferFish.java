// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.animal.fish.WaterAnimal;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.entity.animal.fish.AbstractFish;
import net.minecraft.world.entity.animal.fish.Pufferfish;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.PufferFish;

public class CraftPufferFish extends CraftFish implements PufferFish
{
    public CraftPufferFish(final CraftServer server, final Pufferfish entity) {
        super(server, entity);
    }
    
    @Override
    public Pufferfish getHandle() {
        return (Pufferfish)super.entity;
    }
    
    @Override
    public int getPuffState() {
        return this.getHandle().getPuffState();
    }
    
    @Override
    public void setPuffState(final int state) {
        this.getHandle().setPuffState(state);
    }
}
