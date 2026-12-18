// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import org.bukkit.inventory.ItemType;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.Material;
import com.google.common.base.Preconditions;
import org.bukkit.inventory.ItemStack;
import net.minecraft.world.entity.projectile.throwableitemprojectile.AbstractThrownPotion;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownLingeringPotion;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.LingeringPotion;

public class CraftThrownLingeringPotion extends CraftThrownPotion implements LingeringPotion
{
    public CraftThrownLingeringPotion(final CraftServer server, final ThrownLingeringPotion entity) {
        super(server, entity);
    }
    
    @Override
    public ThrownLingeringPotion getHandle() {
        return (ThrownLingeringPotion)super.entity;
    }
    
    @Override
    public void setItem(final ItemStack item) {
        Preconditions.checkArgument(item != null, (Object)"ItemStack cannot be null");
        final PotionMeta meta = (item.getType() == Material.LINGERING_POTION) ? null : this.getPotionMeta();
        this.getHandle().setItem(CraftItemStack.asNMSCopy(item));
        if (meta != null) {
            this.setPotionMeta(meta);
        }
    }
    
    @Override
    public PotionMeta getPotionMeta() {
        return (PotionMeta)CraftItemStack.getItemMeta(this.getHandle().getItem(), ItemType.LINGERING_POTION);
    }
}
