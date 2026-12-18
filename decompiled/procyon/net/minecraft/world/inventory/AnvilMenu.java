// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.inventory;

import net.minecraft.world.level.block.state.StateHolder;
import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.bukkit.inventory.AnvilInventory;
import org.bukkit.entity.HumanEntity;
import net.minecraft.world.Container;
import org.bukkit.craftbukkit.inventory.CraftInventoryAnvil;
import java.util.Iterator;
import net.minecraft.util.Mth;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.core.Holder;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import org.bukkit.inventory.view.AnvilView;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.core.Direction;
import org.bukkit.block.data.BlockData;
import org.bukkit.inventory.InventoryView;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import com.destroystokyo.paper.event.block.AnvilDamagedEvent;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.util.StringUtil;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Inventory;
import org.bukkit.craftbukkit.inventory.view.CraftAnvilView;
import org.slf4j.Logger;

public class AnvilMenu extends ItemCombinerMenu
{
    public static final int INPUT_SLOT = 0;
    public static final int ADDITIONAL_SLOT = 1;
    public static final int RESULT_SLOT = 2;
    private static final Logger LOGGER;
    private static final boolean DEBUG_COST = false;
    public static final int MAX_NAME_LENGTH = 50;
    public int repairItemCountCost;
    public String itemName;
    public final DataSlot cost;
    private boolean onlyRenaming;
    private static final int COST_FAIL = 0;
    private static final int COST_BASE = 1;
    private static final int COST_ADDED_BASE = 1;
    private static final int COST_REPAIR_MATERIAL = 1;
    private static final int COST_REPAIR_SACRIFICE = 2;
    private static final int COST_INCOMPATIBLE_PENALTY = 1;
    private static final int COST_RENAME = 1;
    private static final int INPUT_SLOT_X_PLACEMENT = 27;
    private static final int ADDITIONAL_SLOT_X_PLACEMENT = 76;
    private static final int RESULT_SLOT_X_PLACEMENT = 134;
    private static final int SLOT_Y_PLACEMENT = 47;
    public static final int DEFAULT_DENIED_COST = -1;
    public int maximumRepairCost;
    private CraftAnvilView bukkitEntity;
    public boolean bypassEnchantmentLevelRestriction;
    
    public AnvilMenu(final int containerId, final Inventory playerInventory) {
        this(containerId, playerInventory, ContainerLevelAccess.NULL);
    }
    
    public AnvilMenu(final int containerId, final Inventory playerInventory, final ContainerLevelAccess access) {
        super(MenuType.ANVIL, containerId, playerInventory, access, createInputSlotDefinitions());
        this.cost = DataSlot.standalone();
        this.onlyRenaming = false;
        this.maximumRepairCost = 40;
        this.bypassEnchantmentLevelRestriction = false;
        this.addDataSlot(this.cost);
    }
    
    private static ItemCombinerMenuSlotDefinition createInputSlotDefinitions() {
        return ItemCombinerMenuSlotDefinition.create().withSlot(0, 27, 47, itemStack -> true).withSlot(1, 76, 47, itemStack -> true).withResultSlot(2, 134, 47).build();
    }
    
    @Override
    protected boolean isValidBlock(final BlockState state) {
        return state.is(BlockTags.ANVIL);
    }
    
    @Override
    protected boolean mayPickup(final Player player, final boolean hasStack) {
        return (player.hasInfiniteMaterials() || player.experienceLevel >= this.cost.get()) && this.cost.get() > -1 && hasStack;
    }
    
    @Override
    protected void onTake(final Player player, final ItemStack stack) {
        if (!player.hasInfiniteMaterials()) {
            player.giveExperienceLevels(-this.cost.get());
        }
        if (this.repairItemCountCost > 0) {
            final ItemStack item = super.inputSlots.getItem(1);
            if (!item.isEmpty() && item.getCount() > this.repairItemCountCost) {
                item.shrink(this.repairItemCountCost);
                super.inputSlots.setItem(1, item);
            }
            else {
                super.inputSlots.setItem(1, ItemStack.EMPTY);
            }
        }
        else if (!this.onlyRenaming) {
            super.inputSlots.setItem(1, ItemStack.EMPTY);
        }
        this.cost.set(-1);
        if (player instanceof final ServerPlayer serverPlayer) {
            if (!StringUtil.isBlank(this.itemName) && !super.inputSlots.getItem(0).getHoverName().getString().equals(this.itemName)) {
                serverPlayer.getTextFilter().processStreamMessage(this.itemName);
            }
        }
        super.inputSlots.setItem(0, ItemStack.EMPTY);
        super.access.execute((level, blockPos) -> {
            final BlockState blockState = level.getBlockState(blockPos);
            if (!player.hasInfiniteMaterials() && blockState.is(BlockTags.ANVIL) && player.getRandom().nextFloat() < 0.12f) {
                final BlockState blockState2 = AnvilBlock.damage(blockState);
                new AnvilDamagedEvent(this.getBukkitView(), (blockState2 != null) ? CraftBlockData.fromData(blockState2) : null);
                final AnvilDamagedEvent anvilDamagedEvent;
                final AnvilDamagedEvent event = anvilDamagedEvent;
                if (!(!event.callEvent())) {
                    BlockState blockState3;
                    if (event.getDamageState() == AnvilDamagedEvent.DamageState.BROKEN) {
                        blockState3 = null;
                    }
                    else {
                        blockState3 = ((StateHolder<O, BlockState>)((CraftBlockData)event.getDamageState().getMaterial().createBlockData()).getState()).setValue(AnvilBlock.FACING, (Direction)blockState.getValue((Property<V>)AnvilBlock.FACING));
                    }
                    if (blockState3 == null) {
                        level.removeBlock(blockPos, false);
                        level.levelEvent(1029, blockPos, 0);
                    }
                    else {
                        level.setBlock(blockPos, blockState3, 2);
                        level.levelEvent(1030, blockPos, 0);
                    }
                }
            }
            else {
                level.levelEvent(1030, blockPos, 0);
            }
        });
    }
    
    @Override
    public void createResult() {
        final ItemStack item = super.inputSlots.getItem(0);
        this.onlyRenaming = false;
        this.cost.set(1);
        int i = 0;
        long l = 0L;
        int i2 = 0;
        if (!item.isEmpty() && EnchantmentHelper.canStoreEnchantments(item)) {
            ItemStack itemStack = item.copy();
            final ItemStack item2 = super.inputSlots.getItem(1);
            final ItemEnchantments.Mutable mutable = new ItemEnchantments.Mutable(EnchantmentHelper.getEnchantmentsForCrafting(itemStack));
            l += item.getOrDefault(DataComponents.REPAIR_COST, 0) + (long)item2.getOrDefault(DataComponents.REPAIR_COST, 0);
            this.repairItemCountCost = 0;
            if (!item2.isEmpty()) {
                final boolean hasStoredEnchantments = item2.has(DataComponents.STORED_ENCHANTMENTS);
                if (itemStack.isDamageableItem() && item.isValidRepairItem(item2)) {
                    int min = Math.min(itemStack.getDamageValue(), itemStack.getMaxDamage() / 4);
                    if (min <= 0) {
                        CraftEventFactory.callPrepareAnvilEvent(this.getBukkitView(), ItemStack.EMPTY);
                        this.cost.set(-1);
                        return;
                    }
                    int i3;
                    for (i3 = 0; min > 0 && i3 < item2.getCount(); min = Math.min(itemStack.getDamageValue(), itemStack.getMaxDamage() / 4), ++i3) {
                        final int i4 = itemStack.getDamageValue() - min;
                        itemStack.setDamageValue(i4);
                        ++i;
                    }
                    this.repairItemCountCost = i3;
                }
                else {
                    if (!hasStoredEnchantments && (!itemStack.is(item2.getItem()) || !itemStack.isDamageableItem())) {
                        CraftEventFactory.callPrepareAnvilEvent(this.getBukkitView(), ItemStack.EMPTY);
                        this.cost.set(-1);
                        return;
                    }
                    if (itemStack.isDamageableItem() && !hasStoredEnchantments) {
                        final int minx = item.getMaxDamage() - item.getDamageValue();
                        final int i3 = item2.getMaxDamage() - item2.getDamageValue();
                        final int i4 = i3 + itemStack.getMaxDamage() * 12 / 100;
                        final int i5 = minx + i4;
                        int i6 = itemStack.getMaxDamage() - i5;
                        if (i6 < 0) {
                            i6 = 0;
                        }
                        if (i6 < itemStack.getDamageValue()) {
                            itemStack.setDamageValue(i6);
                            i += 2;
                        }
                    }
                    final ItemEnchantments enchantmentsForCrafting = EnchantmentHelper.getEnchantmentsForCrafting(item2);
                    boolean flag = false;
                    boolean flag2 = false;
                    for (final Object2IntMap.Entry<Holder<Enchantment>> entry : enchantmentsForCrafting.entrySet()) {
                        final Holder<Enchantment> holder = entry.getKey();
                        final int level = mutable.getLevel(holder);
                        int intValue = entry.getIntValue();
                        intValue = ((level == intValue) ? (intValue + 1) : Math.max(intValue, level));
                        final Enchantment enchantment = holder.value();
                        boolean canEnchant = enchantment.canEnchant(item);
                        if (super.player.hasInfiniteMaterials() || item.is(Items.ENCHANTED_BOOK)) {
                            canEnchant = true;
                        }
                        for (final Holder<Enchantment> holder2 : mutable.keySet()) {
                            if (!holder2.equals(holder) && !Enchantment.areCompatible(holder, holder2)) {
                                canEnchant = false;
                                ++i;
                            }
                        }
                        if (!canEnchant) {
                            flag2 = true;
                        }
                        else {
                            flag = true;
                            if (intValue > enchantment.getMaxLevel() && !this.bypassEnchantmentLevelRestriction) {
                                intValue = enchantment.getMaxLevel();
                            }
                            mutable.set(holder, intValue);
                            int anvilCost = enchantment.getAnvilCost();
                            if (hasStoredEnchantments) {
                                anvilCost = Math.max(1, anvilCost / 2);
                            }
                            i += anvilCost * intValue;
                            if (item.getCount() <= 1) {
                                continue;
                            }
                            i = 40;
                        }
                    }
                    if (flag2 && !flag) {
                        CraftEventFactory.callPrepareAnvilEvent(this.getBukkitView(), ItemStack.EMPTY);
                        this.cost.set(-1);
                        return;
                    }
                }
            }
            if (this.itemName != null && !StringUtil.isBlank(this.itemName)) {
                if (!this.itemName.equals(item.getHoverName().getString())) {
                    i2 = 1;
                    i += i2;
                    itemStack.set(DataComponents.CUSTOM_NAME, Component.literal(this.itemName));
                }
            }
            else if (item.has(DataComponents.CUSTOM_NAME)) {
                i2 = 1;
                i += i2;
                itemStack.remove((DataComponentType<?>)DataComponents.CUSTOM_NAME);
            }
            final int i7 = (i <= 0) ? 0 : ((int)Mth.clamp(l + i, 0L, 2147483647L));
            this.cost.set(i7);
            if (i <= 0) {
                itemStack = ItemStack.EMPTY;
            }
            if (i2 == i && i2 > 0) {
                if (this.cost.get() >= this.maximumRepairCost) {
                    this.cost.set(this.maximumRepairCost - 1);
                }
                this.onlyRenaming = true;
            }
            if (this.cost.get() >= this.maximumRepairCost && !super.player.hasInfiniteMaterials()) {
                itemStack = ItemStack.EMPTY;
            }
            if (!itemStack.isEmpty()) {
                int minxx = itemStack.getOrDefault(DataComponents.REPAIR_COST, 0);
                if (minxx < item2.getOrDefault(DataComponents.REPAIR_COST, 0)) {
                    minxx = item2.getOrDefault(DataComponents.REPAIR_COST, 0);
                }
                if (i2 != i || i2 == 0) {
                    minxx = calculateIncreasedRepairCost(minxx);
                }
                itemStack.set(DataComponents.REPAIR_COST, minxx);
                EnchantmentHelper.setEnchantments(itemStack, mutable.toImmutable());
            }
            CraftEventFactory.callPrepareAnvilEvent(this.getBukkitView(), itemStack);
            this.broadcastChanges();
        }
        else {
            CraftEventFactory.callPrepareAnvilEvent(this.getBukkitView(), ItemStack.EMPTY);
            this.cost.set(-1);
        }
        this.sendAllDataToRemote();
    }
    
    public static int calculateIncreasedRepairCost(final int oldRepairCost) {
        return (int)Math.min(oldRepairCost * 2L + 1L, 2147483647L);
    }
    
    public boolean setItemName(final String itemName) {
        final String string = validateName(itemName);
        if (string != null && !string.equals(this.itemName)) {
            this.itemName = string;
            if (this.getSlot(2).hasItem()) {
                final ItemStack item = this.getSlot(2).getItem();
                if (StringUtil.isBlank(string)) {
                    item.remove((DataComponentType<?>)DataComponents.CUSTOM_NAME);
                }
                else {
                    item.set(DataComponents.CUSTOM_NAME, Component.literal(string));
                }
            }
            this.createResult();
            CraftEventFactory.callPrepareResultEvent(this, 2);
            return true;
        }
        return false;
    }
    
    private static String validateName(final String itemName) {
        final String string = StringUtil.filterText(itemName);
        return (string.length() <= 50) ? string : null;
    }
    
    public int getCost() {
        return this.cost.get();
    }
    
    @Override
    public CraftAnvilView getBukkitView() {
        if (this.bukkitEntity != null) {
            return this.bukkitEntity;
        }
        final CraftInventoryAnvil inventory = new CraftInventoryAnvil(super.access.getLocation(), super.inputSlots, super.resultSlots);
        (this.bukkitEntity = new CraftAnvilView(super.player.getBukkitEntity(), inventory, this)).updateFromLegacy(inventory);
        return this.bukkitEntity;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
