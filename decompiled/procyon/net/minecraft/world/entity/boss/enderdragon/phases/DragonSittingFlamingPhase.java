// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.boss.enderdragon.phases;

import org.bukkit.event.entity.EntityRemoveEvent;
import net.minecraft.world.entity.Entity;
import com.destroystokyo.paper.event.entity.EnderDragonFlameEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.util.Mth;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.PowerParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.AreaEffectCloud;

public class DragonSittingFlamingPhase extends AbstractDragonSittingPhase
{
    private static final int FLAME_DURATION = 200;
    private static final int SITTING_FLAME_ATTACKS_COUNT = 4;
    private static final int WARMUP_TIME = 10;
    private int flameTicks;
    private int flameCount;
    private AreaEffectCloud flame;
    
    public DragonSittingFlamingPhase(final EnderDragon dragon) {
        super(dragon);
    }
    
    @Override
    public void doClientTick() {
        ++this.flameTicks;
        if (this.flameTicks % 2 == 0 && this.flameTicks < 10) {
            final Vec3 vec3 = super.dragon.getHeadLookVector(1.0f).normalize();
            vec3.yRot(-0.7853982f);
            final double x = super.dragon.head.getX();
            final double y = super.dragon.head.getY(0.5);
            final double z = super.dragon.head.getZ();
            for (int i = 0; i < 8; ++i) {
                final double d = x + super.dragon.getRandom().nextGaussian() / 2.0;
                final double d2 = y + super.dragon.getRandom().nextGaussian() / 2.0;
                final double d3 = z + super.dragon.getRandom().nextGaussian() / 2.0;
                for (int i2 = 0; i2 < 6; ++i2) {
                    super.dragon.level().addParticle(PowerParticleOption.create(ParticleTypes.DRAGON_BREATH, 1.0f), d, d2, d3, -vec3.x * 0.07999999821186066 * i2, -vec3.y * 0.6000000238418579, -vec3.z * 0.07999999821186066 * i2);
                }
                vec3.yRot(0.19634955f);
            }
        }
    }
    
    @Override
    public void doServerTick(final ServerLevel level) {
        ++this.flameTicks;
        if (this.flameTicks >= 200) {
            if (this.flameCount >= 4) {
                super.dragon.getPhaseManager().setPhase(EnderDragonPhase.TAKEOFF);
            }
            else {
                super.dragon.getPhaseManager().setPhase(EnderDragonPhase.SITTING_SCANNING);
            }
        }
        else if (this.flameTicks == 10) {
            final Vec3 vec3 = new Vec3(super.dragon.head.getX() - super.dragon.getX(), 0.0, super.dragon.head.getZ() - super.dragon.getZ()).normalize();
            final float f = 5.0f;
            final double d = super.dragon.head.getX() + vec3.x * 5.0 / 2.0;
            final double d2 = super.dragon.head.getZ() + vec3.z * 5.0 / 2.0;
            double d3;
            final double y = d3 = super.dragon.head.getY(0.5);
            final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos(d, y, d2);
            while (level.isEmptyBlock(mutableBlockPos)) {
                if (--d3 < 0.0) {
                    d3 = y;
                    break;
                }
                mutableBlockPos.set(d, d3, d2);
            }
            d3 = Mth.floor(d3) + 1;
            (this.flame = new AreaEffectCloud(level, d, d3, d2)).setOwner(super.dragon);
            this.flame.setRadius(5.0f);
            this.flame.setDuration(200);
            this.flame.setCustomParticle(PowerParticleOption.create(ParticleTypes.DRAGON_BREATH, 1.0f));
            this.flame.setPotionDurationScale(0.25f);
            this.flame.addEffect(new MobEffectInstance(MobEffects.INSTANT_DAMAGE));
            if (new EnderDragonFlameEvent((org.bukkit.entity.EnderDragon)super.dragon.getBukkitEntity(), (org.bukkit.entity.AreaEffectCloud)this.flame.getBukkitEntity()).callEvent()) {
                level.addFreshEntity(this.flame);
            }
            else {
                this.end();
            }
        }
    }
    
    @Override
    public void begin() {
        this.flameTicks = 0;
        ++this.flameCount;
    }
    
    @Override
    public void end() {
        if (this.flame != null) {
            this.flame.discard(EntityRemoveEvent.Cause.DESPAWN);
            this.flame = null;
        }
    }
    
    @Override
    public EnderDragonPhase<DragonSittingFlamingPhase> getPhase() {
        return EnderDragonPhase.SITTING_FLAMING;
    }
    
    public void resetFlameCount() {
        this.flameCount = 0;
    }
}
