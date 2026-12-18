// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.vehicle.boat;

import org.bukkit.Location;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.craftbukkit.entity.CraftHumanEntity;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import org.bukkit.event.entity.EntityRemoveEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import java.util.ArrayList;
import com.universeprojects.util.collection.lists.InternalBackedNonNullList;
import net.minecraft.world.item.Item;
import java.util.function.Supplier;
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
import net.minecraft.world.entity.HasCustomInventoryScreen;

public abstract class AbstractChestBoat extends AbstractBoat implements HasCustomInventoryScreen, ContainerEntity
{
    private static final int CONTAINER_SIZE = 27;
    private NonNullList<ItemStack> itemStacks;
    private ResourceKey<LootTable> lootTable;
    private long lootTableSeed;
    final PaperLootableInventoryData lootableData;
    public List<HumanEntity> transaction;
    private int maxStack;
    
    public AbstractChestBoat(final EntityType<? extends AbstractChestBoat> type, final Level level, final Supplier<Item> dropItem) {
        super(type, level, dropItem);
        this.itemStacks = new InternalBackedNonNullList(27);
        this.lootableData = new PaperLootableInventoryData();
        this.transaction = new ArrayList<HumanEntity>();
        this.maxStack = 99;
    }
    
    @Override
    protected float getSinglePassengerXOffset() {
        return 0.15f;
    }
    
    @Override
    protected int getMaxPassengers() {
        return 1;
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
    
    public void destroy(final ServerLevel level, final DamageSource damageSource) {
        this.destroy(level, this.getDropItem());
        this.chestVehicleDestroyed(damageSource, level, this);
    }
    
    @Override
    public void remove(final RemovalReason reason, final EntityRemoveEvent.Cause cause) {
        if (!this.level().isClientSide() && reason.shouldDestroy()) {
            Containers.dropContents(this.level(), this, this);
        }
        super.remove(reason, cause);
    }
    
    @Override
    public InteractionResult interact(final Player player, final InteractionHand hand) {
        final InteractionResult interactionResult = super.interact(player, hand);
        if (interactionResult != InteractionResult.PASS) {
            return interactionResult;
        }
        if (this.canAddPassenger(player) && !player.isSecondaryUseActive()) {
            return InteractionResult.PASS;
        }
        final InteractionResult interactionResult2 = this.interactWithContainerVehicle(player);
        if (interactionResult2.consumesAction()) {
            final Level level = player.level();
            if (level instanceof final ServerLevel serverLevel) {
                this.gameEvent(GameEvent.CONTAINER_OPEN, player);
                PiglinAi.angerNearbyPiglins(serverLevel, player, true);
            }
        }
        return interactionResult2;
    }
    
    @Override
    public void openCustomInventoryScreen(final Player player) {
        final Level level = player.level();
        if (level instanceof final ServerLevel serverLevel) {
            if (player.openMenu(this).isPresent()) {
                this.gameEvent(GameEvent.CONTAINER_OPEN, player);
                PiglinAi.angerNearbyPiglins(serverLevel, player, true);
            }
        }
    }
    
    @Override
    public void clearContent() {
        this.clearChestVehicleContent();
    }
    
    @Override
    public int getContainerSize() {
        return 27;
    }
    
    @Override
    public ItemStack getItem(final int slot) {
        return this.getChestVehicleItem(slot);
    }
    
    @Override
    public ItemStack removeItem(final int slot, final int amount) {
        return this.removeChestVehicleItem(slot, amount);
    }
    
    @Override
    public ItemStack removeItemNoUpdate(final int slot) {
        return this.removeChestVehicleItemNoUpdate(slot);
    }
    
    @Override
    public void setItem(final int slot, final ItemStack stack) {
        this.setChestVehicleItem(slot, stack);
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
    public AbstractContainerMenu createMenu(final int containerId, final Inventory playerInventory, final Player player) {
        if (this.lootTable != null && player.isSpectator()) {
            return null;
        }
        this.unpackLootTable(playerInventory.player);
        return ChestMenu.threeRows(containerId, playerInventory, this);
    }
    
    public void unpackLootTable(final Player player) {
        this.unpackChestVehicleLootTable(player);
    }
    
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
    public void stopOpen(final ContainerUser user) {
        this.level().gameEvent(GameEvent.CONTAINER_CLOSE, this.position(), GameEvent.Context.of(user.getLivingEntity()));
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
        final org.bukkit.entity.Entity entity = this.getBukkitEntity();
        InventoryHolder inventoryHolder2;
        if (entity instanceof final InventoryHolder inventoryHolder3) {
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
