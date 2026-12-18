// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util;

import net.minecraft.world.item.consume_effects.ConsumeEffect;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import java.util.List;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.component.Consumable;
import org.jspecify.annotations.NullMarked;
import net.minecraft.world.item.Item;

@NullMarked
public final class LegacyGoldenApple extends Item
{
    private static final Consumable LEGACY_ENCHANTED_GOLDEN_APPLE;
    
    public LegacyGoldenApple(final Properties settings) {
        super(settings);
    }
    
    @Override
    public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
        final ItemStack stack = player.getItemInHand(hand);
        if (this.itemHasConsumableComponent(stack)) {
            return super.use(level, player, hand);
        }
        return LegacyGoldenApple.LEGACY_ENCHANTED_GOLDEN_APPLE.startConsuming(player, stack, hand);
    }
    
    @Override
    public ItemStack finishUsingItem(final ItemStack stack, final Level level, final LivingEntity entity) {
        if (this.itemHasConsumableComponent(stack)) {
            return super.finishUsingItem(stack, level, entity);
        }
        return LegacyGoldenApple.LEGACY_ENCHANTED_GOLDEN_APPLE.onConsume(level, entity, stack);
    }
    
    private boolean itemHasConsumableComponent(final ItemStack stack) {
        return !UniverseConfig.oldEnchantedGappleEffects || stack.getComponentsPatch().get((DataComponentType<?>)DataComponents.CONSUMABLE) != null;
    }
    
    static {
        LEGACY_ENCHANTED_GOLDEN_APPLE = Consumables.defaultFood().onConsume(new ApplyStatusEffectsConsumeEffect(List.of(new MobEffectInstance(MobEffects.REGENERATION, 600, 4), new MobEffectInstance(MobEffects.RESISTANCE, 6000, 0), new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 6000, 0), new MobEffectInstance(MobEffects.ABSORPTION, 2400, 0)))).build();
    }
}
