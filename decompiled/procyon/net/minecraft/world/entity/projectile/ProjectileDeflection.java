// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.projectile;

import net.minecraft.world.phys.Vec3;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;

@FunctionalInterface
public interface ProjectileDeflection
{
    public static final ProjectileDeflection NONE = (projectile, entity, random) -> {};
    public static final ProjectileDeflection REVERSE = (projectile, entity, random) -> {
        final float f = 170.0f + random.nextFloat() * 20.0f;
        projectile.setDeltaMovement(projectile.getDeltaMovement().scale(-0.5));
        projectile.setYRot(projectile.getYRot() + f);
        projectile.yRotO += f;
        projectile.needsSync = true;
        return;
    };
    public static final ProjectileDeflection AIM_DEFLECT = (projectile, entity, random) -> {
        if (entity != null) {
            final Vec3 lookAngle = entity.getLookAngle();
            projectile.setDeltaMovement(lookAngle);
            projectile.needsSync = true;
        }
        return;
    };
    public static final ProjectileDeflection MOMENTUM_DEFLECT = (projectile, entity, random) -> {
        if (entity != null) {
            final Vec3 vec3 = entity.getDeltaMovement().normalize();
            projectile.setDeltaMovement(vec3);
            projectile.needsSync = true;
        }
    };
    
    void deflect(final Projectile p0, final Entity p1, final RandomSource p2);
}
