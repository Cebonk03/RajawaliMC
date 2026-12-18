// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.component;

import com.mojang.datafixers.util.Function3;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import com.mojang.datafixers.util.Function9;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.util.ExtraCodecs;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.phys.BlockHitResult;
import java.util.Iterator;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.boss.enderdragon.EnderDragonPart;
import net.minecraft.world.phys.EntityHitResult;
import java.util.List;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import java.util.Collection;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import java.util.function.Function;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.Entity;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.Holder;
import java.util.Optional;

record KineticWeapon(int contactCooldownTicks, int delayTicks, Optional<Condition> dismountConditions, Optional<Condition> knockbackConditions, Optional<Condition> damageConditions, float forwardMovement, float damageMultiplier, Optional<Holder<SoundEvent>> sound, Optional<Holder<SoundEvent>> hitSound) {
    public static final int HIT_FEEDBACK_TICKS = 10;
    public static final Codec<KineticWeapon> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, KineticWeapon> STREAM_CODEC;
    
    public static Vec3 getMotion(Entity entity) {
        if (!(entity instanceof Player) && entity.isPassenger()) {
            entity = entity.getRootVehicle();
        }
        return entity.getKnownSpeed().scale(20.0);
    }
    
    public void makeSound(final Entity entity) {
        this.sound.ifPresent(holder -> entity.level().playSound(entity, entity.getX(), entity.getY(), entity.getZ(), holder, entity.getSoundSource(), 1.0f, 1.0f));
    }
    
    public void makeLocalHitSound(final Entity entity) {
        this.hitSound.ifPresent(holder -> entity.level().playLocalSound(entity, holder.value(), entity.getSoundSource(), 1.0f, 1.0f));
    }
    
    public int computeDamageUseDuration() {
        return this.delayTicks + this.damageConditions.map((Function<? super Condition, ? extends Integer>)Condition::maxDurationTicks).orElse(0);
    }
    
    public void damageEntities(final ItemStack stack, final int remainingUseDuration, final LivingEntity entity, final EquipmentSlot slot) {
        int i = stack.getUseDuration(entity) - remainingUseDuration;
        if (i >= this.delayTicks) {
            i -= this.delayTicks;
            final Vec3 lookAngle = entity.getLookAngle();
            final double d = lookAngle.dot(getMotion(entity));
            final float f = (entity instanceof Player) ? 1.0f : 0.2f;
            final AttackRange attackRange = entity.entityAttackRange();
            final double attributeBaseValue = entity.getAttributeBaseValue(Attributes.ATTACK_DAMAGE);
            boolean flag = false;
            Entity entity2 = null;
            for (final EntityHitResult entityHitResult : ProjectileUtil.getHitEntitiesAlong(entity, attackRange, entity2 -> PiercingWeapon.canHitEntity(entity, entity2), ClipContext.Block.COLLIDER).map(blockHitResult -> List.of(), collection -> collection)) {
                entity2 = entityHitResult.getEntity();
                if (entity2 instanceof final EnderDragonPart enderDragonPart) {
                    entity2 = enderDragonPart.parentMob;
                }
                final boolean flag2 = entity.wasRecentlyStabbed(entity2, this.contactCooldownTicks);
                if (!flag2) {
                    entity.rememberStabbedEntity(entity2);
                    final double d2 = lookAngle.dot(getMotion(entity2));
                    final double max = Math.max(0.0, d - d2);
                    final boolean flag3 = this.dismountConditions.isPresent() && this.dismountConditions.get().test(i, d, max, f);
                    final boolean flag4 = this.knockbackConditions.isPresent() && this.knockbackConditions.get().test(i, d, max, f);
                    final boolean flag5 = this.damageConditions.isPresent() && this.damageConditions.get().test(i, d, max, f);
                    if (!flag3 && !flag4 && !flag5) {
                        continue;
                    }
                    final float f2 = (float)attributeBaseValue + Mth.floor(max * this.damageMultiplier);
                    flag |= entity.stabAttack(slot, entity2, f2, flag5, flag4, flag3);
                }
            }
            if (flag) {
                entity.level().broadcastEntityEvent(entity, (byte)2);
                if (entity instanceof final ServerPlayer serverPlayer) {
                    CriteriaTriggers.SPEAR_MOBS_TRIGGER.trigger(serverPlayer, entity.stabbedEntities(entity2 -> entity2 instanceof LivingEntity));
                }
            }
        }
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("contact_cooldown_ticks", 10).forGetter(KineticWeapon::contactCooldownTicks), ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("delay_ticks", 0).forGetter(KineticWeapon::delayTicks), Condition.CODEC.optionalFieldOf("dismount_conditions").forGetter(KineticWeapon::dismountConditions), Condition.CODEC.optionalFieldOf("knockback_conditions").forGetter(KineticWeapon::knockbackConditions), Condition.CODEC.optionalFieldOf("damage_conditions").forGetter(KineticWeapon::damageConditions), Codec.FLOAT.optionalFieldOf("forward_movement", 0.0f).forGetter(KineticWeapon::forwardMovement), Codec.FLOAT.optionalFieldOf("damage_multiplier", 1.0f).forGetter(KineticWeapon::damageMultiplier), SoundEvent.CODEC.optionalFieldOf("sound").forGetter(KineticWeapon::sound), SoundEvent.CODEC.optionalFieldOf("hit_sound").forGetter(KineticWeapon::hitSound)).apply(instance, KineticWeapon::new));
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, Integer>)ByteBufCodecs.VAR_INT, KineticWeapon::contactCooldownTicks, (StreamCodec<? super RegistryFriendlyByteBuf, Integer>)ByteBufCodecs.VAR_INT, KineticWeapon::delayTicks, (StreamCodec<? super RegistryFriendlyByteBuf, Optional>)Condition.STREAM_CODEC.apply(ByteBufCodecs::optional), KineticWeapon::dismountConditions, (StreamCodec<? super RegistryFriendlyByteBuf, Optional>)Condition.STREAM_CODEC.apply(ByteBufCodecs::optional), KineticWeapon::knockbackConditions, (StreamCodec<? super RegistryFriendlyByteBuf, Optional>)Condition.STREAM_CODEC.apply(ByteBufCodecs::optional), KineticWeapon::damageConditions, (StreamCodec<? super RegistryFriendlyByteBuf, Float>)ByteBufCodecs.FLOAT, KineticWeapon::forwardMovement, (StreamCodec<? super RegistryFriendlyByteBuf, Float>)ByteBufCodecs.FLOAT, KineticWeapon::damageMultiplier, (StreamCodec<? super RegistryFriendlyByteBuf, Optional>)SoundEvent.STREAM_CODEC.apply(ByteBufCodecs::optional), KineticWeapon::sound, (StreamCodec<? super RegistryFriendlyByteBuf, Optional>)SoundEvent.STREAM_CODEC.apply(ByteBufCodecs::optional), KineticWeapon::hitSound, KineticWeapon::new);
    }
    
    record Condition(int maxDurationTicks, float minSpeed, float minRelativeSpeed) {
        public static final Codec<Condition> CODEC;
        public static final StreamCodec<ByteBuf, Condition> STREAM_CODEC;
        
        public boolean test(final int durationTicks, final double speed, final double relativeSpeed, final double speedMultiplier) {
            return durationTicks <= this.maxDurationTicks && speed >= this.minSpeed * speedMultiplier && relativeSpeed >= this.minRelativeSpeed * speedMultiplier;
        }
        
        public static Optional<Condition> ofAttackerSpeed(final int maxDurationTicks, final float minSpeed) {
            return Optional.of(new Condition(maxDurationTicks, minSpeed, 0.0f));
        }
        
        public static Optional<Condition> ofRelativeSpeed(final int maxDurationTicks, final float minRelativeSpeed) {
            return Optional.of(new Condition(maxDurationTicks, 0.0f, minRelativeSpeed));
        }
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(ExtraCodecs.NON_NEGATIVE_INT.fieldOf("max_duration_ticks").forGetter(Condition::maxDurationTicks), Codec.FLOAT.optionalFieldOf("min_speed", 0.0f).forGetter(Condition::minSpeed), Codec.FLOAT.optionalFieldOf("min_relative_speed", 0.0f).forGetter(Condition::minRelativeSpeed)).apply(instance, Condition::new));
            STREAM_CODEC = StreamCodec.composite((StreamCodec<? super ByteBuf, Integer>)ByteBufCodecs.VAR_INT, Condition::maxDurationTicks, (StreamCodec<? super ByteBuf, Float>)ByteBufCodecs.FLOAT, Condition::minSpeed, (StreamCodec<? super ByteBuf, Float>)ByteBufCodecs.FLOAT, Condition::minRelativeSpeed, Condition::new);
        }
    }
}
