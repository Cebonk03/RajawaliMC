// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.Container;
import org.bukkit.craftbukkit.inventory.CraftInventory;
import org.bukkit.inventory.Inventory;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.AgeableMob;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.entity.AbstractVillager;
import org.bukkit.craftbukkit.inventory.CraftMerchant;

public abstract class CraftAbstractVillager extends CraftAgeable implements CraftMerchant, AbstractVillager, InventoryHolder
{
    public CraftAbstractVillager(final CraftServer server, final net.minecraft.world.entity.npc.villager.AbstractVillager entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.npc.villager.AbstractVillager getHandle() {
        return (Villager)super.entity;
    }
    
    @Override
    public net.minecraft.world.item.trading.Merchant getMerchant() {
        return this.getHandle();
    }
    
    @Override
    public Inventory getInventory() {
        return new CraftInventory(this.getHandle().getInventory());
    }
    
    @Override
    public void resetOffers() {
        this.getHandle().resetOffers();
    }
}
