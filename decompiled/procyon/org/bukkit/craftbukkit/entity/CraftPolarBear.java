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
import net.minecraft.world.entity.animal.Animal;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.PolarBear;

public class CraftPolarBear extends CraftAnimals implements PolarBear
{
    public CraftPolarBear(final CraftServer server, final net.minecraft.world.entity.animal.polarbear.PolarBear entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.animal.polarbear.PolarBear getHandle() {
        return (net.minecraft.world.entity.animal.polarbear.PolarBear)super.entity;
    }
    
    @Override
    public boolean isStanding() {
        return this.getHandle().isStanding();
    }
    
    @Override
    public void setStanding(final boolean standing) {
        this.getHandle().setStanding(standing);
    }
}
