// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory.view.builder;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.block.entity.EnchantingTableBlockEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.MenuType;
import org.bukkit.inventory.view.EnchantmentView;

public class CraftEnchantmentInventoryViewBuilder extends CraftAbstractLocationInventoryViewBuilder<EnchantmentView>
{
    public CraftEnchantmentInventoryViewBuilder(final MenuType<?> handle) {
        super(handle);
    }
    
    @Override
    protected AbstractContainerMenu buildContainer(final ServerPlayer player) {
        if (super.world == null) {
            super.world = player.level();
        }
        if (super.position == null) {
            super.position = player.blockPosition();
            super.defaultTitle = new EnchantingTableBlockEntity(super.position, Blocks.ENCHANTING_TABLE.defaultBlockState()).getDisplayName();
            return new EnchantmentMenu(player.nextContainerCounter(), player.getInventory(), ContainerLevelAccess.create(super.world, super.position));
        }
        final BlockEntity entity = super.world.getBlockEntity(super.position);
        if (entity instanceof final EnchantingTableBlockEntity enchantingBlockEntity) {
            super.defaultTitle = enchantingBlockEntity.getDisplayName();
        }
        else {
            super.defaultTitle = new EnchantingTableBlockEntity(super.position, Blocks.ENCHANTING_TABLE.defaultBlockState()).getDisplayName();
        }
        return new EnchantmentMenu(player.nextContainerCounter(), player.getInventory(), ContainerLevelAccess.create(super.world, super.position));
    }
}
