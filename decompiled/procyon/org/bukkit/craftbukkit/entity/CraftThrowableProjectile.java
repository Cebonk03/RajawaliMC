// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import net.minecraft.world.level.ItemLike;
import org.bukkit.inventory.ItemStack;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.ThrowableProjectile;

public abstract class CraftThrowableProjectile extends CraftProjectile implements ThrowableProjectile
{
    public CraftThrowableProjectile(final CraftServer server, final ThrowableItemProjectile entity) {
        super(server, entity);
    }
    
    @Override
    public ThrowableItemProjectile getHandle() {
        return (ThrowableItemProjectile)super.entity;
    }
    
    @Override
    public ItemStack getItem() {
        if (this.getHandle().getItem().isEmpty()) {
            return CraftItemStack.asBukkitCopy(new net.minecraft.world.item.ItemStack(this.getHandle().getDefaultItem()));
        }
        return CraftItemStack.asBukkitCopy(this.getHandle().getItem());
    }
    
    @Override
    public void setItem(final ItemStack item) {
        this.getHandle().setItem(CraftItemStack.asNMSCopy(item));
    }
}
