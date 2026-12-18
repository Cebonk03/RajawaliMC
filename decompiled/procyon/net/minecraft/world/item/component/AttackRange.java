// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.component;

import net.minecraft.network.codec.ByteBufCodecs;
import com.mojang.datafixers.util.Function6;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.util.ExtraCodecs;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.ToDoubleFunction;
import net.minecraft.world.phys.AABB;
import java.util.Objects;
import net.minecraft.world.entity.player.Player;
import java.util.Iterator;
import net.minecraft.world.phys.Vec3;
import com.mojang.datafixers.util.Either;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.core.Position;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.EntityHitResult;
import java.util.Collection;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.LivingEntity;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;

record AttackRange(float minRange, float maxRange, float minCreativeRange, float maxCreativeRange, float hitboxMargin, float mobFactor) {
    public static final AttackRange CODEC_DEFAULT;
    public static final Codec<AttackRange> CODEC;
    public static final StreamCodec<ByteBuf, AttackRange> STREAM_CODEC;
    
    public static AttackRange defaultFor(final LivingEntity livingEntity) {
        return new AttackRange(0.0f, (float)livingEntity.getAttributeValue(Attributes.ENTITY_INTERACTION_RANGE), 0.0f, (float)livingEntity.getAttributeValue(Attributes.ENTITY_INTERACTION_RANGE), 0.0f, 1.0f);
    }
    
    public HitResult getClosesetHit(final Entity attacker, final float partialTick, final Predicate<Entity> filter) {
        final Either<BlockHitResult, Collection<EntityHitResult>> hitEntitiesAlong = ProjectileUtil.getHitEntitiesAlong(attacker, this, filter, ClipContext.Block.OUTLINE);
        if (hitEntitiesAlong.left().isPresent()) {
            return hitEntitiesAlong.left().get();
        }
        final Collection<EntityHitResult> collection = hitEntitiesAlong.right().get();
        EntityHitResult entityHitResult = null;
        final Vec3 eyePosition = attacker.getEyePosition(partialTick);
        double d = Double.MAX_VALUE;
        for (final EntityHitResult entityHitResult2 : collection) {
            final double d2 = eyePosition.distanceToSqr(entityHitResult2.getLocation());
            if (d2 < d) {
                d = d2;
                entityHitResult = entityHitResult2;
            }
        }
        if (entityHitResult != null) {
            return entityHitResult;
        }
        final Vec3 headLookAngle = attacker.getHeadLookAngle();
        final Vec3 vec3 = attacker.getEyePosition(partialTick).add(headLookAngle);
        return BlockHitResult.miss(vec3, Direction.getApproximateNearest(headLookAngle), BlockPos.containing(vec3));
    }
    
    public float effectiveMinRange(final Entity entity) {
        if (!(entity instanceof Player)) {
            return this.minRange * this.mobFactor;
        }
        final Player player = (Player)entity;
        if (player.isSpectator()) {
            return 0.0f;
        }
        return player.isCreative() ? this.minCreativeRange : this.minRange;
    }
    
    public float effectiveMaxRange(final Entity entity) {
        if (entity instanceof final Player player) {
            return player.isCreative() ? this.maxCreativeRange : this.maxRange;
        }
        return this.maxRange * this.mobFactor;
    }
    
    public boolean isInRange(final LivingEntity attacker, final Vec3 location) {
        Objects.requireNonNull(location);
        return this.isInRange(attacker, location::distanceToSqr, 0.0);
    }
    
    public boolean isInRange(final LivingEntity attacker, final AABB boundingBox, final double extraBuffer) {
        Objects.requireNonNull(boundingBox);
        return this.isInRange(attacker, boundingBox::distanceToSqr, extraBuffer);
    }
    
    private boolean isInRange(final LivingEntity attacker, final ToDoubleFunction<Vec3> distanceFunction, final double extraBuffer) {
        final double squareRoot = Math.sqrt(distanceFunction.applyAsDouble(attacker.getEyePosition()));
        final double d = this.effectiveMinRange(attacker) - this.hitboxMargin - extraBuffer;
        final double d2 = this.effectiveMaxRange(attacker) + this.hitboxMargin + extraBuffer;
        return squareRoot >= d && squareRoot <= d2;
    }
    
    static {
        CODEC_DEFAULT = new AttackRange(0.0f, 3.0f, 0.0f, 5.0f, 0.3f, 1.0f);
        CODEC = RecordCodecBuilder.create(instance -> instance.group(ExtraCodecs.floatRange(0.0f, 64.0f).optionalFieldOf("min_reach", 0.0f).forGetter(AttackRange::minRange), ExtraCodecs.floatRange(0.0f, 64.0f).optionalFieldOf("max_reach", 3.0f).forGetter(AttackRange::maxRange), ExtraCodecs.floatRange(0.0f, 64.0f).optionalFieldOf("min_creative_reach", 0.0f).forGetter(AttackRange::minCreativeRange), ExtraCodecs.floatRange(0.0f, 64.0f).optionalFieldOf("max_creative_reach", 5.0f).forGetter(AttackRange::maxCreativeRange), ExtraCodecs.floatRange(0.0f, 1.0f).optionalFieldOf("hitbox_margin", 0.3f).forGetter(AttackRange::hitboxMargin), Codec.floatRange(0.0f, 2.0f).optionalFieldOf("mob_factor", 1.0f).forGetter(AttackRange::mobFactor)).apply(instance, AttackRange::new));
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super ByteBuf, Float>)ByteBufCodecs.FLOAT, AttackRange::minRange, (StreamCodec<? super ByteBuf, Float>)ByteBufCodecs.FLOAT, AttackRange::maxRange, (StreamCodec<? super ByteBuf, Float>)ByteBufCodecs.FLOAT, AttackRange::minCreativeRange, (StreamCodec<? super ByteBuf, Float>)ByteBufCodecs.FLOAT, AttackRange::maxCreativeRange, (StreamCodec<? super ByteBuf, Float>)ByteBufCodecs.FLOAT, AttackRange::hitboxMargin, (StreamCodec<? super ByteBuf, Float>)ByteBufCodecs.FLOAT, AttackRange::mobFactor, AttackRange::new);
    }
}
