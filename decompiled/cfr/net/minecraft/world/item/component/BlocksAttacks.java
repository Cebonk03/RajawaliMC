/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.component;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import io.papermc.paper.event.player.PlayerShieldDisableEvent;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.stats.Stats;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public record BlocksAttacks(float blockDelaySeconds, float disableCooldownScale, List<DamageReduction> damageReductions, ItemDamageFunction itemDamage, Optional<TagKey<DamageType>> bypassedBy, Optional<Holder<SoundEvent>> blockSound, Optional<Holder<SoundEvent>> disableSound) {
    public static final Codec<BlocksAttacks> CODEC = RecordCodecBuilder.create(instance -> instance.group(ExtraCodecs.NON_NEGATIVE_FLOAT.optionalFieldOf("block_delay_seconds", Float.valueOf(0.0f)).forGetter(BlocksAttacks::blockDelaySeconds), ExtraCodecs.NON_NEGATIVE_FLOAT.optionalFieldOf("disable_cooldown_scale", Float.valueOf(1.0f)).forGetter(BlocksAttacks::disableCooldownScale), DamageReduction.CODEC.listOf().optionalFieldOf("damage_reductions", List.of(new DamageReduction(90.0f, Optional.empty(), 0.0f, 1.0f))).forGetter(BlocksAttacks::damageReductions), ItemDamageFunction.CODEC.optionalFieldOf("item_damage", ItemDamageFunction.DEFAULT).forGetter(BlocksAttacks::itemDamage), TagKey.hashedCodec(Registries.DAMAGE_TYPE).optionalFieldOf("bypassed_by").forGetter(BlocksAttacks::bypassedBy), SoundEvent.CODEC.optionalFieldOf("block_sound").forGetter(BlocksAttacks::blockSound), SoundEvent.CODEC.optionalFieldOf("disabled_sound").forGetter(BlocksAttacks::disableSound)).apply((Applicative<BlocksAttacks, ?>)instance, BlocksAttacks::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, BlocksAttacks> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.FLOAT, BlocksAttacks::blockDelaySeconds, ByteBufCodecs.FLOAT, BlocksAttacks::disableCooldownScale, DamageReduction.STREAM_CODEC.apply(ByteBufCodecs.list()), BlocksAttacks::damageReductions, ItemDamageFunction.STREAM_CODEC, BlocksAttacks::itemDamage, TagKey.streamCodec(Registries.DAMAGE_TYPE).apply(ByteBufCodecs::optional), BlocksAttacks::bypassedBy, SoundEvent.STREAM_CODEC.apply(ByteBufCodecs::optional), BlocksAttacks::blockSound, SoundEvent.STREAM_CODEC.apply(ByteBufCodecs::optional), BlocksAttacks::disableSound, BlocksAttacks::new);
    private static transient /* synthetic */ String VhAOogUxrA = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public void onBlocked(ServerLevel level, LivingEntity entity) {
        this.blockSound.ifPresent(sound -> level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), (Holder<SoundEvent>)sound, entity.getSoundSource(), 1.0f, 0.8f + level.random.nextFloat() * 0.4f));
    }

    public void disable(ServerLevel level, LivingEntity entity, float duration, ItemStack stack, LivingEntity attacker) {
        int i = this.disableBlockingForTicks(duration);
        if (i > 0) {
            if (entity instanceof Player) {
                Player player = (Player)entity;
                PlayerShieldDisableEvent shieldDisableEvent = new PlayerShieldDisableEvent((org.bukkit.entity.Player)((Object)player.getBukkitEntity()), attacker.getBukkitEntity(), i);
                if (!shieldDisableEvent.callEvent()) {
                    return;
                }
                player.getCooldowns().addCooldown(stack, shieldDisableEvent.getCooldown());
            }
            entity.stopUsingItem();
            this.disableSound.ifPresent(sound -> level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), (Holder<SoundEvent>)sound, entity.getSoundSource(), 0.8f, 0.8f + level.random.nextFloat() * 0.4f));
        }
    }

    public void hurtBlockingItem(Level level, ItemStack stack, LivingEntity entity, InteractionHand hand, float damage) {
        if (entity instanceof Player) {
            int i;
            Player player = (Player)entity;
            if (!level.isClientSide()) {
                player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
            }
            if ((i = this.itemDamage.apply(damage)) > 0) {
                stack.hurtAndBreak(i, entity, hand.asEquipmentSlot());
            }
        }
    }

    private int disableBlockingForTicks(float duration) {
        float f = duration * this.disableCooldownScale;
        return f > 0.0f ? Math.round(f * 20.0f) : 0;
    }

    public int blockDelayTicks() {
        return Math.round(this.blockDelaySeconds * 20.0f);
    }

    public float resolveBlockedDamage(DamageSource damageSource, float damageAmount, double horizontalAngle) {
        float f = 0.0f;
        for (DamageReduction damageReduction : this.damageReductions) {
            f += damageReduction.resolve(damageSource, damageAmount, horizontalAngle);
        }
        return Mth.clamp(f, 0.0f, damageAmount);
    }

    public record ItemDamageFunction(float threshold, float base, float factor) {
        public static final Codec<ItemDamageFunction> CODEC = RecordCodecBuilder.create(instance -> instance.group(((MapCodec)ExtraCodecs.NON_NEGATIVE_FLOAT.fieldOf("threshold")).forGetter(ItemDamageFunction::threshold), ((MapCodec)Codec.FLOAT.fieldOf("base")).forGetter(ItemDamageFunction::base), ((MapCodec)Codec.FLOAT.fieldOf("factor")).forGetter(ItemDamageFunction::factor)).apply((Applicative<ItemDamageFunction, ?>)instance, ItemDamageFunction::new));
        public static final StreamCodec<ByteBuf, ItemDamageFunction> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.FLOAT, ItemDamageFunction::threshold, ByteBufCodecs.FLOAT, ItemDamageFunction::base, ByteBufCodecs.FLOAT, ItemDamageFunction::factor, ItemDamageFunction::new);
        public static final ItemDamageFunction DEFAULT = new ItemDamageFunction(1.0f, 0.0f, 1.0f);
        private static transient /* synthetic */ String tcPNQYcmFq = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public int apply(float damageAmount) {
            return damageAmount < this.threshold ? 0 : Mth.floor(this.base + this.factor * damageAmount);
        }
    }

    public record DamageReduction(float horizontalBlockingAngle, Optional<HolderSet<DamageType>> type, float base, float factor) {
        public static final Codec<DamageReduction> CODEC = RecordCodecBuilder.create(instance -> instance.group(ExtraCodecs.POSITIVE_FLOAT.optionalFieldOf("horizontal_blocking_angle", Float.valueOf(90.0f)).forGetter(DamageReduction::horizontalBlockingAngle), RegistryCodecs.homogeneousList(Registries.DAMAGE_TYPE).optionalFieldOf("type").forGetter(DamageReduction::type), ((MapCodec)Codec.FLOAT.fieldOf("base")).forGetter(DamageReduction::base), ((MapCodec)Codec.FLOAT.fieldOf("factor")).forGetter(DamageReduction::factor)).apply((Applicative<DamageReduction, ?>)instance, DamageReduction::new));
        public static final StreamCodec<RegistryFriendlyByteBuf, DamageReduction> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.FLOAT, DamageReduction::horizontalBlockingAngle, ByteBufCodecs.holderSet(Registries.DAMAGE_TYPE).apply(ByteBufCodecs::optional), DamageReduction::type, ByteBufCodecs.FLOAT, DamageReduction::base, ByteBufCodecs.FLOAT, DamageReduction::factor, DamageReduction::new);
        private static transient /* synthetic */ String btmHlqGBoq = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public float resolve(DamageSource damageSource, float damageAmount, double horizontalAngle) {
            if (horizontalAngle > (double)((float)Math.PI / 180 * this.horizontalBlockingAngle)) {
                return 0.0f;
            }
            return this.type.isPresent() && !this.type.get().contains(damageSource.typeHolder()) ? 0.0f : Mth.clamp(this.base + this.factor * damageAmount, 0.0f, damageAmount);
        }
    }
}

