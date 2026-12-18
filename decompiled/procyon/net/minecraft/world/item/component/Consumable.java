// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.component;

import net.minecraft.world.item.consume_effects.PlaySoundConsumeEffect;
import java.util.ArrayList;
import net.minecraft.network.codec.ByteBufCodecs;
import com.mojang.datafixers.util.Function5;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.ExtraCodecs;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.server.players.PlayerList;
import net.minecraft.network.protocol.game.ClientboundBundlePacket;
import java.util.function.Consumer;
import java.util.Objects;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.Packet;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.gameevent.GameEvent;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import net.minecraft.world.item.Items;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.stats.Stat;
import net.minecraft.stats.Stats;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import net.minecraft.world.item.consume_effects.ConsumeEffect;
import java.util.List;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemUseAnimation;

record Consumable(float consumeSeconds, ItemUseAnimation animation, Holder<SoundEvent> sound, boolean hasConsumeParticles, List<ConsumeEffect> onConsumeEffects) {
    public static final float DEFAULT_CONSUME_SECONDS = 1.6f;
    private static final int CONSUME_EFFECTS_INTERVAL = 4;
    private static final float CONSUME_EFFECTS_START_FRACTION = 0.21875f;
    public static final Codec<Consumable> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, Consumable> STREAM_CODEC;
    
    public InteractionResult startConsuming(final LivingEntity entity, final ItemStack stack, final InteractionHand hand) {
        if (!this.canConsume(entity, stack)) {
            return InteractionResult.FAIL;
        }
        final boolean flag = this.consumeTicks() > 0;
        if (flag) {
            entity.startUsingItem(hand);
            return InteractionResult.CONSUME;
        }
        final ItemStack itemStack = this.onConsume(entity.level(), entity, stack);
        return InteractionResult.CONSUME.heldItemTransformedTo(itemStack);
    }
    
    public ItemStack onConsume(final Level level, final LivingEntity entity, final ItemStack stack) {
        final RandomSource random = entity.getRandom();
        this.emitParticlesAndSounds(random, entity, stack, 16);
        if (entity instanceof final ServerPlayer serverPlayer) {
            serverPlayer.awardStat(Stats.ITEM_USED.get(stack.getItem()));
            CriteriaTriggers.CONSUME_ITEM.trigger(serverPlayer, stack);
        }
        stack.getAllOfType((Class<?>)ConsumableListener.class).forEach(consumableListener -> consumableListener.onConsume(level, entity, stack, this));
        if (!level.isClientSide()) {
            EntityPotionEffectEvent.Cause cause;
            if (stack.is(Items.MILK_BUCKET)) {
                cause = EntityPotionEffectEvent.Cause.MILK;
            }
            else if (stack.is(Items.POTION)) {
                cause = EntityPotionEffectEvent.Cause.POTION_DRINK;
            }
            else {
                cause = EntityPotionEffectEvent.Cause.FOOD;
            }
            this.onConsumeEffects.forEach(consumeEffect -> consumeEffect.apply(level, stack, entity, cause));
        }
        entity.gameEvent((this.animation == ItemUseAnimation.DRINK) ? GameEvent.DRINK : GameEvent.EAT);
        stack.consume(1, entity);
        return stack;
    }
    
    public void cancelUsingItem(final ServerPlayer player, final ItemStack stack) {
        final List<Packet<? super ClientGamePacketListener>> packets = new ObjectArrayList<Packet<? super ClientGamePacketListener>>();
        stack.getAllOfType((Class<?>)ConsumableListener.class).forEach(listener -> listener.cancelUsingItem(player, stack, packets));
        final PlayerList playerList = player.level().getServer().getPlayerList();
        final List<Packet<? super ClientGamePacketListener>> obj = packets;
        Objects.requireNonNull((ObjectArrayList)obj);
        playerList.sendActiveEffects(player, (Consumer<Packet<? super ClientGamePacketListener>>)obj::add);
        player.connection.send(new ClientboundBundlePacket(packets));
    }
    
    public boolean canConsume(final LivingEntity entity, final ItemStack stack) {
        final FoodProperties foodProperties = stack.get((DataComponentType<? extends FoodProperties>)DataComponents.FOOD);
        if (foodProperties != null && entity instanceof Player) {
            final Player player = (Player)entity;
            if (!player.canEat(foodProperties.canAlwaysEat())) {
                return false;
            }
        }
        return true;
    }
    
    public int consumeTicks() {
        return (int)(this.consumeSeconds * 20.0f);
    }
    
    public void emitParticlesAndSounds(final RandomSource random, final LivingEntity entity, final ItemStack stack, final int amount) {
        final float f = random.nextBoolean() ? 0.5f : 1.0f;
        final float f2 = random.triangle(1.0f, 0.2f);
        final float f3 = 0.5f;
        final float f4 = Mth.randomBetween(random, 0.9f, 1.0f);
        final float f5 = (this.animation == ItemUseAnimation.DRINK) ? 0.5f : f;
        final float f6 = (this.animation == ItemUseAnimation.DRINK) ? f4 : f2;
        if (this.hasConsumeParticles) {
            entity.spawnItemParticles(stack, amount);
        }
        SoundEvent consumeSound;
        if (entity instanceof final OverrideConsumeSound overrideConsumeSound) {
            consumeSound = overrideConsumeSound.getConsumeSound(stack);
        }
        else {
            consumeSound = this.sound.value();
        }
        final SoundEvent soundEvent = consumeSound;
        entity.playSound(soundEvent, f5, f6);
    }
    
    public boolean shouldEmitParticlesAndSounds(final int remainingUseDuration) {
        final int i = this.consumeTicks() - remainingUseDuration;
        final int i2 = (int)(this.consumeTicks() * 0.21875f);
        final boolean flag = i > i2;
        return flag && remainingUseDuration % 4 == 0;
    }
    
    public static Builder builder() {
        return new Builder();
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(ExtraCodecs.NON_NEGATIVE_FLOAT.optionalFieldOf("consume_seconds", 1.6f).forGetter(Consumable::consumeSeconds), ItemUseAnimation.CODEC.optionalFieldOf("animation", ItemUseAnimation.EAT).forGetter(Consumable::animation), SoundEvent.CODEC.optionalFieldOf("sound", SoundEvents.GENERIC_EAT).forGetter(Consumable::sound), Codec.BOOL.optionalFieldOf("has_consume_particles", true).forGetter(Consumable::hasConsumeParticles), ConsumeEffect.CODEC.listOf().optionalFieldOf("on_consume_effects", List.of()).forGetter(Consumable::onConsumeEffects)).apply(instance, Consumable::new));
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, Float>)ByteBufCodecs.FLOAT, Consumable::consumeSeconds, (StreamCodec<? super RegistryFriendlyByteBuf, ItemUseAnimation>)ItemUseAnimation.STREAM_CODEC, Consumable::animation, (StreamCodec<? super RegistryFriendlyByteBuf, Holder<SoundEvent>>)SoundEvent.STREAM_CODEC, Consumable::sound, (StreamCodec<? super RegistryFriendlyByteBuf, Boolean>)ByteBufCodecs.BOOL, Consumable::hasConsumeParticles, (StreamCodec<? super RegistryFriendlyByteBuf, List>)ConsumeEffect.STREAM_CODEC.apply((StreamCodec.CodecOperation<RegistryFriendlyByteBuf, ConsumeEffect, T5>)ByteBufCodecs.list()), Consumable::onConsumeEffects, Consumable::new);
    }
    
    public static class Builder
    {
        private float consumeSeconds;
        private ItemUseAnimation animation;
        private Holder<SoundEvent> sound;
        private boolean hasConsumeParticles;
        private final List<ConsumeEffect> onConsumeEffects;
        
        Builder() {
            this.consumeSeconds = 1.6f;
            this.animation = ItemUseAnimation.EAT;
            this.sound = SoundEvents.GENERIC_EAT;
            this.hasConsumeParticles = true;
            this.onConsumeEffects = new ArrayList<ConsumeEffect>();
        }
        
        public Builder consumeSeconds(final float consumeSeconds) {
            this.consumeSeconds = consumeSeconds;
            return this;
        }
        
        public Builder animation(final ItemUseAnimation animation) {
            this.animation = animation;
            return this;
        }
        
        public Builder sound(final Holder<SoundEvent> sound) {
            this.sound = sound;
            return this;
        }
        
        public Builder soundAfterConsume(final Holder<SoundEvent> consumptionSound) {
            return this.onConsume(new PlaySoundConsumeEffect(consumptionSound));
        }
        
        public Builder hasConsumeParticles(final boolean hasConsumeParticles) {
            this.hasConsumeParticles = hasConsumeParticles;
            return this;
        }
        
        public Builder onConsume(final ConsumeEffect effect) {
            this.onConsumeEffects.add(effect);
            return this;
        }
        
        public Consumable build() {
            return new Consumable(this.consumeSeconds, this.animation, this.sound, this.hasConsumeParticles, this.onConsumeEffects);
        }
    }
    
    public interface OverrideConsumeSound
    {
        SoundEvent getConsumeSound(final ItemStack p0);
    }
}
