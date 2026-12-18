// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.Container;
import org.bukkit.craftbukkit.inventory.CraftInventory;
import org.bukkit.inventory.Inventory;
import net.minecraft.world.entity.monster.illager.AbstractIllager;
import org.bukkit.craftbukkit.CraftServer;
import com.destroystokyo.paper.entity.CraftRangedEntity;
import org.bukkit.entity.Pillager;

public class CraftPillager extends CraftIllager implements Pillager, CraftRangedEntity<net.minecraft.world.entity.monster.illager.Pillager>
{
    public CraftPillager(final CraftServer server, final net.minecraft.world.entity.monster.illager.Pillager entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.monster.illager.Pillager getHandle() {
        return (net.minecraft.world.entity.monster.illager.Pillager)super.entity;
    }
    
    @Override
    public Inventory getInventory() {
        return new CraftInventory(this.getHandle().inventory);
    }
}
