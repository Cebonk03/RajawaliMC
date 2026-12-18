// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.vehicle;

import com.destroystokyo.paper.loottable.PaperLootableInventory;
import net.minecraft.world.entity.SlotAccess;
import java.util.List;
import java.util.Iterator;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.advancements.CriteriaTriggers;
import com.destroystokyo.paper.loottable.PaperLootableInventoryData;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.Containers;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.Container;

public interface ContainerEntity extends Container, MenuProvider
{
    default boolean stillValid() {
        return false;
    }
    
    Vec3 position();
    
    AABB getBoundingBox();
    
    ResourceKey<LootTable> getContainerLootTable();
    
    void setContainerLootTable(final ResourceKey<LootTable> p0);
    
    long getContainerLootTableSeed();
    
    void setContainerLootTableSeed(final long p0);
    
    NonNullList<ItemStack> getItemStacks();
    
    void clearItemStacks();
    
    Level level();
    
    boolean isRemoved();
    
    default boolean isEmpty() {
        return this.isChestVehicleEmpty();
    }
    
    default void addChestVehicleSaveData(final ValueOutput output) {
        if (this.getContainerLootTable() != null) {
            output.putString("LootTable", this.getContainerLootTable().identifier().toString());
            this.lootableData().saveNbt(output);
            if (this.getContainerLootTableSeed() != 0L) {
                output.putLong("LootTableSeed", this.getContainerLootTableSeed());
            }
        }
        ContainerHelper.saveAllItems(output, this.getItemStacks());
    }
    
    default void readChestVehicleSaveData(final ValueInput input) {
        this.clearItemStacks();
        final ResourceKey<LootTable> resourceKey = input.read("LootTable", LootTable.KEY_CODEC).orElse(null);
        this.setContainerLootTable(resourceKey);
        this.setContainerLootTableSeed(input.getLongOr("LootTableSeed", 0L));
        if (this.getContainerLootTable() != null) {
            this.lootableData().loadNbt(input);
        }
        ContainerHelper.loadAllItems(input, this.getItemStacks());
    }
    
    default void chestVehicleDestroyed(final DamageSource damageSource, final ServerLevel level, final Entity entity) {
        if (level.getGameRules().get(GameRules.ENTITY_DROPS)) {
            Containers.dropContents(level, entity, this);
            final Entity directEntity = damageSource.getDirectEntity();
            if (directEntity != null && directEntity.getType() == EntityType.PLAYER) {
                PiglinAi.angerNearbyPiglins(level, (Player)directEntity, true);
            }
        }
    }
    
    default InteractionResult interactWithContainerVehicle(final Player player) {
        if (player.openMenu(this).isEmpty()) {
            return InteractionResult.PASS;
        }
        return InteractionResult.SUCCESS;
    }
    
    default void unpackChestVehicleLootTable(final Player player) {
        final MinecraftServer server = this.level().getServer();
        if (server != null && this.lootableData().shouldReplenish(this, PaperLootableInventoryData.ENTITY, player)) {
            final LootTable lootTable = server.reloadableRegistries().getLootTable(this.getContainerLootTable());
            if (player != null) {
                CriteriaTriggers.GENERATE_LOOT.trigger((ServerPlayer)player, this.getContainerLootTable());
            }
            if (this.lootableData().shouldClearLootTable(this, PaperLootableInventoryData.ENTITY, player)) {
                this.setContainerLootTable(null);
            }
            final LootParams.Builder builder = new LootParams.Builder((ServerLevel)this.level()).withParameter(LootContextParams.ORIGIN, this.position());
            if (player != null) {
                builder.withLuck(player.getLuck()).withParameter(LootContextParams.THIS_ENTITY, player);
            }
            lootTable.fill(this, builder.create(LootContextParamSets.CHEST), this.getContainerLootTableSeed());
        }
    }
    
    default void clearChestVehicleContent() {
        this.unpackChestVehicleLootTable(null);
        this.getItemStacks().clear();
    }
    
    default boolean isChestVehicleEmpty() {
        for (final ItemStack itemStack : this.getItemStacks()) {
            if (!itemStack.isEmpty()) {
                return false;
            }
        }
        return true;
    }
    
    default ItemStack removeChestVehicleItemNoUpdate(final int slot) {
        this.unpackChestVehicleLootTable(null);
        final ItemStack itemStack = this.getItemStacks().get(slot);
        if (itemStack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        this.getItemStacks().set(slot, ItemStack.EMPTY);
        return itemStack;
    }
    
    default ItemStack getChestVehicleItem(final int slot) {
        this.unpackChestVehicleLootTable(null);
        return this.getItemStacks().get(slot);
    }
    
    default ItemStack removeChestVehicleItem(final int slot, final int amount) {
        this.unpackChestVehicleLootTable(null);
        return ContainerHelper.removeItem(this.getItemStacks(), slot, amount);
    }
    
    default void setChestVehicleItem(final int slot, final ItemStack stack) {
        this.unpackChestVehicleLootTable(null);
        this.getItemStacks().set(slot, stack);
        stack.limitSize(this.getMaxStackSize(stack));
    }
    
    default SlotAccess getChestVehicleSlot(final int slot) {
        return (slot >= 0 && slot < this.getContainerSize()) ? new SlotAccess() {
            @Override
            public ItemStack get() {
                return ContainerEntity.this.getChestVehicleItem(slot);
            }
            
            @Override
            public boolean set(final ItemStack carried) {
                ContainerEntity.this.setChestVehicleItem(slot, carried);
                return true;
            }
        } : null;
    }
    
    default boolean isChestVehicleStillValid(final Player player) {
        return !this.isRemoved() && player.isWithinEntityInteractionRange(this.getBoundingBox(), 4.0);
    }
    
    default PaperLootableInventoryData lootableData() {
        throw new UnsupportedOperationException("Implement this method");
    }
    
    default PaperLootableInventory getLootableInventory() {
        return (PaperLootableInventory)((Entity)this).getBukkitEntity();
    }
}
