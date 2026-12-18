// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.boss.enderdragon.phases;

import net.minecraft.core.Vec3i;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.PowerParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.phys.Vec3;

public class DragonLandingPhase extends AbstractDragonPhaseInstance
{
    private Vec3 targetLocation;
    
    public DragonLandingPhase(final EnderDragon dragon) {
        super(dragon);
    }
    
    @Override
    public void doClientTick() {
        final Vec3 vec3 = super.dragon.getHeadLookVector(1.0f).normalize();
        vec3.yRot(-0.7853982f);
        final double x = super.dragon.head.getX();
        final double y = super.dragon.head.getY(0.5);
        final double z = super.dragon.head.getZ();
        for (int i = 0; i < 8; ++i) {
            final RandomSource random = super.dragon.getRandom();
            final double d = x + random.nextGaussian() / 2.0;
            final double d2 = y + random.nextGaussian() / 2.0;
            final double d3 = z + random.nextGaussian() / 2.0;
            final Vec3 deltaMovement = super.dragon.getDeltaMovement();
            super.dragon.level().addParticle(PowerParticleOption.create(ParticleTypes.DRAGON_BREATH, 1.0f), d, d2, d3, -vec3.x * 0.07999999821186066 + deltaMovement.x, -vec3.y * 0.30000001192092896 + deltaMovement.y, -vec3.z * 0.07999999821186066 + deltaMovement.z);
            vec3.yRot(0.19634955f);
        }
    }
    
    @Override
    public void doServerTick(final ServerLevel level) {
        if (this.targetLocation == null) {
            this.targetLocation = Vec3.atBottomCenterOf(level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, super.dragon.getPodium()));
        }
        if (this.targetLocation.distanceToSqr(super.dragon.getX(), super.dragon.getY(), super.dragon.getZ()) < 1.0) {
            super.dragon.getPhaseManager().getPhase(EnderDragonPhase.SITTING_FLAMING).resetFlameCount();
            super.dragon.getPhaseManager().setPhase(EnderDragonPhase.SITTING_SCANNING);
        }
    }
    
    @Override
    public float getFlySpeed() {
        return 1.5f;
    }
    
    @Override
    public float getTurnSpeed() {
        final float f = (float)super.dragon.getDeltaMovement().horizontalDistance() + 1.0f;
        final float min = Math.min(f, 40.0f);
        return min / f;
    }
    
    @Override
    public void begin() {
        this.targetLocation = null;
    }
    
    @Override
    public Vec3 getFlyTargetLocation() {
        return this.targetLocation;
    }
    
    @Override
    public EnderDragonPhase<DragonLandingPhase> getPhase() {
        return EnderDragonPhase.LANDING;
    }
}
