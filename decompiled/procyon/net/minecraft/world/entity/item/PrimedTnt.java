// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.item;

import java.util.Optional;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.util.Mth;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.bukkit.event.entity.ExplosionPrimeEvent;
import net.minecraft.world.level.Explosion;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.entity.Explosive;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import org.bukkit.event.entity.EntityRemoveEvent;
import net.minecraft.world.entity.MoverType;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.entity.Entity;

public class PrimedTnt extends Entity implements TraceableEntity
{
    public static final EntityDataAccessor<Integer> DATA_FUSE_ID;
    public static final EntityDataAccessor<BlockState> DATA_BLOCK_STATE_ID;
    private static final short DEFAULT_FUSE_TIME = 80;
    private static final float DEFAULT_EXPLOSION_POWER = 4.0f;
    private static final BlockState DEFAULT_BLOCK_STATE;
    private static final String TAG_BLOCK_STATE = "block_state";
    public static final String TAG_FUSE = "fuse";
    private static final String TAG_EXPLOSION_POWER = "explosion_power";
    private static final ExplosionDamageCalculator USED_PORTAL_DAMAGE_CALCULATOR;
    public EntityReference<LivingEntity> owner;
    private boolean usedPortal;
    public float explosionPower;
    public boolean isIncendiary;
    
    public PrimedTnt(final EntityType<? extends PrimedTnt> type, final Level level) {
        super(type, level);
        this.explosionPower = 4.0f;
        this.isIncendiary = false;
        super.blocksBuilding = true;
    }
    
    public PrimedTnt(final Level level, final double x, final double y, final double z, final LivingEntity owner) {
        this(EntityType.TNT, level);
        this.setPos(x, y, z);
        final double d = super.random.nextDouble() * 6.2831854820251465;
        this.setDeltaMovement(-Math.sin(d) * 0.02, 0.20000000298023224, -Math.cos(d) * 0.02);
        this.setFuse(80);
        super.xo = x;
        super.yo = y;
        super.zo = z;
        this.owner = EntityReference.of(owner);
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        builder.define(PrimedTnt.DATA_FUSE_ID, 80);
        builder.define(PrimedTnt.DATA_BLOCK_STATE_ID, PrimedTnt.DEFAULT_BLOCK_STATE);
    }
    
    @Override
    protected MovementEmission getMovementEmission() {
        return MovementEmission.NONE;
    }
    
    @Override
    public boolean isPickable() {
        return !this.isRemoved();
    }
    
    @Override
    protected double getDefaultGravity() {
        return 0.04;
    }
    
    @Override
    public void tick() {
        if (this.level().spigotConfig.maxTntTicksPerTick > 0 && ++this.level().spigotConfig.currentPrimedTnt > this.level().spigotConfig.maxTntTicksPerTick) {
            return;
        }
        this.handlePortal();
        this.applyGravity();
        this.move(MoverType.SELF, this.getDeltaMovement());
        this.applyEffectsFromBlocks();
        if (this.level().paperConfig().fixes.tntEntityHeightNerf.test(v -> this.getY() > v)) {
            this.discard(EntityRemoveEvent.Cause.OUT_OF_WORLD);
            return;
        }
        this.setDeltaMovement(this.getDeltaMovement().scale(0.98));
        if (this.onGround()) {
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.7, -0.5, 0.7));
        }
        final int i = this.getFuse() - 1;
        this.setFuse(i);
        if (i <= 0) {
            if (!this.level().isClientSide()) {
                this.explode();
            }
            this.discard(EntityRemoveEvent.Cause.EXPLODE);
        }
        else {
            this.updateInWaterStateAndDoFluidPushing();
            if (this.level().isClientSide()) {
                this.level().addParticle(ParticleTypes.SMOKE, this.getX(), this.getY() + 0.5, this.getZ(), 0.0, 0.0, 0.0);
            }
        }
        if (!this.isRemoved() && super.wasTouchingWater && this.level().paperConfig().fixes.preventTntFromMovingInWater) {
            super.hurtMarked = true;
            super.needsSync = true;
        }
    }
    
    private void explode() {
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            if (serverLevel.getGameRules().get(GameRules.TNT_EXPLODES)) {
                final ExplosionPrimeEvent event = CraftEventFactory.callExplosionPrimeEvent((Explosive)this.getBukkitEntity());
                if (event.isCancelled()) {
                    return;
                }
                this.level().explode(this, Explosion.getDefaultDamageSource(this.level(), this), this.usedPortal ? PrimedTnt.USED_PORTAL_DAMAGE_CALCULATOR : null, this.getX(), this.getY(0.0625), this.getZ(), event.getRadius(), event.getFire(), Level.ExplosionInteraction.TNT);
            }
        }
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        output.putShort("fuse", (short)this.getFuse());
        output.store("block_state", BlockState.CODEC, this.getBlockState());
        if (this.explosionPower != 4.0f) {
            output.putFloat("explosion_power", this.explosionPower);
        }
        EntityReference.store(this.owner, output, "owner");
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        this.setFuse(input.getShortOr("fuse", (short)80));
        this.setBlockState(input.read("block_state", BlockState.CODEC).orElse(PrimedTnt.DEFAULT_BLOCK_STATE));
        this.explosionPower = Mth.clamp(input.getFloatOr("explosion_power", 4.0f), 0.0f, 128.0f);
        this.owner = EntityReference.read(input, "owner");
    }
    
    @Override
    public LivingEntity getOwner() {
        return EntityReference.getLivingEntity(this.owner, this.level());
    }
    
    @Override
    public void restoreFrom(final Entity entity) {
        super.restoreFrom(entity);
        if (entity instanceof final PrimedTnt primedTnt) {
            this.owner = primedTnt.owner;
        }
    }
    
    public void setFuse(final int life) {
        super.entityData.set(PrimedTnt.DATA_FUSE_ID, life);
    }
    
    public int getFuse() {
        return super.entityData.get(PrimedTnt.DATA_FUSE_ID);
    }
    
    public void setBlockState(final BlockState state) {
        super.entityData.set(PrimedTnt.DATA_BLOCK_STATE_ID, state);
    }
    
    public BlockState getBlockState() {
        return super.entityData.get(PrimedTnt.DATA_BLOCK_STATE_ID);
    }
    
    private void setUsedPortal(final boolean usedPortal) {
        this.usedPortal = usedPortal;
    }
    
    @Override
    public Entity teleport(final TeleportTransition teleportTransition) {
        final Entity entity = super.teleport(teleportTransition);
        if (entity instanceof final PrimedTnt primedTnt) {
            primedTnt.setUsedPortal(true);
        }
        return entity;
    }
    
    @Override
    public final boolean hurtServer(final ServerLevel level, final DamageSource damageSource, final float amount) {
        return false;
    }
    
    @Override
    public boolean isPushedByFluid() {
        return !this.level().paperConfig().fixes.preventTntFromMovingInWater && super.isPushedByFluid();
    }
    
    static {
        DATA_FUSE_ID = SynchedEntityData.defineId(PrimedTnt.class, EntityDataSerializers.INT);
        DATA_BLOCK_STATE_ID = SynchedEntityData.defineId(PrimedTnt.class, EntityDataSerializers.BLOCK_STATE);
        DEFAULT_BLOCK_STATE = Blocks.TNT.defaultBlockState();
        USED_PORTAL_DAMAGE_CALCULATOR = new ExplosionDamageCalculator() {
            @Override
            public boolean shouldBlockExplode(final Explosion explosion, final BlockGetter level, final BlockPos pos, final BlockState state, final float power) {
                return !state.is(Blocks.NETHER_PORTAL) && super.shouldBlockExplode(explosion, level, pos, state, power);
            }
            
            @Override
            public Optional<Float> getBlockExplosionResistance(final Explosion explosion, final BlockGetter level, final BlockPos pos, final BlockState state, final FluidState fluid) {
                return state.is(Blocks.NETHER_PORTAL) ? Optional.empty() : super.getBlockExplosionResistance(explosion, level, pos, state, fluid);
            }
        };
    }
}
