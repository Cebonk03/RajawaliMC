// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function9;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import com.mojang.serialization.Codec;
import java.util.Optional;

record EntityFlagsPredicate(Optional<Boolean> isOnGround, Optional<Boolean> isOnFire, Optional<Boolean> isCrouching, Optional<Boolean> isSprinting, Optional<Boolean> isSwimming, Optional<Boolean> isFlying, Optional<Boolean> isBaby, Optional<Boolean> isInWater, Optional<Boolean> isFallFlying) {
    public static final Codec<EntityFlagsPredicate> CODEC;
    
    public boolean matches(final Entity entity) {
        if (this.isOnGround.isPresent() && entity.onGround() != this.isOnGround.get()) {
            return false;
        }
        if (this.isOnFire.isPresent() && entity.isOnFire() != this.isOnFire.get()) {
            return false;
        }
        if (this.isCrouching.isPresent() && entity.isCrouching() != this.isCrouching.get()) {
            return false;
        }
        if (this.isSprinting.isPresent() && entity.isSprinting() != this.isSprinting.get()) {
            return false;
        }
        if (this.isSwimming.isPresent() && entity.isSwimming() != this.isSwimming.get()) {
            return false;
        }
        if (this.isFlying.isPresent()) {
            boolean b = false;
            Label_0220: {
                Label_0219: {
                    if (entity instanceof final LivingEntity livingEntity) {
                        if (!livingEntity.isFallFlying()) {
                            if (!(livingEntity instanceof Player)) {
                                break Label_0219;
                            }
                            final Player player = (Player)livingEntity;
                            if (!player.getAbilities().flying) {
                                break Label_0219;
                            }
                        }
                        b = true;
                        break Label_0220;
                    }
                }
                b = false;
            }
            final boolean flag = b;
            if (flag != this.isFlying.get()) {
                return false;
            }
        }
        if (!this.isInWater.isPresent() || entity.isInWater() == this.isInWater.get()) {
            if (this.isFallFlying.isPresent() && entity instanceof LivingEntity) {
                final LivingEntity livingEntity1x = (LivingEntity)entity;
                if (livingEntity1x.isFallFlying() != this.isFallFlying.get()) {
                    return false;
                }
            }
            if (this.isBaby.isPresent() && entity instanceof LivingEntity) {
                final LivingEntity livingEntity2 = (LivingEntity)entity;
                if (livingEntity2.isBaby() != this.isBaby.get()) {
                    return false;
                }
            }
            return true;
        }
        return false;
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.BOOL.optionalFieldOf("is_on_ground").forGetter(EntityFlagsPredicate::isOnGround), Codec.BOOL.optionalFieldOf("is_on_fire").forGetter(EntityFlagsPredicate::isOnFire), Codec.BOOL.optionalFieldOf("is_sneaking").forGetter(EntityFlagsPredicate::isCrouching), Codec.BOOL.optionalFieldOf("is_sprinting").forGetter(EntityFlagsPredicate::isSprinting), Codec.BOOL.optionalFieldOf("is_swimming").forGetter(EntityFlagsPredicate::isSwimming), Codec.BOOL.optionalFieldOf("is_flying").forGetter(EntityFlagsPredicate::isFlying), Codec.BOOL.optionalFieldOf("is_baby").forGetter(EntityFlagsPredicate::isBaby), Codec.BOOL.optionalFieldOf("is_in_water").forGetter(EntityFlagsPredicate::isInWater), Codec.BOOL.optionalFieldOf("is_fall_flying").forGetter(EntityFlagsPredicate::isFallFlying)).apply(instance, EntityFlagsPredicate::new));
    }
    
    public static class Builder
    {
        private Optional<Boolean> isOnGround;
        private Optional<Boolean> isOnFire;
        private Optional<Boolean> isCrouching;
        private Optional<Boolean> isSprinting;
        private Optional<Boolean> isSwimming;
        private Optional<Boolean> isFlying;
        private Optional<Boolean> isBaby;
        private Optional<Boolean> isInWater;
        private Optional<Boolean> isFallFlying;
        
        public Builder() {
            this.isOnGround = Optional.empty();
            this.isOnFire = Optional.empty();
            this.isCrouching = Optional.empty();
            this.isSprinting = Optional.empty();
            this.isSwimming = Optional.empty();
            this.isFlying = Optional.empty();
            this.isBaby = Optional.empty();
            this.isInWater = Optional.empty();
            this.isFallFlying = Optional.empty();
        }
        
        public static Builder flags() {
            return new Builder();
        }
        
        public Builder setOnGround(final Boolean onGround) {
            this.isOnGround = Optional.of(onGround);
            return this;
        }
        
        public Builder setOnFire(final Boolean onFire) {
            this.isOnFire = Optional.of(onFire);
            return this;
        }
        
        public Builder setCrouching(final Boolean isCrouching) {
            this.isCrouching = Optional.of(isCrouching);
            return this;
        }
        
        public Builder setSprinting(final Boolean isSprinting) {
            this.isSprinting = Optional.of(isSprinting);
            return this;
        }
        
        public Builder setSwimming(final Boolean isSwimming) {
            this.isSwimming = Optional.of(isSwimming);
            return this;
        }
        
        public Builder setIsFlying(final Boolean isFlying) {
            this.isFlying = Optional.of(isFlying);
            return this;
        }
        
        public Builder setIsBaby(final Boolean isBaby) {
            this.isBaby = Optional.of(isBaby);
            return this;
        }
        
        public Builder setIsInWater(final Boolean isInWater) {
            this.isInWater = Optional.of(isInWater);
            return this;
        }
        
        public Builder setIsFallFlying(final Boolean isFallFlying) {
            this.isFallFlying = Optional.of(isFallFlying);
            return this;
        }
        
        public EntityFlagsPredicate build() {
            return new EntityFlagsPredicate(this.isOnGround, this.isOnFire, this.isCrouching, this.isSprinting, this.isSwimming, this.isFlying, this.isBaby, this.isInWater, this.isFallFlying);
        }
    }
}
