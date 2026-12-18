/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.HangingEntityItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class ItemFrameItem
extends HangingEntityItem {
    private static transient /* synthetic */ String ovlhlrCrKl = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public ItemFrameItem(EntityType<? extends HangingEntity> type, Item.Properties properties) {
        super(type, properties);
    }

    @Override
    protected boolean mayPlace(Player player, Direction direction, ItemStack stack, BlockPos pos) {
        return !player.level().isOutsideBuildHeight(pos) && player.mayUseItemAt(pos, direction, stack);
    }
}

