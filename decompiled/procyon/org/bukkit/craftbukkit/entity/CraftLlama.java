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
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.AbstractHorseInventory;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Horse;
import net.minecraft.world.Container;
import org.bukkit.craftbukkit.inventory.CraftInventoryLlama;
import net.minecraft.world.entity.EquipmentSlot;
import org.bukkit.inventory.LlamaInventory;
import com.google.common.base.Preconditions;
import net.minecraft.world.entity.animal.equine.AbstractChestedHorse;
import org.bukkit.craftbukkit.CraftServer;
import com.destroystokyo.paper.entity.CraftRangedEntity;
import org.bukkit.entity.Llama;

public class CraftLlama extends CraftChestedHorse implements Llama, CraftRangedEntity<net.minecraft.world.entity.animal.equine.Llama>
{
    public CraftLlama(final CraftServer server, final net.minecraft.world.entity.animal.equine.Llama entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.animal.equine.Llama getHandle() {
        return (net.minecraft.world.entity.animal.equine.Llama)super.entity;
    }
    
    @Override
    public Color getColor() {
        return Color.values()[this.getHandle().getVariant().ordinal()];
    }
    
    @Override
    public void setColor(final Color color) {
        Preconditions.checkArgument(color != null, (Object)"color");
        this.getHandle().setVariant(net.minecraft.world.entity.animal.equine.Llama.Variant.byId(color.ordinal()));
    }
    
    @Override
    public LlamaInventory getInventory() {
        return new CraftInventoryLlama(this.getHandle().inventory, this.getHandle().createEquipmentSlotContainer(EquipmentSlot.BODY), this.getHandle().createEquipmentSlotContainer(EquipmentSlot.SADDLE));
    }
    
    @Override
    public int getStrength() {
        return this.getHandle().getStrength();
    }
    
    @Override
    public void setStrength(final int strength) {
        Preconditions.checkArgument(1 <= strength && strength <= 5, (Object)"strength must be [1,5]");
        if (strength == this.getStrength()) {
            return;
        }
        this.getHandle().setStrength(strength);
        this.getHandle().createInventory();
    }
    
    @Override
    public Horse.Variant getVariant() {
        return Horse.Variant.LLAMA;
    }
    
    @Override
    public boolean inCaravan() {
        return this.getHandle().inCaravan();
    }
    
    @Override
    public void joinCaravan(@NotNull final Llama llama) {
        this.getHandle().joinCaravan(((CraftLlama)llama).getHandle());
    }
    
    @Override
    public void leaveCaravan() {
        this.getHandle().leaveCaravan();
    }
    
    @Override
    public boolean hasCaravanTail() {
        return this.getHandle().hasCaravanTail();
    }
    
    @Override
    public Llama getCaravanHead() {
        return (this.getHandle().getCaravanHead() == null) ? null : ((Llama)this.getHandle().getCaravanHead().getBukkitEntity());
    }
    
    @Override
    public Llama getCaravanTail() {
        return (this.getHandle().caravanTail == null) ? null : ((Llama)this.getHandle().caravanTail.getBukkitEntity());
    }
}
