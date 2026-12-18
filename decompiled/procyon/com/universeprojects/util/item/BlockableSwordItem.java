// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util.item;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.core.component.DataComponentType;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.PatchedDataComponentMap;
import net.minecraft.world.item.component.Consumable;
import org.jspecify.annotations.NullMarked;
import net.minecraft.world.item.Item;

@NullMarked
public final class BlockableSwordItem extends Item
{
    private static final Consumable BLOCKING_ANIMATION;
    
    public BlockableSwordItem(final Properties properties) {
        super(properties);
    }
    
    @Override
    public void modifyComponentsSentToClient(final PatchedDataComponentMap components) {
        if (!hasCustomAnimationOrDisabled(components)) {
            components.set(DataComponents.CONSUMABLE, BlockableSwordItem.BLOCKING_ANIMATION);
        }
    }
    
    @Override
    public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
        final ItemStack stack = player.getItemInHand(hand);
        if (hasCustomAnimationOrDisabled(stack.getComponents())) {
            return super.use(level, player, hand);
        }
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }
    
    @Override
    public int getUseDuration(final ItemStack stack, final LivingEntity entity) {
        if (hasCustomAnimationOrDisabled(stack.getComponents())) {
            return super.getUseDuration(stack, entity);
        }
        return BlockableSwordItem.BLOCKING_ANIMATION.consumeTicks();
    }
    
    public boolean isSafeToOverrideBlocking(final ItemStack stack) {
        return !hasCustomAnimationOrDisabled(stack.getComponents());
    }
    
    private static boolean hasCustomAnimationOrDisabled(final DataComponentMap componentMap) {
        return !UniverseConfig.enableSwordBlocking || componentMap.has(DataComponents.CONSUMABLE) || componentMap.has(DataComponents.BLOCKS_ATTACKS);
    }
    
    static {
        BLOCKING_ANIMATION = Consumable.builder().consumeSeconds(3600.0f).animation(ItemUseAnimation.BLOCK).sound(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.EMPTY)).hasConsumeParticles(false).build();
    }
}
