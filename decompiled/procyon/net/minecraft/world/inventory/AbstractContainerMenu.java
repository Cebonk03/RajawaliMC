// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.inventory;

import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.bukkit.inventory.BlockInventoryHolder;
import java.util.OptionalInt;
import com.google.common.collect.Table;
import com.google.common.collect.HashBasedTable;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.flag.FeatureFlagSet;
import java.util.Optional;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.Map;
import net.minecraft.world.entity.player.Inventory;
import org.bukkit.event.inventory.InventoryType;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.server.level.ServerPlayer;
import org.bukkit.event.Event;
import org.bukkit.event.inventory.InventoryDragEvent;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import java.util.HashMap;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.CrashReport;
import net.minecraft.world.item.BundleItem;
import net.minecraft.network.HashedStack;
import com.universeprojects.config.UniverseConfig;
import java.util.function.Supplier;
import com.google.common.base.Suppliers;
import java.util.Objects;
import java.util.Iterator;
import net.minecraft.world.InteractionHand;
import java.util.ArrayList;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.Container;
import com.google.common.collect.Sets;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import com.google.common.collect.Lists;
import com.google.common.base.Preconditions;
import org.bukkit.craftbukkit.inventory.CraftInventory;
import org.bukkit.craftbukkit.entity.CraftHumanEntity;
import org.bukkit.inventory.InventoryView;
import net.minecraft.network.chat.Component;
import java.util.Set;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;
import org.slf4j.Logger;

public abstract class AbstractContainerMenu
{
    private static final Logger LOGGER;
    public static final int SLOT_CLICKED_OUTSIDE = -999;
    public static final int QUICKCRAFT_TYPE_CHARITABLE = 0;
    public static final int QUICKCRAFT_TYPE_GREEDY = 1;
    public static final int QUICKCRAFT_TYPE_CLONE = 2;
    public static final int QUICKCRAFT_HEADER_START = 0;
    public static final int QUICKCRAFT_HEADER_CONTINUE = 1;
    public static final int QUICKCRAFT_HEADER_END = 2;
    public static final int CARRIED_SLOT_SIZE = Integer.MAX_VALUE;
    public static final int SLOTS_PER_ROW = 9;
    public static final int SLOT_SIZE = 18;
    public NonNullList<ItemStack> lastSlots;
    public NonNullList<Slot> slots;
    public List<DataSlot> dataSlots;
    private ItemStack carried;
    public NonNullList<RemoteSlot> remoteSlots;
    public IntList remoteDataSlots;
    private RemoteSlot remoteCarried;
    private int stateId;
    public final MenuType<?> menuType;
    public final int containerId;
    public int quickcraftType;
    public int quickcraftStatus;
    public final Set<Slot> quickcraftSlots;
    private final List<ContainerListener> containerListeners;
    private ContainerSynchronizer synchronizer;
    private boolean suppressRemoteUpdates;
    public boolean checkReachable;
    private Component title;
    
    public abstract InventoryView getBukkitView();
    
    public void transferTo(final AbstractContainerMenu other, final CraftHumanEntity player) {
        final InventoryView source = this.getBukkitView();
        final InventoryView destination = other.getBukkitView();
        ((CraftInventory)source.getTopInventory()).getInventory().onClose(player);
        ((CraftInventory)source.getBottomInventory()).getInventory().onClose(player);
        ((CraftInventory)destination.getTopInventory()).getInventory().onOpen(player);
        ((CraftInventory)destination.getBottomInventory()).getInventory().onOpen(player);
    }
    
    public final Component getTitle() {
        if (this.title == null) {
            return Component.empty();
        }
        return this.title;
    }
    
    public final void setTitle(final Component title) {
        Preconditions.checkState(this.title == null, (Object)"Title already set");
        this.title = title;
    }
    
    public void startOpen() {
    }
    
    protected AbstractContainerMenu(final MenuType<?> menuType, final int containerId) {
        this.lastSlots = NonNullList.create();
        this.slots = NonNullList.create();
        this.dataSlots = (List<DataSlot>)Lists.newArrayList();
        this.carried = ItemStack.EMPTY;
        this.remoteSlots = NonNullList.create();
        this.remoteDataSlots = new IntArrayList();
        this.remoteCarried = RemoteSlot.PLACEHOLDER;
        this.quickcraftType = -1;
        this.quickcraftSlots = (Set<Slot>)Sets.newHashSet();
        this.containerListeners = (List<ContainerListener>)Lists.newArrayList();
        this.checkReachable = true;
        this.menuType = menuType;
        this.containerId = containerId;
    }
    
    protected void addInventoryHotbarSlots(final Container container, final int x, final int y) {
        for (int i = 0; i < 9; ++i) {
            this.addSlot(new Slot(container, i, x + i * 18, y));
        }
    }
    
    protected void addInventoryExtendedSlots(final Container container, final int x, final int y) {
        for (int i = 0; i < 3; ++i) {
            for (int i2 = 0; i2 < 9; ++i2) {
                this.addSlot(new Slot(container, i2 + (i + 1) * 9, x + i2 * 18, y + i * 18));
            }
        }
    }
    
    protected void addStandardInventorySlots(final Container container, final int x, final int y) {
        this.addInventoryExtendedSlots(container, x, y);
        final int i = 4;
        final int i2 = 58;
        this.addInventoryHotbarSlots(container, x, y + 58);
    }
    
    protected static boolean stillValid(final ContainerLevelAccess access, final Player player, final Block targetBlock) {
        return access.evaluate((level, pos) -> level.getBlockState(pos).is(targetBlock) && player.isWithinBlockInteractionRange(pos, 4.0), Boolean.valueOf(true));
    }
    
    public MenuType<?> getType() {
        if (this.menuType == null) {
            throw new UnsupportedOperationException("Unable to construct this menu by type");
        }
        return this.menuType;
    }
    
    protected static void checkContainerSize(final Container container, final int minSize) {
        final int containerSize = container.getContainerSize();
        if (containerSize < minSize) {
            throw new IllegalArgumentException("Container size " + containerSize + " is smaller than expected " + minSize);
        }
    }
    
    protected static void checkContainerDataCount(final ContainerData intArray, final int minSize) {
        final int count = intArray.getCount();
        if (count < minSize) {
            throw new IllegalArgumentException("Container data count " + count + " is smaller than expected " + minSize);
        }
    }
    
    public boolean isValidSlotIndex(final int slotIndex) {
        return slotIndex == -1 || slotIndex == -999 || slotIndex < this.slots.size();
    }
    
    protected Slot addSlot(final Slot slot) {
        slot.index = this.slots.size();
        this.slots.add(slot);
        this.lastSlots.add(ItemStack.EMPTY);
        this.remoteSlots.add((this.synchronizer != null) ? this.synchronizer.createSlot() : RemoteSlot.PLACEHOLDER);
        return slot;
    }
    
    protected DataSlot addDataSlot(final DataSlot slot) {
        this.dataSlots.add(slot);
        this.remoteDataSlots.add(0);
        return slot;
    }
    
    protected void addDataSlots(final ContainerData array) {
        for (int i = 0; i < array.getCount(); ++i) {
            this.addDataSlot(DataSlot.forContainer(array, i));
        }
    }
    
    public void addSlotListener(final ContainerListener listener) {
        if (!this.containerListeners.contains(listener)) {
            this.containerListeners.add(listener);
            this.broadcastChanges();
        }
    }
    
    public void setSynchronizer(final ContainerSynchronizer synchronizer) {
        this.synchronizer = synchronizer;
        this.remoteCarried = synchronizer.createSlot();
        this.remoteSlots.replaceAll(remoteSlot -> synchronizer.createSlot());
        this.sendAllDataToRemote();
    }
    
    public void sendAllDataToRemote() {
        final List<ItemStack> list = new ArrayList<ItemStack>(this.slots.size());
        for (int i = 0, size = this.slots.size(); i < size; ++i) {
            final ItemStack item = this.slots.get(i).getItem();
            list.add(item.copyForPacket());
            this.remoteSlots.get(i).force(item);
        }
        final ItemStack carried = this.getCarried();
        this.remoteCarried.force(carried);
        for (int size2 = 0, size3 = this.dataSlots.size(); size2 < size3; ++size2) {
            this.remoteDataSlots.set(size2, this.dataSlots.get(size2).get());
        }
        if (this.synchronizer != null) {
            this.synchronizer.sendInitialData(this, list, carried.copyForPacket(), this.remoteDataSlots.toIntArray());
            this.synchronizer.sendOffHandSlotChange();
        }
    }
    
    public void forceHeldSlot(final InteractionHand hand) {
        this.sendAllDataToRemote();
    }
    
    public void forceHeldSlotAndArmor(final InteractionHand hand) {
        this.sendAllDataToRemote();
    }
    
    public void forceSlot(final Container container, final int slot) {
        final int slotsIndex = this.findSlot(container, slot).orElse(-1);
        if (slotsIndex == -1) {
            return;
        }
        final ItemStack item = this.slots.get(slotsIndex).getItem();
        this.remoteSlots.get(slotsIndex).force(item);
        if (this.synchronizer != null) {
            this.synchronizer.sendSlotChange(this, slotsIndex, item.copyForPacket());
        }
    }
    
    public void broadcastCarriedItem() {
        final ItemStack carried = this.getCarried();
        this.remoteCarried.force(carried);
        if (this.synchronizer != null) {
            this.synchronizer.sendCarriedChange(this, carried.copyForPacket());
        }
    }
    
    public void removeSlotListener(final ContainerListener listener) {
        this.containerListeners.remove(listener);
    }
    
    public NonNullList<ItemStack> getItems() {
        final NonNullList<ItemStack> list = NonNullList.create();
        for (final Slot slot : this.slots) {
            list.add(slot.getItem());
        }
        return list;
    }
    
    private void broadcastChangesAsynchronously() {
        for (int i = 0; i < this.slots.size(); ++i) {
            final ItemStack item2;
            final ItemStack item = item2 = this.slots.get(i).getItem();
            Objects.requireNonNull(item2);
            final Supplier<ItemStack> supplier = Suppliers.memoize(item2::copy);
            this.triggerSlotListeners(i, item, supplier);
            this.synchronizeSlotToRemote(i, item, supplier);
        }
        this.synchronizeCarriedToRemote();
        for (int i = 0; i < this.dataSlots.size(); ++i) {
            final DataSlot dataSlot = this.dataSlots.get(i);
            final int i2 = dataSlot.get();
            if (dataSlot.checkAndClearUpdateFlag()) {
                this.updateDataSlotListeners(i, i2);
            }
            this.synchronizeDataSlotToRemote(i, i2);
        }
    }
    
    public void broadcastChanges() {
        if (UniverseConfig.enableAsynchronousInventoryUpdates) {
            Thread.ofVirtual().name("universe-inventory-thread").start(this::broadcastChangesAsynchronously);
            return;
        }
        for (int i = 0; i < this.slots.size(); ++i) {
            final ItemStack item2;
            final ItemStack item = item2 = this.slots.get(i).getItem();
            Objects.requireNonNull(item2);
            final Supplier<ItemStack> supplier = Suppliers.memoize(item2::copy);
            this.triggerSlotListeners(i, item, supplier);
            this.synchronizeSlotToRemote(i, item, supplier);
        }
        this.synchronizeCarriedToRemote();
        for (int i = 0; i < this.dataSlots.size(); ++i) {
            final DataSlot dataSlot = this.dataSlots.get(i);
            final int i2 = dataSlot.get();
            if (dataSlot.checkAndClearUpdateFlag()) {
                this.updateDataSlotListeners(i, i2);
            }
            this.synchronizeDataSlotToRemote(i, i2);
        }
    }
    
    public void broadcastFullState() {
        for (int i = 0; i < this.slots.size(); ++i) {
            final ItemStack item = this.slots.get(i).getItem();
            final int slotIndex = i;
            final ItemStack stack = item;
            final ItemStack obj = item;
            Objects.requireNonNull(obj);
            this.triggerSlotListeners(slotIndex, stack, obj::copy);
        }
        for (int i = 0; i < this.dataSlots.size(); ++i) {
            final DataSlot dataSlot = this.dataSlots.get(i);
            if (dataSlot.checkAndClearUpdateFlag()) {
                this.updateDataSlotListeners(i, dataSlot.get());
            }
        }
        this.sendAllDataToRemote();
    }
    
    private void updateDataSlotListeners(final int slotIndex, final int value) {
        for (final ContainerListener containerListener : this.containerListeners) {
            containerListener.dataChanged(this, slotIndex, value);
        }
    }
    
    public void triggerSlotListeners(final int slotIndex, final ItemStack stack, final Supplier<ItemStack> supplier) {
        final ItemStack itemStack = this.lastSlots.get(slotIndex);
        if (!ItemStack.matches(itemStack, stack)) {
            final ItemStack itemStack2 = supplier.get();
            this.lastSlots.set(slotIndex, itemStack2);
            for (final ContainerListener containerListener : this.containerListeners) {
                containerListener.slotChanged(this, slotIndex, itemStack, itemStack2);
            }
        }
    }
    
    public void synchronizeSlotToRemote(final int slotIndex, final ItemStack stack, final Supplier<ItemStack> supplier) {
        if (!this.suppressRemoteUpdates) {
            final RemoteSlot remoteSlot = this.remoteSlots.get(slotIndex);
            if (!remoteSlot.matches(stack)) {
                remoteSlot.force(stack);
                if (this.synchronizer != null) {
                    this.synchronizer.sendSlotChange(this, slotIndex, supplier.get());
                }
            }
        }
    }
    
    private void synchronizeDataSlotToRemote(final int slotIndex, final int value) {
        if (!this.suppressRemoteUpdates) {
            final int _int = this.remoteDataSlots.getInt(slotIndex);
            if (_int != value) {
                this.remoteDataSlots.set(slotIndex, value);
                if (this.synchronizer != null) {
                    this.synchronizer.sendDataChange(this, slotIndex, value);
                }
            }
        }
    }
    
    private void synchronizeCarriedToRemote() {
        if (!this.suppressRemoteUpdates) {
            final ItemStack carried = this.getCarried();
            if (!this.remoteCarried.matches(carried)) {
                this.remoteCarried.force(carried);
                if (this.synchronizer != null) {
                    this.synchronizer.sendCarriedChange(this, carried.copy());
                }
            }
        }
    }
    
    public void setRemoteSlot(final int slot, final ItemStack stack) {
        this.remoteSlots.get(slot).force(stack);
    }
    
    public void setRemoteSlotUnsafe(final int slot, final HashedStack stack) {
        if (slot >= 0 && slot < this.remoteSlots.size()) {
            this.remoteSlots.get(slot).receive(stack);
        }
        else {
            AbstractContainerMenu.LOGGER.debug("Incorrect slot index: {} available slots: {}", (Object)slot, this.remoteSlots.size());
        }
    }
    
    public void setRemoteCarried(final HashedStack stack) {
        this.remoteCarried.receive(stack);
    }
    
    public boolean clickMenuButton(final Player player, final int id) {
        return false;
    }
    
    public Slot getSlot(final int slotIndex) {
        return this.slots.get(slotIndex);
    }
    
    public abstract ItemStack quickMoveStack(final Player p0, final int p1);
    
    public void setSelectedBundleItemIndex(final int slotIndex, final int bundleItemIndex) {
        if (slotIndex >= 0 && slotIndex < this.slots.size()) {
            final ItemStack item = this.slots.get(slotIndex).getItem();
            BundleItem.toggleSelectedItem(item, bundleItemIndex);
        }
    }
    
    public void clicked(final int slotIndex, final int button, final ClickType clickType, final Player player) {
        try {
            this.doClick(slotIndex, button, clickType, player);
        }
        catch (final Exception var8) {
            final CrashReport crashReport = CrashReport.forThrowable(var8, "Container click");
            final CrashReportCategory crashReportCategory = crashReport.addCategory("Click info");
            crashReportCategory.setDetail("Menu Type", () -> (this.menuType != null) ? BuiltInRegistries.MENU.getKey(this.menuType).toString() : "<no type>");
            crashReportCategory.setDetail("Menu Class", () -> this.getClass().getCanonicalName());
            crashReportCategory.setDetail("Slot Count", this.slots.size());
            crashReportCategory.setDetail("Slot", slotIndex);
            crashReportCategory.setDetail("Button", button);
            crashReportCategory.setDetail("Type", clickType);
            throw new ReportedException(crashReport);
        }
    }
    
    private void doClick(final int slotIndex, final int button, final ClickType clickType, final Player player) {
        final Inventory inventory = player.getInventory();
        if (clickType == ClickType.QUICK_CRAFT) {
            final int i = this.quickcraftStatus;
            this.quickcraftStatus = getQuickcraftHeader(button);
            if ((i != 1 || this.quickcraftStatus != 2) && i != this.quickcraftStatus) {
                this.resetQuickCraft();
            }
            else if (this.getCarried().isEmpty()) {
                this.resetQuickCraft();
            }
            else if (this.quickcraftStatus == 0) {
                this.quickcraftType = getQuickcraftType(button);
                if (isValidQuickcraftType(this.quickcraftType, player)) {
                    this.quickcraftStatus = 1;
                    this.quickcraftSlots.clear();
                }
                else {
                    this.resetQuickCraft();
                }
            }
            else if (this.quickcraftStatus == 1) {
                if (slotIndex < 0) {
                    return;
                }
                final Slot slot = this.slots.get(slotIndex);
                final ItemStack carried = this.getCarried();
                if (canItemQuickReplace(slot, carried, true) && slot.mayPlace(carried) && (this.quickcraftType == 2 || carried.getCount() > this.quickcraftSlots.size()) && this.canDragTo(slot)) {
                    this.quickcraftSlots.add(slot);
                }
            }
            else if (this.quickcraftStatus == 2) {
                if (!this.quickcraftSlots.isEmpty()) {
                    if (this.quickcraftSlots.size() == 1) {
                        final int i2 = this.quickcraftSlots.iterator().next().index;
                        this.resetQuickCraft();
                        this.doClick(i2, this.quickcraftType, ClickType.PICKUP, player);
                        return;
                    }
                    final ItemStack itemStack = this.getCarried().copy();
                    if (itemStack.isEmpty()) {
                        this.resetQuickCraft();
                        return;
                    }
                    int count = this.getCarried().getCount();
                    final Int2ObjectMap<ItemStack> draggedSlots = new Int2ObjectOpenHashMap<ItemStack>();
                    for (final Slot slot2 : this.quickcraftSlots) {
                        final ItemStack carried2 = this.getCarried();
                        if (slot2 != null && canItemQuickReplace(slot2, carried2, true) && slot2.mayPlace(carried2) && (this.quickcraftType == 2 || carried2.getCount() >= this.quickcraftSlots.size()) && this.canDragTo(slot2)) {
                            final int i3 = slot2.hasItem() ? slot2.getItem().getCount() : 0;
                            final int min = Math.min(itemStack.getMaxStackSize(), slot2.getMaxStackSize(itemStack));
                            final int min2 = Math.min(getQuickCraftPlaceCount(this.quickcraftSlots, this.quickcraftType, itemStack) + i3, min);
                            count -= min2 - i3;
                            draggedSlots.put(slot2.index, itemStack.copyWithCount(min2));
                        }
                    }
                    final InventoryView view = this.getBukkitView();
                    final org.bukkit.inventory.ItemStack newCarried = CraftItemStack.asCraftMirror(itemStack);
                    newCarried.setAmount(count);
                    final Map<Integer, org.bukkit.inventory.ItemStack> eventMap = new HashMap<Integer, org.bukkit.inventory.ItemStack>();
                    for (final Int2ObjectMap.Entry<ItemStack> entry : draggedSlots.int2ObjectEntrySet()) {
                        eventMap.put(entry.getIntKey(), CraftItemStack.asBukkitCopy(entry.getValue()));
                    }
                    final ItemStack oldCarried = this.getCarried();
                    this.setCarried(CraftItemStack.asNMSCopy(newCarried));
                    final InventoryDragEvent event = new InventoryDragEvent(view, newCarried, CraftItemStack.asBukkitCopy(oldCarried), this.quickcraftType == 1, eventMap);
                    event.callEvent();
                    if (event.getResult() != Event.Result.DENY) {
                        for (final Int2ObjectMap.Entry<ItemStack> entry2 : draggedSlots.int2ObjectEntrySet()) {
                            view.setItem(entry2.getIntKey(), CraftItemStack.asBukkitCopy(entry2.getValue()));
                        }
                        this.setCarried(CraftItemStack.asNMSCopy(event.getCursor()));
                    }
                    else {
                        this.setCarried(oldCarried);
                    }
                }
                this.resetQuickCraft();
            }
            else {
                this.resetQuickCraft();
            }
        }
        else if (this.quickcraftStatus != 0) {
            this.resetQuickCraft();
        }
        else if ((clickType == ClickType.PICKUP || clickType == ClickType.QUICK_MOVE) && (button == 0 || button == 1)) {
            final ClickAction clickAction = (button == 0) ? ClickAction.PRIMARY : ClickAction.SECONDARY;
            if (slotIndex == -999) {
                if (!this.getCarried().isEmpty()) {
                    if (clickAction == ClickAction.PRIMARY) {
                        final ItemStack carried3 = this.getCarried();
                        this.setCarried(ItemStack.EMPTY);
                        player.drop(carried3, true);
                    }
                    else {
                        player.drop(this.getCarried().split(1), true);
                    }
                }
            }
            else if (clickType == ClickType.QUICK_MOVE) {
                if (slotIndex < 0) {
                    return;
                }
                final Slot slot = this.slots.get(slotIndex);
                if (!slot.mayPickup(player)) {
                    return;
                }
                for (ItemStack carried = this.quickMoveStack(player, slotIndex); !carried.isEmpty() && ItemStack.isSameItem(slot.getItem(), carried); carried = this.quickMoveStack(player, slotIndex)) {}
            }
            else {
                if (slotIndex < 0) {
                    return;
                }
                final Slot slot = this.slots.get(slotIndex);
                final ItemStack carried = slot.getItem();
                final ItemStack carried4 = this.getCarried();
                player.updateTutorialInventoryAction(carried4, slot.getItem(), clickAction);
                if (!this.tryItemClickBehaviourOverride(player, clickAction, slot, carried, carried4)) {
                    if (carried.isEmpty()) {
                        if (!carried4.isEmpty()) {
                            final int i4 = (clickAction == ClickAction.PRIMARY) ? carried4.getCount() : 1;
                            this.setCarried(slot.safeInsert(carried4, i4));
                        }
                    }
                    else if (slot.mayPickup(player)) {
                        if (carried4.isEmpty()) {
                            final int i4 = (clickAction == ClickAction.PRIMARY) ? carried.getCount() : ((carried.getCount() + 1) / 2);
                            final Optional<ItemStack> optional = slot.tryRemove(i4, Integer.MAX_VALUE, player);
                            final ItemStack itemStack2;
                            optional.ifPresent(itemStack2 -> {
                                this.setCarried(itemStack2);
                                slot.onTake(player, itemStack2);
                                return;
                            });
                        }
                        else if (slot.mayPlace(carried4)) {
                            if (ItemStack.isSameItemSameComponents(carried, carried4)) {
                                final int i4 = (clickAction == ClickAction.PRIMARY) ? carried4.getCount() : 1;
                                this.setCarried(slot.safeInsert(carried4, i4));
                            }
                            else if (carried4.getCount() <= slot.getMaxStackSize(carried4)) {
                                this.setCarried(carried);
                                slot.setByPlayer(carried4);
                            }
                        }
                        else if (ItemStack.isSameItemSameComponents(carried, carried4)) {
                            final Optional<ItemStack> optional2 = slot.tryRemove(carried.getCount(), carried4.getMaxStackSize() - carried4.getCount(), player);
                            final ItemStack carried2;
                            final ItemStack itemStack2;
                            optional2.ifPresent(itemStack2 -> {
                                carried2.grow(itemStack2.getCount());
                                slot.onTake(player, itemStack2);
                                return;
                            });
                        }
                    }
                }
                slot.setChanged();
                if (player instanceof final ServerPlayer serverPlayer) {
                    if (slot.getMaxStackSize() != 99) {
                        serverPlayer.connection.send(new ClientboundContainerSetSlotPacket(this.containerId, this.incrementStateId(), slot.index, slot.getItem()));
                        if (this.getBukkitView().getType() == InventoryType.WORKBENCH || this.getBukkitView().getType() == InventoryType.CRAFTING) {
                            serverPlayer.connection.send(new ClientboundContainerSetSlotPacket(this.containerId, this.incrementStateId(), 0, this.getSlot(0).getItem()));
                        }
                    }
                }
            }
        }
        else if (clickType == ClickType.SWAP && ((button >= 0 && button < 9) || button == 40)) {
            if (slotIndex < 0) {
                return;
            }
            final ItemStack item = inventory.getItem(button);
            final Slot slot = this.slots.get(slotIndex);
            final ItemStack carried = slot.getItem();
            if (!item.isEmpty() || !carried.isEmpty()) {
                if (item.isEmpty()) {
                    if (slot.mayPickup(player)) {
                        inventory.setItem(button, carried);
                        slot.onSwapCraft(carried.getCount());
                        slot.setByPlayer(ItemStack.EMPTY);
                        slot.onTake(player, carried);
                    }
                }
                else if (carried.isEmpty()) {
                    if (slot.mayPlace(item)) {
                        final int maxStackSize = slot.getMaxStackSize(item);
                        if (item.getCount() > maxStackSize) {
                            slot.setByPlayer(item.split(maxStackSize));
                        }
                        else {
                            inventory.setItem(button, ItemStack.EMPTY);
                            slot.setByPlayer(item);
                        }
                    }
                }
                else if (slot.mayPickup(player) && slot.mayPlace(item)) {
                    final int maxStackSize = slot.getMaxStackSize(item);
                    if (item.getCount() > maxStackSize) {
                        slot.setByPlayer(item.split(maxStackSize));
                        slot.onTake(player, carried);
                        if (!inventory.add(carried)) {
                            player.drop(carried, true);
                        }
                    }
                    else {
                        inventory.setItem(button, carried);
                        slot.setByPlayer(item);
                        slot.onTake(player, carried);
                    }
                }
            }
        }
        else if (clickType == ClickType.CLONE && player.hasInfiniteMaterials() && this.getCarried().isEmpty() && slotIndex >= 0) {
            final Slot slot3 = this.slots.get(slotIndex);
            if (slot3.hasItem()) {
                final ItemStack itemStack = slot3.getItem();
                this.setCarried(itemStack.copyWithCount(itemStack.getMaxStackSize()));
            }
        }
        else if (clickType == ClickType.THROW && this.getCarried().isEmpty() && slotIndex >= 0) {
            final Slot slot3 = this.slots.get(slotIndex);
            final int i2 = (button == 0) ? 1 : slot3.getItem().getCount();
            if (!player.canDropItems()) {
                return;
            }
            ItemStack carried = slot3.safeTake(i2, Integer.MAX_VALUE, player);
            player.drop(carried, true);
            player.handleCreativeModeItemDrop(carried);
            if (button == 1) {
                while (!carried.isEmpty() && ItemStack.isSameItem(slot3.getItem(), carried)) {
                    if (!player.canDropItems()) {
                        return;
                    }
                    carried = slot3.safeTake(i2, Integer.MAX_VALUE, player);
                    if (player.drop(carried, true) == null) {
                        break;
                    }
                    player.handleCreativeModeItemDrop(carried);
                }
            }
        }
        else if (clickType == ClickType.PICKUP_ALL && slotIndex >= 0) {
            final Slot slot2x = this.slots.get(slotIndex);
            final ItemStack itemStack = this.getCarried();
            if (!itemStack.isEmpty() && (!slot2x.hasItem() || !slot2x.mayPickup(player))) {
                final int count = (button == 0) ? 0 : (this.slots.size() - 1);
                final int maxStackSize = (button == 0) ? 1 : -1;
                for (int i4 = 0; i4 < 2; ++i4) {
                    for (int i5 = count; i5 >= 0 && i5 < this.slots.size() && itemStack.getCount() < itemStack.getMaxStackSize(); i5 += maxStackSize) {
                        final Slot slot4 = this.slots.get(i5);
                        if (slot4.hasItem() && canItemQuickReplace(slot4, itemStack, true) && slot4.mayPickup(player) && this.canTakeItemForPickAll(itemStack, slot4)) {
                            final ItemStack item2 = slot4.getItem();
                            if (i4 != 0 || item2.getCount() != item2.getMaxStackSize()) {
                                final ItemStack itemStack2 = slot4.safeTake(item2.getCount(), itemStack.getMaxStackSize() - itemStack.getCount(), player);
                                itemStack.grow(itemStack2.getCount());
                            }
                        }
                    }
                }
            }
        }
    }
    
    private boolean tryItemClickBehaviourOverride(final Player player, final ClickAction action, final Slot slot, final ItemStack clickedItem, final ItemStack carriedItem) {
        final FeatureFlagSet featureFlagSet = player.level().enabledFeatures();
        return (carriedItem.isItemEnabled(featureFlagSet) && carriedItem.overrideStackedOnOther(slot, action, player)) || (clickedItem.isItemEnabled(featureFlagSet) && clickedItem.overrideOtherStackedOnMe(carriedItem, slot, action, player, this.createCarriedSlotAccess()));
    }
    
    private SlotAccess createCarriedSlotAccess() {
        return new SlotAccess() {
            @Override
            public ItemStack get() {
                return AbstractContainerMenu.this.getCarried();
            }
            
            @Override
            public boolean set(final ItemStack carried) {
                AbstractContainerMenu.this.setCarried(carried);
                return true;
            }
        };
    }
    
    public boolean canTakeItemForPickAll(final ItemStack stack, final Slot slot) {
        return true;
    }
    
    public void removed(final Player player) {
        if (player instanceof ServerPlayer) {
            final ItemStack carried = this.getCarried();
            if (!carried.isEmpty()) {
                this.setCarried(ItemStack.EMPTY);
                dropOrPlaceInInventory(player, carried);
            }
        }
    }
    
    private static void dropOrPlaceInInventory(final Player player, final ItemStack stack) {
        final boolean flag = player.isRemoved() && player.getRemovalReason() != Entity.RemovalReason.CHANGED_DIMENSION;
        boolean b = false;
        Label_0049: {
            if (player instanceof final ServerPlayer serverPlayer) {
                if (serverPlayer.hasDisconnected()) {
                    b = true;
                    break Label_0049;
                }
            }
            b = false;
        }
        final boolean flag2 = b;
        if (flag || flag2) {
            player.drop(stack, false);
        }
        else if (player instanceof ServerPlayer) {
            player.getInventory().placeItemBackInInventory(stack);
        }
    }
    
    protected void clearContainer(final Player player, final Container container) {
        for (int i = 0; i < container.getContainerSize(); ++i) {
            dropOrPlaceInInventory(player, container.removeItemNoUpdate(i));
        }
    }
    
    public void slotsChanged(final Container container) {
        this.broadcastChanges();
    }
    
    public void setItem(final int slotIndex, final int stateId, final ItemStack stack) {
        this.getSlot(slotIndex).set(stack);
        this.stateId = stateId;
    }
    
    public void initializeContents(final int stateId, final List<ItemStack> items, final ItemStack carried) {
        for (int i = 0; i < items.size(); ++i) {
            this.getSlot(i).set(items.get(i));
        }
        this.carried = carried;
        this.stateId = stateId;
    }
    
    public void setData(final int id, final int data) {
        this.dataSlots.get(id).set(data);
    }
    
    public abstract boolean stillValid(final Player p0);
    
    protected boolean moveItemStackTo(final ItemStack stack, final int startIndex, final int endIndex, final boolean reverseDirection) {
        return this.moveItemStackTo(stack, startIndex, endIndex, reverseDirection, false);
    }
    
    protected boolean moveItemStackTo(ItemStack stack, final int startIndex, final int endIndex, final boolean reverseDirection, final boolean isCheck) {
        if (isCheck) {
            stack = stack.copy();
        }
        boolean flag = false;
        int i = startIndex;
        if (reverseDirection) {
            i = endIndex - 1;
        }
        if (stack.isStackable()) {
            while (!stack.isEmpty()) {
                if (reverseDirection) {
                    if (i < startIndex) {
                        break;
                    }
                }
                else if (i >= endIndex) {
                    break;
                }
                final Slot slot = this.slots.get(i);
                ItemStack item = slot.getItem();
                if (isCheck) {
                    item = item.copy();
                }
                if (!item.isEmpty() && ItemStack.isSameItemSameComponents(stack, item)) {
                    final int i2 = item.getCount() + stack.getCount();
                    final int maxStackSize = slot.getMaxStackSize(item);
                    if (i2 <= maxStackSize) {
                        stack.setCount(0);
                        item.setCount(i2);
                        if (!isCheck) {
                            slot.setChanged();
                        }
                        flag = true;
                    }
                    else if (item.getCount() < maxStackSize) {
                        stack.shrink(maxStackSize - item.getCount());
                        item.setCount(maxStackSize);
                        if (!isCheck) {
                            slot.setChanged();
                        }
                        flag = true;
                    }
                }
                if (reverseDirection) {
                    --i;
                }
                else {
                    ++i;
                }
            }
        }
        if (!stack.isEmpty()) {
            if (reverseDirection) {
                i = endIndex - 1;
            }
            else {
                i = startIndex;
            }
            while (true) {
                if (reverseDirection) {
                    if (i < startIndex) {
                        break;
                    }
                }
                else if (i >= endIndex) {
                    break;
                }
                final Slot slotx = this.slots.get(i);
                ItemStack itemx = slotx.getItem();
                if (isCheck) {
                    itemx = itemx.copy();
                }
                if (itemx.isEmpty() && slotx.mayPlace(stack)) {
                    final int i2 = slotx.getMaxStackSize(stack);
                    if (isCheck) {
                        stack.shrink(Math.min(stack.getCount(), i2));
                    }
                    else {
                        slotx.setByPlayer(stack.split(Math.min(stack.getCount(), i2)));
                        slotx.setChanged();
                    }
                    flag = true;
                    break;
                }
                if (reverseDirection) {
                    --i;
                }
                else {
                    ++i;
                }
            }
        }
        return flag;
    }
    
    public static int getQuickcraftType(final int eventButton) {
        return eventButton >> 2 & 0x3;
    }
    
    public static int getQuickcraftHeader(final int clickedButton) {
        return clickedButton & 0x3;
    }
    
    public static int getQuickcraftMask(final int quickCraftingHeader, final int quickCraftingType) {
        return (quickCraftingHeader & 0x3) | (quickCraftingType & 0x3) << 2;
    }
    
    public static boolean isValidQuickcraftType(final int dragMode, final Player player) {
        return dragMode == 0 || dragMode == 1 || (dragMode == 2 && player.hasInfiniteMaterials());
    }
    
    public void resetQuickCraft() {
        this.quickcraftStatus = 0;
        this.quickcraftSlots.clear();
    }
    
    public static boolean canItemQuickReplace(final Slot slot, final ItemStack stack, final boolean stackSizeMatters) {
        final boolean flag = slot == null || !slot.hasItem();
        return (!flag && ItemStack.isSameItemSameComponents(stack, slot.getItem())) ? (slot.getItem().getCount() + (stackSizeMatters ? 0 : stack.getCount()) <= stack.getMaxStackSize()) : flag;
    }
    
    public static int getQuickCraftPlaceCount(final Set<Slot> slots, final int type, final ItemStack stack) {
        return switch (type) {
            case 0 -> Mth.floor(stack.getCount() / (float)slots.size());
            case 1 -> 1;
            case 2 -> stack.getMaxStackSize();
            default -> stack.getCount();
        };
    }
    
    public boolean canDragTo(final Slot slot) {
        return true;
    }
    
    public static int getRedstoneSignalFromBlockEntity(final BlockEntity blockEntity) {
        return (blockEntity instanceof Container) ? getRedstoneSignalFromContainer((Container)blockEntity) : 0;
    }
    
    public static int getRedstoneSignalFromContainer(final Container container) {
        if (container == null) {
            return 0;
        }
        float f = 0.0f;
        for (int i = 0; i < container.getContainerSize(); ++i) {
            final ItemStack item = container.getItem(i);
            if (!item.isEmpty()) {
                f += item.getCount() / (float)container.getMaxStackSize(item);
            }
        }
        f /= container.getContainerSize();
        return Mth.lerpDiscrete(f, 0, 15);
    }
    
    public void setCarried(final ItemStack stack) {
        this.carried = stack;
    }
    
    public ItemStack getCarried() {
        if (this.carried.isEmpty()) {
            this.setCarried(ItemStack.EMPTY);
        }
        return this.carried;
    }
    
    public void suppressRemoteUpdates() {
        this.suppressRemoteUpdates = true;
    }
    
    public void resumeRemoteUpdates() {
        this.suppressRemoteUpdates = false;
    }
    
    public void transferState(final AbstractContainerMenu menu) {
        final Table<Container, Integer, Integer> table = (Table<Container, Integer, Integer>)HashBasedTable.create();
        for (int i = 0; i < menu.slots.size(); ++i) {
            final Slot slot = menu.slots.get(i);
            table.put(slot.container, slot.getContainerSlot(), i);
        }
        for (int i = 0; i < this.slots.size(); ++i) {
            final Slot slot = this.slots.get(i);
            final Integer integer = table.get(slot.container, slot.getContainerSlot());
            if (integer != null) {
                this.lastSlots.set(i, menu.lastSlots.get(integer));
                final RemoteSlot remoteSlot = menu.remoteSlots.get(integer);
                final RemoteSlot remoteSlot2 = this.remoteSlots.get(i);
                if (remoteSlot instanceof final RemoteSlot.Synchronized _synchronized) {
                    if (remoteSlot2 instanceof final RemoteSlot.Synchronized _synchronized2) {
                        _synchronized2.copyFrom(_synchronized);
                    }
                }
            }
        }
    }
    
    public OptionalInt findSlot(final Container container, final int slotIndex) {
        for (int i = 0; i < this.slots.size(); ++i) {
            final Slot slot = this.slots.get(i);
            if (slot.container == container && slotIndex == slot.getContainerSlot()) {
                return OptionalInt.of(i);
            }
        }
        return OptionalInt.empty();
    }
    
    public int getStateId() {
        return this.stateId;
    }
    
    public int incrementStateId() {
        return this.stateId = (this.stateId + 1 & 0x7FFF);
    }
    
    protected final Supplier<BlockInventoryHolder> createBlockHolder(final ContainerLevelAccess context) {
        Preconditions.checkArgument(context != null, (Object)"context was null");
        return () -> context.createBlockHolder(this);
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
