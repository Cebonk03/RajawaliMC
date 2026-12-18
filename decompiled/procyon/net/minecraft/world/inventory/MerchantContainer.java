// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.inventory;

import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.ContainerHelper;
import java.util.Iterator;
import java.util.ArrayList;
import com.universeprojects.util.collection.lists.InternalBackedNonNullList;
import org.bukkit.Location;
import javax.annotation.Nullable;
import org.bukkit.craftbukkit.entity.CraftAbstractVillager;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import org.bukkit.inventory.InventoryHolder;
import net.minecraft.world.entity.player.Player;
import org.bukkit.craftbukkit.entity.CraftHumanEntity;
import org.bukkit.entity.HumanEntity;
import java.util.List;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.Container;

public class MerchantContainer implements Container
{
    private final Merchant merchant;
    private final NonNullList<ItemStack> itemStacks;
    private MerchantOffer activeOffer;
    public int selectionHint;
    private int futureXp;
    public List<HumanEntity> transaction;
    private int maxStack;
    
    @Override
    public List<ItemStack> getContents() {
        return this.itemStacks;
    }
    
    @Override
    public void onOpen(final CraftHumanEntity player) {
        this.transaction.add(player);
    }
    
    @Override
    public void onClose(final CraftHumanEntity player) {
        this.transaction.remove(player);
        this.merchant.setTradingPlayer(null);
    }
    
    @Override
    public List<HumanEntity> getViewers() {
        return this.transaction;
    }
    
    @Override
    public boolean stillValid() {
        return this.merchant.stillValid();
    }
    
    @Override
    public int getMaxStackSize() {
        return this.maxStack;
    }
    
    @Override
    public void setMaxStackSize(final int size) {
        this.maxStack = size;
    }
    
    @Nullable
    @Override
    public InventoryHolder getOwner() {
        final Merchant merchant = this.merchant;
        InventoryHolder inventoryHolder;
        if (merchant instanceof final AbstractVillager abstractVillager) {
            inventoryHolder = (CraftAbstractVillager)abstractVillager.getBukkitEntity();
        }
        else {
            inventoryHolder = null;
        }
        return inventoryHolder;
    }
    
    @Nullable
    @Override
    public Location getLocation() {
        final Merchant merchant = this.merchant;
        Location location;
        if (merchant instanceof final AbstractVillager abstractVillager) {
            location = abstractVillager.getBukkitEntity().getLocation();
        }
        else {
            location = null;
        }
        return location;
    }
    
    public MerchantContainer(final Merchant merchant) {
        this.itemStacks = new InternalBackedNonNullList(3);
        this.transaction = new ArrayList<HumanEntity>();
        this.maxStack = 99;
        this.merchant = merchant;
    }
    
    @Override
    public int getContainerSize() {
        return this.itemStacks.size();
    }
    
    @Override
    public boolean isEmpty() {
        for (final ItemStack itemStack : this.itemStacks) {
            if (!itemStack.isEmpty()) {
                return false;
            }
        }
        return true;
    }
    
    @Override
    public ItemStack getItem(final int index) {
        return this.itemStacks.get(index);
    }
    
    @Override
    public ItemStack removeItem(final int index, final int count) {
        final ItemStack itemStack = this.itemStacks.get(index);
        if (index == 2 && !itemStack.isEmpty()) {
            return ContainerHelper.removeItem(this.itemStacks, index, itemStack.getCount());
        }
        final ItemStack itemStack2 = ContainerHelper.removeItem(this.itemStacks, index, count);
        if (!itemStack2.isEmpty() && this.isPaymentSlot(index)) {
            this.updateSellItem();
        }
        return itemStack2;
    }
    
    private boolean isPaymentSlot(final int slot) {
        return slot == 0 || slot == 1;
    }
    
    @Override
    public ItemStack removeItemNoUpdate(final int index) {
        return ContainerHelper.takeItem(this.itemStacks, index);
    }
    
    @Override
    public void setItem(final int index, final ItemStack stack) {
        this.itemStacks.set(index, stack);
        stack.limitSize(this.getMaxStackSize(stack));
        if (this.isPaymentSlot(index)) {
            this.updateSellItem();
        }
    }
    
    @Override
    public boolean stillValid(final Player player) {
        return this.merchant.getTradingPlayer() == player;
    }
    
    @Override
    public void setChanged() {
        this.updateSellItem();
    }
    
    public void updateSellItem() {
        this.activeOffer = null;
        ItemStack itemStack;
        ItemStack itemStack2;
        if (this.itemStacks.get(0).isEmpty()) {
            itemStack = this.itemStacks.get(1);
            itemStack2 = ItemStack.EMPTY;
        }
        else {
            itemStack = this.itemStacks.get(0);
            itemStack2 = this.itemStacks.get(1);
        }
        if (itemStack.isEmpty()) {
            this.setItem(2, ItemStack.EMPTY);
            this.futureXp = 0;
        }
        else {
            final MerchantOffers offers = this.merchant.getOffers();
            if (!offers.isEmpty()) {
                MerchantOffer recipeFor = offers.getRecipeFor(itemStack, itemStack2, this.selectionHint);
                if (recipeFor == null || recipeFor.isOutOfStock()) {
                    this.activeOffer = recipeFor;
                    recipeFor = offers.getRecipeFor(itemStack2, itemStack, this.selectionHint);
                }
                if (recipeFor != null && !recipeFor.isOutOfStock()) {
                    this.activeOffer = recipeFor;
                    this.setItem(2, recipeFor.assemble());
                    this.futureXp = recipeFor.getXp();
                }
                else {
                    this.setItem(2, ItemStack.EMPTY);
                    this.futureXp = 0;
                }
            }
            this.merchant.notifyTradeUpdated(this.getItem(2));
        }
    }
    
    public MerchantOffer getActiveOffer() {
        return this.activeOffer;
    }
    
    public void setSelectionHint(final int currentRecipeIndex) {
        this.selectionHint = currentRecipeIndex;
        this.updateSellItem();
    }
    
    @Override
    public void clearContent() {
        this.itemStacks.clear();
    }
    
    public int getFutureXp() {
        return this.futureXp;
    }
}
