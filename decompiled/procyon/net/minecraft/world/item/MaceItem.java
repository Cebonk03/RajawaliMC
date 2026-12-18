// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.TamableAnimal;
import java.util.function.Predicate;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.phys.Vec3;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.Level;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.entity.Entity;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import org.bukkit.event.Event;
import io.papermc.paper.event.entity.EntityAttemptSmashAttackEvent;
import net.minecraft.world.entity.LivingEntity;
import java.util.List;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.component.ItemAttributeModifiers;

public class MaceItem extends Item
{
    private static final int DEFAULT_ATTACK_DAMAGE = 5;
    private static final float DEFAULT_ATTACK_SPEED = -3.4f;
    public static final float SMASH_ATTACK_FALL_THRESHOLD = 1.5f;
    private static final float SMASH_ATTACK_HEAVY_THRESHOLD = 5.0f;
    public static final float SMASH_ATTACK_KNOCKBACK_RADIUS = 3.5f;
    private static final float SMASH_ATTACK_KNOCKBACK_POWER = 0.7f;
    
    public MaceItem(final Properties properties) {
        super(properties);
    }
    
    public static ItemAttributeModifiers createAttributes() {
        return ItemAttributeModifiers.builder().add(Attributes.ATTACK_DAMAGE, new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, 5.0, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND).add(Attributes.ATTACK_SPEED, new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, -3.4000000953674316, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND).build();
    }
    
    public static Tool createToolProperties() {
        return new Tool(List.of(), 1.0f, 2, false);
    }
    
    @Override
    public void hurtEnemy(final ItemStack stack, final LivingEntity target, final LivingEntity attacker) {
        final boolean canSmashAttack = canSmashAttack(attacker);
        final EntityAttemptSmashAttackEvent event = new EntityAttemptSmashAttackEvent(attacker.getBukkitLivingEntity(), target.getBukkitLivingEntity(), stack.asBukkitCopy(), canSmashAttack);
        event.callEvent();
        final Event.Result result = event.getResult();
        if (result == Event.Result.ALLOW || (canSmashAttack && result == Event.Result.DEFAULT)) {
            final ServerLevel serverLevel = (ServerLevel)attacker.level();
            attacker.setDeltaMovement(attacker.getDeltaMovement().with(Direction.Axis.Y, 0.009999999776482582));
            if (attacker instanceof final ServerPlayer serverPlayer) {
                serverPlayer.currentImpulseImpactPos = this.calculateImpactPosition(serverPlayer);
                serverPlayer.setIgnoreFallDamageFromCurrentImpulse(true);
                serverPlayer.connection.send(new ClientboundSetEntityMotionPacket(serverPlayer));
            }
            if (target.onGround()) {
                if (attacker instanceof final ServerPlayer serverPlayer) {
                    serverPlayer.setSpawnExtraParticlesOnFall(true);
                }
                final SoundEvent soundEvent = (attacker.fallDistance > 5.0) ? SoundEvents.MACE_SMASH_GROUND_HEAVY : SoundEvents.MACE_SMASH_GROUND;
                serverLevel.playSound(null, attacker.getX(), attacker.getY(), attacker.getZ(), soundEvent, attacker.getSoundSource(), 1.0f, 1.0f);
            }
            else {
                serverLevel.playSound(null, attacker.getX(), attacker.getY(), attacker.getZ(), SoundEvents.MACE_SMASH_AIR, attacker.getSoundSource(), 1.0f, 1.0f);
            }
            knockback(serverLevel, attacker, target);
        }
    }
    
    private Vec3 calculateImpactPosition(final ServerPlayer player) {
        return (player.isIgnoringFallDamageFromCurrentImpulse() && player.currentImpulseImpactPos != null && player.currentImpulseImpactPos.y <= player.position().y) ? player.currentImpulseImpactPos : player.position();
    }
    
    @Override
    public void postHurtEnemy(final ItemStack stack, final LivingEntity target, final LivingEntity attacker) {
        if (canSmashAttack(attacker)) {
            attacker.resetFallDistance();
        }
    }
    
    @Override
    public float getAttackDamageBonus(final Entity target, final float damageAmount, final DamageSource damageSource) {
        if (!UniverseConfig.disableMaceFallDistanceDamage) {
            final Entity directEntity = damageSource.getDirectEntity();
            if (directEntity instanceof final LivingEntity livingEntity) {
                if (!canSmashAttack(livingEntity)) {
                    return 0.0f;
                }
                final double d = 3.0;
                final double d2 = 8.0;
                final double d3 = (UniverseConfig.limitMaceFallDistance == -1.0) ? livingEntity.fallDistance : Math.min(livingEntity.fallDistance, UniverseConfig.limitMaceFallDistance);
                double d4;
                if (d3 <= 3.0) {
                    d4 = 4.0 * d3;
                }
                else if (d3 <= 8.0) {
                    d4 = 12.0 + 2.0 * (d3 - 3.0);
                }
                else {
                    d4 = 22.0 + d3 - 8.0;
                }
                final Level level = livingEntity.level();
                float n;
                if (level instanceof final ServerLevel serverLevel) {
                    n = (float)(d4 + EnchantmentHelper.modifyFallBasedDamage(serverLevel, livingEntity.getWeaponItem(), target, damageSource, 0.0f) * d3);
                }
                else {
                    n = (float)d4;
                }
                return n;
            }
        }
        return 0.0f;
    }
    
    private static void knockback(final Level level, final Entity attacker, final Entity target) {
        level.levelEvent(2013, target.getOnPos(), 750);
        level.getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(3.5), (Predicate<? super LivingEntity>)knockbackPredicate(attacker, target)).forEach(livingEntity -> {
            final Vec3 vec3 = livingEntity.position().subtract(target.position());
            final double knockbackPower = getKnockbackPower(attacker, livingEntity, vec3);
            final Vec3 vec4 = vec3.normalize().scale(knockbackPower);
            if (knockbackPower > 0.0) {
                livingEntity.push(vec4.x, 0.699999988079071, vec4.z, attacker);
                if (livingEntity instanceof final ServerPlayer serverPlayer) {
                    serverPlayer.connection.send(new ClientboundSetEntityMotionPacket(serverPlayer));
                }
            }
        });
    }
    
    private static Predicate<LivingEntity> knockbackPredicate(final Entity attacker, final Entity target) {
        return livingEntity -> {
            final boolean flag = !livingEntity.isSpectator();
            final boolean flag2 = livingEntity != attacker && livingEntity != target;
            final boolean flag3 = !attacker.isAlliedTo(livingEntity);
            Label_0094_1: {
                if (livingEntity instanceof final TamableAnimal tamableAnimal) {
                    if (target instanceof final LivingEntity livingEntity2) {
                        if (tamableAnimal.isTame() && tamableAnimal.isOwnedBy(livingEntity2)) {
                            break Label_0094_1;
                        }
                    }
                }
            }
            final Object o;
            final boolean flag4 = (boolean)!o;
            Label_0130_1: {
                if (livingEntity instanceof final ArmorStand armorStand) {
                    if (armorStand.isMarker()) {
                        break Label_0130_1;
                    }
                }
            }
            final Object o2;
            final boolean flag5 = (boolean)!o2;
            final boolean flag6 = target.distanceToSqr(livingEntity) <= Math.pow(3.5, 2.0);
            Label_0202_1: {
                if (livingEntity instanceof final Player player) {
                    if (player.isCreative() && player.getAbilities().flying) {
                        break Label_0202_1;
                    }
                }
            }
            final Object o3;
            final boolean flag7 = (boolean)!o3;
            return flag && flag2 && flag3 && flag4 && flag5 && flag6 && flag7;
        };
    }
    
    private static double getKnockbackPower(final Entity attacker, final LivingEntity entity, final Vec3 offset) {
        return (3.5 - offset.length()) * 0.699999988079071 * ((attacker.fallDistance > 5.0) ? 2 : 1) * (1.0 - entity.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
    }
    
    public static boolean canSmashAttack(final LivingEntity entity) {
        return entity.fallDistance > 1.5 && !entity.isFallFlying();
    }
    
    @Override
    public DamageSource getItemDamageSource(final LivingEntity entity) {
        return canSmashAttack(entity) ? entity.damageSources().mace(entity) : super.getItemDamageSource(entity);
    }
}
