// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world;

import org.bukkit.block.Block;
import org.bukkit.craftbukkit.block.CraftBlock;
import java.util.Objects;
import net.minecraft.world.level.LevelAccessor;
import com.destroystokyo.paper.loottable.PaperLootableInventory;
import org.jetbrains.annotations.Contract;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.server.level.ServerPlayer;
import com.destroystokyo.paper.loottable.PaperLootableInventoryData;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.resources.ResourceKey;

public interface RandomizableContainer extends Container
{
    public static final String LOOT_TABLE_TAG = "LootTable";
    public static final String LOOT_TABLE_SEED_TAG = "LootTableSeed";
    
    ResourceKey<LootTable> getLootTable();
    
    void setLootTable(final ResourceKey<LootTable> p0);
    
    default void setLootTable(final ResourceKey<LootTable> lootTable, final long seed) {
        this.setLootTable(lootTable);
        this.setLootTableSeed(seed);
    }
    
    long getLootTableSeed();
    
    void setLootTableSeed(final long p0);
    
    BlockPos getBlockPos();
    
    Level getLevel();
    
    default void setBlockEntityLootTable(final BlockGetter level, final RandomSource random, final BlockPos pos, final ResourceKey<LootTable> lootTable) {
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof final RandomizableContainer randomizableContainer) {
            randomizableContainer.setLootTable(lootTable, random.nextLong());
        }
    }
    
    default boolean tryLoadLootTable(final ValueInput input) {
        final ResourceKey<LootTable> resourceKey = input.read("LootTable", LootTable.KEY_CODEC).orElse(null);
        this.setLootTable(resourceKey);
        if (this.lootableData() != null && resourceKey != null) {
            this.lootableData().loadNbt(input);
        }
        this.setLootTableSeed(input.getLongOr("LootTableSeed", 0L));
        return resourceKey != null && this.lootableData() == null;
    }
    
    default boolean trySaveLootTable(final ValueOutput output) {
        final ResourceKey<LootTable> lootTable = this.getLootTable();
        if (lootTable == null) {
            return false;
        }
        output.store("LootTable", LootTable.KEY_CODEC, lootTable);
        if (this.lootableData() != null) {
            this.lootableData().saveNbt(output);
        }
        final long lootTableSeed = this.getLootTableSeed();
        if (lootTableSeed != 0L) {
            output.putLong("LootTableSeed", lootTableSeed);
        }
        return this.lootableData() == null;
    }
    
    default void unpackLootTable(final Player player) {
        this.unpackLootTable(player, false);
    }
    
    default void unpackLootTable(final Player player, final boolean forceClearLootTable) {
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
    
    @Contract(pure = true)
    default PaperLootableInventoryData lootableData() {
        return null;
    }
    
    default PaperLootableInventory getLootableInventory() {
        final Block block = CraftBlock.at(Objects.requireNonNull(this.getLevel(), "Cannot manage loot tables on block entities not in world"), this.getBlockPos());
        return (PaperLootableInventory)block.getState(false);
    }
}
