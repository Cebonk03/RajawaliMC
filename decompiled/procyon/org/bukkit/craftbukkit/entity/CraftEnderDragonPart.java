// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import org.bukkit.entity.ComplexLivingEntity;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import org.bukkit.entity.Entity;
import org.bukkit.damage.DamageSource;
import org.bukkit.entity.EnderDragon;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.EnderDragonPart;

public class CraftEnderDragonPart extends CraftComplexPart implements EnderDragonPart
{
    public CraftEnderDragonPart(final CraftServer server, final net.minecraft.world.entity.boss.enderdragon.EnderDragonPart entity) {
        super(server, entity);
    }
    
    @Override
    public EnderDragon getParent() {
        return (EnderDragon)super.getParent();
    }
    
    @Override
    public void damage(final double amount, final DamageSource damageSource) {
        this.getParent().damage(amount, damageSource);
    }
    
    @Override
    public void damage(final double amount) {
        this.getParent().damage(amount);
    }
    
    @Override
    public void damage(final double amount, final Entity source) {
        this.getParent().damage(amount, source);
    }
    
    @Override
    public double getHealth() {
        return this.getParent().getHealth();
    }
    
    @Override
    public void setHealth(final double health) {
        this.getParent().setHealth(health);
    }
    
    @Override
    public void heal(final double amount, final EntityRegainHealthEvent.RegainReason reason) {
        this.getParent().heal(amount, reason);
    }
    
    @Override
    public double getAbsorptionAmount() {
        return this.getParent().getAbsorptionAmount();
    }
    
    @Override
    public void setAbsorptionAmount(final double amount) {
        this.getParent().setAbsorptionAmount(amount);
    }
    
    @Override
    public double getMaxHealth() {
        return this.getParent().getMaxHealth();
    }
    
    @Override
    public void setMaxHealth(final double health) {
        this.getParent().setMaxHealth(health);
    }
    
    @Override
    public void resetMaxHealth() {
        this.getParent().resetMaxHealth();
    }
}
