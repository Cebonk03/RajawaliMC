/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.core.cauldron;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

final class CauldronInteraction$$Lambda
implements CauldronInteraction {
    private static transient /* synthetic */ String lktXbHiglx = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private CauldronInteraction$$Lambda() {
    }

    @Override
    public InteractionResult interact(BlockState blockState, Level level, BlockPos blockPos, Player player, InteractionHand interactionHand, ItemStack itemStack, Direction direction) {
        return CauldronInteraction.lambda$bootStrap$9(blockState, level, blockPos, player, interactionHand, itemStack, direction);
    }
}

