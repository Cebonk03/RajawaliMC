// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import org.bukkit.entity.Entity;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.entity.HumanEntity;
import net.minecraft.network.protocol.game.ClientboundSetHeldSlotPacket;
import org.bukkit.craftbukkit.CraftEquipmentSlot;
import com.google.common.base.Preconditions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSetPlayerInventoryPacket;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import java.util.List;
import org.bukkit.inventory.ItemStack;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.PlayerInventory;

public class CraftInventoryPlayer extends CraftInventory implements PlayerInventory, EntityEquipment
{
    public CraftInventoryPlayer(final net.minecraft.world.entity.player.Inventory inventory) {
        super(inventory);
    }
    
    @Override
    public net.minecraft.world.entity.player.Inventory getInventory() {
        return (net.minecraft.world.entity.player.Inventory)super.inventory;
    }
    
    @Override
    public ItemStack[] getStorageContents() {
        return this.asCraftMirror(this.getInventory().getNonEquipmentItems());
    }
    
    @Override
    public ItemStack getItemInMainHand() {
        return CraftItemStack.asCraftMirror(this.getInventory().getSelectedItem());
    }
    
    @Override
    public void setItemInMainHand(final ItemStack item) {
        this.setItem(this.getHeldItemSlot(), item);
    }
    
    @Override
    public void setItemInMainHand(final ItemStack item, final boolean silent) {
        this.setItemInMainHand(item);
    }
    
    @Override
    public ItemStack getItemInOffHand() {
        return CraftItemStack.asCraftMirror(this.getInventory().equipment.get(EquipmentSlot.OFFHAND));
    }
    
    @Override
    public void setItemInOffHand(final ItemStack item) {
        this.getInventory().equipment.set(EquipmentSlot.OFFHAND, CraftItemStack.asNMSCopy(item));
    }
    
    @Override
    public void setItemInOffHand(final ItemStack item, final boolean silent) {
        this.setItemInOffHand(item);
    }
    
    @Override
    public ItemStack getItemInHand() {
        return this.getItemInMainHand();
    }
    
    @Override
    public void setItemInHand(final ItemStack stack) {
        this.setItemInMainHand(stack);
    }
    
    @Override
    public void setItem(int index, final ItemStack item) {
        if (index < 0 || index > 42) {
            throw new ArrayIndexOutOfBoundsException("Index must be between 0 and 42");
        }
        super.setItem(index, item);
        if (this.getHolder() == null) {
            return;
        }
        final ServerPlayer player = ((CraftPlayer)this.getHolder()).getHandle();
        if (player.connection == null) {
            return;
        }
        if (index > 40) {
            player.connection.send(new ClientboundSetPlayerInventoryPacket(index, CraftItemStack.asNMSCopy(item)));
            return;
        }
        if (index < net.minecraft.world.entity.player.Inventory.getSelectionSize()) {
            index += 36;
        }
        else if (index > 39) {
            index += 5;
        }
        else if (index > 35) {
            index = 8 - (index - 36);
        }
        player.connection.send(new ClientboundContainerSetSlotPacket(player.inventoryMenu.containerId, player.inventoryMenu.incrementStateId(), index, CraftItemStack.asNMSCopy(item)));
    }
    
    @Override
    public void setItem(final org.bukkit.inventory.EquipmentSlot slot, final ItemStack item) {
        Preconditions.checkArgument(slot != null, (Object)"slot must not be null");
        switch (slot) {
            case HAND: {
                this.setItemInMainHand(item);
                break;
            }
            case OFF_HAND:
            case FEET:
            case LEGS:
            case CHEST:
            case HEAD:
            case BODY:
            case SADDLE: {
                this.getInventory().equipment.set(CraftEquipmentSlot.getNMS(slot), CraftItemStack.asNMSCopy(item));
                break;
            }
        }
    }
    
    @Override
    public void setItem(final org.bukkit.inventory.EquipmentSlot slot, final ItemStack item, final boolean silent) {
        this.setItem(slot, item);
    }
    
    @Override
    public ItemStack getItem(final org.bukkit.inventory.EquipmentSlot slot) {
        Preconditions.checkArgument(slot != null, (Object)"slot must not be null");
        return switch (slot) {
            default -> throw new MatchException(null, null);
            case HAND -> this.getItemInMainHand();
            case OFF_HAND,  FEET,  LEGS,  CHEST,  HEAD,  
                 BODY,  SADDLE -> CraftItemStack.asCraftMirror(this.getInventory().equipment.get(CraftEquipmentSlot.getNMS(slot)));
        };
    }
    
    @Override
    public int getHeldItemSlot() {
        return this.getInventory().getSelectedSlot();
    }
    
    @Override
    public void setHeldItemSlot(final int slot) {
        Preconditions.checkArgument(slot >= 0 && slot < net.minecraft.world.entity.player.Inventory.getSelectionSize(), "Slot (%s) is not between 0 and %s inclusive", slot, net.minecraft.world.entity.player.Inventory.getSelectionSize() - 1);
        this.getInventory().setSelectedSlot(slot);
        ((CraftPlayer)this.getHolder()).getHandle().connection.send(new ClientboundSetHeldSlotPacket(slot));
    }
    
    @Override
    public ItemStack getHelmet() {
        return this.getItem(org.bukkit.inventory.EquipmentSlot.HEAD);
    }
    
    @Override
    public ItemStack getChestplate() {
        return this.getItem(org.bukkit.inventory.EquipmentSlot.CHEST);
    }
    
    @Override
    public ItemStack getLeggings() {
        return this.getItem(org.bukkit.inventory.EquipmentSlot.LEGS);
    }
    
    @Override
    public ItemStack getBoots() {
        return this.getItem(org.bukkit.inventory.EquipmentSlot.FEET);
    }
    
    @Override
    public void setHelmet(final ItemStack helmet) {
        this.setItem(org.bukkit.inventory.EquipmentSlot.HEAD, helmet);
    }
    
    @Override
    public void setHelmet(final ItemStack helmet, final boolean silent) {
        this.setHelmet(helmet);
    }
    
    @Override
    public void setChestplate(final ItemStack chestplate) {
        this.setItem(org.bukkit.inventory.EquipmentSlot.CHEST, chestplate);
    }
    
    @Override
    public void setChestplate(final ItemStack chestplate, final boolean silent) {
        this.setChestplate(chestplate);
    }
    
    @Override
    public void setLeggings(final ItemStack leggings) {
        this.setItem(org.bukkit.inventory.EquipmentSlot.LEGS, leggings);
    }
    
    @Override
    public void setLeggings(final ItemStack leggings, final boolean silent) {
        this.setLeggings(leggings);
    }
    
    @Override
    public void setBoots(final ItemStack boots) {
        this.setItem(org.bukkit.inventory.EquipmentSlot.FEET, boots);
    }
    
    @Override
    public void setBoots(final ItemStack boots, final boolean silent) {
        this.setBoots(boots);
    }
    
    @Override
    public ItemStack[] getArmorContents() {
        return this.asCraftMirror(this.getInventory().getArmorContents());
    }
    
    private void setSlots(ItemStack[] items, final int baseSlot, final int length) {
        if (items == null) {
            items = new ItemStack[length];
        }
        Preconditions.checkArgument(items.length <= length, "items.length must be <= %s", length);
        for (int i = 0; i < length; ++i) {
            if (i >= items.length) {
                this.setItem(baseSlot + i, null);
            }
            else {
                this.setItem(baseSlot + i, items[i]);
            }
        }
    }
    
    @Override
    public void setStorageContents(final ItemStack[] items) throws IllegalArgumentException {
        this.setSlots(items, 0, this.getInventory().getNonEquipmentItems().size());
    }
    
    @Override
    public void setArmorContents(final ItemStack[] items) {
        this.setSlots(items, this.getInventory().getNonEquipmentItems().size(), this.getInventory().getArmorContents().size());
    }
    
    @Override
    public ItemStack[] getExtraContents() {
        return this.asCraftMirror(this.getInventory().getExtraContent());
    }
    
    @Override
    public void setExtraContents(final ItemStack[] items) {
        this.setSlots(items, this.getInventory().getNonEquipmentItems().size() + this.getInventory().getArmorContents().size(), 3);
    }
    
    @Override
    public HumanEntity getHolder() {
        return (HumanEntity)super.inventory.getOwner();
    }
    
    @Override
    public float getItemInHandDropChance() {
        return this.getItemInMainHandDropChance();
    }
    
    @Override
    public void setItemInHandDropChance(final float chance) {
        this.setItemInMainHandDropChance(chance);
    }
    
    @Override
    public float getItemInMainHandDropChance() {
        return 1.0f;
    }
    
    @Override
    public void setItemInMainHandDropChance(final float chance) {
        throw new UnsupportedOperationException("Cannot set drop chance for PlayerInventory");
    }
    
    @Override
    public float getItemInOffHandDropChance() {
        return 1.0f;
    }
    
    @Override
    public void setItemInOffHandDropChance(final float chance) {
        throw new UnsupportedOperationException("Cannot set drop chance for PlayerInventory");
    }
    
    @Override
    public float getHelmetDropChance() {
        return 1.0f;
    }
    
    @Override
    public void setHelmetDropChance(final float chance) {
        throw new UnsupportedOperationException("Cannot set drop chance for PlayerInventory");
    }
    
    @Override
    public float getChestplateDropChance() {
        return 1.0f;
    }
    
    @Override
    public void setChestplateDropChance(final float chance) {
        throw new UnsupportedOperationException("Cannot set drop chance for PlayerInventory");
    }
    
    @Override
    public float getLeggingsDropChance() {
        return 1.0f;
    }
    
    @Override
    public void setLeggingsDropChance(final float chance) {
        throw new UnsupportedOperationException("Cannot set drop chance for PlayerInventory");
    }
    
    @Override
    public float getBootsDropChance() {
        return 1.0f;
    }
    
    @Override
    public void setBootsDropChance(final float chance) {
        throw new UnsupportedOperationException("Cannot set drop chance for PlayerInventory");
    }
    
    @Override
    public float getDropChance(final org.bukkit.inventory.EquipmentSlot slot) {
        return 1.0f;
    }
    
    @Override
    public void setDropChance(final org.bukkit.inventory.EquipmentSlot slot, final float chance) {
        throw new UnsupportedOperationException("Cannot set drop chance for PlayerInventory");
    }
}
