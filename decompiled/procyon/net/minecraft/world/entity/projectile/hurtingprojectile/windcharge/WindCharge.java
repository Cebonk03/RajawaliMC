// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.projectile.hurtingprojectile.windcharge;

import net.minecraft.util.Mth;
import net.minecraft.world.level.SimpleExplosionDamageCalculator;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.HolderSet;
import java.util.function.Function;
import net.minecraft.tags.BlockTags;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.Optional;
import org.bukkit.event.entity.ExplosionPrimeEvent;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.random.WeightedList;
import net.minecraft.core.particles.ParticleTypes;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ExplosionDamageCalculator;

public class WindCharge extends AbstractWindCharge
{
    private static final ExplosionDamageCalculator EXPLOSION_DAMAGE_CALCULATOR;
    private static final float RADIUS = 1.2f;
    private static final float MIN_CAMERA_DISTANCE_SQUARED;
    private int noDeflectTicks;
    
    public WindCharge(final EntityType<? extends AbstractWindCharge> type, final Level level) {
        super(type, level);
        this.noDeflectTicks = 5;
    }
    
    public WindCharge(final Player player, final Level level, final double x, final double y, final double z) {
        super(EntityType.WIND_CHARGE, level, player, x, y, z);
        this.noDeflectTicks = 5;
    }
    
    public WindCharge(final Level level, final double x, final double y, final double z, final Vec3 movement) {
        super(EntityType.WIND_CHARGE, x, y, z, movement, level);
        this.noDeflectTicks = 5;
    }
    
    @Override
    public void tick() {
        super.tick();
        if (this.noDeflectTicks > 0) {
            --this.noDeflectTicks;
        }
    }
    
    @Override
    public boolean deflect(final ProjectileDeflection deflection, final Entity entity, final EntityReference<Entity> owner, final boolean deflectedByPlayer) {
        return this.noDeflectTicks <= 0 && super.deflect(deflection, entity, owner, deflectedByPlayer);
    }
    
    @Override
    public void explode(final Vec3 pos) {
        final ExplosionPrimeEvent event = CraftEventFactory.callExplosionPrimeEvent(this, 1.2f, false);
        if (event.isCancelled()) {
            return;
        }
        this.level().explode(this, null, WindCharge.EXPLOSION_DAMAGE_CALCULATOR, pos.x(), pos.y(), pos.z(), event.getRadius(), event.getFire(), Level.ExplosionInteraction.TRIGGER, ParticleTypes.GUST_EMITTER_SMALL, ParticleTypes.GUST_EMITTER_LARGE, WeightedList.of(), SoundEvents.WIND_CHARGE_BURST);
    }
    
    @Override
    public boolean shouldRenderAtSqrDistance(final double distance) {
        return (super.tickCount >= 2 || distance >= WindCharge.MIN_CAMERA_DISTANCE_SQUARED) && super.shouldRenderAtSqrDistance(distance);
    }
    
    static {
        EXPLOSION_DAMAGE_CALCULATOR = new SimpleExplosionDamageCalculator(true, false, Optional.of(1.22f), BuiltInRegistries.BLOCK.get(BlockTags.BLOCKS_WIND_CHARGE_EXPLOSIONS).map((Function<? super HolderSet.Named<Block>, ? extends HolderSet<Block>>)Function.identity()));
        MIN_CAMERA_DISTANCE_SQUARED = Mth.square(3.5f);
    }
}
