/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import java.util.Arrays;
import java.util.Collection;
import java.util.Set;
import java.util.function.Consumer;
import net.kyori.adventure.key.Key;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Sign;
import org.bukkit.block.sign.Side;
import org.bukkit.entity.AnimalTamer;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Firework;
import org.bukkit.entity.FishHook;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Villager;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MainHand;
import org.bukkit.inventory.Merchant;
import org.bukkit.inventory.PlayerInventory;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public interface HumanEntity
extends LivingEntity,
AnimalTamer,
InventoryHolder {
    @Override
    public EntityEquipment getEquipment();

    @Override
    public String getName();

    @Override
    public PlayerInventory getInventory();

    public Inventory getEnderChest();

    public MainHand getMainHand();

    @Deprecated(forRemoval=true, since="1.21")
    public boolean setWindowProperty(InventoryView.Property var1, int var2);

    public int getEnchantmentSeed();

    public void setEnchantmentSeed(int var1);

    public InventoryView getOpenInventory();

    public @Nullable InventoryView openInventory(Inventory var1);

    @Deprecated(since="1.21.4")
    public @Nullable InventoryView openWorkbench(@Nullable Location var1, boolean var2);

    @Deprecated(since="1.21.4")
    public @Nullable InventoryView openEnchanting(@Nullable Location var1, boolean var2);

    public void openInventory(InventoryView var1);

    @Deprecated(since="1.21.4")
    default public @Nullable InventoryView openMerchant(Villager trader, boolean force) {
        return this.openMerchant((Merchant)trader, force);
    }

    @Deprecated(since="1.21.4")
    public @Nullable InventoryView openMerchant(Merchant var1, boolean var2);

    @Deprecated(since="1.21.4")
    public @Nullable InventoryView openAnvil(@Nullable Location var1, boolean var2);

    @Deprecated(since="1.21.4")
    public @Nullable InventoryView openCartographyTable(@Nullable Location var1, boolean var2);

    @Deprecated(since="1.21.4")
    public @Nullable InventoryView openGrindstone(@Nullable Location var1, boolean var2);

    @Deprecated(since="1.21.4")
    public @Nullable InventoryView openLoom(@Nullable Location var1, boolean var2);

    @Deprecated(since="1.21.4")
    public @Nullable InventoryView openSmithingTable(@Nullable Location var1, boolean var2);

    @Deprecated(since="1.21.4")
    public @Nullable InventoryView openStonecutter(@Nullable Location var1, boolean var2);

    default public void closeInventory() {
        this.closeInventory(InventoryCloseEvent.Reason.PLUGIN);
    }

    public void closeInventory(InventoryCloseEvent.Reason var1);

    @Deprecated(since="1.9")
    public ItemStack getItemInHand();

    @Deprecated(since="1.9")
    public void setItemInHand(@Nullable ItemStack var1);

    public ItemStack getItemOnCursor();

    public void setItemOnCursor(@Nullable ItemStack var1);

    public boolean hasCooldown(Material var1);

    public int getCooldown(Material var1);

    default public void setCooldown(Material material, int ticks) {
        this.setCooldown(ItemStack.of(material), ticks);
    }

    @Override
    public void setHurtDirection(float var1);

    public boolean isDeeplySleeping();

    public boolean hasCooldown(ItemStack var1);

    public int getCooldown(ItemStack var1);

    public void setCooldown(ItemStack var1, int var2);

    public int getCooldown(Key var1);

    public void setCooldown(Key var1, int var2);

    public int getSleepTicks();

    @Deprecated(since="1.21.4")
    default public @Nullable Location getPotentialBedLocation() {
        return this.getPotentialRespawnLocation();
    }

    @Deprecated(since="1.21.5")
    public @Nullable Location getPotentialRespawnLocation();

    public @Nullable FishHook getFishHook();

    public boolean sleep(Location var1, boolean var2);

    public void wakeup(boolean var1);

    public void startRiptideAttack(int var1, float var2, @Nullable ItemStack var3);

    public Location getBedLocation();

    public GameMode getGameMode();

    public void setGameMode(GameMode var1);

    public boolean isBlocking();

    @Override
    @ApiStatus.Obsolete(since="1.20.4")
    public boolean isHandRaised();

    public int getExpToLevel();

    public @Nullable Entity releaseLeftShoulderEntity();

    public @Nullable Entity releaseRightShoulderEntity();

    public float getAttackCooldown();

    default public boolean discoverRecipe(NamespacedKey recipe) {
        return this.discoverRecipes(Arrays.asList(recipe)) != 0;
    }

    public int discoverRecipes(Collection<NamespacedKey> var1);

    default public boolean undiscoverRecipe(NamespacedKey recipe) {
        return this.undiscoverRecipes(Arrays.asList(recipe)) != 0;
    }

    public int undiscoverRecipes(Collection<NamespacedKey> var1);

    public boolean hasDiscoveredRecipe(NamespacedKey var1);

    public Set<NamespacedKey> getDiscoveredRecipes();

    @Deprecated(since="1.12")
    public @Nullable Entity getShoulderEntityLeft();

    @Deprecated(since="1.12")
    public void setShoulderEntityLeft(@Nullable Entity var1);

    @Deprecated(since="1.12")
    public @Nullable Entity getShoulderEntityRight();

    @Deprecated(since="1.12")
    public void setShoulderEntityRight(@Nullable Entity var1);

    @Deprecated
    default public void openSign(Sign sign) {
        this.openSign(sign, Side.FRONT);
    }

    public void openSign(Sign var1, Side var2);

    @ApiStatus.Obsolete(since="1.21.4")
    public boolean dropItem(boolean var1);

    default public @Nullable Item dropItem(int slot) {
        return this.dropItem(slot, Integer.MAX_VALUE);
    }

    default public @Nullable Item dropItem(int slot, int amount) {
        return this.dropItem(slot, amount, false, null);
    }

    public @Nullable Item dropItem(int var1, int var2, boolean var3, @Nullable Consumer<Item> var4);

    default public @Nullable Item dropItem(EquipmentSlot slot) {
        return this.dropItem(slot, Integer.MAX_VALUE);
    }

    default public @Nullable Item dropItem(EquipmentSlot slot, int amount) {
        return this.dropItem(slot, amount, false, null);
    }

    public @Nullable Item dropItem(EquipmentSlot var1, int var2, boolean var3, @Nullable Consumer<Item> var4);

    default public @Nullable Item dropItem(ItemStack itemStack) {
        return this.dropItem(itemStack, false, null);
    }

    public @Nullable Item dropItem(ItemStack var1, boolean var2, @Nullable Consumer<Item> var3);

    public float getExhaustion();

    public void setExhaustion(float var1);

    public float getSaturation();

    public void setSaturation(float var1);

    public int getFoodLevel();

    public void setFoodLevel(int var1);

    public int getSaturatedRegenRate();

    public void setSaturatedRegenRate(int var1);

    public int getUnsaturatedRegenRate();

    public void setUnsaturatedRegenRate(int var1);

    public int getStarvationRate();

    public void setStarvationRate(int var1);

    public @Nullable Location getLastDeathLocation();

    public void setLastDeathLocation(@Nullable Location var1);

    public @Nullable Firework fireworkBoost(ItemStack var1);
}

