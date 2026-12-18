// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.consume_effects;

import net.minecraft.network.codec.ByteBufCodecs;
import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Iterator;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.core.HolderSet;

record RemoveStatusEffectsConsumeEffect(HolderSet<MobEffect> effects) implements ConsumeEffect {
    public static final MapCodec<RemoveStatusEffectsConsumeEffect> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, RemoveStatusEffectsConsumeEffect> STREAM_CODEC;
    
    public RemoveStatusEffectsConsumeEffect(final Holder<MobEffect> effects) {
        this((HolderSet<MobEffect>)HolderSet.direct(effects));
    }
    
    @Override
    public Type<RemoveStatusEffectsConsumeEffect> getType() {
        return Type.REMOVE_EFFECTS;
    }
    
    @Override
    public boolean apply(final Level level, final ItemStack stack, final LivingEntity entity, final EntityPotionEffectEvent.Cause cause) {
        boolean flag = false;
        for (final Holder<MobEffect> holder : this.effects) {
            if (entity.removeEffect(holder, cause)) {
                flag = true;
            }
        }
        return flag;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(RegistryCodecs.homogeneousList((ResourceKey<? extends Registry<Object>>)Registries.MOB_EFFECT).fieldOf("effects").forGetter(RemoveStatusEffectsConsumeEffect::effects)).apply(instance, RemoveStatusEffectsConsumeEffect::new));
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, HolderSet<Object>>)ByteBufCodecs.holderSet((ResourceKey<? extends Registry<Object>>)Registries.MOB_EFFECT), RemoveStatusEffectsConsumeEffect::effects, RemoveStatusEffectsConsumeEffect::new);
    }
}
