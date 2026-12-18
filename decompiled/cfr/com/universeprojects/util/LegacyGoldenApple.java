/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.util;

import com.universeprojects.config.UniverseConfig;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.NullMarked;

@NullMarked
public final class LegacyGoldenApple
extends Item {
    private static final Consumable LEGACY_ENCHANTED_GOLDEN_APPLE = Consumables.defaultFood().onConsume(new ApplyStatusEffectsConsumeEffect(List.of(new MobEffectInstance(MobEffects.REGENERATION, 600, 4), new MobEffectInstance(MobEffects.RESISTANCE, 6000, 0), new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 6000, 0), new MobEffectInstance(MobEffects.ABSORPTION, 2400, 0)))).build();
    private static transient /* synthetic */ String KXotSvHumF = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public LegacyGoldenApple(Item.Properties settings) {
        super(settings);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (this.itemHasConsumableComponent(stack)) {
            return super.use(level, player, hand);
        }
        return LEGACY_ENCHANTED_GOLDEN_APPLE.startConsuming(player, stack, hand);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (this.itemHasConsumableComponent(stack)) {
            return super.finishUsingItem(stack, level, entity);
        }
        return LEGACY_ENCHANTED_GOLDEN_APPLE.onConsume(level, entity, stack);
    }

    private boolean itemHasConsumableComponent(ItemStack stack) {
        return !UniverseConfig.oldEnchantedGappleEffects || stack.getComponentsPatch().get(DataComponents.CONSUMABLE) != null;
    }
}

