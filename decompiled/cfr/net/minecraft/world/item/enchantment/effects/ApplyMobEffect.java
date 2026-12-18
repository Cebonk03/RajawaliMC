/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.enchantment.effects;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import org.bukkit.event.entity.EntityPotionEffectEvent;

public record ApplyMobEffect(HolderSet<MobEffect> toApply, LevelBasedValue minDuration, LevelBasedValue maxDuration, LevelBasedValue minAmplifier, LevelBasedValue maxAmplifier) implements EnchantmentEntityEffect
{
    public static final MapCodec<ApplyMobEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(((MapCodec)RegistryCodecs.homogeneousList(Registries.MOB_EFFECT).fieldOf("to_apply")).forGetter(ApplyMobEffect::toApply), ((MapCodec)LevelBasedValue.CODEC.fieldOf("min_duration")).forGetter(ApplyMobEffect::minDuration), ((MapCodec)LevelBasedValue.CODEC.fieldOf("max_duration")).forGetter(ApplyMobEffect::maxDuration), ((MapCodec)LevelBasedValue.CODEC.fieldOf("min_amplifier")).forGetter(ApplyMobEffect::minAmplifier), ((MapCodec)LevelBasedValue.CODEC.fieldOf("max_amplifier")).forGetter(ApplyMobEffect::maxAmplifier)).apply((Applicative<ApplyMobEffect, ?>)instance, ApplyMobEffect::new));
    private static transient /* synthetic */ String ldvadQEUAb = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        LivingEntity livingEntity;
        RandomSource random;
        Optional<Holder<MobEffect>> randomElement;
        if (entity instanceof LivingEntity && (randomElement = this.toApply.getRandomElement(random = (livingEntity = (LivingEntity)entity).getRandom())).isPresent()) {
            int rounded = Math.round(Mth.randomBetween(random, this.minDuration.calculate(enchantmentLevel), this.maxDuration.calculate(enchantmentLevel)) * 20.0f);
            int max = Math.max(0, Math.round(Mth.randomBetween(random, this.minAmplifier.calculate(enchantmentLevel), this.maxAmplifier.calculate(enchantmentLevel))));
            livingEntity.addEffect(new MobEffectInstance(randomElement.get(), rounded, max), EntityPotionEffectEvent.Cause.ATTACK);
        }
    }

    public MapCodec<ApplyMobEffect> codec() {
        return CODEC;
    }
}

