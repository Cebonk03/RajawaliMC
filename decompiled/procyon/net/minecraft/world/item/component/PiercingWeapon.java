// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.component;

import net.minecraft.network.codec.ByteBufCodecs;
import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.phys.BlockHitResult;
import java.util.Iterator;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.EntityHitResult;
import java.util.List;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import java.util.Collection;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Interaction;
import net.minecraft.world.entity.Entity;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.Holder;
import java.util.Optional;

record PiercingWeapon(boolean dealsKnockback, boolean dismounts, Optional<Holder<SoundEvent>> sound, Optional<Holder<SoundEvent>> hitSound) {
    public static final Codec<PiercingWeapon> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, PiercingWeapon> STREAM_CODEC;
    
    public void makeSound(final Entity entity) {
        this.sound.ifPresent(holder -> entity.level().playSound(entity, entity.getX(), entity.getY(), entity.getZ(), holder, entity.getSoundSource(), 1.0f, 1.0f));
    }
    
    public void makeHitSound(final Entity entity) {
        this.hitSound.ifPresent(holder -> entity.level().playSound(null, entity.getX(), entity.getY(), entity.getZ(), holder, entity.getSoundSource(), 1.0f, 1.0f));
    }
    
    public static boolean canHitEntity(final Entity entity, final Entity target) {
        if (!target.isInvulnerable() && target.isAlive()) {
            if (!(target instanceof Interaction)) {
                if (!target.canBeHitByProjectile()) {
                    return false;
                }
                if (target instanceof final Player player) {
                    if (entity instanceof final Player player2) {
                        if (!player2.canHarmPlayer(player)) {
                            return false;
                        }
                    }
                }
                if (entity.isPassengerOfSameVehicle(target)) {
                    return false;
                }
            }
            return true;
        }
        return false;
    }
    
    public void attack(final LivingEntity entity, final EquipmentSlot slot) {
        final float f = (float)entity.getAttributeValue(Attributes.ATTACK_DAMAGE);
        final AttackRange attackRange = entity.entityAttackRange();
        boolean flag = false;
        for (final EntityHitResult entityHitResult : ProjectileUtil.getHitEntitiesAlong(entity, attackRange, entity1 -> canHitEntity(entity, entity1), ClipContext.Block.COLLIDER).map(blockHitResult -> List.of(), collection -> collection)) {
            flag |= entity.stabAttack(slot, entityHitResult.getEntity(), f, true, this.dealsKnockback, this.dismounts);
        }
        entity.onAttack();
        entity.lungeForwardMaybe();
        if (flag) {
            this.makeHitSound(entity);
        }
        this.makeSound(entity);
        entity.swing(InteractionHand.MAIN_HAND, false);
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.BOOL.optionalFieldOf("deals_knockback", true).forGetter(PiercingWeapon::dealsKnockback), Codec.BOOL.optionalFieldOf("dismounts", false).forGetter(PiercingWeapon::dismounts), SoundEvent.CODEC.optionalFieldOf("sound").forGetter(PiercingWeapon::sound), SoundEvent.CODEC.optionalFieldOf("hit_sound").forGetter(PiercingWeapon::hitSound)).apply(instance, PiercingWeapon::new));
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, Boolean>)ByteBufCodecs.BOOL, PiercingWeapon::dealsKnockback, (StreamCodec<? super RegistryFriendlyByteBuf, Boolean>)ByteBufCodecs.BOOL, PiercingWeapon::dismounts, (StreamCodec<? super RegistryFriendlyByteBuf, Optional>)SoundEvent.STREAM_CODEC.apply(ByteBufCodecs::optional), PiercingWeapon::sound, (StreamCodec<? super RegistryFriendlyByteBuf, Optional>)SoundEvent.STREAM_CODEC.apply(ByteBufCodecs::optional), PiercingWeapon::hitSound, PiercingWeapon::new);
    }
}
