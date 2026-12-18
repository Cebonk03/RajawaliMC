// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.player;

import it.unimi.dsi.fastutil.ints.Int2ObjectArrayMap;
import java.util.Map;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import java.util.Iterator;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.ItemStackWithSlot;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.protocol.game.ClientboundSetPlayerInventoryPacket;
import net.minecraft.network.protocol.Packet;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.world.item.Item;
import net.minecraft.CrashReport;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.ContainerHelper;
import java.util.function.Predicate;
import io.papermc.paper.inventory.recipe.ItemOrExact;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import com.universeprojects.util.collection.lists.InternalBackedNonNullList;
import org.bukkit.Location;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.craftbukkit.entity.CraftHumanEntity;
import java.util.Collection;
import java.util.ArrayList;
import org.bukkit.entity.HumanEntity;
import java.util.List;
import net.minecraft.world.entity.EntityEquipment;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.EquipmentSlot;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.world.Nameable;
import net.minecraft.world.Container;

public class Inventory implements Container, Nameable
{
    public static final int POP_TIME_DURATION = 5;
    public static final int INVENTORY_SIZE = 36;
    public static final int SELECTION_SIZE = 9;
    public static final int SLOT_OFFHAND = 40;
    public static final int SLOT_BODY_ARMOR = 41;
    public static final int SLOT_SADDLE = 42;
    public static final int NOT_FOUND_INDEX = -1;
    public static final Int2ObjectMap<EquipmentSlot> EQUIPMENT_SLOT_MAPPING;
    public static final EquipmentSlot[] EQUIPMENT_SLOT_MAPPING_ARRAY;
    public static final int EQUIPMENT_SLOT_MAPPING_SIZE = 7;
    private final NonNullList<ItemStack> items;
    private static final Component DEFAULT_NAME;
    private int selected;
    public final Player player;
    public final EntityEquipment equipment;
    private int timesChanged;
    public static final EquipmentSlot[] EQUIPMENT_SLOTS_SORTED_BY_INDEX;
    public List<HumanEntity> transaction;
    private int maxStack;
    
    @Override
    public List<ItemStack> getContents() {
        final List<ItemStack> combined = new ArrayList<ItemStack>(this.items.size() + 7);
        combined.addAll(this.items);
        for (final EquipmentSlot equipmentSlot : Inventory.EQUIPMENT_SLOTS_SORTED_BY_INDEX) {
            final ItemStack itemStack = this.equipment.get(equipmentSlot);
            combined.add(itemStack);
        }
        return combined;
    }
    
    public List<ItemStack> getArmorContents() {
        final List<ItemStack> items = new ArrayList<ItemStack>(4);
        for (final EquipmentSlot equipmentSlot : Inventory.EQUIPMENT_SLOTS_SORTED_BY_INDEX) {
            if (equipmentSlot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR) {
                items.add(this.equipment.get(equipmentSlot));
            }
        }
        return items;
    }
    
    public List<ItemStack> getExtraContent() {
        final List<ItemStack> items = new ArrayList<ItemStack>();
        for (final EquipmentSlot equipmentSlot : Inventory.EQUIPMENT_SLOTS_SORTED_BY_INDEX) {
            if (equipmentSlot.getType() != EquipmentSlot.Type.HUMANOID_ARMOR) {
                items.add(this.equipment.get(equipmentSlot));
            }
        }
        return items;
    }
    
    @Override
    public void onOpen(final CraftHumanEntity player) {
        this.transaction.add(player);
    }
    
    @Override
    public void onClose(final CraftHumanEntity player) {
        this.transaction.remove(player);
    }
    
    @Override
    public List<HumanEntity> getViewers() {
        return this.transaction;
    }
    
    @Override
    public InventoryHolder getOwner() {
        return this.player.getBukkitEntity();
    }
    
    @Override
    public int getMaxStackSize() {
        return this.maxStack;
    }
    
    @Override
    public void setMaxStackSize(final int size) {
        this.maxStack = size;
    }
    
    @Override
    public Location getLocation() {
        return this.player.getBukkitEntity().getLocation();
    }
    
    public Inventory(final Player player, final EntityEquipment equipment) {
        this.items = new InternalBackedNonNullList(36);
        this.transaction = new ArrayList<HumanEntity>();
        this.maxStack = 99;
        this.player = player;
        this.equipment = equipment;
    }
    
    public int getSelectedSlot() {
        return this.selected;
    }
    
    public void setSelectedSlot(final int slot) {
        if (!isHotbarSlot(slot)) {
            throw new IllegalArgumentException("Invalid selected slot");
        }
        this.selected = slot;
    }
    
    public ItemStack getSelectedItem() {
        return this.items.get(this.selected);
    }
    
    public ItemStack setSelectedItem(final ItemStack stack) {
        return this.items.set(this.selected, stack);
    }
    
    public static int getSelectionSize() {
        return 9;
    }
    
    public NonNullList<ItemStack> getNonEquipmentItems() {
        return this.items;
    }
    
    private boolean hasRemainingSpaceForItem(final ItemStack destination, final ItemStack origin) {
        return !destination.isEmpty() && destination.isStackable() && destination.getCount() < this.getMaxStackSize(destination) && ItemStack.isSameItemSameComponents(destination, origin);
    }
    
    public int canHold(final ItemStack itemStack) {
        int remains = itemStack.getCount();
        for (int slot = 0; slot < this.items.size(); ++slot) {
            final ItemStack itemInSlot = this.getItem(slot);
            if (itemInSlot.isEmpty()) {
                return itemStack.getCount();
            }
            if (this.hasRemainingSpaceForItem(itemInSlot, itemStack)) {
                remains -= ((itemInSlot.getMaxStackSize() < this.getMaxStackSize()) ? itemInSlot.getMaxStackSize() : this.getMaxStackSize()) - itemInSlot.getCount();
            }
            if (remains <= 0) {
                return itemStack.getCount();
            }
        }
        final ItemStack itemInOffhand = this.equipment.get(EquipmentSlot.OFFHAND);
        if (this.hasRemainingSpaceForItem(itemInOffhand, itemStack)) {
            remains -= ((itemInOffhand.getMaxStackSize() < this.getMaxStackSize()) ? itemInOffhand.getMaxStackSize() : this.getMaxStackSize()) - itemInOffhand.getCount();
        }
        if (remains <= 0) {
            return itemStack.getCount();
        }
        return itemStack.getCount() - remains;
    }
    
    public int getFreeSlot() {
        for (int i = 0; i < this.items.size(); ++i) {
            if (this.items.get(i).isEmpty()) {
                return i;
            }
        }
        return -1;
    }
    
    public void addAndPickItem(final ItemStack stack, final int targetSlot) {
        this.setSelectedSlot(targetSlot);
        if (!this.items.get(this.selected).isEmpty()) {
            final int freeSlot = this.getFreeSlot();
            if (freeSlot != -1) {
                this.items.set(freeSlot, this.items.get(this.selected));
            }
        }
        this.items.set(this.selected, stack);
    }
    
    public void pickSlot(final int index, final int targetSlot) {
        this.setSelectedSlot(targetSlot);
        final ItemStack itemStack = this.items.get(this.selected);
        this.items.set(this.selected, this.items.get(index));
        this.items.set(index, itemStack);
    }
    
    public static boolean isHotbarSlot(final int index) {
        return index >= 0 && index < 9;
    }
    
    public int findSlotMatchingItem(final ItemStack stack) {
        for (int i = 0; i < this.items.size(); ++i) {
            if (!this.items.get(i).isEmpty() && ItemStack.isSameItemSameComponents(stack, this.items.get(i))) {
                return i;
            }
        }
        return -1;
    }
    
    public static boolean isUsableForCrafting(final ItemStack stack) {
        return !stack.isDamaged() && !stack.isEnchanted() && !stack.has(DataComponents.CUSTOM_NAME);
    }
    
    public int findSlotMatchingCraftingIngredient(final ItemOrExact item, final ItemStack stack) {
        for (int i = 0; i < this.items.size(); ++i) {
            final ItemStack itemStack = this.items.get(i);
            if (!itemStack.isEmpty() && item.matches(itemStack) && (!(item instanceof ItemOrExact.Item) || isUsableForCrafting(itemStack)) && (stack.isEmpty() || ItemStack.isSameItemSameComponents(stack, itemStack))) {
                return i;
            }
        }
        return -1;
    }
    
    public int getSuitableHotbarSlot() {
        for (int i = 0; i < 9; ++i) {
            final int i2 = (this.selected + i) % 9;
            if (this.items.get(i2).isEmpty()) {
                return i2;
            }
        }
        for (int ix = 0; ix < 9; ++ix) {
            final int i2 = (this.selected + ix) % 9;
            if (!this.items.get(i2).isEnchanted()) {
                return i2;
            }
        }
        return this.selected;
    }
    
    public int clearOrCountMatchingItems(final Predicate<ItemStack> stackPredicate, final int maxCount, final Container inventory) {
        int i = 0;
        final boolean flag = maxCount == 0;
        i += ContainerHelper.clearOrCountMatchingItems(this, stackPredicate, maxCount - i, flag);
        i += ContainerHelper.clearOrCountMatchingItems(inventory, stackPredicate, maxCount - i, flag);
        final ItemStack carried = this.player.containerMenu.getCarried();
        i += ContainerHelper.clearOrCountMatchingItems(carried, stackPredicate, maxCount - i, flag);
        if (carried.isEmpty()) {
            this.player.containerMenu.setCarried(ItemStack.EMPTY);
        }
        return i;
    }
    
    private int addResource(final ItemStack stack) {
        int slotWithRemainingSpace = this.getSlotWithRemainingSpace(stack);
        if (slotWithRemainingSpace == -1) {
            slotWithRemainingSpace = this.getFreeSlot();
        }
        return (slotWithRemainingSpace == -1) ? stack.getCount() : this.addResource(slotWithRemainingSpace, stack);
    }
    
    private int addResource(final int slot, final ItemStack stack) {
        int count = stack.getCount();
        ItemStack item = this.getItem(slot);
        if (item.isEmpty()) {
            item = stack.copyWithCount(0);
            this.setItem(slot, item);
        }
        final int i = this.getMaxStackSize(item) - item.getCount();
        final int min = Math.min(count, i);
        if (min == 0) {
            return count;
        }
        count -= min;
        item.grow(min);
        item.setPopTime(5);
        return count;
    }
    
    public int getSlotWithRemainingSpace(final ItemStack stack) {
        if (this.hasRemainingSpaceForItem(this.getItem(this.selected), stack)) {
            return this.selected;
        }
        if (this.hasRemainingSpaceForItem(this.getItem(40), stack)) {
            return 40;
        }
        for (int i = 0; i < this.items.size(); ++i) {
            if (this.hasRemainingSpaceForItem(this.items.get(i), stack)) {
                return i;
            }
        }
        return -1;
    }
    
    public void tick() {
        for (int i = 0; i < this.items.size(); ++i) {
            final ItemStack item = this.getItem(i);
            if (!item.isEmpty()) {
                item.inventoryTick(this.player.level(), this.player, (i == this.selected) ? EquipmentSlot.MAINHAND : null);
            }
        }
    }
    
    public boolean add(final ItemStack stack) {
        return this.add(-1, stack);
    }
    
    public boolean add(int slot, final ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        try {
            if (stack.isDamaged()) {
                if (slot == -1) {
                    slot = this.getFreeSlot();
                }
                if (slot >= 0) {
                    this.items.set(slot, stack.copyAndClear());
                    this.items.get(slot).setPopTime(5);
                    return true;
                }
                if (this.player.hasInfiniteMaterials()) {
                    stack.setCount(0);
                    return true;
                }
                return false;
            }
            else {
                int count;
                do {
                    count = stack.getCount();
                    if (slot == -1) {
                        stack.setCount(this.addResource(stack));
                    }
                    else {
                        stack.setCount(this.addResource(slot, stack));
                    }
                } while (!stack.isEmpty() && stack.getCount() < count);
                if (stack.getCount() == count && this.player.hasInfiniteMaterials()) {
                    stack.setCount(0);
                    return true;
                }
                return stack.getCount() < count;
            }
        }
        catch (final Throwable var6) {
            final CrashReport crashReport = CrashReport.forThrowable(var6, "Adding item to inventory");
            final CrashReportCategory crashReportCategory = crashReport.addCategory("Item being added");
            crashReportCategory.setDetail("Item ID", Item.getId(stack.getItem()));
            crashReportCategory.setDetail("Item data", stack.getDamageValue());
            crashReportCategory.setDetail("Item name", () -> stack.getHoverName().getString());
            throw new ReportedException(crashReport);
        }
    }
    
    public void placeItemBackInInventory(final ItemStack stack) {
        this.placeItemBackInInventory(stack, true);
    }
    
    public void placeItemBackInInventory(final ItemStack stack, final boolean sendPacket) {
        while (!stack.isEmpty()) {
            int slotWithRemainingSpace = this.getSlotWithRemainingSpace(stack);
            if (slotWithRemainingSpace == -1) {
                slotWithRemainingSpace = this.getFreeSlot();
            }
            if (slotWithRemainingSpace == -1) {
                this.player.drop(stack, false);
                break;
            }
            final int i = stack.getMaxStackSize() - this.getItem(slotWithRemainingSpace).getCount();
            if (!this.add(slotWithRemainingSpace, stack.split(i)) || !sendPacket) {
                continue;
            }
            final Player player = this.player;
            if (!(player instanceof ServerPlayer)) {
                continue;
            }
            final ServerPlayer serverPlayer = (ServerPlayer)player;
            serverPlayer.connection.send(this.createInventoryUpdatePacket(slotWithRemainingSpace));
        }
    }
    
    public ClientboundSetPlayerInventoryPacket createInventoryUpdatePacket(final int slot) {
        return new ClientboundSetPlayerInventoryPacket(slot, this.getItem(slot).copy());
    }
    
    @Override
    public ItemStack removeItem(final int index, final int count) {
        if (index < this.items.size()) {
            return ContainerHelper.removeItem(this.items, index, count);
        }
        final EquipmentSlot equipmentSlot = Inventory.EQUIPMENT_SLOT_MAPPING_ARRAY[index];
        if (equipmentSlot != null) {
            final ItemStack itemStack = this.equipment.get(equipmentSlot);
            if (!itemStack.isEmpty()) {
                return itemStack.split(count);
            }
        }
        return ItemStack.EMPTY;
    }
    
    public void removeItem(final ItemStack stack) {
        for (int i = 0; i < this.items.size(); ++i) {
            if (this.items.get(i) == stack) {
                this.items.set(i, ItemStack.EMPTY);
                return;
            }
        }
        for (final EquipmentSlot equipmentSlot : Inventory.EQUIPMENT_SLOTS_SORTED_BY_INDEX) {
            final ItemStack itemStack = this.equipment.get(equipmentSlot);
            if (itemStack == stack) {
                this.equipment.set(equipmentSlot, ItemStack.EMPTY);
                return;
            }
        }
    }
    
    @Override
    public ItemStack removeItemNoUpdate(final int index) {
        if (index < this.items.size()) {
            final ItemStack itemStack = this.items.get(index);
            this.items.set(index, ItemStack.EMPTY);
            return itemStack;
        }
        final EquipmentSlot equipmentSlot = Inventory.EQUIPMENT_SLOT_MAPPING_ARRAY[index];
        return (equipmentSlot != null) ? this.equipment.set(equipmentSlot, ItemStack.EMPTY) : ItemStack.EMPTY;
    }
    
    @Override
    public void setItem(final int index, final ItemStack stack) {
        if (index < this.items.size()) {
            this.items.set(index, stack);
        }
        final EquipmentSlot equipmentSlot = Inventory.EQUIPMENT_SLOT_MAPPING_ARRAY[index];
        if (equipmentSlot != null) {
            this.equipment.set(equipmentSlot, stack);
        }
    }
    
    public void save(final ValueOutput.TypedOutputList<ItemStackWithSlot> output) {
        for (int i = 0; i < this.items.size(); ++i) {
            final ItemStack itemStack = this.items.get(i);
            if (!itemStack.isEmpty()) {
                output.add(new ItemStackWithSlot(i, itemStack));
            }
        }
    }
    
    public void load(final ValueInput.TypedInputList<ItemStackWithSlot> input) {
        this.items.clear();
        for (final ItemStackWithSlot itemStackWithSlot : input) {
            if (itemStackWithSlot.isValidInContainer(this.items.size())) {
                this.setItem(itemStackWithSlot.slot(), itemStackWithSlot.stack());
            }
        }
    }
    
    @Override
    public int getContainerSize() {
        return this.items.size() + 7;
    }
    
    @Override
    public boolean isEmpty() {
        for (int itr = 0, len = this.items.size(); itr < len; ++itr) {
            if (!this.items.get(itr).isEmpty()) {
                return false;
            }
        }
        for (final EquipmentSlot equipmentSlot : Inventory.EQUIPMENT_SLOTS_SORTED_BY_INDEX) {
            if (!this.equipment.get(equipmentSlot).isEmpty()) {
                return false;
            }
        }
        return true;
    }
    
    @Override
    public ItemStack getItem(final int index) {
        if (index < this.items.size()) {
            return this.items.get(index);
        }
        final EquipmentSlot equipmentSlot = Inventory.EQUIPMENT_SLOT_MAPPING_ARRAY[index];
        return (equipmentSlot != null) ? this.equipment.get(equipmentSlot) : ItemStack.EMPTY;
    }
    
    @Override
    public Component getName() {
        return Inventory.DEFAULT_NAME;
    }
    
    public void dropAll() {
        for (int i = 0; i < this.items.size(); ++i) {
            final ItemStack itemStack = this.items.get(i);
            if (!itemStack.isEmpty()) {
                this.player.drop(itemStack, true, false);
                this.items.set(i, ItemStack.EMPTY);
            }
        }
        this.equipment.dropAll(this.player);
    }
    
    @Override
    public void setChanged() {
        ++this.timesChanged;
    }
    
    public int getTimesChanged() {
        return this.timesChanged;
    }
    
    @Override
    public boolean stillValid(final Player player) {
        return true;
    }
    
    @Override
    public boolean stillValid() {
        return true;
    }
    
    public boolean contains(final ItemStack stack) {
        for (int itr = 0, len = this.items.size(); itr < len; ++itr) {
            final ItemStack itemStack = this.items.get(itr);
            if (!itemStack.isEmpty() && ItemStack.isSameItemSameComponents(itemStack, stack)) {
                return true;
            }
        }
        for (final EquipmentSlot equipmentSlot : Inventory.EQUIPMENT_SLOTS_SORTED_BY_INDEX) {
            final ItemStack itemStack2 = this.equipment.get(equipmentSlot);
            if (!itemStack2.isEmpty() && ItemStack.isSameItemSameComponents(itemStack2, stack)) {
                return true;
            }
        }
        return false;
    }
    
    public boolean contains(final TagKey<Item> tag) {
        for (int itr = 0, len = this.items.size(); itr < len; ++itr) {
            final ItemStack itemStack = this.items.get(itr);
            if (!itemStack.isEmpty() && itemStack.is(tag)) {
                return true;
            }
        }
        for (final EquipmentSlot equipmentSlot : Inventory.EQUIPMENT_SLOTS_SORTED_BY_INDEX) {
            final ItemStack itemStack2 = this.equipment.get(equipmentSlot);
            if (!itemStack2.isEmpty() && itemStack2.is(tag)) {
                return true;
            }
        }
        return false;
    }
    
    public boolean contains(final Predicate<ItemStack> predicate) {
        for (int itr = 0, len = this.items.size(); itr < len; ++itr) {
            final ItemStack itemStack = this.items.get(itr);
            if (predicate.test(itemStack)) {
                return true;
            }
        }
        for (final EquipmentSlot equipmentSlot : Inventory.EQUIPMENT_SLOTS_SORTED_BY_INDEX) {
            final ItemStack itemStack2 = this.equipment.get(equipmentSlot);
            if (predicate.test(itemStack2)) {
                return true;
            }
        }
        return false;
    }
    
    public void replaceWith(final Inventory playerInventory) {
        for (int i = 0; i < this.getContainerSize(); ++i) {
            this.setItem(i, playerInventory.getItem(i));
        }
        this.setSelectedSlot(playerInventory.getSelectedSlot());
    }
    
    @Override
    public void clearContent() {
        this.items.clear();
        this.equipment.clear();
    }
    
    public void fillStackedContents(final StackedItemContents contents) {
        for (int itr = 0, len = this.items.size(); itr < len; ++itr) {
            contents.accountSimpleStack(this.items.get(itr));
        }
    }
    
    public ItemStack removeFromSelected(final boolean removeStack) {
        final ItemStack selectedItem = this.getSelectedItem();
        return selectedItem.isEmpty() ? ItemStack.EMPTY : this.removeItem(this.selected, removeStack ? selectedItem.getCount() : 1);
    }
    
    static {
        EQUIPMENT_SLOT_MAPPING_ARRAY = new EquipmentSlot[54];
        final Map<Integer, EquipmentSlot> mapping = Map.ofEntries(Map.entry(EquipmentSlot.FEET.getIndex(36), EquipmentSlot.FEET), Map.entry(EquipmentSlot.LEGS.getIndex(36), EquipmentSlot.LEGS), Map.entry(EquipmentSlot.CHEST.getIndex(36), EquipmentSlot.CHEST), Map.entry(EquipmentSlot.HEAD.getIndex(36), EquipmentSlot.HEAD), Map.entry(40, EquipmentSlot.OFFHAND), Map.entry(41, EquipmentSlot.BODY), Map.entry(42, EquipmentSlot.SADDLE));
        EQUIPMENT_SLOT_MAPPING = (Int2ObjectMap)new Int2ObjectArrayMap((Map)mapping);
        mapping.forEach((index, slot) -> Inventory.EQUIPMENT_SLOT_MAPPING_ARRAY[index] = slot);
        DEFAULT_NAME = Component.translatable("container.inventory");
        EQUIPMENT_SLOTS_SORTED_BY_INDEX = new EquipmentSlot[7];
        int pos = 0;
        for (int itr = 36; itr <= 42; ++itr) {
            Inventory.EQUIPMENT_SLOTS_SORTED_BY_INDEX[pos++] = Inventory.EQUIPMENT_SLOT_MAPPING_ARRAY[itr];
        }
    }
}
