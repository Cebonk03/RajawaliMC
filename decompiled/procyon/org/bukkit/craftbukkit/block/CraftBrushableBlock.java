// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import org.bukkit.block.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.bukkit.craftbukkit.CraftLootTable;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.resources.ResourceKey;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.inventory.ItemStack;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.BrushableBlock;
import net.minecraft.world.level.block.entity.BrushableBlockEntity;

public class CraftBrushableBlock extends CraftBlockEntityState<BrushableBlockEntity> implements BrushableBlock
{
    public CraftBrushableBlock(final World world, final BrushableBlockEntity blockEntity) {
        super(world, blockEntity);
    }
    
    protected CraftBrushableBlock(final CraftBrushableBlock state, final Location location) {
        super(state, location);
    }
    
    @Override
    public ItemStack getItem() {
        return CraftItemStack.asBukkitCopy(this.getSnapshot().getItem());
    }
    
    @Override
    public void setItem(final ItemStack item) {
        this.getSnapshot().item = CraftItemStack.asNMSCopy(item);
    }
    
    public void applyTo(final BrushableBlockEntity blockEntity) {
        super.applyTo(blockEntity);
        if (this.getSnapshot().lootTable == null) {
            blockEntity.setLootTable(null, 0L);
        }
    }
    
    @Override
    public org.bukkit.loot.LootTable getLootTable() {
        return CraftLootTable.minecraftToBukkit(this.getSnapshot().lootTable);
    }
    
    @Override
    public void setLootTable(final org.bukkit.loot.LootTable table) {
        this.setLootTable(table, this.getSeed());
    }
    
    @Override
    public long getSeed() {
        return this.getSnapshot().lootTableSeed;
    }
    
    @Override
    public void setSeed(final long seed) {
        this.setLootTable(this.getLootTable(), seed);
    }
    
    @Override
    public void setLootTable(final org.bukkit.loot.LootTable table, final long seed) {
        this.getSnapshot().setLootTable(CraftLootTable.bukkitToMinecraft(table), seed);
    }
    
    @Override
    public CraftBrushableBlock copy() {
        return new CraftBrushableBlock(this, null);
    }
    
    @Override
    public CraftBrushableBlock copy(final Location location) {
        return new CraftBrushableBlock(this, location);
    }
}
