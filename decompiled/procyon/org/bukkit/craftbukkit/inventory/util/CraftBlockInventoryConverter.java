// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory.util;

import net.minecraft.world.level.block.entity.CrafterBlockEntity;
import net.minecraft.world.level.block.entity.SmokerBlockEntity;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.level.block.entity.BlastFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.entity.DropperBlockEntity;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import org.bukkit.craftbukkit.inventory.CraftInventoryBrewer;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import org.bukkit.craftbukkit.inventory.CraftInventoryFurnace;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.FurnaceBlockEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import org.bukkit.craftbukkit.inventory.CraftInventory;
import org.bukkit.craftbukkit.inventory.CraftInventoryCustom;
import org.bukkit.craftbukkit.util.CraftChatMessage;
import io.papermc.paper.adventure.PaperAdventure;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.kyori.adventure.text.Component;
import org.bukkit.inventory.Inventory;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.InventoryHolder;
import net.minecraft.world.Container;

public abstract class CraftBlockInventoryConverter implements CraftInventoryCreator.InventoryConverter
{
    public abstract Container getBlockEntity();
    
    @Override
    public Inventory createInventory(final InventoryHolder holder, final InventoryType type) {
        return this.getInventory(holder, type, this.getBlockEntity());
    }
    
    @Override
    public Inventory createInventory(final InventoryHolder owner, final InventoryType type, final Component title) {
        final Container blockEntity = this.getBlockEntity();
        if (blockEntity instanceof final RandomizableContainerBlockEntity randomizableContainerBlockEntity) {
            randomizableContainerBlockEntity.name = PaperAdventure.asVanilla(title);
        }
        return this.getInventory(owner, type, blockEntity);
    }
    
    @Override
    public Inventory createInventory(final InventoryHolder holder, final InventoryType type, final String title) {
        final Container blockEntity = this.getBlockEntity();
        if (blockEntity instanceof final RandomizableContainerBlockEntity randomizableContainerBlockEntity) {
            randomizableContainerBlockEntity.name = CraftChatMessage.fromStringOrNull(title);
        }
        return this.getInventory(holder, type, blockEntity);
    }
    
    @Deprecated
    public Inventory getInventory(final Container blockEntity) {
        return this.getInventory(null, null, blockEntity);
    }
    
    public Inventory getInventory(final InventoryHolder owner, final InventoryType type, final Container blockEntity) {
        if (owner != null) {
            return new CraftInventoryCustom(owner, type, blockEntity);
        }
        return new CraftInventory(blockEntity);
    }
    
    public static class Furnace extends AbstractFurnaceInventoryConverter
    {
        @Override
        public Container getBlockEntity() {
            final AbstractFurnaceBlockEntity furnace = new FurnaceBlockEntity(BlockPos.ZERO, Blocks.FURNACE.defaultBlockState());
            return furnace;
        }
    }
    
    public abstract static class AbstractFurnaceInventoryConverter extends CraftBlockInventoryConverter
    {
        @Override
        public Inventory createInventory(final InventoryHolder owner, final InventoryType type, final Component title) {
            final Container blockEntity = this.getBlockEntity();
            ((AbstractFurnaceBlockEntity)blockEntity).name = PaperAdventure.asVanilla(title);
            return this.getInventory(owner, type, blockEntity);
        }
        
        @Override
        public Inventory createInventory(final InventoryHolder owner, final InventoryType type, final String title) {
            final Container blockEntity = this.getBlockEntity();
            ((AbstractFurnaceBlockEntity)blockEntity).name = CraftChatMessage.fromStringOrNull(title);
            return this.getInventory(owner, type, blockEntity);
        }
        
        @Override
        public Inventory getInventory(final Container blockEntity) {
            return this.getInventory(null, null, blockEntity);
        }
        
        @Override
        public Inventory getInventory(final InventoryHolder owner, final InventoryType type, final Container blockEntity) {
            if (owner != null) {
                return new CraftInventoryCustom(owner, type, blockEntity);
            }
            return new CraftInventoryFurnace((AbstractFurnaceBlockEntity)blockEntity);
        }
    }
    
    public static class BrewingStand extends CraftBlockInventoryConverter
    {
        @Override
        public Container getBlockEntity() {
            return new BrewingStandBlockEntity(BlockPos.ZERO, Blocks.BREWING_STAND.defaultBlockState());
        }
        
        @Override
        public Inventory createInventory(final InventoryHolder owner, final InventoryType type, final Component title) {
            final Container blockEntity = this.getBlockEntity();
            if (blockEntity instanceof final BrewingStandBlockEntity brewingStandBlockEntity) {
                brewingStandBlockEntity.name = PaperAdventure.asVanilla(title);
            }
            return this.getInventory(owner, type, blockEntity);
        }
        
        @Override
        public Inventory createInventory(final InventoryHolder holder, final InventoryType type, final String title) {
            final Container blockEntity = this.getBlockEntity();
            if (blockEntity instanceof final BrewingStandBlockEntity brewingStandBlockEntity) {
                brewingStandBlockEntity.name = CraftChatMessage.fromStringOrNull(title);
            }
            return this.getInventory(holder, type, blockEntity);
        }
        
        @Override
        public Inventory getInventory(final Container blockEntity) {
            return this.getInventory(null, null, blockEntity);
        }
        
        @Override
        public Inventory getInventory(final InventoryHolder owner, final InventoryType type, final Container blockEntity) {
            if (owner != null) {
                return new CraftInventoryCustom(owner, type, blockEntity);
            }
            return new CraftInventoryBrewer(blockEntity);
        }
    }
    
    public static class Dispenser extends CraftBlockInventoryConverter
    {
        @Override
        public Container getBlockEntity() {
            return new DispenserBlockEntity(BlockPos.ZERO, Blocks.DISPENSER.defaultBlockState());
        }
    }
    
    public static class Dropper extends CraftBlockInventoryConverter
    {
        @Override
        public Container getBlockEntity() {
            return new DropperBlockEntity(BlockPos.ZERO, Blocks.DROPPER.defaultBlockState());
        }
    }
    
    public static class Hopper extends CraftBlockInventoryConverter
    {
        @Override
        public Container getBlockEntity() {
            return new HopperBlockEntity(BlockPos.ZERO, Blocks.HOPPER.defaultBlockState());
        }
    }
    
    public static class BlastFurnace extends AbstractFurnaceInventoryConverter
    {
        @Override
        public Container getBlockEntity() {
            return new BlastFurnaceBlockEntity(BlockPos.ZERO, Blocks.BLAST_FURNACE.defaultBlockState());
        }
    }
    
    public static class Lectern extends CraftBlockInventoryConverter
    {
        @Override
        public Container getBlockEntity() {
            return new LecternBlockEntity(BlockPos.ZERO, Blocks.LECTERN.defaultBlockState()).bookAccess;
        }
    }
    
    public static class Smoker extends AbstractFurnaceInventoryConverter
    {
        @Override
        public Container getBlockEntity() {
            return new SmokerBlockEntity(BlockPos.ZERO, Blocks.SMOKER.defaultBlockState());
        }
    }
    
    public static class Crafter extends CraftBlockInventoryConverter
    {
        @Override
        public Container getBlockEntity() {
            return new CrafterBlockEntity(BlockPos.ZERO, Blocks.CRAFTER.defaultBlockState());
        }
    }
}
