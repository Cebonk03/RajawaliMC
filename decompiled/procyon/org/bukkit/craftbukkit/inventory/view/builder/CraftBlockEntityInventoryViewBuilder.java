// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory.view.builder;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import org.bukkit.inventory.view.builder.InventoryViewBuilder;
import org.bukkit.inventory.view.builder.LocationInventoryViewBuilder;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuConstructor;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.Block;
import org.bukkit.inventory.InventoryView;

public class CraftBlockEntityInventoryViewBuilder<V extends InventoryView> extends CraftAbstractLocationInventoryViewBuilder<V>
{
    private final Block block;
    private final boolean useFakeBlockEntity;
    private final CraftBlockInventoryBuilder builder;
    
    public CraftBlockEntityInventoryViewBuilder(final MenuType<?> handle, final Block block, final CraftBlockInventoryBuilder builder) {
        this(handle, block, builder, true);
    }
    
    public CraftBlockEntityInventoryViewBuilder(final MenuType<?> handle, final Block block, final CraftBlockInventoryBuilder builder, final boolean useFakeBlockEntity) {
        super(handle);
        this.useFakeBlockEntity = useFakeBlockEntity;
        this.block = block;
        this.builder = builder;
    }
    
    @Override
    protected AbstractContainerMenu buildContainer(final ServerPlayer player) {
        if (super.world == null) {
            super.world = player.level();
        }
        if (super.position == null) {
            super.position = player.blockPosition();
            return this.buildFakeBlockEntity(player);
        }
        final BlockEntity entity = super.world.getBlockEntity(super.position);
        if (!(entity instanceof MenuConstructor)) {
            return this.buildFakeBlockEntity(player);
        }
        final MenuConstructor container = (MenuConstructor)entity;
        final AbstractContainerMenu atBlock = container.createMenu(player.nextContainerCounter(), player.getInventory(), player);
        if (atBlock.getType() != super.handle) {
            return this.buildFakeBlockEntity(player);
        }
        if (entity instanceof final MenuProvider provider) {
            super.defaultTitle = provider.getDisplayName();
            return atBlock;
        }
        throw new IllegalStateException("Provided blockEntity during MenuType creation can not find a default title! This is a bug!");
    }
    
    private AbstractContainerMenu buildFakeBlockEntity(final ServerPlayer player) {
        final MenuProvider inventory = this.builder.build(super.position, this.block.defaultBlockState());
        if (inventory instanceof final BlockEntity blockEntity) {
            blockEntity.setLevel(super.world);
            super.defaultTitle = inventory.getDisplayName();
        }
        if (!this.useFakeBlockEntity) {
            return (AbstractContainerMenu)super.handle.create(player.nextContainerCounter(), player.getInventory());
        }
        return inventory.createMenu(player.nextContainerCounter(), player.getInventory(), player);
    }
    
    @Override
    public LocationInventoryViewBuilder<V> copy() {
        final CraftBlockEntityInventoryViewBuilder<V> copy = new CraftBlockEntityInventoryViewBuilder<V>(super.handle, this.block, this.builder, this.useFakeBlockEntity);
        copy.world = super.world;
        copy.position = super.position;
        copy.checkReachable = super.checkReachable;
        copy.title = super.title;
        return copy;
    }
    
    public interface CraftBlockInventoryBuilder
    {
        MenuProvider build(final BlockPos p0, final BlockState p1);
    }
}
