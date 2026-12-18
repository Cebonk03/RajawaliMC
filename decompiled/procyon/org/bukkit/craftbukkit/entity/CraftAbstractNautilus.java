// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import org.bukkit.inventory.Inventory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.Container;
import org.bukkit.craftbukkit.CraftInventoryArmoredSaddledMount;
import net.minecraft.world.entity.EquipmentSlot;
import org.bukkit.inventory.ArmoredSaddledMountInventory;
import net.minecraft.world.entity.TamableAnimal;
import org.bukkit.craftbukkit.CraftServer;
import org.jspecify.annotations.NullMarked;
import org.bukkit.entity.AbstractNautilus;

@NullMarked
public class CraftAbstractNautilus extends CraftTameableAnimal implements AbstractNautilus
{
    public CraftAbstractNautilus(final CraftServer server, final net.minecraft.world.entity.animal.nautilus.AbstractNautilus entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.animal.nautilus.AbstractNautilus getHandle() {
        return (net.minecraft.world.entity.animal.nautilus.AbstractNautilus)super.entity;
    }
    
    @Override
    public ArmoredSaddledMountInventory getInventory() {
        return new CraftInventoryArmoredSaddledMount(this.getHandle().inventory, this.getHandle().createEquipmentSlotContainer(EquipmentSlot.BODY), this.getHandle().createEquipmentSlotContainer(EquipmentSlot.SADDLE));
    }
}
