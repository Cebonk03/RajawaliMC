// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.Vec3;
import java.util.OptionalInt;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.world.level.Level;

public interface ProjectileItem
{
    Projectile asProjectile(final Level p0, final Position p1, final ItemStack p2, final Direction p3);
    
    default DispenseConfig createDispenseConfig() {
        return DispenseConfig.DEFAULT;
    }
    
    default void shoot(final Projectile projectile, final double x, final double y, final double z, final float velocity, final float inaccuracy) {
        projectile.shoot(x, y, z, velocity, inaccuracy);
    }
    
    record DispenseConfig(PositionFunction positionFunction, float uncertainty, float power, OptionalInt overrideDispenseEvent) {
        public static final DispenseConfig DEFAULT;
        
        public static Builder builder() {
            return new Builder();
        }
        
        static {
            DEFAULT = builder().build();
        }
        
        public static class Builder
        {
            private PositionFunction positionFunction;
            private float uncertainty;
            private float power;
            private OptionalInt overrideDispenseEvent;
            
            public Builder() {
                this.positionFunction = ((source, direction) -> DispenserBlock.getDispensePosition(source, 0.7, new Vec3(0.0, 0.1, 0.0)));
                this.uncertainty = 6.0f;
                this.power = 1.1f;
                this.overrideDispenseEvent = OptionalInt.empty();
            }
            
            public Builder positionFunction(final PositionFunction positionFunction) {
                this.positionFunction = positionFunction;
                return this;
            }
            
            public Builder uncertainty(final float uncertainty) {
                this.uncertainty = uncertainty;
                return this;
            }
            
            public Builder power(final float power) {
                this.power = power;
                return this;
            }
            
            public Builder overrideDispenseEvent(final int overrideDispenseEvent) {
                this.overrideDispenseEvent = OptionalInt.of(overrideDispenseEvent);
                return this;
            }
            
            public DispenseConfig build() {
                return new DispenseConfig(this.positionFunction, this.uncertainty, this.power, this.overrideDispenseEvent);
            }
        }
    }
    
    @FunctionalInterface
    public interface PositionFunction
    {
        Position getDispensePosition(final BlockSource p0, final Direction p1);
    }
}
