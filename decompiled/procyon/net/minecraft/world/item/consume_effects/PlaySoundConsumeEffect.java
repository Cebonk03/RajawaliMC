// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.consume_effects;

import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.MapCodec;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.Holder;

record PlaySoundConsumeEffect(Holder<SoundEvent> sound) implements ConsumeEffect {
    public static final MapCodec<PlaySoundConsumeEffect> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, PlaySoundConsumeEffect> STREAM_CODEC;
    
    @Override
    public Type<PlaySoundConsumeEffect> getType() {
        return Type.PLAY_SOUND;
    }
    
    @Override
    public boolean apply(final Level level, final ItemStack stack, final LivingEntity entity) {
        level.playSound(null, entity.blockPosition(), this.sound.value(), entity.getSoundSource(), 1.0f, 1.0f);
        return true;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(SoundEvent.CODEC.fieldOf("sound").forGetter(PlaySoundConsumeEffect::sound)).apply(instance, PlaySoundConsumeEffect::new));
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, Holder<SoundEvent>>)SoundEvent.STREAM_CODEC, PlaySoundConsumeEffect::sound, PlaySoundConsumeEffect::new);
    }
}
