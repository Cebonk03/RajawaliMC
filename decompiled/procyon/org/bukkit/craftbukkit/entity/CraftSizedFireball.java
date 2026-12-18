// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.projectile.hurtingprojectile.Fireball;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.SizedFireball;

public class CraftSizedFireball extends CraftFireball implements SizedFireball
{
    public CraftSizedFireball(final CraftServer server, final net.minecraft.world.entity.projectile.hurtingprojectile.Fireball entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.projectile.hurtingprojectile.Fireball getHandle() {
        return (net.minecraft.world.entity.projectile.hurtingprojectile.Fireball)super.entity;
    }
    
    @Override
    public ItemStack getDisplayItem() {
        if (this.getHandle().getItem().isEmpty()) {
            return new ItemStack(Material.FIRE_CHARGE);
        }
        return CraftItemStack.asBukkitCopy(this.getHandle().getItem());
    }
    
    @Override
    public void setDisplayItem(final ItemStack item) {
        this.getHandle().setItem(CraftItemStack.asNMSCopy(item));
    }
}
