// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.vehicle.minecart;

import org.bukkit.Location;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.craftbukkit.entity.CraftHumanEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import org.bukkit.event.entity.EntityRemoveEvent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.server.level.ServerLevel;
import java.util.ArrayList;
import com.universeprojects.util.collection.lists.InternalBackedNonNullList;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import org.bukkit.entity.HumanEntity;
import java.util.List;
import com.destroystokyo.paper.loottable.PaperLootableInventoryData;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.vehicle.ContainerEntity;

public abstract class AbstractMinecartContainer extends AbstractMinecart implements ContainerEntity
{
    private NonNullList<ItemStack> itemStacks;
    public ResourceKey<LootTable> lootTable;
    public long lootTableSeed;
    private final PaperLootableInventoryData lootableData;
    public List<HumanEntity> transaction;
    private int maxStack;
    
    protected AbstractMinecartContainer(final EntityType<?> type, final Level level) {
        super(type, level);
        this.itemStacks = new InternalBackedNonNullList(this.getContainerSize());
        this.lootableData = new PaperLootableInventoryData();
        this.transaction = new ArrayList<HumanEntity>();
        this.maxStack = 99;
    }
    
    public void destroy(final ServerLevel level, final DamageSource damageSource) {
        super.destroy(level, damageSource);
        this.chestVehicleDestroyed(damageSource, level, this);
    }
    
    @Override
    public ItemStack getItem(final int index) {
        return this.getChestVehicleItem(index);
    }
    
    @Override
    public ItemStack removeItem(final int index, final int count) {
        return this.removeChestVehicleItem(index, count);
    }
    
    @Override
    public ItemStack removeItemNoUpdate(final int index) {
        return this.removeChestVehicleItemNoUpdate(index);
    }
    
    @Override
    public void setItem(final int index, final ItemStack stack) {
        this.setChestVehicleItem(index, stack);
    }
    
    @Override
    public SlotAccess getSlot(final int slot) {
        return this.getChestVehicleSlot(slot);
    }
    
    @Override
    public void setChanged() {
    }
    
    @Override
    public boolean stillValid(final Player player) {
        return this.isChestVehicleStillValid(player);
    }
    
    @Override
    public void remove(final RemovalReason reason, final EntityRemoveEvent.Cause cause) {
        if (!this.level().isClientSide() && reason.shouldDestroy()) {
            Containers.dropContents(this.level(), this, this);
        }
        super.remove(reason, cause);
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        this.addChestVehicleSaveData(output);
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.readChestVehicleSaveData(input);
    }
    
    @Override
    public InteractionResult interact(final Player player, final InteractionHand hand) {
        return this.interactWithContainerVehicle(player);
    }
    
    @Override
    protected Vec3 applyNaturalSlowdown(final Vec3 speed) {
        float f = 0.98f;
        if (this.lootTable == null) {
            final int i = 15 - AbstractContainerMenu.getRedstoneSignalFromContainer(this);
            f += i * 0.001f;
        }
        if (this.isInWater()) {
            f *= 0.95f;
        }
        return speed.multiply(f, 0.0, f);
    }
    
    @Override
    public void clearContent() {
        this.clearChestVehicleContent();
    }
    
    public void setLootTable(final ResourceKey<LootTable> lootTable, final long seed) {
        this.lootTable = lootTable;
        this.lootTableSeed = seed;
    }
    
    @Override
    public AbstractContainerMenu createMenu(final int containerId, final Inventory playerInventory, final Player player) {
        if (this.lootTable != null && player.isSpectator()) {
            return null;
        }
        this.unpackChestVehicleLootTable(playerInventory.player);
        return this.createMenu(containerId, playerInventory);
    }
    
    protected abstract AbstractContainerMenu createMenu(final int p0, final Inventory p1);
    
    @Override
    public ResourceKey<LootTable> getContainerLootTable() {
        return this.lootTable;
    }
    
    @Override
    public void setContainerLootTable(final ResourceKey<LootTable> lootTable) {
        this.lootTable = lootTable;
    }
    
    @Override
    public long getContainerLootTableSeed() {
        return this.lootTableSeed;
    }
    
    @Override
    public void setContainerLootTableSeed(final long lootTableSeed) {
        this.lootTableSeed = lootTableSeed;
    }
    
    @Override
    public NonNullList<ItemStack> getItemStacks() {
        return this.itemStacks;
    }
    
    @Override
    public void clearItemStacks() {
        this.itemStacks = new InternalBackedNonNullList(this.getContainerSize());
    }
    
    @Override
    public PaperLootableInventoryData lootableData() {
        return this.lootableData;
    }
    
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
    }
    
    @Override
    public List<HumanEntity> getViewers() {
        return this.transaction;
    }
    
    @Override
    public InventoryHolder getOwner() {
        final CraftEntity bukkitEntity = this.getBukkitEntity();
        InventoryHolder inventoryHolder2;
        if (bukkitEntity instanceof final InventoryHolder inventoryHolder3) {
            final InventoryHolder inventoryHolder = inventoryHolder2 = inventoryHolder3;
        }
        else {
            inventoryHolder2 = null;
        }
        return inventoryHolder2;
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
        return this.getBukkitEntity().getLocation();
    }
}
