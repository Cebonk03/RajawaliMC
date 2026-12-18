// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.boss.enderdragon;

import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.dimension.end.EndDragonFight;
import org.bukkit.event.entity.ExplosionPrimeEvent;
import net.minecraft.world.level.ExplosionDamageCalculator;
import org.bukkit.event.entity.EntityRemoveEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.dimension.end.DragonRespawnAnimation;
import java.util.Objects;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BaseFireBlock;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.server.level.ServerLevel;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.core.BlockPos;
import java.util.Optional;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.Entity;

public class EndCrystal extends Entity
{
    public static final EntityDataAccessor<Optional<BlockPos>> DATA_BEAM_TARGET;
    public static final EntityDataAccessor<Boolean> DATA_SHOW_BOTTOM;
    private static final boolean DEFAULT_SHOW_BOTTOM = true;
    public int time;
    public boolean generatedByDragonFight;
    
    public EndCrystal(final EntityType<? extends EndCrystal> type, final Level level) {
        super(type, level);
        this.generatedByDragonFight = false;
        super.blocksBuilding = true;
        this.time = super.random.nextInt(100000);
    }
    
    public EndCrystal(final Level level, final double x, final double y, final double z) {
        this(EntityType.END_CRYSTAL, level);
        this.setPos(x, y, z);
    }
    
    @Override
    protected MovementEmission getMovementEmission() {
        return MovementEmission.NONE;
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        builder.define(EndCrystal.DATA_BEAM_TARGET, Optional.empty());
        builder.define(EndCrystal.DATA_SHOW_BOTTOM, true);
    }
    
    @Override
    public void tick() {
        ++this.time;
        this.applyEffectsFromBlocks();
        if (!UniverseConfig.enableParallelWorldTicking) {
            this.handlePortal();
        }
        if (this.level() instanceof ServerLevel) {
            final BlockPos blockPos = this.blockPosition();
            if (((ServerLevel)this.level()).getDragonFight() != null && this.level().getBlockState(blockPos).isAir() && !CraftEventFactory.callBlockIgniteEvent(this.level(), blockPos, this).isCancelled()) {
                this.level().setBlockAndUpdate(blockPos, BaseFireBlock.getState(this.level(), blockPos));
            }
        }
        if (this.level().paperConfig().unsupportedSettings.fixInvulnerableEndCrystalExploit && this.generatedByDragonFight && this.isInvulnerable() && (!Objects.equals(((ServerLevel)this.level()).uuid, super.originWorld) || ((ServerLevel)this.level()).getDragonFight() == null || ((ServerLevel)this.level()).getDragonFight().respawnStage == null || ((ServerLevel)this.level()).getDragonFight().respawnStage.ordinal() > DragonRespawnAnimation.SUMMONING_DRAGON.ordinal())) {
            this.setInvulnerable(false);
            this.setBeamTarget(null);
        }
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        output.storeNullable("beam_target", BlockPos.CODEC, this.getBeamTarget());
        output.putBoolean("ShowBottom", this.showsBottom());
        output.putBoolean("Paper.GeneratedByDragonFight", this.generatedByDragonFight);
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        this.setBeamTarget(input.read("beam_target", BlockPos.CODEC).orElse(null));
        this.setShowBottom(input.getBooleanOr("ShowBottom", true));
        this.generatedByDragonFight = input.getBooleanOr("Paper.GeneratedByDragonFight", false);
    }
    
    @Override
    public boolean isPickable() {
        return true;
    }
    
    @Override
    public final boolean hurtClient(final DamageSource damageSource) {
        return !this.isInvulnerableToBase(damageSource) && !(damageSource.getEntity() instanceof EnderDragon);
    }
    
    @Override
    public final boolean hurtServer(final ServerLevel level, final DamageSource damageSource, final float amount) {
        if (this.isInvulnerableToBase(damageSource)) {
            return false;
        }
        if (damageSource.getEntity() instanceof EnderDragon) {
            return false;
        }
        if (!this.isRemoved()) {
            if (CraftEventFactory.handleNonLivingEntityDamageEvent(this, damageSource, amount, false)) {
                return false;
            }
            if (!damageSource.is(DamageTypeTags.IS_EXPLOSION)) {
                final DamageSource damageSource2 = (damageSource.getEntity() != null) ? this.damageSources().explosion(this, damageSource.getEntity()) : null;
                final ExplosionPrimeEvent event = CraftEventFactory.callExplosionPrimeEvent(this, 6.0f, false);
                if (event.isCancelled()) {
                    return false;
                }
                this.remove(RemovalReason.KILLED, EntityRemoveEvent.Cause.EXPLODE);
                level.explode(this, damageSource2, null, this.getX(), this.getY(), this.getZ(), event.getRadius(), event.getFire(), Level.ExplosionInteraction.BLOCK);
            }
            else {
                this.remove(RemovalReason.KILLED, EntityRemoveEvent.Cause.DEATH);
            }
            this.onDestroyedBy(level, damageSource);
        }
        return true;
    }
    
    @Override
    public void kill(final ServerLevel level) {
        this.onDestroyedBy(level, this.damageSources().generic());
        super.kill(level);
    }
    
    private void onDestroyedBy(final ServerLevel level, final DamageSource damageSource) {
        final EndDragonFight dragonFight = level.getDragonFight();
        if (dragonFight != null) {
            dragonFight.onCrystalDestroyed(this, damageSource);
        }
    }
    
    public void setBeamTarget(final BlockPos beamTarget) {
        this.getEntityData().set(EndCrystal.DATA_BEAM_TARGET, Optional.ofNullable(beamTarget));
    }
    
    public BlockPos getBeamTarget() {
        return this.getEntityData().get(EndCrystal.DATA_BEAM_TARGET).orElse(null);
    }
    
    public void setShowBottom(final boolean showBottom) {
        this.getEntityData().set(EndCrystal.DATA_SHOW_BOTTOM, showBottom);
    }
    
    public boolean showsBottom() {
        return this.getEntityData().get(EndCrystal.DATA_SHOW_BOTTOM);
    }
    
    @Override
    public boolean shouldRenderAtSqrDistance(final double distance) {
        return super.shouldRenderAtSqrDistance(distance) || this.getBeamTarget() != null;
    }
    
    @Override
    public ItemStack getPickResult() {
        return new ItemStack(Items.END_CRYSTAL);
    }
    
    static {
        DATA_BEAM_TARGET = SynchedEntityData.defineId(EndCrystal.class, EntityDataSerializers.OPTIONAL_BLOCK_POS);
        DATA_SHOW_BOTTOM = SynchedEntityData.defineId(EndCrystal.class, EntityDataSerializers.BOOLEAN);
    }
}
