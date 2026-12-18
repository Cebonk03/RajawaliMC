// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.AgeableMob;
import org.bukkit.event.entity.EntityTargetEvent;
import net.minecraft.world.entity.LivingEntity;
import org.bukkit.entity.AnimalTamer;
import net.minecraft.Optionull;
import net.minecraft.world.entity.EntityReference;
import java.util.UUID;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.TamableAnimal;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Creature;
import org.bukkit.entity.Tameable;

public class CraftTameableAnimal extends CraftAnimals implements Tameable, Creature
{
    public CraftTameableAnimal(final CraftServer server, final TamableAnimal entity) {
        super(server, entity);
    }
    
    @Override
    public TamableAnimal getHandle() {
        return (TamableAnimal)super.entity;
    }
    
    @Override
    public UUID getOwnerUniqueId() {
        return this.getOwnerUUID();
    }
    
    public UUID getOwnerUUID() {
        return Optionull.map(this.getHandle().getOwnerReference(), EntityReference::getUUID);
    }
    
    public void setOwnerUUID(final UUID uuid) {
        this.getHandle().setOwnerReference((uuid == null) ? null : EntityReference.of(uuid));
    }
    
    @Override
    public AnimalTamer getOwner() {
        if (this.getOwnerUUID() == null) {
            return null;
        }
        AnimalTamer owner = this.getServer().getPlayer(this.getOwnerUUID());
        if (owner == null) {
            owner = this.getServer().getOfflinePlayer(this.getOwnerUUID());
        }
        return owner;
    }
    
    @Override
    public boolean isTamed() {
        return this.getHandle().isTame();
    }
    
    @Override
    public void setOwner(final AnimalTamer tamer) {
        if (tamer != null) {
            this.setTamed(true);
            this.getHandle().setTarget(null, null);
            this.setOwnerUUID(tamer.getUniqueId());
        }
        else {
            this.setTamed(false);
            this.setOwnerUUID(null);
        }
    }
    
    @Override
    public void setTamed(final boolean tame) {
        this.getHandle().setTame(tame, true);
        if (!tame) {
            this.setOwnerUUID(null);
        }
    }
    
    public boolean isSitting() {
        return this.getHandle().isInSittingPose();
    }
    
    public void setSitting(final boolean sitting) {
        this.getHandle().setInSittingPose(sitting);
        this.getHandle().setOrderedToSit(sitting);
    }
}
