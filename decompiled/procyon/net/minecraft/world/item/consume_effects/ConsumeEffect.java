// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.consume_effects;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.core.registries.Registries;
import com.mojang.serialization.MapCodec;
import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;

public interface ConsumeEffect
{
    public static final Codec<ConsumeEffect> CODEC = BuiltInRegistries.CONSUME_EFFECT_TYPE.byNameCodec().dispatch((Function<? super ConsumeEffect, ? extends Type<?>>)ConsumeEffect::getType, (Function<? super Type<?>, ? extends MapCodec<? extends ConsumeEffect>>)Type::codec);
    public static final StreamCodec<RegistryFriendlyByteBuf, ConsumeEffect> STREAM_CODEC = ByteBufCodecs.registry((ResourceKey<? extends Registry<Object>>)Registries.CONSUME_EFFECT_TYPE).dispatch((Function<? super ConsumeEffect, ?>)ConsumeEffect::getType, (Function<? super Object, ? extends StreamCodec<? super RegistryFriendlyByteBuf, ? extends ConsumeEffect>>)Type::streamCodec);
    
    Type<? extends ConsumeEffect> getType();
    
    default boolean apply(final Level level, final ItemStack stack, final LivingEntity entity) {
        return this.apply(level, stack, entity, EntityPotionEffectEvent.Cause.UNKNOWN);
    }
    
    default boolean apply(final Level level, final ItemStack stack, final LivingEntity entity, final EntityPotionEffectEvent.Cause cause) {
        return this.apply(level, stack, entity);
    }
    
    record Type<T extends ConsumeEffect>(MapCodec<T> codec, StreamCodec<RegistryFriendlyByteBuf, T> streamCodec) {
        public static final Type<ApplyStatusEffectsConsumeEffect> APPLY_EFFECTS;
        public static final Type<RemoveStatusEffectsConsumeEffect> REMOVE_EFFECTS;
        public static final Type<ClearAllStatusEffectsConsumeEffect> CLEAR_ALL_EFFECTS;
        public static final Type<TeleportRandomlyConsumeEffect> TELEPORT_RANDOMLY;
        public static final Type<PlaySoundConsumeEffect> PLAY_SOUND;
        
        private static <T extends ConsumeEffect> Type<T> register(final String name, final MapCodec<T> codec, final StreamCodec<RegistryFriendlyByteBuf, T> streamCodec) {
            return Registry.register(BuiltInRegistries.CONSUME_EFFECT_TYPE, name, new Type<T>(codec, streamCodec));
        }
        
        static {
            APPLY_EFFECTS = register("apply_effects", ApplyStatusEffectsConsumeEffect.CODEC, ApplyStatusEffectsConsumeEffect.STREAM_CODEC);
            REMOVE_EFFECTS = register("remove_effects", RemoveStatusEffectsConsumeEffect.CODEC, RemoveStatusEffectsConsumeEffect.STREAM_CODEC);
            CLEAR_ALL_EFFECTS = register("clear_all_effects", ClearAllStatusEffectsConsumeEffect.CODEC, ClearAllStatusEffectsConsumeEffect.STREAM_CODEC);
            TELEPORT_RANDOMLY = register("teleport_randomly", TeleportRandomlyConsumeEffect.CODEC, TeleportRandomlyConsumeEffect.STREAM_CODEC);
            PLAY_SOUND = register("play_sound", PlaySoundConsumeEffect.CODEC, PlaySoundConsumeEffect.STREAM_CODEC);
        }
    }
}
