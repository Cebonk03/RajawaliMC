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
import net.minecraft.world.entity.Pose;
import org.bukkit.entity.Horse;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Camel;

public class CraftCamel extends CraftAbstractHorse implements Camel
{
    public CraftCamel(final CraftServer server, final net.minecraft.world.entity.animal.camel.Camel entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.animal.camel.Camel getHandle() {
        return (net.minecraft.world.entity.animal.camel.Camel)super.entity;
    }
    
    @Override
    public Horse.Variant getVariant() {
        return Horse.Variant.CAMEL;
    }
    
    @Override
    public boolean isDashing() {
        return this.getHandle().isDashing();
    }
    
    @Override
    public void setDashing(final boolean dashing) {
        this.getHandle().setDashing(dashing);
    }
    
    @Override
    public boolean isSitting() {
        return this.getHandle().getPose() == Pose.SITTING;
    }
    
    @Override
    public void setSitting(final boolean sitting) {
        if (sitting) {
            this.getHandle().sitDown();
        }
        else {
            this.getHandle().standUp();
        }
    }
}
