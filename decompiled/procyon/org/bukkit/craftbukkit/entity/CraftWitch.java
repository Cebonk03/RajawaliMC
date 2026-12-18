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
import com.google.common.base.Preconditions;
import org.bukkit.Material;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.inventory.ItemStack;
import net.minecraft.world.entity.raid.Raider;
import org.bukkit.craftbukkit.CraftServer;
import com.destroystokyo.paper.entity.CraftRangedEntity;
import org.bukkit.entity.Witch;

public class CraftWitch extends CraftRaider implements Witch, CraftRangedEntity<net.minecraft.world.entity.monster.Witch>
{
    public CraftWitch(final CraftServer server, final net.minecraft.world.entity.monster.Witch entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.monster.Witch getHandle() {
        return (net.minecraft.world.entity.monster.Witch)super.entity;
    }
    
    @Override
    public boolean isDrinkingPotion() {
        return this.getHandle().isDrinkingPotion();
    }
    
    @Override
    public int getPotionUseTimeLeft() {
        return this.getHandle().usingTime;
    }
    
    @Override
    public void setPotionUseTimeLeft(final int ticks) {
        this.getHandle().usingTime = ticks;
    }
    
    @Override
    public ItemStack getDrinkingPotion() {
        return CraftItemStack.asCraftMirror(this.getHandle().getMainHandItem());
    }
    
    @Override
    public void setDrinkingPotion(final ItemStack potion) {
        Preconditions.checkArgument(potion == null || potion.getType().isEmpty() || potion.getType() == Material.POTION, (Object)"must be potion, air, or null");
        this.getHandle().setDrinkingPotion(CraftItemStack.asNMSCopy(potion));
    }
}
