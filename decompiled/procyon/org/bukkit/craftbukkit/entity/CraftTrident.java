// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import com.google.common.base.Preconditions;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.inventory.ItemStack;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Trident;

public class CraftTrident extends CraftAbstractArrow implements Trident
{
    public CraftTrident(final CraftServer server, final ThrownTrident entity) {
        super(server, entity);
    }
    
    @Override
    public ThrownTrident getHandle() {
        return (ThrownTrident)super.entity;
    }
    
    @Override
    public ItemStack getItem() {
        return CraftItemStack.asBukkitCopy(this.getHandle().pickupItemStack);
    }
    
    @Override
    public void setItem(final ItemStack itemStack) {
        this.getHandle().pickupItemStack = CraftItemStack.asNMSCopy(itemStack);
    }
    
    @Override
    public boolean hasGlint() {
        return this.getHandle().isFoil();
    }
    
    @Override
    public void setGlint(final boolean glint) {
        this.getHandle().setFoil(glint);
    }
    
    @Override
    public int getLoyaltyLevel() {
        return this.getHandle().getLoyalty();
    }
    
    @Override
    public void setLoyaltyLevel(final int loyaltyLevel) {
        Preconditions.checkArgument(loyaltyLevel >= 0 && loyaltyLevel <= 127, (Object)"The loyalty level has to be between 0 and 127");
        this.getHandle().setLoyalty((byte)loyaltyLevel);
    }
    
    @Override
    public boolean hasDealtDamage() {
        return this.getHandle().dealtDamage;
    }
    
    @Override
    public void setHasDealtDamage(final boolean hasDealtDamage) {
        this.getHandle().dealtDamage = hasDealtDamage;
    }
}
