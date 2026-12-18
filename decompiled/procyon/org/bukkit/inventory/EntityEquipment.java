// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory;

import org.bukkit.entity.Entity;
import org.bukkit.UndefinedNullability;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;

public interface EntityEquipment
{
    void setItem(@NotNull final EquipmentSlot p0, @Nullable final ItemStack p1);
    
    void setItem(@NotNull final EquipmentSlot p0, @Nullable final ItemStack p1, final boolean p2);
    
    @NotNull
    ItemStack getItem(@NotNull final EquipmentSlot p0);
    
    @NotNull
    ItemStack getItemInMainHand();
    
    void setItemInMainHand(@Nullable final ItemStack p0);
    
    void setItemInMainHand(@Nullable final ItemStack p0, final boolean p1);
    
    @NotNull
    ItemStack getItemInOffHand();
    
    void setItemInOffHand(@Nullable final ItemStack p0);
    
    void setItemInOffHand(@Nullable final ItemStack p0, final boolean p1);
    
    @Deprecated(since = "1.9")
    @NotNull
    ItemStack getItemInHand();
    
    @Deprecated(since = "1.9")
    void setItemInHand(@Nullable final ItemStack p0);
    
    @UndefinedNullability("not null for entities, nullable for players")
    ItemStack getHelmet();
    
    void setHelmet(@Nullable final ItemStack p0);
    
    void setHelmet(@Nullable final ItemStack p0, final boolean p1);
    
    @UndefinedNullability("not null for entities, nullable for players")
    ItemStack getChestplate();
    
    void setChestplate(@Nullable final ItemStack p0);
    
    void setChestplate(@Nullable final ItemStack p0, final boolean p1);
    
    @UndefinedNullability("not null for entities, nullable for players")
    ItemStack getLeggings();
    
    void setLeggings(@Nullable final ItemStack p0);
    
    void setLeggings(@Nullable final ItemStack p0, final boolean p1);
    
    @UndefinedNullability("not null for entities, nullable for players")
    ItemStack getBoots();
    
    void setBoots(@Nullable final ItemStack p0);
    
    void setBoots(@Nullable final ItemStack p0, final boolean p1);
    
    @UndefinedNullability("not null elements for entities, nullable elements for players")
    ItemStack[] getArmorContents();
    
    void setArmorContents(@NotNull final ItemStack[] p0);
    
    void clear();
    
    @Deprecated(since = "1.9")
    float getItemInHandDropChance();
    
    @Deprecated(since = "1.9")
    void setItemInHandDropChance(final float p0);
    
    float getItemInMainHandDropChance();
    
    void setItemInMainHandDropChance(final float p0);
    
    float getItemInOffHandDropChance();
    
    void setItemInOffHandDropChance(final float p0);
    
    float getHelmetDropChance();
    
    void setHelmetDropChance(final float p0);
    
    float getChestplateDropChance();
    
    void setChestplateDropChance(final float p0);
    
    float getLeggingsDropChance();
    
    void setLeggingsDropChance(final float p0);
    
    float getBootsDropChance();
    
    void setBootsDropChance(final float p0);
    
    @NotNull
    Entity getHolder();
    
    float getDropChance(@NotNull final EquipmentSlot p0);
    
    void setDropChance(@NotNull final EquipmentSlot p0, final float p1);
}
