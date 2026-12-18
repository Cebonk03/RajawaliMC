// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory.view.builder;

import org.bukkit.inventory.view.builder.InventoryViewBuilder;
import org.bukkit.inventory.view.builder.LocationInventoryViewBuilder;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.Block;
import org.bukkit.inventory.InventoryView;

public class CraftAccessLocationInventoryViewBuilder<V extends InventoryView> extends CraftAbstractLocationInventoryViewBuilder<V>
{
    private final Block block;
    
    public CraftAccessLocationInventoryViewBuilder(final MenuType<?> handle, final Block block) {
        super(handle);
        this.block = block;
    }
    
    @Override
    protected AbstractContainerMenu buildContainer(final ServerPlayer player) {
        BlockPos effectiveBlockPos;
        Level effectiveLevel;
        BlockState effectiveBlockState;
        if (super.position != null) {
            effectiveBlockPos = super.position;
            effectiveLevel = super.world;
            effectiveBlockState = super.world.getBlockState(super.position);
        }
        else {
            effectiveBlockPos = player.blockPosition();
            effectiveLevel = player.level();
            effectiveBlockState = this.block.defaultBlockState();
        }
        final MenuProvider provider = this.block.getMenuProvider(effectiveBlockState, effectiveLevel, effectiveBlockPos);
        super.defaultTitle = provider.getDisplayName();
        return provider.createMenu(player.nextContainerCounter(), player.getInventory(), player);
    }
    
    @Override
    public LocationInventoryViewBuilder<V> copy() {
        final CraftAccessLocationInventoryViewBuilder<V> copy = new CraftAccessLocationInventoryViewBuilder<V>(super.handle, this.block);
        copy.world = super.world;
        copy.position = super.position;
        copy.checkReachable = super.checkReachable;
        copy.title = super.title;
        return copy;
    }
}
