/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item;

import com.universeprojects.config.UniverseConfig;
import io.papermc.paper.event.entity.EntityAttemptSmashAttackEvent;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.bukkit.event.Event;
import org.jspecify.annotations.Nullable;

public class MaceItem
extends Item {
    private static final int DEFAULT_ATTACK_DAMAGE = 5;
    private static final float DEFAULT_ATTACK_SPEED = -3.4f;
    public static final float SMASH_ATTACK_FALL_THRESHOLD = 1.5f;
    private static final float SMASH_ATTACK_HEAVY_THRESHOLD = 5.0f;
    public static final float SMASH_ATTACK_KNOCKBACK_RADIUS = 3.5f;
    private static final float SMASH_ATTACK_KNOCKBACK_POWER = 0.7f;
    private static transient /* synthetic */ String YlxVaFmylX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public MaceItem(Item.Properties properties) {
        super(properties);
    }

    public static ItemAttributeModifiers createAttributes() {
        return ItemAttributeModifiers.builder().add(Attributes.ATTACK_DAMAGE, new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, 5.0, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND).add(Attributes.ATTACK_SPEED, new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, -3.4f, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND).build();
    }

    public static Tool createToolProperties() {
        return new Tool(List.of(), 1.0f, 2, false);
    }

    @Override
    public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        boolean canSmashAttack = MaceItem.canSmashAttack(attacker);
        EntityAttemptSmashAttackEvent event = new EntityAttemptSmashAttackEvent(attacker.getBukkitLivingEntity(), target.getBukkitLivingEntity(), stack.asBukkitCopy(), canSmashAttack);
        event.callEvent();
        Event.Result result = event.getResult();
        if (result == Event.Result.ALLOW || canSmashAttack && result == Event.Result.DEFAULT) {
            ServerPlayer serverPlayer;
            ServerLevel serverLevel = (ServerLevel)attacker.level();
            attacker.setDeltaMovement(attacker.getDeltaMovement().with(Direction.Axis.Y, 0.01f));
            if (attacker instanceof ServerPlayer) {
                serverPlayer = (ServerPlayer)attacker;
                serverPlayer.currentImpulseImpactPos = this.calculateImpactPosition(serverPlayer);
                serverPlayer.setIgnoreFallDamageFromCurrentImpulse(true);
                serverPlayer.connection.send(new ClientboundSetEntityMotionPacket(serverPlayer));
            }
            if (target.onGround()) {
                if (attacker instanceof ServerPlayer) {
                    serverPlayer = (ServerPlayer)attacker;
                    serverPlayer.setSpawnExtraParticlesOnFall(true);
                }
                SoundEvent soundEvent = attacker.fallDistance > 5.0 ? SoundEvents.MACE_SMASH_GROUND_HEAVY : SoundEvents.MACE_SMASH_GROUND;
                serverLevel.playSound(null, attacker.getX(), attacker.getY(), attacker.getZ(), soundEvent, attacker.getSoundSource(), 1.0f, 1.0f);
            } else {
                serverLevel.playSound(null, attacker.getX(), attacker.getY(), attacker.getZ(), SoundEvents.MACE_SMASH_AIR, attacker.getSoundSource(), 1.0f, 1.0f);
            }
            MaceItem.knockback(serverLevel, attacker, target);
        }
    }

    private Vec3 calculateImpactPosition(ServerPlayer player) {
        return player.isIgnoringFallDamageFromCurrentImpulse() && player.currentImpulseImpactPos != null && player.currentImpulseImpactPos.y <= player.position().y ? player.currentImpulseImpactPos : player.position();
    }

    @Override
    public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (MaceItem.canSmashAttack(attacker)) {
            attacker.resetFallDistance();
        }
    }

    @Override
    public float getAttackDamageBonus(Entity target, float damageAmount, DamageSource damageSource) {
        Entity entity;
        if (!UniverseConfig.disableMaceFallDistanceDamage && (entity = damageSource.getDirectEntity()) instanceof LivingEntity) {
            float f;
            double d2;
            LivingEntity livingEntity = (LivingEntity)entity;
            if (!MaceItem.canSmashAttack(livingEntity)) {
                return 0.0f;
            }
            double d = 3.0;
            double d1 = 8.0;
            double d3 = d2 = UniverseConfig.limitMaceFallDistance == -1.0 ? livingEntity.fallDistance : Math.min(livingEntity.fallDistance, UniverseConfig.limitMaceFallDistance);
            double d32 = d2 <= 3.0 ? 4.0 * d2 : (d2 <= 8.0 ? 12.0 + 2.0 * (d2 - 3.0) : 22.0 + d2 - 8.0);
            Level level = livingEntity.level();
            if (level instanceof ServerLevel) {
                ServerLevel serverLevel = (ServerLevel)level;
                f = (float)(d32 + (double)EnchantmentHelper.modifyFallBasedDamage(serverLevel, livingEntity.getWeaponItem(), target, damageSource, 0.0f) * d2);
            } else {
                f = (float)d32;
            }
            return f;
        }
        return 0.0f;
    }

    private static void knockback(Level level, Entity attacker, Entity target) {
        level.levelEvent(2013, target.getOnPos(), 750);
        level.getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(3.5), MaceItem.knockbackPredicate(attacker, target)).forEach(livingEntity -> {
            Vec3 vec3 = livingEntity.position().subtract(target.position());
            double knockbackPower = MaceItem.getKnockbackPower(attacker, livingEntity, vec3);
            Vec3 vec31 = vec3.normalize().scale(knockbackPower);
            if (knockbackPower > 0.0) {
                livingEntity.push(vec31.x, 0.7f, vec31.z, attacker);
                if (livingEntity instanceof ServerPlayer) {
                    ServerPlayer serverPlayer = (ServerPlayer)livingEntity;
                    serverPlayer.connection.send(new ClientboundSetEntityMotionPacket(serverPlayer));
                }
            }
        });
    }

    private static Predicate<LivingEntity> knockbackPredicate(Entity attacker, Entity target) {
        return arg_0 -> MaceItem.lambda$knockbackPredicate$1(attacker, target, arg_0);
    }

    private static double getKnockbackPower(Entity attacker, LivingEntity entity, Vec3 offset) {
        return (3.5 - offset.length()) * (double)0.7f * (double)(attacker.fallDistance > 5.0 ? 2 : 1) * (1.0 - entity.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
    }

    public static boolean canSmashAttack(LivingEntity entity) {
        return entity.fallDistance > 1.5 && !entity.isFallFlying();
    }

    @Override
    public @Nullable DamageSource getItemDamageSource(LivingEntity entity) {
        return MaceItem.canSmashAttack(entity) ? entity.damageSources().mace(entity) : super.getItemDamageSource(entity);
    }

    /*
     * Unable to fully structure code
     */
    private static /* synthetic */ boolean lambda$knockbackPredicate$1(Entity attacker, Entity target, LivingEntity livingEntity) {
        flag = livingEntity.isSpectator() == false;
        flag1 = livingEntity != attacker && livingEntity != target;
        v0 = flag2 = attacker.isAlliedTo(livingEntity) == false;
        if (!(livingEntity instanceof TamableAnimal)) ** GOTO lbl-1000
        tamableAnimal = (TamableAnimal)livingEntity;
        if (!(target instanceof LivingEntity)) ** GOTO lbl-1000
        livingEntity1 = (LivingEntity)target;
        if (tamableAnimal.isTame() && tamableAnimal.isOwnedBy(livingEntity1)) {
            v1 = true;
        } else lbl-1000:
        // 3 sources

        {
            v1 = false;
        }
        flag3 = v1 == false;
        flag4 = (livingEntity instanceof ArmorStand != false && (armorStand = (ArmorStand)livingEntity).isMarker() != false) == false;
        flag5 = target.distanceToSqr(livingEntity) <= Math.pow(3.5, 2.0);
        flag6 = (livingEntity instanceof Player != false && (player = (Player)livingEntity).isCreative() != false && player.getAbilities().flying != false) == false;
        return flag != false && flag1 != false && flag2 != false && flag3 != false && flag4 != false && flag5 != false && flag6 != false;
    }
}

