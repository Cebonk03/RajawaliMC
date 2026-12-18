// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.vehicle.minecart;

import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.util.Mth;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.ExplosionDamageCalculator;
import org.bukkit.event.entity.ExplosionPrimeEvent;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import org.bukkit.event.entity.EntityRemoveEvent;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.damagesource.DamageSource;

public class MinecartTNT extends AbstractMinecart
{
    private static final byte EVENT_PRIME = 10;
    private static final String TAG_EXPLOSION_POWER = "explosion_power";
    private static final String TAG_EXPLOSION_SPEED_FACTOR = "explosion_speed_factor";
    private static final String TAG_FUSE = "fuse";
    private static final float DEFAULT_EXPLOSION_POWER_BASE = 4.0f;
    private static final float DEFAULT_EXPLOSION_SPEED_FACTOR = 1.0f;
    private static final int NO_FUSE = -1;
    private DamageSource ignitionSource;
    public int fuse;
    public float explosionPowerBase;
    public float explosionSpeedFactor;
    public boolean isIncendiary;
    
    public MinecartTNT(final EntityType<? extends MinecartTNT> type, final Level level) {
        super(type, level);
        this.fuse = -1;
        this.explosionPowerBase = 4.0f;
        this.explosionSpeedFactor = 1.0f;
        this.isIncendiary = false;
    }
    
    @Override
    public BlockState getDefaultDisplayBlockState() {
        return Blocks.TNT.defaultBlockState();
    }
    
    @Override
    public void tick() {
        super.tick();
        if (this.fuse > 0) {
            if (this.level().paperConfig().fixes.tntEntityHeightNerf.test(v -> this.getY() > v)) {
                this.discard(EntityRemoveEvent.Cause.OUT_OF_WORLD);
                return;
            }
            --this.fuse;
            this.level().addParticle(ParticleTypes.SMOKE, this.getX(), this.getY() + 0.5, this.getZ(), 0.0, 0.0, 0.0);
        }
        else if (this.fuse == 0) {
            this.explode(this.ignitionSource, this.getDeltaMovement().horizontalDistanceSqr());
        }
        if (super.horizontalCollision) {
            final double d = this.getDeltaMovement().horizontalDistanceSqr();
            if (d >= 0.009999999776482582) {
                this.explode(this.ignitionSource, d);
            }
        }
    }
    
    @Override
    public boolean hurtServer(final ServerLevel level, final DamageSource damageSource, final float amount) {
        final Entity directEntity = damageSource.getDirectEntity();
        if (directEntity instanceof final AbstractArrow abstractArrow) {
            if (abstractArrow.isOnFire()) {
                final DamageSource damageSource2 = this.damageSources().explosion(this, damageSource.getEntity());
                this.explode(damageSource2, abstractArrow.getDeltaMovement().lengthSqr());
            }
        }
        return super.hurtServer(level, damageSource, amount);
    }
    
    public void destroy(final ServerLevel level, final DamageSource damageSource) {
        final double d = this.getDeltaMovement().horizontalDistanceSqr();
        if (!damageSourceIgnitesTnt(damageSource) && d < 0.009999999776482582) {
            this.destroy(level, this.getDropItem());
        }
        else if (this.fuse < 0) {
            this.primeFuse(damageSource);
            this.fuse = super.random.nextInt(20) + super.random.nextInt(20);
        }
    }
    
    @Override
    public Item getDropItem() {
        return Items.TNT_MINECART;
    }
    
    @Override
    public ItemStack getPickResult() {
        return new ItemStack(Items.TNT_MINECART);
    }
    
    public void explode(final DamageSource damageSource, final double radiusModifier) {
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            if (serverLevel.getGameRules().get(GameRules.TNT_EXPLODES)) {
                final double min = Math.min(Math.sqrt(radiusModifier), 5.0);
                final ExplosionPrimeEvent event = new ExplosionPrimeEvent(this.getBukkitEntity(), (float)(this.explosionPowerBase + this.explosionSpeedFactor * super.random.nextDouble() * 1.5 * min), this.isIncendiary);
                if (!event.callEvent()) {
                    this.fuse = -1;
                    return;
                }
                serverLevel.explode(this, damageSource, null, this.getX(), this.getY(), this.getZ(), event.getRadius(), event.getFire(), Level.ExplosionInteraction.TNT);
                this.discard(EntityRemoveEvent.Cause.EXPLODE);
            }
            else if (this.isPrimed()) {
                this.discard(null);
            }
        }
    }
    
    @Override
    public boolean causeFallDamage(final double fallDistance, final float damageMultiplier, final DamageSource damageSource) {
        if (fallDistance >= 3.0) {
            final double d = fallDistance / 10.0;
            this.explode(this.ignitionSource, d * d);
        }
        return super.causeFallDamage(fallDistance, damageMultiplier, damageSource);
    }
    
    @Override
    public void activateMinecart(final ServerLevel level, final int x, final int y, final int z, final boolean receivingPower) {
        if (receivingPower && this.fuse < 0) {
            this.primeFuse(null);
        }
    }
    
    @Override
    public void handleEntityEvent(final byte id) {
        if (id == 10) {
            this.primeFuse(null);
        }
        else {
            super.handleEntityEvent(id);
        }
    }
    
    public void primeFuse(final DamageSource damageSource) {
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            if (!serverLevel.getGameRules().get(GameRules.TNT_EXPLODES)) {
                return;
            }
        }
        this.fuse = 80;
        if (!this.level().isClientSide()) {
            if (damageSource != null && this.ignitionSource == null) {
                this.ignitionSource = this.damageSources().explosion(this, damageSource.getEntity());
            }
            this.level().broadcastEntityEvent(this, (byte)10);
            if (!this.isSilent()) {
                this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.TNT_PRIMED, SoundSource.BLOCKS, 1.0f, 1.0f);
            }
        }
    }
    
    public int getFuse() {
        return this.fuse;
    }
    
    public boolean isPrimed() {
        return this.fuse > -1;
    }
    
    @Override
    public float getBlockExplosionResistance(final Explosion explosion, final BlockGetter level, final BlockPos pos, final BlockState state, final FluidState fluidState, final float explosionPower) {
        return (!this.isPrimed() || (!state.is(BlockTags.RAILS) && !level.getBlockState(pos.above()).is(BlockTags.RAILS))) ? super.getBlockExplosionResistance(explosion, level, pos, state, fluidState, explosionPower) : 0.0f;
    }
    
    @Override
    public boolean shouldBlockExplode(final Explosion explosion, final BlockGetter level, final BlockPos pos, final BlockState state, final float explosionPower) {
        return (!this.isPrimed() || (!state.is(BlockTags.RAILS) && !level.getBlockState(pos.above()).is(BlockTags.RAILS))) && super.shouldBlockExplode(explosion, level, pos, state, explosionPower);
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.fuse = input.getIntOr("fuse", -1);
        this.explosionPowerBase = Mth.clamp(input.getFloatOr("explosion_power", 4.0f), 0.0f, 128.0f);
        this.explosionSpeedFactor = Mth.clamp(input.getFloatOr("explosion_speed_factor", 1.0f), 0.0f, 128.0f);
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("fuse", this.fuse);
        if (this.explosionPowerBase != 4.0f) {
            output.putFloat("explosion_power", this.explosionPowerBase);
        }
        if (this.explosionSpeedFactor != 1.0f) {
            output.putFloat("explosion_speed_factor", this.explosionSpeedFactor);
        }
    }
    
    @Override
    protected boolean shouldSourceDestroy(final DamageSource damageSource) {
        return damageSourceIgnitesTnt(damageSource);
    }
    
    private static boolean damageSourceIgnitesTnt(final DamageSource damageSource) {
        final Entity directEntity = damageSource.getDirectEntity();
        boolean onFire;
        if (directEntity instanceof final Projectile projectile) {
            onFire = projectile.isOnFire();
        }
        else {
            onFire = (damageSource.is(DamageTypeTags.IS_FIRE) || damageSource.is(DamageTypeTags.IS_EXPLOSION));
        }
        return onFire;
    }
}
