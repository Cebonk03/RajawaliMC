/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.util.item;

import com.universeprojects.config.UniverseConfig;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.PatchedDataComponentMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.NullMarked;

@NullMarked
public final class BlockableSwordItem
extends Item {
    private static final Consumable BLOCKING_ANIMATION = Consumable.builder().consumeSeconds(3600.0f).animation(ItemUseAnimation.BLOCK).sound(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.EMPTY)).hasConsumeParticles(false).build();
    private static transient /* synthetic */ String PSvNtZvZVo = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public BlockableSwordItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public void modifyComponentsSentToClient(PatchedDataComponentMap components) {
        if (!BlockableSwordItem.hasCustomAnimationOrDisabled(components)) {
            components.set(DataComponents.CONSUMABLE, BLOCKING_ANIMATION);
        }
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (BlockableSwordItem.hasCustomAnimationOrDisabled(stack.getComponents())) {
            return super.use(level, player, hand);
        }
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        if (BlockableSwordItem.hasCustomAnimationOrDisabled(stack.getComponents())) {
            return super.getUseDuration(stack, entity);
        }
        return BLOCKING_ANIMATION.consumeTicks();
    }

    public boolean isSafeToOverrideBlocking(ItemStack stack) {
        return !BlockableSwordItem.hasCustomAnimationOrDisabled(stack.getComponents());
    }

    private static boolean hasCustomAnimationOrDisabled(DataComponentMap componentMap) {
        return !UniverseConfig.enableSwordBlocking || componentMap.has(DataComponents.CONSUMABLE) || componentMap.has(DataComponents.BLOCKS_ATTACKS);
    }
}

