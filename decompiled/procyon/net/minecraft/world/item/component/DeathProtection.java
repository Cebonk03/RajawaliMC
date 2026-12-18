// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.component;

import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.consume_effects.ClearAllStatusEffectsConsumeEffect;
import net.minecraft.network.codec.ByteBufCodecs;
import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Iterator;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import net.minecraft.world.item.consume_effects.ConsumeEffect;
import java.util.List;

record DeathProtection(List<ConsumeEffect> deathEffects) {
    public static final Codec<DeathProtection> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, DeathProtection> STREAM_CODEC;
    public static final DeathProtection TOTEM_OF_UNDYING;
    
    public void applyEffects(final ItemStack stack, final LivingEntity entity) {
        for (final ConsumeEffect consumeEffect : this.deathEffects) {
            consumeEffect.apply(entity.level(), stack, entity, EntityPotionEffectEvent.Cause.TOTEM);
        }
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(ConsumeEffect.CODEC.listOf().optionalFieldOf("death_effects", List.of()).forGetter(DeathProtection::deathEffects)).apply(instance, DeathProtection::new));
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, List>)ConsumeEffect.STREAM_CODEC.apply((StreamCodec.CodecOperation<RegistryFriendlyByteBuf, ConsumeEffect, T1>)ByteBufCodecs.list()), DeathProtection::deathEffects, DeathProtection::new);
        TOTEM_OF_UNDYING = new DeathProtection(List.of(new ClearAllStatusEffectsConsumeEffect(), new ApplyStatusEffectsConsumeEffect(List.of(new MobEffectInstance(MobEffects.REGENERATION, 900, 1), new MobEffectInstance(MobEffects.ABSORPTION, 100, 1), new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 800, 0)))));
    }
}
