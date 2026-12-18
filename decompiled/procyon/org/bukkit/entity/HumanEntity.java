// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.bukkit.inventory.EquipmentSlot;
import java.util.function.Consumer;
import org.bukkit.block.sign.Side;
import org.bukkit.block.Sign;
import java.util.Set;
import java.util.Collection;
import java.util.Arrays;
import org.bukkit.NamespacedKey;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.GameMode;
import net.kyori.adventure.key.Key;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Merchant;
import org.bukkit.Location;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.MainHand;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.EntityEquipment;
import org.jspecify.annotations.NullMarked;
import org.bukkit.inventory.InventoryHolder;

@NullMarked
public interface HumanEntity extends LivingEntity, AnimalTamer, InventoryHolder
{
    EntityEquipment getEquipment();
    
    String getName();
    
    PlayerInventory getInventory();
    
    Inventory getEnderChest();
    
    MainHand getMainHand();
    
    @Deprecated(forRemoval = true, since = "1.21")
    boolean setWindowProperty(final InventoryView.Property p0, final int p1);
    
    int getEnchantmentSeed();
    
    void setEnchantmentSeed(final int p0);
    
    InventoryView getOpenInventory();
    
    InventoryView openInventory(final Inventory p0);
    
    @Deprecated(since = "1.21.4")
    InventoryView openWorkbench(final Location p0, final boolean p1);
    
    @Deprecated(since = "1.21.4")
    InventoryView openEnchanting(final Location p0, final boolean p1);
    
    void openInventory(final InventoryView p0);
    
    @Deprecated(since = "1.21.4")
    default InventoryView openMerchant(final Villager trader, final boolean force) {
        return this.openMerchant((Merchant)trader, force);
    }
    
    @Deprecated(since = "1.21.4")
    InventoryView openMerchant(final Merchant p0, final boolean p1);
    
    @Deprecated(since = "1.21.4")
    InventoryView openAnvil(final Location p0, final boolean p1);
    
    @Deprecated(since = "1.21.4")
    InventoryView openCartographyTable(final Location p0, final boolean p1);
    
    @Deprecated(since = "1.21.4")
    InventoryView openGrindstone(final Location p0, final boolean p1);
    
    @Deprecated(since = "1.21.4")
    InventoryView openLoom(final Location p0, final boolean p1);
    
    @Deprecated(since = "1.21.4")
    InventoryView openSmithingTable(final Location p0, final boolean p1);
    
    @Deprecated(since = "1.21.4")
    InventoryView openStonecutter(final Location p0, final boolean p1);
    
    default void closeInventory() {
        this.closeInventory(InventoryCloseEvent.Reason.PLUGIN);
    }
    
    void closeInventory(final InventoryCloseEvent.Reason p0);
    
    @Deprecated(since = "1.9")
    ItemStack getItemInHand();
    
    @Deprecated(since = "1.9")
    void setItemInHand(final ItemStack p0);
    
    ItemStack getItemOnCursor();
    
    void setItemOnCursor(final ItemStack p0);
    
    boolean hasCooldown(final Material p0);
    
    int getCooldown(final Material p0);
    
    default void setCooldown(final Material material, final int ticks) {
        this.setCooldown(ItemStack.of(material), ticks);
    }
    
    void setHurtDirection(final float p0);
    
    boolean isDeeplySleeping();
    
    boolean hasCooldown(final ItemStack p0);
    
    int getCooldown(final ItemStack p0);
    
    void setCooldown(final ItemStack p0, final int p1);
    
    int getCooldown(final Key p0);
    
    void setCooldown(final Key p0, final int p1);
    
    int getSleepTicks();
    
    @Deprecated(since = "1.21.4")
    default Location getPotentialBedLocation() {
        return this.getPotentialRespawnLocation();
    }
    
    @Deprecated(since = "1.21.5")
    Location getPotentialRespawnLocation();
    
    FishHook getFishHook();
    
    boolean sleep(final Location p0, final boolean p1);
    
    void wakeup(final boolean p0);
    
    void startRiptideAttack(final int p0, final float p1, final ItemStack p2);
    
    Location getBedLocation();
    
    GameMode getGameMode();
    
    void setGameMode(final GameMode p0);
    
    boolean isBlocking();
    
    @ApiStatus.Obsolete(since = "1.20.4")
    boolean isHandRaised();
    
    int getExpToLevel();
    
    Entity releaseLeftShoulderEntity();
    
    Entity releaseRightShoulderEntity();
    
    float getAttackCooldown();
    
    default boolean discoverRecipe(final NamespacedKey recipe) {
        return this.discoverRecipes(Arrays.asList(recipe)) != 0;
    }
    
    int discoverRecipes(final Collection<NamespacedKey> p0);
    
    default boolean undiscoverRecipe(final NamespacedKey recipe) {
        return this.undiscoverRecipes(Arrays.asList(recipe)) != 0;
    }
    
    int undiscoverRecipes(final Collection<NamespacedKey> p0);
    
    boolean hasDiscoveredRecipe(final NamespacedKey p0);
    
    Set<NamespacedKey> getDiscoveredRecipes();
    
    @Deprecated(since = "1.12")
    Entity getShoulderEntityLeft();
    
    @Deprecated(since = "1.12")
    void setShoulderEntityLeft(final Entity p0);
    
    @Deprecated(since = "1.12")
    Entity getShoulderEntityRight();
    
    @Deprecated(since = "1.12")
    void setShoulderEntityRight(final Entity p0);
    
    @Deprecated
    default void openSign(final Sign sign) {
        this.openSign(sign, Side.FRONT);
    }
    
    void openSign(final Sign p0, final Side p1);
    
    @ApiStatus.Obsolete(since = "1.21.4")
    boolean dropItem(final boolean p0);
    
    default Item dropItem(final int slot) {
        return this.dropItem(slot, Integer.MAX_VALUE);
    }
    
    default Item dropItem(final int slot, final int amount) {
        return this.dropItem(slot, amount, false, null);
    }
    
    Item dropItem(final int p0, final int p1, final boolean p2, final Consumer<Item> p3);
    
    default Item dropItem(final EquipmentSlot slot) {
        return this.dropItem(slot, Integer.MAX_VALUE);
    }
    
    default Item dropItem(final EquipmentSlot slot, final int amount) {
        return this.dropItem(slot, amount, false, null);
    }
    
    Item dropItem(final EquipmentSlot p0, final int p1, final boolean p2, final Consumer<Item> p3);
    
    default Item dropItem(final ItemStack itemStack) {
        return this.dropItem(itemStack, false, null);
    }
    
    Item dropItem(final ItemStack p0, final boolean p1, final Consumer<Item> p2);
    
    float getExhaustion();
    
    void setExhaustion(final float p0);
    
    float getSaturation();
    
    void setSaturation(final float p0);
    
    int getFoodLevel();
    
    void setFoodLevel(final int p0);
    
    int getSaturatedRegenRate();
    
    void setSaturatedRegenRate(final int p0);
    
    int getUnsaturatedRegenRate();
    
    void setUnsaturatedRegenRate(final int p0);
    
    int getStarvationRate();
    
    void setStarvationRate(final int p0);
    
    Location getLastDeathLocation();
    
    void setLastDeathLocation(final Location p0);
    
    Firework fireworkBoost(final ItemStack p0);
}
