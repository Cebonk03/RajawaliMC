// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.food;

import net.minecraft.network.codec.ByteBufCodecs;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.util.ExtraCodecs;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Mth;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import net.minecraft.world.item.component.ConsumableListener;

record FoodProperties(int nutrition, float saturation, boolean canAlwaysEat) implements ConsumableListener {
    public static final Codec<FoodProperties> DIRECT_CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, FoodProperties> DIRECT_STREAM_CODEC;
    
    @Override
    public boolean equals(final Object obj) {
        if (this != obj && obj instanceof FoodProperties) {
            final FoodProperties other = (FoodProperties)obj;
            return this.nutrition == other.nutrition && this.saturation == other.saturation && this.canAlwaysEat == other.canAlwaysEat;
        }
        return true;
    }
    
    @Override
    public int hashCode() {
        int result = this.nutrition;
        result = 31 * result + Float.floatToIntBits(this.saturation);
        result = 31 * result + (this.canAlwaysEat ? 1 : 0);
        return result;
    }
    
    @Override
    public void onConsume(final Level level, final LivingEntity entity, final ItemStack stack, final Consumable consumable) {
        final RandomSource random = entity.getRandom();
        level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), consumable.sound().value(), SoundSource.NEUTRAL, 1.0f, random.triangle(1.0f, 0.4f));
        if (entity instanceof final Player player) {
            player.getFoodData().eat(this, stack, (ServerPlayer)player);
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_BURP, SoundSource.PLAYERS, 0.5f, Mth.randomBetween(random, 0.9f, 1.0f));
        }
    }
    
    static {
        DIRECT_CODEC = RecordCodecBuilder.create(instance -> instance.group(ExtraCodecs.NON_NEGATIVE_INT.fieldOf("nutrition").forGetter(FoodProperties::nutrition), Codec.FLOAT.fieldOf("saturation").forGetter(FoodProperties::saturation), Codec.BOOL.optionalFieldOf("can_always_eat", false).forGetter(FoodProperties::canAlwaysEat)).apply(instance, FoodProperties::new));
        DIRECT_STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, Integer>)ByteBufCodecs.VAR_INT, FoodProperties::nutrition, (StreamCodec<? super RegistryFriendlyByteBuf, Float>)ByteBufCodecs.FLOAT, FoodProperties::saturation, (StreamCodec<? super RegistryFriendlyByteBuf, Boolean>)ByteBufCodecs.BOOL, FoodProperties::canAlwaysEat, FoodProperties::new);
    }
    
    public static class Builder
    {
        private int nutrition;
        private float saturationModifier;
        private boolean canAlwaysEat;
        
        public Builder nutrition(final int nutrition) {
            this.nutrition = nutrition;
            return this;
        }
        
        public Builder saturationModifier(final float saturationModifier) {
            this.saturationModifier = saturationModifier;
            return this;
        }
        
        public Builder alwaysEdible() {
            this.canAlwaysEat = true;
            return this;
        }
        
        public FoodProperties build() {
            final float f = FoodConstants.saturationByModifier(this.nutrition, this.saturationModifier);
            return new FoodProperties(this.nutrition, f, this.canAlwaysEat);
        }
    }
}
