// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.SeededContainerLoot;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.Container;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import com.destroystokyo.paper.loottable.PaperLootableInventoryData;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.RandomizableContainer;

public abstract class RandomizableContainerBlockEntity extends BaseContainerBlockEntity implements RandomizableContainer
{
    public ResourceKey<LootTable> lootTable;
    public long lootTableSeed;
    final PaperLootableInventoryData lootableData;
    
    protected RandomizableContainerBlockEntity(final BlockEntityType<?> type, final BlockPos pos, final BlockState blockState) {
        super(type, pos, blockState);
        this.lootTableSeed = 0L;
        this.lootableData = new PaperLootableInventoryData();
    }
    
    @Override
    public void unpackLootTable(final Player player, final boolean forceClearLootTable) {
        final Level level = this.getLevel();
        final BlockPos blockPos = this.getBlockPos();
        final ResourceKey<LootTable> lootTable = this.getLootTable();
        if (lootTable != null && level != null && level.getServer() != null) {
            if (this.lootableData() != null && !this.lootableData().shouldReplenish(this, PaperLootableInventoryData.CONTAINER, player)) {
                if (forceClearLootTable) {
                    this.setLootTable(null);
                }
            }
            else {
                final LootTable lootTable2 = level.getServer().reloadableRegistries().getLootTable(lootTable);
                if (player instanceof final ServerPlayer serverPlayer) {
                    CriteriaTriggers.GENERATE_LOOT.trigger(serverPlayer, lootTable);
                }
                if (forceClearLootTable || this.lootableData() == null || this.lootableData().shouldClearLootTable(this, PaperLootableInventoryData.CONTAINER, player)) {
                    this.setLootTable(null);
                }
                final LootParams.Builder builder = new LootParams.Builder((ServerLevel)level).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(blockPos));
                if (player != null) {
                    builder.withLuck(player.getLuck()).withParameter(LootContextParams.THIS_ENTITY, player);
                }
                lootTable2.fill(this, builder.create(LootContextParamSets.CHEST), this.getLootTableSeed());
            }
        }
    }
    
    @Override
    public ResourceKey<LootTable> getLootTable() {
        return this.lootTable;
    }
    
    @Override
    public void setLootTable(final ResourceKey<LootTable> lootTable) {
        this.lootTable = lootTable;
    }
    
    @Override
    public long getLootTableSeed() {
        return this.lootTableSeed;
    }
    
    @Override
    public void setLootTableSeed(final long seed) {
        this.lootTableSeed = seed;
    }
    
    @Override
    public boolean isEmpty() {
        this.unpackLootTable(null);
        return super.isEmpty();
    }
    
    @Override
    public ItemStack getItem(final int index) {
        if (index == 0) {
            this.unpackLootTable(null, false);
        }
        return super.getItem(index);
    }
    
    @Override
    public ItemStack removeItem(final int index, final int count) {
        this.unpackLootTable(null);
        return super.removeItem(index, count);
    }
    
    @Override
    public ItemStack removeItemNoUpdate(final int index) {
        this.unpackLootTable(null);
        return super.removeItemNoUpdate(index);
    }
    
    @Override
    public void setItem(final int index, final ItemStack stack) {
        this.unpackLootTable(null);
        super.setItem(index, stack);
    }
    
    @Override
    public boolean canOpen(final Player player) {
        return super.canOpen(player) && (this.lootTable == null || !player.isSpectator());
    }
    
    @Override
    public AbstractContainerMenu createMenu(final int containerId, final Inventory playerInventory, final Player player) {
        if (this.canOpen(player)) {
            this.unpackLootTable(playerInventory.player);
            return this.createMenu(containerId, playerInventory);
        }
        BaseContainerBlockEntity.sendChestLockedNotifications(this.getBlockPos().getCenter(), player, this.getDisplayName());
        return null;
    }
    
    @Override
    protected void applyImplicitComponents(final DataComponentGetter componentGetter) {
        super.applyImplicitComponents(componentGetter);
        final SeededContainerLoot seededContainerLoot = componentGetter.get((DataComponentType<? extends SeededContainerLoot>)DataComponents.CONTAINER_LOOT);
        if (seededContainerLoot != null) {
            this.lootTable = seededContainerLoot.lootTable();
            this.lootTableSeed = seededContainerLoot.seed();
        }
    }
    
    @Override
    protected void collectImplicitComponents(final DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        if (this.lootTable != null) {
            components.set(DataComponents.CONTAINER_LOOT, new SeededContainerLoot(this.lootTable, this.lootTableSeed));
        }
    }
    
    @Override
    public void removeComponentsFromTag(final ValueOutput output) {
        super.removeComponentsFromTag(output);
        output.discard("LootTable");
        output.discard("LootTableSeed");
    }
    
    @Override
    public PaperLootableInventoryData lootableData() {
        return this.lootableData;
    }
}
