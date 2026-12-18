// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.animal.equine.AbstractChestedHorse;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.ChestedHorse;

public abstract class CraftChestedHorse extends CraftAbstractHorse implements ChestedHorse
{
    public CraftChestedHorse(final CraftServer server, final AbstractChestedHorse entity) {
        super(server, entity);
    }
    
    @Override
    public AbstractChestedHorse getHandle() {
        return (AbstractChestedHorse)super.entity;
    }
    
    @Override
    public boolean isCarryingChest() {
        return this.getHandle().hasChest();
    }
    
    @Override
    public void setCarryingChest(final boolean chest) {
        if (chest == this.isCarryingChest()) {
            return;
        }
        this.getHandle().setChest(chest);
        this.getHandle().createInventory();
    }
}
