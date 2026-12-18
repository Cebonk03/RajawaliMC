/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.inventory.view.builder;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.EnchantingTableBlockEntity;
import org.bukkit.craftbukkit.inventory.view.builder.CraftAbstractLocationInventoryViewBuilder;
import org.bukkit.inventory.view.EnchantmentView;

public class CraftEnchantmentInventoryViewBuilder
extends CraftAbstractLocationInventoryViewBuilder<EnchantmentView> {
    private static transient /* synthetic */ String JrrrNEFIPR = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftEnchantmentInventoryViewBuilder(MenuType<?> handle) {
        super(handle);
    }

    @Override
    protected AbstractContainerMenu buildContainer(ServerPlayer player) {
        if (this.world == null) {
            this.world = player.level();
        }
        if (this.position == null) {
            this.position = player.blockPosition();
            this.defaultTitle = new EnchantingTableBlockEntity(this.position, Blocks.ENCHANTING_TABLE.defaultBlockState()).getDisplayName();
            return new EnchantmentMenu(player.nextContainerCounter(), player.getInventory(), ContainerLevelAccess.create(this.world, this.position));
        }
        BlockEntity entity = this.world.getBlockEntity(this.position);
        if (entity instanceof EnchantingTableBlockEntity) {
            EnchantingTableBlockEntity enchantingBlockEntity = (EnchantingTableBlockEntity)entity;
            this.defaultTitle = enchantingBlockEntity.getDisplayName();
        } else {
            this.defaultTitle = new EnchantingTableBlockEntity(this.position, Blocks.ENCHANTING_TABLE.defaultBlockState()).getDisplayName();
        }
        return new EnchantmentMenu(player.nextContainerCounter(), player.getInventory(), ContainerLevelAccess.create(this.world, this.position));
    }
}

