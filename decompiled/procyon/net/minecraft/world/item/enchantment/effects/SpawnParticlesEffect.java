// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.enchantment.effects;

import java.util.function.BiFunction;
import net.minecraft.util.StringRepresentable;
import com.mojang.datafixers.util.Function3;
import net.minecraft.util.ExtraCodecs;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.datafixers.util.Function6;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.particles.ParticleTypes;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.valueproviders.ConstantFloat;
import com.mojang.serialization.MapCodec;
import net.minecraft.util.valueproviders.FloatProvider;
import net.minecraft.core.particles.ParticleOptions;

record SpawnParticlesEffect(ParticleOptions particle, PositionSource horizontalPosition, PositionSource verticalPosition, VelocitySource horizontalVelocity, VelocitySource verticalVelocity, FloatProvider speed) implements EnchantmentEntityEffect {
    public static final MapCodec<SpawnParticlesEffect> CODEC;
    
    public static PositionSource offsetFromEntityPosition(final float offset) {
        return new PositionSource(PositionSourceType.ENTITY_POSITION, offset, 1.0f);
    }
    
    public static PositionSource inBoundingBox() {
        return new PositionSource(PositionSourceType.BOUNDING_BOX, 0.0f, 1.0f);
    }
    
    public static VelocitySource movementScaled(final float movementScale) {
        return new VelocitySource(movementScale, ConstantFloat.ZERO);
    }
    
    public static VelocitySource fixedVelocity(final FloatProvider velocity) {
        return new VelocitySource(0.0f, velocity);
    }
    
    @Override
    public void apply(final ServerLevel level, final int enchantmentLevel, final EnchantedItemInUse item, final Entity entity, final Vec3 origin) {
        final RandomSource random = entity.getRandom();
        final Vec3 knownMovement = entity.getKnownMovement();
        final float bbWidth = entity.getBbWidth();
        final float bbHeight = entity.getBbHeight();
        level.sendParticlesSource(entity, this.particle, false, false, this.horizontalPosition.getCoordinate(origin.x(), origin.x(), bbWidth, random), this.verticalPosition.getCoordinate(origin.y(), origin.y() + bbHeight / 2.0f, bbHeight, random), this.horizontalPosition.getCoordinate(origin.z(), origin.z(), bbWidth, random), 0, this.horizontalVelocity.getVelocity(knownMovement.x(), random), this.verticalVelocity.getVelocity(knownMovement.y(), random), this.horizontalVelocity.getVelocity(knownMovement.z(), random), this.speed.sample(random));
    }
    
    @Override
    public MapCodec<SpawnParticlesEffect> codec() {
        return SpawnParticlesEffect.CODEC;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(ParticleTypes.CODEC.fieldOf("particle").forGetter(SpawnParticlesEffect::particle), PositionSource.CODEC.fieldOf("horizontal_position").forGetter(SpawnParticlesEffect::horizontalPosition), PositionSource.CODEC.fieldOf("vertical_position").forGetter(SpawnParticlesEffect::verticalPosition), VelocitySource.CODEC.fieldOf("horizontal_velocity").forGetter(SpawnParticlesEffect::horizontalVelocity), VelocitySource.CODEC.fieldOf("vertical_velocity").forGetter(SpawnParticlesEffect::verticalVelocity), FloatProvider.CODEC.optionalFieldOf("speed", ConstantFloat.ZERO).forGetter(SpawnParticlesEffect::speed)).apply(instance, SpawnParticlesEffect::new));
    }
    
    record PositionSource(PositionSourceType type, float offset, float scale) {
        public static final MapCodec<PositionSource> CODEC;
        
        public double getCoordinate(final double position, final double center, final float size, final RandomSource random) {
            return this.type.getCoordinate(position, center, size * this.scale, random) + this.offset;
        }
        
        static {
            CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(PositionSourceType.CODEC.fieldOf("type").forGetter(PositionSource::type), Codec.FLOAT.optionalFieldOf("offset", 0.0f).forGetter(PositionSource::offset), ExtraCodecs.POSITIVE_FLOAT.optionalFieldOf("scale", 1.0f).forGetter(PositionSource::scale)).apply(instance, PositionSource::new)).validate(sourceType -> (sourceType.type() == PositionSourceType.ENTITY_POSITION && sourceType.scale() != 1.0f) ? DataResult.error(() -> "Cannot scale an entity position coordinate source") : DataResult.success(sourceType));
        }
    }
    
    public enum PositionSourceType implements StringRepresentable
    {
        ENTITY_POSITION("entity_position", (position, center, size, random) -> position), 
        BOUNDING_BOX("in_bounding_box", (position, center, size, random) -> center + (random.nextDouble() - 0.5) * size);
        
        public static final Codec<PositionSourceType> CODEC;
        private final String id;
        private final CoordinateSource source;
        
        private PositionSourceType(final String id, final CoordinateSource source) {
            this.id = id;
            this.source = source;
        }
        
        public double getCoordinate(final double position, final double center, final float size, final RandomSource random) {
            return this.source.getCoordinate(position, center, size, random);
        }
        
        @Override
        public String getSerializedName() {
            return this.id;
        }
        
        static {
            CODEC = StringRepresentable.fromEnum(PositionSourceType::values);
        }
        
        @FunctionalInterface
        interface CoordinateSource
        {
            double getCoordinate(final double p0, final double p1, final float p2, final RandomSource p3);
        }
    }
    
    record VelocitySource(float movementScale, FloatProvider base) {
        public static final MapCodec<VelocitySource> CODEC;
        
        public double getVelocity(final double scale, final RandomSource random) {
            return scale * this.movementScale + this.base.sample(random);
        }
        
        static {
            CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.FLOAT.optionalFieldOf("movement_scale", 0.0f).forGetter(VelocitySource::movementScale), FloatProvider.CODEC.optionalFieldOf("base", ConstantFloat.ZERO).forGetter(VelocitySource::base)).apply(instance, VelocitySource::new));
        }
    }
}
