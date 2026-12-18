// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.consume_effects;

import org.bukkit.event.entity.EntityPotionEffectEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.MapCodec;

record ClearAllStatusEffectsConsumeEffect() implements ConsumeEffect {
    public static final ClearAllStatusEffectsConsumeEffect INSTANCE;
    public static final MapCodec<ClearAllStatusEffectsConsumeEffect> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, ClearAllStatusEffectsConsumeEffect> STREAM_CODEC;
    
    @Override
    public Type<ClearAllStatusEffectsConsumeEffect> getType() {
        return Type.CLEAR_ALL_EFFECTS;
    }
    
    @Override
    public boolean apply(final Level level, final ItemStack stack, final LivingEntity entity, final EntityPotionEffectEvent.Cause cause) {
        return entity.removeAllEffects(cause);
    }
    
    static {
        INSTANCE = new ClearAllStatusEffectsConsumeEffect();
        CODEC = MapCodec.unit(ClearAllStatusEffectsConsumeEffect.INSTANCE);
        STREAM_CODEC = StreamCodec.unit(ClearAllStatusEffectsConsumeEffect.INSTANCE);
    }
}
