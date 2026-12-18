/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.component;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.Collection;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public record AttackRange(float minRange, float maxRange, float minCreativeRange, float maxCreativeRange, float hitboxMargin, float mobFactor) {
    public static final AttackRange CODEC_DEFAULT = new AttackRange(0.0f, 3.0f, 0.0f, 5.0f, 0.3f, 1.0f);
    public static final Codec<AttackRange> CODEC = RecordCodecBuilder.create(instance -> instance.group(ExtraCodecs.floatRange(0.0f, 64.0f).optionalFieldOf("min_reach", Float.valueOf(0.0f)).forGetter(AttackRange::minRange), ExtraCodecs.floatRange(0.0f, 64.0f).optionalFieldOf("max_reach", Float.valueOf(3.0f)).forGetter(AttackRange::maxRange), ExtraCodecs.floatRange(0.0f, 64.0f).optionalFieldOf("min_creative_reach", Float.valueOf(0.0f)).forGetter(AttackRange::minCreativeRange), ExtraCodecs.floatRange(0.0f, 64.0f).optionalFieldOf("max_creative_reach", Float.valueOf(5.0f)).forGetter(AttackRange::maxCreativeRange), ExtraCodecs.floatRange(0.0f, 1.0f).optionalFieldOf("hitbox_margin", Float.valueOf(0.3f)).forGetter(AttackRange::hitboxMargin), Codec.floatRange(0.0f, 2.0f).optionalFieldOf("mob_factor", Float.valueOf(1.0f)).forGetter(AttackRange::mobFactor)).apply((Applicative<AttackRange, ?>)instance, AttackRange::new));
    public static final StreamCodec<ByteBuf, AttackRange> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.FLOAT, AttackRange::minRange, ByteBufCodecs.FLOAT, AttackRange::maxRange, ByteBufCodecs.FLOAT, AttackRange::minCreativeRange, ByteBufCodecs.FLOAT, AttackRange::maxCreativeRange, ByteBufCodecs.FLOAT, AttackRange::hitboxMargin, ByteBufCodecs.FLOAT, AttackRange::mobFactor, AttackRange::new);
    private static transient /* synthetic */ String rkeUzhMezZ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static AttackRange defaultFor(LivingEntity livingEntity) {
        return new AttackRange(0.0f, (float)livingEntity.getAttributeValue(Attributes.ENTITY_INTERACTION_RANGE), 0.0f, (float)livingEntity.getAttributeValue(Attributes.ENTITY_INTERACTION_RANGE), 0.0f, 1.0f);
    }

    public HitResult getClosesetHit(Entity attacker, float partialTick, Predicate<Entity> filter) {
        Either<BlockHitResult, Collection<EntityHitResult>> hitEntitiesAlong = ProjectileUtil.getHitEntitiesAlong(attacker, this, filter, ClipContext.Block.OUTLINE);
        if (hitEntitiesAlong.left().isPresent()) {
            return hitEntitiesAlong.left().get();
        }
        Collection<EntityHitResult> collection = hitEntitiesAlong.right().get();
        EntityHitResult entityHitResult = null;
        Vec3 eyePosition = attacker.getEyePosition(partialTick);
        double d = Double.MAX_VALUE;
        for (EntityHitResult entityHitResult1 : collection) {
            double d1 = eyePosition.distanceToSqr(entityHitResult1.getLocation());
            if (!(d1 < d)) continue;
            d = d1;
            entityHitResult = entityHitResult1;
        }
        if (entityHitResult != null) {
            return entityHitResult;
        }
        Vec3 headLookAngle = attacker.getHeadLookAngle();
        Vec3 vec3 = attacker.getEyePosition(partialTick).add(headLookAngle);
        return BlockHitResult.miss(vec3, Direction.getApproximateNearest(headLookAngle), BlockPos.containing(vec3));
    }

    public float effectiveMinRange(Entity entity) {
        if (entity instanceof Player) {
            Player player = (Player)entity;
            if (player.isSpectator()) {
                return 0.0f;
            }
            return player.isCreative() ? this.minCreativeRange : this.minRange;
        }
        return this.minRange * this.mobFactor;
    }

    public float effectiveMaxRange(Entity entity) {
        if (entity instanceof Player) {
            Player player = (Player)entity;
            return player.isCreative() ? this.maxCreativeRange : this.maxRange;
        }
        return this.maxRange * this.mobFactor;
    }

    public boolean isInRange(LivingEntity attacker, Vec3 location) {
        return this.isInRange(attacker, location::distanceToSqr, 0.0);
    }

    public boolean isInRange(LivingEntity attacker, AABB boundingBox, double extraBuffer) {
        return this.isInRange(attacker, boundingBox::distanceToSqr, extraBuffer);
    }

    private boolean isInRange(LivingEntity attacker, ToDoubleFunction<Vec3> distanceFunction, double extraBuffer) {
        double squareRoot = Math.sqrt(distanceFunction.applyAsDouble(attacker.getEyePosition()));
        double d = (double)(this.effectiveMinRange(attacker) - this.hitboxMargin) - extraBuffer;
        double d1 = (double)(this.effectiveMaxRange(attacker) + this.hitboxMargin) + extraBuffer;
        return squareRoot >= d && squareRoot <= d1;
    }
}

