// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.component;

import com.mojang.datafixers.util.Function3;
import io.netty.buffer.ByteBuf;
import com.mojang.datafixers.util.Function4;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.HolderSet;
import net.minecraft.network.codec.ByteBufCodecs;
import com.mojang.datafixers.util.Function7;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.ExtraCodecs;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Iterator;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.stats.Stat;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.Level;
import io.papermc.paper.event.player.PlayerShieldDisableEvent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.Holder;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.tags.TagKey;
import java.util.Optional;
import java.util.List;

record BlocksAttacks(float blockDelaySeconds, float disableCooldownScale, List<DamageReduction> damageReductions, ItemDamageFunction itemDamage, Optional<TagKey<DamageType>> bypassedBy, Optional<Holder<SoundEvent>> blockSound, Optional<Holder<SoundEvent>> disableSound) {
    public static final Codec<BlocksAttacks> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, BlocksAttacks> STREAM_CODEC;
    
    public void onBlocked(final ServerLevel level, final LivingEntity entity) {
        this.blockSound.ifPresent(sound -> level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), sound, entity.getSoundSource(), 1.0f, 0.8f + level.random.nextFloat() * 0.4f));
    }
    
    public void disable(final ServerLevel level, final LivingEntity entity, final float duration, final ItemStack stack, final LivingEntity attacker) {
        final int i = this.disableBlockingForTicks(duration);
        if (i > 0) {
            if (entity instanceof final Player player) {
                final PlayerShieldDisableEvent shieldDisableEvent = new PlayerShieldDisableEvent((org.bukkit.entity.Player)player.getBukkitEntity(), attacker.getBukkitEntity(), i);
                if (!shieldDisableEvent.callEvent()) {
                    return;
                }
                player.getCooldowns().addCooldown(stack, shieldDisableEvent.getCooldown());
            }
            entity.stopUsingItem();
            this.disableSound.ifPresent(sound -> level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), sound, entity.getSoundSource(), 0.8f, 0.8f + level.random.nextFloat() * 0.4f));
        }
    }
    
    public void hurtBlockingItem(final Level level, final ItemStack stack, final LivingEntity entity, final InteractionHand hand, final float damage) {
        if (entity instanceof final Player player) {
            if (!level.isClientSide()) {
                player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
            }
            final int i = this.itemDamage.apply(damage);
            if (i > 0) {
                stack.hurtAndBreak(i, entity, hand.asEquipmentSlot());
            }
        }
    }
    
    private int disableBlockingForTicks(final float duration) {
        final float f = duration * this.disableCooldownScale;
        return (f > 0.0f) ? Math.round(f * 20.0f) : 0;
    }
    
    public int blockDelayTicks() {
        return Math.round(this.blockDelaySeconds * 20.0f);
    }
    
    public float resolveBlockedDamage(final DamageSource damageSource, final float damageAmount, final double horizontalAngle) {
        float f = 0.0f;
        for (final DamageReduction damageReduction : this.damageReductions) {
            f += damageReduction.resolve(damageSource, damageAmount, horizontalAngle);
        }
        return Mth.clamp(f, 0.0f, damageAmount);
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(ExtraCodecs.NON_NEGATIVE_FLOAT.optionalFieldOf("block_delay_seconds", 0.0f).forGetter(BlocksAttacks::blockDelaySeconds), ExtraCodecs.NON_NEGATIVE_FLOAT.optionalFieldOf("disable_cooldown_scale", 1.0f).forGetter(BlocksAttacks::disableCooldownScale), DamageReduction.CODEC.listOf().optionalFieldOf("damage_reductions", List.of(new DamageReduction(90.0f, Optional.empty(), 0.0f, 1.0f))).forGetter(BlocksAttacks::damageReductions), ItemDamageFunction.CODEC.optionalFieldOf("item_damage", ItemDamageFunction.DEFAULT).forGetter(BlocksAttacks::itemDamage), TagKey.hashedCodec((ResourceKey<? extends Registry<Object>>)Registries.DAMAGE_TYPE).optionalFieldOf("bypassed_by").forGetter(BlocksAttacks::bypassedBy), SoundEvent.CODEC.optionalFieldOf("block_sound").forGetter(BlocksAttacks::blockSound), SoundEvent.CODEC.optionalFieldOf("disabled_sound").forGetter(BlocksAttacks::disableSound)).apply(instance, BlocksAttacks::new));
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, Float>)ByteBufCodecs.FLOAT, BlocksAttacks::blockDelaySeconds, (StreamCodec<? super RegistryFriendlyByteBuf, Float>)ByteBufCodecs.FLOAT, BlocksAttacks::disableCooldownScale, (StreamCodec<? super RegistryFriendlyByteBuf, List>)DamageReduction.STREAM_CODEC.apply((StreamCodec.CodecOperation<RegistryFriendlyByteBuf, DamageReduction, T3>)ByteBufCodecs.list()), BlocksAttacks::damageReductions, (StreamCodec<? super RegistryFriendlyByteBuf, ItemDamageFunction>)ItemDamageFunction.STREAM_CODEC, BlocksAttacks::itemDamage, (StreamCodec<? super RegistryFriendlyByteBuf, Optional>)TagKey.streamCodec((ResourceKey<? extends Registry<Object>>)Registries.DAMAGE_TYPE).apply(ByteBufCodecs::optional), BlocksAttacks::bypassedBy, (StreamCodec<? super RegistryFriendlyByteBuf, Optional>)SoundEvent.STREAM_CODEC.apply(ByteBufCodecs::optional), BlocksAttacks::blockSound, (StreamCodec<? super RegistryFriendlyByteBuf, Optional>)SoundEvent.STREAM_CODEC.apply(ByteBufCodecs::optional), BlocksAttacks::disableSound, BlocksAttacks::new);
    }
    
    record DamageReduction(float horizontalBlockingAngle, Optional<HolderSet<DamageType>> type, float base, float factor) {
        public static final Codec<DamageReduction> CODEC;
        public static final StreamCodec<RegistryFriendlyByteBuf, DamageReduction> STREAM_CODEC;
        
        public float resolve(final DamageSource damageSource, final float damageAmount, final double horizontalAngle) {
            if (horizontalAngle > 0.017453292f * this.horizontalBlockingAngle) {
                return 0.0f;
            }
            return (this.type.isPresent() && !this.type.get().contains(damageSource.typeHolder())) ? 0.0f : Mth.clamp(this.base + this.factor * damageAmount, 0.0f, damageAmount);
        }
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(ExtraCodecs.POSITIVE_FLOAT.optionalFieldOf("horizontal_blocking_angle", 90.0f).forGetter(DamageReduction::horizontalBlockingAngle), RegistryCodecs.homogeneousList((ResourceKey<? extends Registry<Object>>)Registries.DAMAGE_TYPE).optionalFieldOf("type").forGetter(DamageReduction::type), Codec.FLOAT.fieldOf("base").forGetter(DamageReduction::base), Codec.FLOAT.fieldOf("factor").forGetter(DamageReduction::factor)).apply(instance, DamageReduction::new));
            STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, Float>)ByteBufCodecs.FLOAT, DamageReduction::horizontalBlockingAngle, (StreamCodec<? super RegistryFriendlyByteBuf, Optional>)ByteBufCodecs.holderSet((ResourceKey<? extends Registry<Object>>)Registries.DAMAGE_TYPE).apply(ByteBufCodecs::optional), DamageReduction::type, (StreamCodec<? super RegistryFriendlyByteBuf, Float>)ByteBufCodecs.FLOAT, DamageReduction::base, (StreamCodec<? super RegistryFriendlyByteBuf, Float>)ByteBufCodecs.FLOAT, DamageReduction::factor, DamageReduction::new);
        }
    }
    
    record ItemDamageFunction(float threshold, float base, float factor) {
        public static final Codec<ItemDamageFunction> CODEC;
        public static final StreamCodec<ByteBuf, ItemDamageFunction> STREAM_CODEC;
        public static final ItemDamageFunction DEFAULT;
        
        public int apply(final float damageAmount) {
            return (damageAmount < this.threshold) ? 0 : Mth.floor(this.base + this.factor * damageAmount);
        }
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(ExtraCodecs.NON_NEGATIVE_FLOAT.fieldOf("threshold").forGetter(ItemDamageFunction::threshold), Codec.FLOAT.fieldOf("base").forGetter(ItemDamageFunction::base), Codec.FLOAT.fieldOf("factor").forGetter(ItemDamageFunction::factor)).apply(instance, ItemDamageFunction::new));
            STREAM_CODEC = StreamCodec.composite((StreamCodec<? super ByteBuf, Float>)ByteBufCodecs.FLOAT, ItemDamageFunction::threshold, (StreamCodec<? super ByteBuf, Float>)ByteBufCodecs.FLOAT, ItemDamageFunction::base, (StreamCodec<? super ByteBuf, Float>)ByteBufCodecs.FLOAT, ItemDamageFunction::factor, ItemDamageFunction::new);
            DEFAULT = new ItemDamageFunction(1.0f, 0.0f, 1.0f);
        }
    }
}
