// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.inventory;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.Items;
import net.minecraft.core.component.DataComponents;
import org.bukkit.inventory.InventoryView;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.core.BlockPos;
import java.util.Iterator;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.core.Holder;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.Entity;
import org.bukkit.entity.ExperienceOrb;
import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.Vec3;
import org.bukkit.block.Block;
import org.bukkit.event.block.BlockExpEvent;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.ItemStack;
import org.bukkit.Location;
import net.minecraft.world.SimpleContainer;
import org.bukkit.inventory.InventoryHolder;
import java.util.function.Supplier;
import net.minecraft.world.entity.player.Inventory;
import org.bukkit.entity.HumanEntity;
import org.bukkit.craftbukkit.inventory.CraftInventoryGrindstone;
import net.minecraft.world.Container;
import org.bukkit.entity.Player;
import javax.annotation.Nullable;
import org.bukkit.craftbukkit.inventory.CraftInventoryView;

public class GrindstoneMenu extends AbstractContainerMenu
{
    @Nullable
    private CraftInventoryView view;
    private final Player player;
    public static final int MAX_NAME_LENGTH = 35;
    public static final int INPUT_SLOT = 0;
    public static final int ADDITIONAL_SLOT = 1;
    public static final int RESULT_SLOT = 2;
    private static final int INV_SLOT_START = 3;
    private static final int INV_SLOT_END = 30;
    private static final int USE_ROW_SLOT_START = 30;
    private static final int USE_ROW_SLOT_END = 39;
    private final Container resultSlots;
    final Container repairSlots;
    private final ContainerLevelAccess access;
    
    @Override
    public CraftInventoryView getBukkitView() {
        if (this.view != null) {
            return this.view;
        }
        final CraftInventoryGrindstone inventory = new CraftInventoryGrindstone(this.repairSlots, this.resultSlots);
        return this.view = new CraftInventoryView(this.player, (I)inventory, (T)this);
    }
    
    public GrindstoneMenu(final int containerId, final Inventory playerInventory) {
        this(containerId, playerInventory, ContainerLevelAccess.NULL);
    }
    
    public GrindstoneMenu(final int containerId, final Inventory playerInventory, final ContainerLevelAccess access) {
        super(MenuType.GRINDSTONE, containerId);
        this.view = null;
        this.resultSlots = new ResultContainer(this.createBlockHolder(access));
        this.repairSlots = new SimpleContainer(this.createBlockHolder(access), 2) {
            @Override
            public void setChanged() {
                super.setChanged();
                GrindstoneMenu.this.slotsChanged(this);
            }
            
            @Override
            public Location getLocation() {
                return access.getLocation();
            }
        };
        this.access = access;
        this.addSlot(new Slot(this, this.repairSlots, 0, 49, 19) {
            @Override
            public boolean mayPlace(final ItemStack stack) {
                return stack.isDamageableItem() || EnchantmentHelper.hasAnyEnchantments(stack);
            }
        });
        this.addSlot(new Slot(this, this.repairSlots, 1, 49, 40) {
            @Override
            public boolean mayPlace(final ItemStack stack) {
                return stack.isDamageableItem() || EnchantmentHelper.hasAnyEnchantments(stack);
            }
        });
        this.addSlot(new Slot(this.resultSlots, 2, 129, 34) {
            @Override
            public boolean mayPlace(final ItemStack stack) {
                return false;
            }
            
            @Override
            public void onTake(final net.minecraft.world.entity.player.Player player, final ItemStack stack) {
                access.execute((level, blockPos) -> {
                    if (level instanceof ServerLevel) {
                        final BlockExpEvent event = new BlockExpEvent(CraftBlock.at(level, blockPos), this.getExperienceAmount(level));
                        event.callEvent();
                        net.minecraft.world.entity.ExperienceOrb.awardWithDirection((ServerLevel)level, Vec3.atCenterOf(blockPos), Vec3.ZERO, event.getExpToDrop(), ExperienceOrb.SpawnReason.GRINDSTONE, player, null);
                    }
                    level.levelEvent(1042, blockPos, 0);
                    return;
                });
                GrindstoneMenu.this.repairSlots.setItem(0, ItemStack.EMPTY);
                GrindstoneMenu.this.repairSlots.setItem(1, ItemStack.EMPTY);
            }
            
            private int getExperienceAmount(final Level level) {
                int i = 0;
                i += this.getExperienceFromItem(GrindstoneMenu.this.repairSlots.getItem(0));
                i += this.getExperienceFromItem(GrindstoneMenu.this.repairSlots.getItem(1));
                if (i > 0) {
                    final int i2 = (int)Math.ceil(i / 2.0);
                    return i2 + level.random.nextInt(i2);
                }
                return 0;
            }
            
            private int getExperienceFromItem(final ItemStack stack) {
                int i = 0;
                final ItemEnchantments enchantmentsForCrafting = EnchantmentHelper.getEnchantmentsForCrafting(stack);
                for (final Object2IntMap.Entry<Holder<Enchantment>> entry : enchantmentsForCrafting.entrySet()) {
                    final Holder<Enchantment> holder = entry.getKey();
                    final int intValue = entry.getIntValue();
                    if (!holder.is(EnchantmentTags.CURSE)) {
                        i += holder.value().getMinCost(intValue);
                    }
                }
                return i;
            }
        });
        this.addStandardInventorySlots(playerInventory, 8, 84);
        this.player = (Player)playerInventory.player.getBukkitEntity();
    }
    
    @Override
    public void slotsChanged(final Container inventory) {
        super.slotsChanged(inventory);
        if (inventory == this.repairSlots) {
            this.createResult();
            CraftEventFactory.callPrepareResultEvent(this, 2);
        }
    }
    
    private void createResult() {
        CraftEventFactory.callPrepareGrindstoneEvent(this.getBukkitView(), this.computeResult(this.repairSlots.getItem(0), this.repairSlots.getItem(1)));
        this.sendAllDataToRemote();
        this.broadcastChanges();
    }
    
    private ItemStack computeResult(final ItemStack inputItem, final ItemStack additionalItem) {
        final boolean flag = !inputItem.isEmpty() || !additionalItem.isEmpty();
        if (!flag) {
            return ItemStack.EMPTY;
        }
        if (inputItem.getCount() > 1 || additionalItem.getCount() > 1) {
            return ItemStack.EMPTY;
        }
        final boolean flag2 = !inputItem.isEmpty() && !additionalItem.isEmpty();
        if (!flag2) {
            final ItemStack itemStack = inputItem.isEmpty() ? additionalItem : inputItem;
            return EnchantmentHelper.hasAnyEnchantments(itemStack) ? this.removeNonCursesFrom(itemStack.copy()) : ItemStack.EMPTY;
        }
        return this.mergeItems(inputItem, additionalItem);
    }
    
    private ItemStack mergeItems(final ItemStack inputItem, final ItemStack additionalItem) {
        if (!inputItem.is(additionalItem.getItem())) {
            return ItemStack.EMPTY;
        }
        final int max = Math.max(inputItem.getMaxDamage(), additionalItem.getMaxDamage());
        final int i = inputItem.getMaxDamage() - inputItem.getDamageValue();
        final int i2 = additionalItem.getMaxDamage() - additionalItem.getDamageValue();
        final int i3 = i + i2 + max * 5 / 100;
        int i4 = 1;
        if (!inputItem.isDamageableItem()) {
            if (inputItem.getMaxStackSize() < 2 || !ItemStack.matches(inputItem, additionalItem)) {
                return ItemStack.EMPTY;
            }
            i4 = 2;
        }
        final ItemStack itemStack = inputItem.copyWithCount(i4);
        if (itemStack.isDamageableItem()) {
            itemStack.set(DataComponents.MAX_DAMAGE, max);
            itemStack.setDamageValue(Math.max(max - i3, 0));
        }
        this.mergeEnchantsFrom(itemStack, additionalItem);
        return this.removeNonCursesFrom(itemStack);
    }
    
    private void mergeEnchantsFrom(final ItemStack inputItem, final ItemStack additionalItem) {
        EnchantmentHelper.updateEnchantments(inputItem, mutable -> {
            final ItemEnchantments enchantmentsForCrafting = EnchantmentHelper.getEnchantmentsForCrafting(additionalItem);
            enchantmentsForCrafting.entrySet().iterator();
            final Iterator iterator;
            while (iterator.hasNext()) {
                final Object2IntMap.Entry<Holder<Enchantment>> entry = iterator.next();
                final Holder<Enchantment> holder = (Holder<Enchantment>)entry.getKey();
                if (!holder.is(EnchantmentTags.CURSE) || mutable.getLevel(holder) == 0) {
                    mutable.upgrade(holder, entry.getIntValue());
                }
            }
        });
    }
    
    private ItemStack removeNonCursesFrom(ItemStack item) {
        final ItemEnchantments itemEnchantments = EnchantmentHelper.updateEnchantments(item, mutable -> mutable.removeIf(holder -> !holder.is(EnchantmentTags.CURSE)));
        if (item.is(Items.ENCHANTED_BOOK) && itemEnchantments.isEmpty()) {
            item = item.transmuteCopy(Items.BOOK);
        }
        int i = 0;
        for (int i2 = 0; i2 < itemEnchantments.size(); ++i2) {
            i = AnvilMenu.calculateIncreasedRepairCost(i);
        }
        item.set(DataComponents.REPAIR_COST, i);
        return item;
    }
    
    @Override
    public void removed(final net.minecraft.world.entity.player.Player player) {
        super.removed(player);
        this.access.execute((level, blockPos) -> this.clearContainer(player, this.repairSlots));
    }
    
    @Override
    public boolean stillValid(final net.minecraft.world.entity.player.Player player) {
        return !super.checkReachable || AbstractContainerMenu.stillValid(this.access, player, Blocks.GRINDSTONE);
    }
    
    @Override
    public ItemStack quickMoveStack(final net.minecraft.world.entity.player.Player player, final int slotIndex) {
        ItemStack itemStack = ItemStack.EMPTY;
        final Slot slot = super.slots.get(slotIndex);
        if (slot != null && slot.hasItem()) {
            final ItemStack item = slot.getItem();
            itemStack = item.copy();
            final ItemStack item2 = this.repairSlots.getItem(0);
            final ItemStack item3 = this.repairSlots.getItem(1);
            if (slotIndex == 2) {
                if (!this.moveItemStackTo(item, 3, 39, true)) {
                    return ItemStack.EMPTY;
                }
                slot.onQuickCraft(item, itemStack);
            }
            else if (slotIndex != 0 && slotIndex != 1) {
                if (!item2.isEmpty() && !item3.isEmpty()) {
                    if (slotIndex >= 3 && slotIndex < 30) {
                        if (!this.moveItemStackTo(item, 30, 39, false)) {
                            return ItemStack.EMPTY;
                        }
                    }
                    else if (slotIndex >= 30 && slotIndex < 39 && !this.moveItemStackTo(item, 3, 30, false)) {
                        return ItemStack.EMPTY;
                    }
                }
                else if (!this.moveItemStackTo(item, 0, 2, false)) {
                    return ItemStack.EMPTY;
                }
            }
            else if (!this.moveItemStackTo(item, 3, 39, false)) {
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
}
