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
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.AbstractHorseInventory;
import net.minecraft.world.Container;
import org.bukkit.craftbukkit.inventory.CraftInventoryHorse;
import net.minecraft.world.entity.EquipmentSlot;
import org.bukkit.inventory.HorseInventory;
import net.minecraft.world.entity.animal.equine.Markings;
import net.minecraft.world.entity.animal.equine.Variant;
import com.google.common.base.Preconditions;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Horse;

public class CraftHorse extends CraftAbstractHorse implements Horse
{
    public CraftHorse(final CraftServer server, final net.minecraft.world.entity.animal.equine.Horse entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.animal.equine.Horse getHandle() {
        return (net.minecraft.world.entity.animal.equine.Horse)super.entity;
    }
    
    @Override
    public Variant getVariant() {
        return Variant.HORSE;
    }
    
    @Override
    public Color getColor() {
        return Color.values()[this.getHandle().getVariant().getId()];
    }
    
    @Override
    public void setColor(final Color color) {
        Preconditions.checkArgument(color != null, (Object)"Color cannot be null");
        this.getHandle().setVariantAndMarkings(net.minecraft.world.entity.animal.equine.Variant.byId(color.ordinal()), this.getHandle().getMarkings());
    }
    
    @Override
    public Style getStyle() {
        return Style.values()[this.getHandle().getMarkings().getId()];
    }
    
    @Override
    public void setStyle(final Style style) {
        Preconditions.checkArgument(style != null, (Object)"Style cannot be null");
        this.getHandle().setVariantAndMarkings(this.getHandle().getVariant(), Markings.byId(style.ordinal()));
    }
    
    @Override
    public boolean isCarryingChest() {
        return false;
    }
    
    @Override
    public void setCarryingChest(final boolean chest) {
        throw new UnsupportedOperationException("Not supported.");
    }
    
    @Override
    public HorseInventory getInventory() {
        return new CraftInventoryHorse(this.getHandle().inventory, this.getHandle().createEquipmentSlotContainer(EquipmentSlot.BODY), this.getHandle().createEquipmentSlotContainer(EquipmentSlot.SADDLE));
    }
}
