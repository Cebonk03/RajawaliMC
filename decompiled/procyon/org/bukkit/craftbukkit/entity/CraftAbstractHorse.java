// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import org.bukkit.inventory.Inventory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.Container;
import org.bukkit.craftbukkit.inventory.CraftInventorySaddledHorse;
import net.minecraft.world.entity.EquipmentSlot;
import org.bukkit.inventory.AbstractHorseInventory;
import net.minecraft.Optionull;
import net.minecraft.world.entity.EntityReference;
import java.util.UUID;
import org.bukkit.event.entity.EntityTargetEvent;
import net.minecraft.world.entity.LivingEntity;
import org.bukkit.entity.AnimalTamer;
import net.minecraft.world.entity.ai.attributes.Attributes;
import com.google.common.base.Preconditions;
import org.bukkit.entity.Horse;
import net.minecraft.world.entity.animal.Animal;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.AbstractHorse;

public abstract class CraftAbstractHorse extends CraftAnimals implements AbstractHorse
{
    public CraftAbstractHorse(final CraftServer server, final net.minecraft.world.entity.animal.equine.AbstractHorse entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.animal.equine.AbstractHorse getHandle() {
        return (net.minecraft.world.entity.animal.equine.AbstractHorse)super.entity;
    }
    
    @Override
    public void setVariant(final Horse.Variant variant) {
        throw new UnsupportedOperationException("Not supported.");
    }
    
    @Override
    public int getDomestication() {
        return this.getHandle().getTemper();
    }
    
    @Override
    public void setDomestication(final int value) {
        Preconditions.checkArgument(value >= 0 && value <= this.getMaxDomestication(), "Domestication level (%s) need to be between %s and %s (max domestication)", (Object)value, 0, this.getMaxDomestication());
        this.getHandle().setTemper(value);
    }
    
    @Override
    public int getMaxDomestication() {
        return this.getHandle().getMaxTemper();
    }
    
    @Override
    public void setMaxDomestication(final int value) {
        Preconditions.checkArgument(value > 0, "Max domestication (%s) cannot be zero or less", value);
        this.getHandle().maxDomestication = value;
    }
    
    @Override
    public double getJumpStrength() {
        return this.getHandle().getAttributeValue(Attributes.JUMP_STRENGTH);
    }
    
    @Override
    public void setJumpStrength(final double strength) {
        Preconditions.checkArgument(strength >= 0.0, "Jump strength (%s) cannot be less than zero", (Object)strength);
        this.getHandle().getAttribute(Attributes.JUMP_STRENGTH).setBaseValue(strength);
    }
    
    @Override
    public boolean isTamed() {
        return this.getHandle().isTamed();
    }
    
    @Override
    public void setTamed(final boolean tamed) {
        this.getHandle().setTamed(tamed);
    }
    
    @Override
    public AnimalTamer getOwner() {
        if (this.getOwnerUUID() == null) {
            return null;
        }
        return this.getServer().getOfflinePlayer(this.getOwnerUUID());
    }
    
    @Override
    public void setOwner(final AnimalTamer owner) {
        if (owner != null) {
            this.setTamed(true);
            this.getHandle().setTarget(null, null);
            this.setOwnerUUID(owner.getUniqueId());
        }
        else {
            this.setTamed(false);
            this.setOwnerUUID(null);
        }
    }
    
    @Override
    public UUID getOwnerUniqueId() {
        return this.getOwnerUUID();
    }
    
    public UUID getOwnerUUID() {
        return Optionull.map(this.getHandle().getOwnerReference(), EntityReference::getUUID);
    }
    
    public void setOwnerUUID(final UUID uuid) {
        this.getHandle().owner = ((uuid == null) ? null : EntityReference.of(uuid));
    }
    
    @Override
    public boolean isEatingHaystack() {
        return this.getHandle().isEating();
    }
    
    @Override
    public void setEatingHaystack(final boolean eatingHaystack) {
        this.getHandle().setEating(eatingHaystack);
    }
    
    @Override
    public AbstractHorseInventory getInventory() {
        return new CraftInventorySaddledHorse(this.getHandle().inventory, this.getHandle().createEquipmentSlotContainer(EquipmentSlot.BODY), this.getHandle().createEquipmentSlotContainer(EquipmentSlot.SADDLE));
    }
    
    @Override
    public boolean isEatingGrass() {
        return this.getHandle().isEating();
    }
    
    @Override
    public void setEatingGrass(final boolean eating) {
        this.getHandle().setEating(eating);
    }
    
    @Override
    public boolean isRearing() {
        return this.getHandle().isStanding();
    }
    
    @Override
    public void setRearing(final boolean rearing) {
        if (rearing) {
            this.getHandle().setStanding(Integer.MAX_VALUE);
        }
        else {
            this.getHandle().clearStanding();
        }
    }
    
    @Override
    public boolean isEating() {
        return this.getHandle().isMouthOpen();
    }
    
    @Override
    public void setEating(final boolean eating) {
        this.getHandle().setMouthOpen(eating);
    }
}
