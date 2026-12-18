// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.inventory;

import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.BeaconInventory;
import org.bukkit.entity.HumanEntity;
import org.bukkit.craftbukkit.inventory.CraftInventoryBeacon;
import net.minecraft.world.level.Level;
import io.papermc.paper.event.player.PlayerChangeBeaconEffectEvent;
import net.minecraft.world.effect.MobEffects;
import java.util.function.Function;
import org.bukkit.craftbukkit.potion.CraftPotionEffectType;
import org.bukkit.potion.PotionEffectType;
import java.util.Optional;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.entity.player.Player;
import org.bukkit.Location;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import org.bukkit.inventory.InventoryHolder;
import java.util.function.Supplier;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import org.bukkit.craftbukkit.inventory.view.CraftBeaconView;
import net.minecraft.world.Container;

public class BeaconMenu extends AbstractContainerMenu
{
    private static final int PAYMENT_SLOT = 0;
    private static final int SLOT_COUNT = 1;
    private static final int DATA_COUNT = 3;
    private static final int INV_SLOT_START = 1;
    private static final int INV_SLOT_END = 28;
    private static final int USE_ROW_SLOT_START = 28;
    private static final int USE_ROW_SLOT_END = 37;
    private static final int NO_EFFECT = 0;
    private final Container beacon;
    private final PaymentSlot paymentSlot;
    private final ContainerLevelAccess access;
    private final ContainerData beaconData;
    private CraftBeaconView view;
    private final Inventory inventory;
    
    public BeaconMenu(final int containerId, final Container container) {
        this(containerId, container, new SimpleContainerData(3), ContainerLevelAccess.NULL);
    }
    
    public BeaconMenu(final int containerId, final Container container, final ContainerData beaconData, final ContainerLevelAccess access) {
        super(MenuType.BEACON, containerId);
        this.view = null;
        this.inventory = (Inventory)container;
        this.beacon = new SimpleContainer(this, this.createBlockHolder(access), 1) {
            @Override
            public boolean canPlaceItem(final int slot, final ItemStack stack) {
                return stack.is(ItemTags.BEACON_PAYMENT_ITEMS);
            }
            
            @Override
            public int getMaxStackSize() {
                return 1;
            }
            
            @Override
            public Location getLocation() {
                return access.getLocation();
            }
        };
        AbstractContainerMenu.checkContainerDataCount(beaconData, 3);
        this.beaconData = beaconData;
        this.access = access;
        this.addSlot(this.paymentSlot = new PaymentSlot(this.beacon, 0, 136, 110));
        this.addDataSlots(beaconData);
        this.addStandardInventorySlots(container, 36, 137);
    }
    
    @Override
    public void removed(final Player player) {
        super.removed(player);
        if (!player.level().isClientSide()) {
            final ItemStack itemStack = this.paymentSlot.remove(this.paymentSlot.getMaxStackSize());
            if (!itemStack.isEmpty()) {
                player.drop(itemStack, false);
            }
        }
    }
    
    @Override
    public boolean stillValid(final Player player) {
        return !super.checkReachable || AbstractContainerMenu.stillValid(this.access, player, Blocks.BEACON);
    }
    
    @Override
    public void setData(final int id, final int data) {
        super.setData(id, data);
        this.broadcastChanges();
    }
    
    @Override
    public ItemStack quickMoveStack(final Player player, final int slotIndex) {
        ItemStack itemStack = ItemStack.EMPTY;
        final Slot slot = super.slots.get(slotIndex);
        if (slot != null && slot.hasItem()) {
            final ItemStack item = slot.getItem();
            itemStack = item.copy();
            if (slotIndex == 0) {
                if (!this.moveItemStackTo(item, 1, 37, true)) {
                    return ItemStack.EMPTY;
                }
                slot.onQuickCraft(item, itemStack);
            }
            else if (!this.paymentSlot.hasItem() && this.paymentSlot.mayPlace(item) && item.getCount() == 1) {
                if (!this.moveItemStackTo(item, 0, 1, false)) {
                    return ItemStack.EMPTY;
                }
            }
            else if (slotIndex >= 1 && slotIndex < 28) {
                if (!this.moveItemStackTo(item, 28, 37, false)) {
                    return ItemStack.EMPTY;
                }
            }
            else if (slotIndex >= 28 && slotIndex < 37) {
                if (!this.moveItemStackTo(item, 1, 28, false)) {
                    return ItemStack.EMPTY;
                }
            }
            else if (!this.moveItemStackTo(item, 1, 37, false)) {
                return ItemStack.EMPTY;
            }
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
        return itemStack;
    }
    
    public int getLevels() {
        return this.beaconData.get(0);
    }
    
    public static int encodeEffect(final Holder<MobEffect> effect) {
        return (effect == null) ? 0 : (BuiltInRegistries.MOB_EFFECT.asHolderIdMap().getId(effect) + 1);
    }
    
    public static Holder<MobEffect> decodeEffect(final int effectId) {
        return (effectId == 0) ? null : BuiltInRegistries.MOB_EFFECT.asHolderIdMap().byId(effectId - 1);
    }
    
    public Holder<MobEffect> getPrimaryEffect() {
        return decodeEffect(this.beaconData.get(1));
    }
    
    public Holder<MobEffect> getSecondaryEffect() {
        return decodeEffect(this.beaconData.get(2));
    }
    
    private static PotionEffectType convert(final Optional<Holder<MobEffect>> optionalEffect) {
        return optionalEffect.map((Function<? super Holder<MobEffect>, ? extends PotionEffectType>)CraftPotionEffectType::minecraftHolderToBukkit).orElse(null);
    }
    
    public void updateEffects(final Optional<Holder<MobEffect>> primaryEffect, Optional<Holder<MobEffect>> secondaryEffect) {
        if (secondaryEffect.isPresent() && secondaryEffect.get() != MobEffects.REGENERATION && primaryEffect.isPresent() && secondaryEffect.get() != primaryEffect.get()) {
            secondaryEffect = Optional.empty();
        }
        if (this.paymentSlot.hasItem()) {
            final PlayerChangeBeaconEffectEvent event = new PlayerChangeBeaconEffectEvent((org.bukkit.entity.Player)this.inventory.player.getBukkitEntity(), convert(primaryEffect), convert(secondaryEffect), this.access.getLocation().getBlock());
            if (event.callEvent()) {
                this.beaconData.set(1, encodeEffect((event.getPrimary() == null) ? null : CraftPotionEffectType.bukkitToMinecraftHolder(event.getPrimary())));
                this.beaconData.set(2, encodeEffect((event.getSecondary() == null) ? null : CraftPotionEffectType.bukkitToMinecraftHolder(event.getSecondary())));
                if (event.willConsumeItem()) {
                    this.paymentSlot.remove(1);
                }
                this.access.execute(Level::blockEntityChanged);
            }
        }
    }
    
    public boolean hasPayment() {
        return !this.beacon.getItem(0).isEmpty();
    }
    
    @Override
    public CraftBeaconView getBukkitView() {
        if (this.view != null) {
            return this.view;
        }
        final CraftInventoryBeacon inventory = new CraftInventoryBeacon(this.beacon);
        return this.view = new CraftBeaconView(this.inventory.player.getBukkitEntity(), inventory, this);
    }
    
    static class PaymentSlot extends Slot
    {
        public PaymentSlot(final Container container, final int slot, final int x, final int y) {
            super(container, slot, x, y);
        }
        
        @Override
        public boolean mayPlace(final ItemStack stack) {
            return stack.is(ItemTags.BEACON_PAYMENT_ITEMS);
        }
        
        @Override
        public int getMaxStackSize() {
            return 1;
        }
    }
}
