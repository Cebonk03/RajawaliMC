// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.inventory;

import org.bukkit.inventory.InventoryView;
import java.util.function.Supplier;
import com.google.common.base.Suppliers;
import java.util.Objects;
import net.minecraft.world.InteractionHand;
import org.bukkit.entity.HumanEntity;
import org.bukkit.craftbukkit.inventory.CraftInventoryCrafting;
import java.util.List;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.Container;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import javax.annotation.Nullable;
import org.bukkit.craftbukkit.inventory.CraftInventoryView;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.EquipmentSlot;
import java.util.Map;
import net.minecraft.resources.Identifier;

public class InventoryMenu extends AbstractCraftingMenu
{
    public static final int CONTAINER_ID = 0;
    public static final int RESULT_SLOT = 0;
    private static final int CRAFTING_GRID_WIDTH = 2;
    private static final int CRAFTING_GRID_HEIGHT = 2;
    public static final int CRAFT_SLOT_START = 1;
    public static final int CRAFT_SLOT_COUNT = 4;
    public static final int CRAFT_SLOT_END = 5;
    public static final int ARMOR_SLOT_START = 5;
    public static final int ARMOR_SLOT_COUNT = 4;
    public static final int ARMOR_SLOT_END = 9;
    public static final int INV_SLOT_START = 9;
    public static final int INV_SLOT_END = 36;
    public static final int USE_ROW_SLOT_START = 36;
    public static final int USE_ROW_SLOT_END = 45;
    public static final int SHIELD_SLOT = 45;
    public static final Identifier EMPTY_ARMOR_SLOT_HELMET;
    public static final Identifier EMPTY_ARMOR_SLOT_CHESTPLATE;
    public static final Identifier EMPTY_ARMOR_SLOT_LEGGINGS;
    public static final Identifier EMPTY_ARMOR_SLOT_BOOTS;
    public static final Identifier EMPTY_ARMOR_SLOT_SHIELD;
    private static final Map<EquipmentSlot, Identifier> TEXTURE_EMPTY_SLOTS;
    private static final EquipmentSlot[] SLOT_IDS;
    public final boolean active;
    private final Player owner;
    @Nullable
    private CraftInventoryView view;
    
    public InventoryMenu(final Inventory playerInventory, final boolean active, final Player owner) {
        super(null, 0, 2, 2, playerInventory);
        this.view = null;
        this.setTitle(Component.translatable("container.crafting"));
        this.active = active;
        this.addResultSlot(this.owner = owner, 154, 28);
        this.addCraftingGridSlots(98, 18);
        for (int i = 0; i < 4; ++i) {
            final EquipmentSlot equipmentSlot = InventoryMenu.SLOT_IDS[i];
            final Identifier identifier = InventoryMenu.TEXTURE_EMPTY_SLOTS.get(equipmentSlot);
            this.addSlot(new ArmorSlot(playerInventory, owner, equipmentSlot, 39 - i, 8, 8 + i * 18, identifier));
        }
        this.addStandardInventorySlots(playerInventory, 8, 84);
        this.addSlot(new Slot(this, playerInventory, 40, 77, 62) {
            @Override
            public void setByPlayer(final ItemStack newStack, final ItemStack oldStack) {
                owner.onEquipItem(EquipmentSlot.OFFHAND, oldStack, newStack);
                super.setByPlayer(newStack, oldStack);
            }
            
            @Override
            public Identifier getNoItemIcon() {
                return InventoryMenu.EMPTY_ARMOR_SLOT_SHIELD;
            }
        });
    }
    
    public static boolean isHotbarSlot(final int index) {
        return (index >= 36 && index < 45) || index == 45;
    }
    
    @Override
    public void slotsChanged(final Container inventory) {
        final Level level = this.owner.level();
        if (level instanceof final ServerLevel serverLevel) {
            CraftingMenu.slotChangedCraftingGrid(this, serverLevel, this.owner, super.craftSlots, super.resultSlots, null);
        }
    }
    
    @Override
    public void removed(final Player player) {
        super.removed(player);
        super.resultSlots.clearContent();
        if (!player.level().isClientSide()) {
            this.clearContainer(player, super.craftSlots);
        }
    }
    
    @Override
    public boolean stillValid(final Player player) {
        return true;
    }
    
    @Override
    public ItemStack quickMoveStack(final Player player, final int slotIndex) {
        ItemStack itemStack = ItemStack.EMPTY;
        final Slot slot = super.slots.get(slotIndex);
        if (slot.hasItem()) {
            final ItemStack item = slot.getItem();
            itemStack = item.copy();
            final EquipmentSlot equipmentSlotForItem = player.getEquipmentSlotForItem(itemStack);
            if (slotIndex == 0) {
                if (!this.moveItemStackTo(item, 9, 45, true)) {
                    return ItemStack.EMPTY;
                }
                slot.onQuickCraft(item, itemStack);
            }
            else if (slotIndex >= 1 && slotIndex < 5) {
                if (!this.moveItemStackTo(item, 9, 45, false)) {
                    return ItemStack.EMPTY;
                }
            }
            else if (slotIndex >= 5 && slotIndex < 9) {
                if (!this.moveItemStackTo(item, 9, 45, false)) {
                    return ItemStack.EMPTY;
                }
            }
            else if (equipmentSlotForItem.getType() == EquipmentSlot.Type.HUMANOID_ARMOR && !super.slots.get(8 - equipmentSlotForItem.getIndex()).hasItem()) {
                final int i = 8 - equipmentSlotForItem.getIndex();
                if (!this.moveItemStackTo(item, i, i + 1, false)) {
                    return ItemStack.EMPTY;
                }
            }
            else if (equipmentSlotForItem == EquipmentSlot.OFFHAND && !super.slots.get(45).hasItem()) {
                if (!this.moveItemStackTo(item, 45, 46, false)) {
                    return ItemStack.EMPTY;
                }
            }
            else if (slotIndex >= 9 && slotIndex < 36) {
                if (!this.moveItemStackTo(item, 36, 45, false)) {
                    return ItemStack.EMPTY;
                }
            }
            else if (slotIndex >= 36 && slotIndex < 45) {
                if (!this.moveItemStackTo(item, 9, 36, false)) {
                    return ItemStack.EMPTY;
                }
            }
            else if (!this.moveItemStackTo(item, 9, 45, false)) {
                return ItemStack.EMPTY;
            }
            if (item.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY, itemStack);
            }
            else {
                slot.setChanged();
            }
            if (item.getCount() == itemStack.getCount()) {
                return ItemStack.EMPTY;
            }
            slot.onTake(player, item);
            if (slotIndex == 0) {
                player.drop(item, false);
            }
        }
        return itemStack;
    }
    
    @Override
    public boolean canTakeItemForPickAll(final ItemStack stack, final Slot slot) {
        return slot.container != super.resultSlots && super.canTakeItemForPickAll(stack, slot);
    }
    
    @Override
    public Slot getResultSlot() {
        return super.slots.get(0);
    }
    
    @Override
    public List<Slot> getInputGridSlots() {
        return super.slots.subList(1, 5);
    }
    
    public CraftingContainer getCraftSlots() {
        return super.craftSlots;
    }
    
    @Override
    public RecipeBookType getRecipeBookType() {
        return RecipeBookType.CRAFTING;
    }
    
    @Override
    protected Player owner() {
        return this.owner;
    }
    
    @Override
    public CraftInventoryView getBukkitView() {
        if (this.view != null) {
            return this.view;
        }
        final CraftInventoryCrafting inventory = new CraftInventoryCrafting(super.craftSlots, super.resultSlots);
        return this.view = new CraftInventoryView(this.owner.getBukkitEntity(), (I)inventory, (T)this);
    }
    
    @Override
    public void forceHeldSlot(final InteractionHand hand) {
        final int slot = (hand == InteractionHand.MAIN_HAND) ? this.owner.getInventory().getSelectedSlot() : 40;
        this.forceSlot(this.owner.getInventory(), slot);
    }
    
    @Override
    public void forceHeldSlotAndArmor(final InteractionHand hand) {
        this.forceHeldSlot(hand);
        final int size = 36;
        final Inventory inventory = this.owner.getInventory();
        this.forceSlot(inventory, EquipmentSlot.FEET.getIndex(36));
        this.forceSlot(inventory, EquipmentSlot.LEGS.getIndex(36));
        this.forceSlot(inventory, EquipmentSlot.CHEST.getIndex(36));
        this.forceSlot(inventory, EquipmentSlot.HEAD.getIndex(36));
    }
    
    public void broadcastNonContainerSlotChanges() {
        for (int i = 0; i < 9; ++i) {
            this.broadcastSlotChange(i);
        }
        this.broadcastSlotChange(45);
    }
    
    private void broadcastSlotChange(final int slot) {
        final ItemStack item2;
        final ItemStack item = item2 = super.slots.get(slot).getItem();
        Objects.requireNonNull(item2);
        final Supplier<ItemStack> supplier = Suppliers.memoize(item2::copy);
        this.triggerSlotListeners(slot, item, supplier);
        this.synchronizeSlotToRemote(slot, item, supplier);
    }
    
    static {
        EMPTY_ARMOR_SLOT_HELMET = Identifier.withDefaultNamespace("container/slot/helmet");
        EMPTY_ARMOR_SLOT_CHESTPLATE = Identifier.withDefaultNamespace("container/slot/chestplate");
        EMPTY_ARMOR_SLOT_LEGGINGS = Identifier.withDefaultNamespace("container/slot/leggings");
        EMPTY_ARMOR_SLOT_BOOTS = Identifier.withDefaultNamespace("container/slot/boots");
        EMPTY_ARMOR_SLOT_SHIELD = Identifier.withDefaultNamespace("container/slot/shield");
        TEXTURE_EMPTY_SLOTS = Map.of(EquipmentSlot.FEET, InventoryMenu.EMPTY_ARMOR_SLOT_BOOTS, EquipmentSlot.LEGS, InventoryMenu.EMPTY_ARMOR_SLOT_LEGGINGS, EquipmentSlot.CHEST, InventoryMenu.EMPTY_ARMOR_SLOT_CHESTPLATE, EquipmentSlot.HEAD, InventoryMenu.EMPTY_ARMOR_SLOT_HELMET);
        SLOT_IDS = new EquipmentSlot[] { EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET };
    }
}
