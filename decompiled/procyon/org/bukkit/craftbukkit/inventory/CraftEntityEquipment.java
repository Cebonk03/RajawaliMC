// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import net.minecraft.world.entity.Mob;
import org.bukkit.entity.Entity;
import org.apache.commons.lang3.ArrayUtils;
import org.bukkit.craftbukkit.CraftEquipmentSlot;
import com.google.common.base.Preconditions;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.craftbukkit.entity.CraftLivingEntity;
import org.bukkit.inventory.EntityEquipment;

public class CraftEntityEquipment implements EntityEquipment
{
    private final CraftLivingEntity entity;
    
    public CraftEntityEquipment(final CraftLivingEntity entity) {
        this.entity = entity;
    }
    
    @Override
    public void setItem(final EquipmentSlot slot, final ItemStack item) {
        this.setItem(slot, item, false);
    }
    
    @Override
    public void setItem(final EquipmentSlot slot, final ItemStack item, final boolean silent) {
        Preconditions.checkArgument(slot != null, (Object)"slot must not be null");
        final net.minecraft.world.entity.EquipmentSlot nmsSlot = CraftEquipmentSlot.getNMS(slot);
        this.setEquipment(nmsSlot, item, silent);
    }
    
    @Override
    public ItemStack getItem(final EquipmentSlot slot) {
        Preconditions.checkArgument(slot != null, (Object)"slot must not be null");
        final net.minecraft.world.entity.EquipmentSlot nmsSlot = CraftEquipmentSlot.getNMS(slot);
        return this.getEquipment(nmsSlot);
    }
    
    @Override
    public ItemStack getItemInMainHand() {
        return this.getEquipment(net.minecraft.world.entity.EquipmentSlot.MAINHAND);
    }
    
    @Override
    public void setItemInMainHand(final ItemStack item) {
        this.setItemInMainHand(item, false);
    }
    
    @Override
    public void setItemInMainHand(final ItemStack item, final boolean silent) {
        this.setEquipment(net.minecraft.world.entity.EquipmentSlot.MAINHAND, item, silent);
    }
    
    @Override
    public ItemStack getItemInOffHand() {
        return this.getEquipment(net.minecraft.world.entity.EquipmentSlot.OFFHAND);
    }
    
    @Override
    public void setItemInOffHand(final ItemStack item) {
        this.setItemInOffHand(item, false);
    }
    
    @Override
    public void setItemInOffHand(final ItemStack item, final boolean silent) {
        this.setEquipment(net.minecraft.world.entity.EquipmentSlot.OFFHAND, item, silent);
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
    public ItemStack getHelmet() {
        return this.getEquipment(net.minecraft.world.entity.EquipmentSlot.HEAD);
    }
    
    @Override
    public void setHelmet(final ItemStack helmet) {
        this.setHelmet(helmet, false);
    }
    
    @Override
    public void setHelmet(final ItemStack helmet, final boolean silent) {
        this.setEquipment(net.minecraft.world.entity.EquipmentSlot.HEAD, helmet, silent);
    }
    
    @Override
    public ItemStack getChestplate() {
        return this.getEquipment(net.minecraft.world.entity.EquipmentSlot.CHEST);
    }
    
    @Override
    public void setChestplate(final ItemStack chestplate) {
        this.setChestplate(chestplate, false);
    }
    
    @Override
    public void setChestplate(final ItemStack chestplate, final boolean silent) {
        this.setEquipment(net.minecraft.world.entity.EquipmentSlot.CHEST, chestplate, silent);
    }
    
    @Override
    public ItemStack getLeggings() {
        return this.getEquipment(net.minecraft.world.entity.EquipmentSlot.LEGS);
    }
    
    @Override
    public void setLeggings(final ItemStack leggings) {
        this.setLeggings(leggings, false);
    }
    
    @Override
    public void setLeggings(final ItemStack leggings, final boolean silent) {
        this.setEquipment(net.minecraft.world.entity.EquipmentSlot.LEGS, leggings, silent);
    }
    
    @Override
    public ItemStack getBoots() {
        return this.getEquipment(net.minecraft.world.entity.EquipmentSlot.FEET);
    }
    
    @Override
    public void setBoots(final ItemStack boots) {
        this.setBoots(boots, false);
    }
    
    @Override
    public void setBoots(final ItemStack boots, final boolean silent) {
        this.setEquipment(net.minecraft.world.entity.EquipmentSlot.FEET, boots, silent);
    }
    
    @Override
    public ItemStack[] getArmorContents() {
        return new ItemStack[] { this.getEquipment(net.minecraft.world.entity.EquipmentSlot.FEET), this.getEquipment(net.minecraft.world.entity.EquipmentSlot.LEGS), this.getEquipment(net.minecraft.world.entity.EquipmentSlot.CHEST), this.getEquipment(net.minecraft.world.entity.EquipmentSlot.HEAD) };
    }
    
    @Override
    public void setArmorContents(final ItemStack[] items) {
        this.setEquipment(net.minecraft.world.entity.EquipmentSlot.FEET, ArrayUtils.get(items, 0), false);
        this.setEquipment(net.minecraft.world.entity.EquipmentSlot.LEGS, ArrayUtils.get(items, 1), false);
        this.setEquipment(net.minecraft.world.entity.EquipmentSlot.CHEST, ArrayUtils.get(items, 2), false);
        this.setEquipment(net.minecraft.world.entity.EquipmentSlot.HEAD, ArrayUtils.get(items, 3), false);
    }
    
    private ItemStack getEquipment(final net.minecraft.world.entity.EquipmentSlot slot) {
        return CraftItemStack.asBukkitCopy(this.entity.getHandle().getItemBySlot(slot));
    }
    
    private void setEquipment(final net.minecraft.world.entity.EquipmentSlot slot, final ItemStack stack, final boolean silent) {
        this.entity.getHandle().setItemSlot(slot, CraftItemStack.asNMSCopy(stack), silent);
    }
    
    @Override
    public void clear() {
        for (final net.minecraft.world.entity.EquipmentSlot slot : net.minecraft.world.entity.EquipmentSlot.values()) {
            this.setEquipment(slot, null, false);
        }
    }
    
    @Override
    public Entity getHolder() {
        return this.entity;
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
        return this.getDropChance(net.minecraft.world.entity.EquipmentSlot.MAINHAND);
    }
    
    @Override
    public void setItemInMainHandDropChance(final float chance) {
        this.setDropChance(net.minecraft.world.entity.EquipmentSlot.MAINHAND, chance);
    }
    
    @Override
    public float getItemInOffHandDropChance() {
        return this.getDropChance(net.minecraft.world.entity.EquipmentSlot.OFFHAND);
    }
    
    @Override
    public void setItemInOffHandDropChance(final float chance) {
        this.setDropChance(net.minecraft.world.entity.EquipmentSlot.OFFHAND, chance);
    }
    
    @Override
    public float getHelmetDropChance() {
        return this.getDropChance(net.minecraft.world.entity.EquipmentSlot.HEAD);
    }
    
    @Override
    public void setHelmetDropChance(final float chance) {
        this.setDropChance(net.minecraft.world.entity.EquipmentSlot.HEAD, chance);
    }
    
    @Override
    public float getChestplateDropChance() {
        return this.getDropChance(net.minecraft.world.entity.EquipmentSlot.CHEST);
    }
    
    @Override
    public void setChestplateDropChance(final float chance) {
        this.setDropChance(net.minecraft.world.entity.EquipmentSlot.CHEST, chance);
    }
    
    @Override
    public float getLeggingsDropChance() {
        return this.getDropChance(net.minecraft.world.entity.EquipmentSlot.LEGS);
    }
    
    @Override
    public void setLeggingsDropChance(final float chance) {
        this.setDropChance(net.minecraft.world.entity.EquipmentSlot.LEGS, chance);
    }
    
    @Override
    public float getBootsDropChance() {
        return this.getDropChance(net.minecraft.world.entity.EquipmentSlot.FEET);
    }
    
    @Override
    public void setBootsDropChance(final float chance) {
        this.setDropChance(net.minecraft.world.entity.EquipmentSlot.FEET, chance);
    }
    
    @Override
    public float getDropChance(final EquipmentSlot slot) {
        return this.getDropChance(CraftEquipmentSlot.getNMS(slot));
    }
    
    @Override
    public void setDropChance(final EquipmentSlot slot, final float chance) {
        this.setDropChance(CraftEquipmentSlot.getNMS(slot), chance);
    }
    
    private void setDropChance(final net.minecraft.world.entity.EquipmentSlot slot, final float chance) {
        Preconditions.checkArgument(this.entity.getHandle() instanceof Mob, (Object)"Cannot set drop chance for non-Mob entity");
        ((Mob)this.entity.getHandle()).setDropChance(slot, chance);
    }
    
    private float getDropChance(final net.minecraft.world.entity.EquipmentSlot slot) {
        if (!(this.entity.getHandle() instanceof Mob)) {
            return 1.0f;
        }
        return ((Mob)this.entity.getHandle()).getDropChances().byEquipment(slot);
    }
}
