// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.consume_effects;

import net.minecraft.network.codec.ByteBufCodecs;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Iterator;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.effect.MobEffectInstance;
import java.util.List;

record ApplyStatusEffectsConsumeEffect(List<MobEffectInstance> effects, float probability) implements ConsumeEffect {
    public static final MapCodec<ApplyStatusEffectsConsumeEffect> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, ApplyStatusEffectsConsumeEffect> STREAM_CODEC;
    
    public ApplyStatusEffectsConsumeEffect(final MobEffectInstance effect, final float probability) {
        this(List.of(effect), probability);
    }
    
    public ApplyStatusEffectsConsumeEffect(final List<MobEffectInstance> effects) {
        this(effects, 1.0f);
    }
    
    public ApplyStatusEffectsConsumeEffect(final MobEffectInstance effect) {
        this(effect, 1.0f);
    }
    
    @Override
    public Type<ApplyStatusEffectsConsumeEffect> getType() {
        return Type.APPLY_EFFECTS;
    }
    
    @Override
    public boolean apply(final Level level, final ItemStack stack, final LivingEntity entity, final EntityPotionEffectEvent.Cause cause) {
        if (entity.getRandom().nextFloat() >= this.probability) {
            return false;
        }
        boolean flag = false;
        for (final MobEffectInstance mobEffectInstance : this.effects) {
            if (entity.addEffect(new MobEffectInstance(mobEffectInstance), cause)) {
                flag = true;
            }
        }
        return flag;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(MobEffectInstance.CODEC.listOf().fieldOf("effects").forGetter(ApplyStatusEffectsConsumeEffect::effects), Codec.floatRange(0.0f, 1.0f).optionalFieldOf("probability", 1.0f).forGetter(ApplyStatusEffectsConsumeEffect::probability)).apply(instance, ApplyStatusEffectsConsumeEffect::new));
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, List>)MobEffectInstance.STREAM_CODEC.apply((StreamCodec.CodecOperation<RegistryFriendlyByteBuf, MobEffectInstance, T1>)ByteBufCodecs.list()), ApplyStatusEffectsConsumeEffect::effects, (StreamCodec<? super RegistryFriendlyByteBuf, Float>)ByteBufCodecs.FLOAT, ApplyStatusEffectsConsumeEffect::probability, ApplyStatusEffectsConsumeEffect::new);
    }
}
