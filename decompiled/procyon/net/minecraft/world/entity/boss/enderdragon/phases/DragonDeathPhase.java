// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.boss.enderdragon.phases;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.phys.Vec3;

public class DragonDeathPhase extends AbstractDragonPhaseInstance
{
    private Vec3 targetLocation;
    private int time;
    
    public DragonDeathPhase(final EnderDragon dragon) {
        super(dragon);
    }
    
    @Override
    public void doClientTick() {
        if (this.time++ % 10 == 0) {
            final float f = (super.dragon.getRandom().nextFloat() - 0.5f) * 8.0f;
            final float f2 = (super.dragon.getRandom().nextFloat() - 0.5f) * 4.0f;
            final float f3 = (super.dragon.getRandom().nextFloat() - 0.5f) * 8.0f;
            super.dragon.level().addParticle(ParticleTypes.EXPLOSION_EMITTER, super.dragon.getX() + f, super.dragon.getY() + 2.0 + f2, super.dragon.getZ() + f3, 0.0, 0.0, 0.0);
        }
    }
    
    @Override
    public void doServerTick(final ServerLevel level) {
        ++this.time;
        if (this.targetLocation == null) {
            final BlockPos heightmapPos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, super.dragon.getPodium());
            this.targetLocation = Vec3.atBottomCenterOf(heightmapPos);
        }
        final double d = this.targetLocation.distanceToSqr(super.dragon.getX(), super.dragon.getY(), super.dragon.getZ());
        if (d >= 100.0 && d <= 22500.0 && !super.dragon.horizontalCollision && !super.dragon.verticalCollision) {
            super.dragon.setHealth(1.0f);
        }
        else {
            super.dragon.setHealth(0.0f);
        }
    }
    
    @Override
    public void begin() {
        this.targetLocation = null;
        this.time = 0;
    }
    
    @Override
    public float getFlySpeed() {
        return 3.0f;
    }
    
    @Override
    public Vec3 getFlyTargetLocation() {
        return this.targetLocation;
    }
    
    @Override
    public EnderDragonPhase<DragonDeathPhase> getPhase() {
        return EnderDragonPhase.DYING;
    }
}
