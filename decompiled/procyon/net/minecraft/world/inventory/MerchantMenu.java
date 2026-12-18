// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.inventory;

import org.bukkit.inventory.InventoryView;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.Container;
import net.minecraft.world.entity.npc.ClientSideMerchant;
import org.bukkit.inventory.MerchantInventory;
import org.bukkit.entity.HumanEntity;
import org.bukkit.craftbukkit.inventory.CraftInventoryMerchant;
import net.minecraft.world.entity.player.Inventory;
import javax.annotation.Nullable;
import org.bukkit.craftbukkit.inventory.view.CraftMerchantView;
import net.minecraft.world.item.trading.Merchant;

public class MerchantMenu extends AbstractContainerMenu
{
    protected static final int PAYMENT1_SLOT = 0;
    protected static final int PAYMENT2_SLOT = 1;
    protected static final int RESULT_SLOT = 2;
    private static final int INV_SLOT_START = 3;
    private static final int INV_SLOT_END = 30;
    private static final int USE_ROW_SLOT_START = 30;
    private static final int USE_ROW_SLOT_END = 39;
    private static final int SELLSLOT1_X = 136;
    private static final int SELLSLOT2_X = 162;
    private static final int BUYSLOT_X = 220;
    private static final int ROW_Y = 37;
    private final Merchant trader;
    private final MerchantContainer tradeContainer;
    private int merchantLevel;
    private boolean showProgressBar;
    private boolean canRestock;
    @Nullable
    private CraftMerchantView view;
    private final Inventory inventory;
    
    @Override
    public CraftMerchantView getBukkitView() {
        if (this.view == null) {
            this.view = new CraftMerchantView(this.inventory.player.getBukkitEntity(), new CraftInventoryMerchant(this.trader, this.tradeContainer), this, this.trader);
        }
        return this.view;
    }
    
    public MerchantMenu(final int containerId, final Inventory playerInventory) {
        this(containerId, playerInventory, new ClientSideMerchant(playerInventory.player));
    }
    
    public MerchantMenu(final int containerId, final Inventory playerInventory, final Merchant trader) {
        super(MenuType.MERCHANT, containerId);
        this.view = null;
        this.trader = trader;
        this.tradeContainer = new MerchantContainer(trader);
        this.addSlot(new Slot(this.tradeContainer, 0, 136, 37));
        this.addSlot(new Slot(this.tradeContainer, 1, 162, 37));
        this.addSlot(new MerchantResultSlot(playerInventory.player, trader, this.tradeContainer, 2, 220, 37));
        this.addStandardInventorySlots(this.inventory = playerInventory, 108, 84);
    }
    
    public void setShowProgressBar(final boolean showProgressBar) {
        this.showProgressBar = showProgressBar;
    }
    
    @Override
    public void slotsChanged(final Container inventory) {
        this.tradeContainer.updateSellItem();
        super.slotsChanged(inventory);
    }
    
    public void setSelectionHint(final int currentRecipeIndex) {
        this.tradeContainer.setSelectionHint(currentRecipeIndex);
    }
    
    @Override
    public boolean stillValid(final Player player) {
        return !super.checkReachable || this.trader.stillValid(player);
    }
    
    public int getTraderXp() {
        return this.trader.getVillagerXp();
    }
    
    public int getFutureTraderXp() {
        return this.tradeContainer.getFutureXp();
    }
    
    public void setXp(final int xp) {
        this.trader.overrideXp(xp);
    }
    
    public int getTraderLevel() {
        return this.merchantLevel;
    }
    
    public void setMerchantLevel(final int level) {
        this.merchantLevel = level;
    }
    
    public void setCanRestock(final boolean canRestock) {
        this.canRestock = canRestock;
    }
    
    public boolean canRestock() {
        return this.canRestock;
    }
    
    @Override
    public boolean canTakeItemForPickAll(final ItemStack stack, final Slot slot) {
        return false;
    }
    
    @Override
    public ItemStack quickMoveStack(final Player player, final int slotIndex) {
        ItemStack itemStack = ItemStack.EMPTY;
        final Slot slot = super.slots.get(slotIndex);
        if (slot != null && slot.hasItem()) {
            final ItemStack item = slot.getItem();
            itemStack = item.copy();
            if (slotIndex == 2) {
                if (!this.moveItemStackTo(item, 3, 39, true, true)) {
                    return ItemStack.EMPTY;
                }
            }
            else if (slotIndex != 0 && slotIndex != 1) {
                if (slotIndex >= 3 && slotIndex < 30) {
                    if (!this.moveItemStackTo(item, 30, 39, false)) {
                        return ItemStack.EMPTY;
                    }
                }
                else if (slotIndex >= 30 && slotIndex < 39 && !this.moveItemStackTo(item, 3, 30, false)) {
                    return ItemStack.EMPTY;
                }
            }
            else if (!this.moveItemStackTo(item, 3, 39, false)) {
                return ItemStack.EMPTY;
            }
            if (slotIndex != 2) {
                if (item.isEmpty()) {
                    slot.setByPlayer(ItemStack.EMPTY);
                }
                else {
                    slot.setChanged();
                }
                if (item.getCount() == itemStack.getCount()) {
                    return ItemStack.EMPTY;
                }
                slot.onTake(player, item);
            }
            if (slotIndex == 2) {
                slot.onTake(player, item);
                if (item.isEmpty()) {
                    slot.set(ItemStack.EMPTY);
                    return ItemStack.EMPTY;
                }
                this.moveItemStackTo(item, 3, 39, true, false);
                slot.onQuickCraft(item, itemStack);
                this.playTradeSound();
                slot.set(ItemStack.EMPTY);
            }
        }
        return itemStack;
    }
    
    private void playTradeSound() {
        if (this.trader instanceof final Entity entity) {
            entity.level().playLocalSound(entity.getX(), entity.getY(), entity.getZ(), this.trader.getNotifyTradeSound(), SoundSource.NEUTRAL, 1.0f, 1.0f, false);
        }
    }
    
    @Override
    public void removed(final Player player) {
        super.removed(player);
        this.trader.setTradingPlayer(null);
        if (!player.isAlive() || (player instanceof ServerPlayer && ((ServerPlayer)player).hasDisconnected())) {
            ItemStack itemStack = this.tradeContainer.removeItemNoUpdate(0);
            if (!itemStack.isEmpty()) {
                player.drop(itemStack, false);
            }
            itemStack = this.tradeContainer.removeItemNoUpdate(1);
            if (!itemStack.isEmpty()) {
                player.drop(itemStack, false);
            }
        }
        else if (player instanceof ServerPlayer) {
            player.getInventory().placeItemBackInInventory(this.tradeContainer.removeItemNoUpdate(0));
            player.getInventory().placeItemBackInInventory(this.tradeContainer.removeItemNoUpdate(1));
        }
    }
    
    public void tryMoveItems(final int selectedMerchantRecipe) {
        if (selectedMerchantRecipe >= 0 && this.getOffers().size() > selectedMerchantRecipe) {
            final ItemStack item = this.tradeContainer.getItem(0);
            if (!item.isEmpty()) {
                if (!this.moveItemStackTo(item, 3, 39, true)) {
                    return;
                }
                this.tradeContainer.setItem(0, item);
            }
            final ItemStack item2 = this.tradeContainer.getItem(1);
            if (!item2.isEmpty()) {
                if (!this.moveItemStackTo(item2, 3, 39, true)) {
                    return;
                }
                this.tradeContainer.setItem(1, item2);
            }
            if (this.tradeContainer.getItem(0).isEmpty() && this.tradeContainer.getItem(1).isEmpty()) {
                final MerchantOffer merchantOffer = this.getOffers().get(selectedMerchantRecipe);
                this.moveFromInventoryToPaymentSlot(0, merchantOffer.getItemCostA());
                merchantOffer.getItemCostB().ifPresent(itemCost -> this.moveFromInventoryToPaymentSlot(1, itemCost));
            }
        }
    }
    
    private void moveFromInventoryToPaymentSlot(final int paymentSlotIndex, final ItemCost payment) {
        for (int i = 3; i < 39; ++i) {
            final ItemStack item = super.slots.get(i).getItem();
            if (!item.isEmpty() && payment.test(item)) {
                final ItemStack item2 = this.tradeContainer.getItem(paymentSlotIndex);
                if (item2.isEmpty() || ItemStack.isSameItemSameComponents(item, item2)) {
                    final int maxStackSize = item.getMaxStackSize();
                    final int min = Math.min(maxStackSize - item2.getCount(), item.getCount());
                    final ItemStack itemStack = item.copyWithCount(item2.getCount() + min);
                    item.shrink(min);
                    this.tradeContainer.setItem(paymentSlotIndex, itemStack);
                    if (itemStack.getCount() >= maxStackSize) {
                        break;
                    }
                }
            }
        }
    }
    
    public void setOffers(final MerchantOffers offers) {
        this.trader.overrideOffers(offers);
    }
    
    public MerchantOffers getOffers() {
        return this.trader.getOffers();
    }
    
    public boolean showProgressBar() {
        return this.showProgressBar;
    }
}
