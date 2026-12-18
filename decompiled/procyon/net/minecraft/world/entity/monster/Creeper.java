// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.monster;

import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import com.destroystokyo.paper.event.entity.CreeperIgniteEvent;
import java.util.Iterator;
import java.util.Collection;
import org.bukkit.event.entity.CreatureSpawnEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AreaEffectCloud;
import org.bukkit.event.entity.ExplosionPrimeEvent;
import org.bukkit.event.entity.EntityRemoveEvent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.event.entity.CreeperPowerEvent;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.util.Mth;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.animal.goat.Goat;
import org.bukkit.event.entity.EntityTargetEvent;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import com.universeprojects.ticklimiter.manager.TLManager;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.animal.feline.Ocelot;
import net.minecraft.world.entity.ai.goal.SwellGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity;
import net.minecraft.network.syncher.EntityDataAccessor;

public class Creeper extends Monster
{
    public static final EntityDataAccessor<Integer> DATA_SWELL_DIR;
    public static final EntityDataAccessor<Boolean> DATA_IS_POWERED;
    public static final EntityDataAccessor<Boolean> DATA_IS_IGNITED;
    private static final boolean DEFAULT_IGNITED = false;
    private static final boolean DEFAULT_POWERED = false;
    private static final short DEFAULT_MAX_SWELL = 30;
    private static final byte DEFAULT_EXPLOSION_RADIUS = 3;
    private int oldSwell;
    public int swell;
    public int maxSwell;
    public int explosionRadius;
    public boolean droppedSkulls;
    public Entity entityIgniter;
    
    public Creeper(final EntityType<? extends Creeper> type, final Level level) {
        super(type, level);
        this.maxSwell = 30;
        this.explosionRadius = 3;
    }
    
    @Override
    protected void registerGoals() {
        super.goalSelector.addGoal(1, new FloatGoal(this));
        super.goalSelector.addGoal(2, new SwellGoal(this));
        super.goalSelector.addGoal(3, new AvoidEntityGoal<Object>(this, Ocelot.class, 6.0f, 1.0, 1.2));
        super.goalSelector.addGoal(3, new AvoidEntityGoal<Object>(this, Cat.class, 6.0f, 1.0, 1.2));
        super.goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.0, false));
        super.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
        super.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0f));
        super.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        super.targetSelector.addGoal(1, new NearestAttackableTargetGoal<Object>(this, Player.class, true));
        super.targetSelector.addGoal(2, new HurtByTargetGoal(this, (Class<?>[])new Class[0]));
    }
    
    @Override
    public void aiStep() {
        if (TLManager.getTickLimiter().doTick(super.tickCount, super.ticksToSkip)) {
            super.aiStep();
        }
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MOVEMENT_SPEED, 0.25);
    }
    
    @Override
    public int getMaxFallDistance() {
        return (this.getTarget() == null) ? this.getComfortableFallDistance(0.0f) : this.getComfortableFallDistance(this.getHealth() - 1.0f);
    }
    
    @Override
    public boolean causeFallDamage(final double fallDistance, final float damageMultiplier, final DamageSource damageSource) {
        final boolean flag = super.causeFallDamage(fallDistance, damageMultiplier, damageSource);
        this.swell += (int)(fallDistance * 1.5);
        if (this.swell > this.maxSwell - 5) {
            this.swell = this.maxSwell - 5;
        }
        return flag;
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(Creeper.DATA_SWELL_DIR, -1);
        builder.define(Creeper.DATA_IS_POWERED, false);
        builder.define(Creeper.DATA_IS_IGNITED, false);
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("powered", this.isPowered());
        output.putShort("Fuse", (short)this.maxSwell);
        output.putByte("ExplosionRadius", (byte)this.explosionRadius);
        output.putBoolean("ignited", this.isIgnited());
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        super.entityData.set(Creeper.DATA_IS_POWERED, input.getBooleanOr("powered", false));
        this.maxSwell = input.getShortOr("Fuse", (short)30);
        this.explosionRadius = input.getByteOr("ExplosionRadius", (byte)3);
        if (input.getBooleanOr("ignited", false)) {
            super.entityData.set(Creeper.DATA_IS_IGNITED, true);
        }
    }
    
    @Override
    public void tick() {
        if (this.isAlive()) {
            this.oldSwell = this.swell;
            if (this.isIgnited()) {
                this.setSwellDir(1);
            }
            final int swellDir = this.getSwellDir();
            if (swellDir > 0 && this.swell == 0) {
                this.playSound(SoundEvents.CREEPER_PRIMED, 1.0f, 0.5f);
                this.gameEvent(GameEvent.PRIME_FUSE);
            }
            this.swell += swellDir;
            if (this.swell < 0) {
                this.swell = 0;
            }
            if (this.swell >= this.maxSwell) {
                this.swell = this.maxSwell;
                this.explodeCreeper();
            }
        }
        super.tick();
    }
    
    @Override
    public boolean setTarget(final LivingEntity target, final EntityTargetEvent.TargetReason reason) {
        return !(target instanceof Goat) && super.setTarget(target, reason);
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.CREEPER_HURT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.CREEPER_DEATH;
    }
    
    @Override
    public boolean killedEntity(final ServerLevel level, final LivingEntity entity, final DamageSource damageSource) {
        if (this.shouldDropLoot(level) && this.isPowered() && !this.droppedSkulls) {
            entity.dropFromLootTable(level, damageSource, false, BuiltInLootTables.CHARGED_CREEPER, itemStack -> {
                entity.spawnAtLocation(level, itemStack);
                this.droppedSkulls = true;
                return;
            });
        }
        return super.killedEntity(level, entity, damageSource);
    }
    
    @Override
    public boolean doHurtTarget(final ServerLevel level, final Entity target) {
        return true;
    }
    
    public boolean isPowered() {
        return super.entityData.get(Creeper.DATA_IS_POWERED);
    }
    
    public float getSwelling(final float partialTick) {
        return Mth.lerp(partialTick, (float)this.oldSwell, (float)this.swell) / (this.maxSwell - 2);
    }
    
    public int getSwellDir() {
        return super.entityData.get(Creeper.DATA_SWELL_DIR);
    }
    
    public void setSwellDir(final int state) {
        super.entityData.set(Creeper.DATA_SWELL_DIR, state);
    }
    
    @Override
    public void thunderHit(final ServerLevel level, final LightningBolt lightning) {
        super.thunderHit(level, lightning);
        if (CraftEventFactory.callCreeperPowerEvent(this, lightning, CreeperPowerEvent.PowerCause.LIGHTNING).isCancelled()) {
            return;
        }
        super.entityData.set(Creeper.DATA_IS_POWERED, true);
    }
    
    public void setPowered(final boolean powered) {
        super.entityData.set(Creeper.DATA_IS_POWERED, powered);
    }
    
    @Override
    protected InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        final ItemStack itemInHand = player.getItemInHand(hand);
        if (itemInHand.is(ItemTags.CREEPER_IGNITERS)) {
            final SoundEvent soundEvent = itemInHand.is(Items.FIRE_CHARGE) ? SoundEvents.FIRECHARGE_USE : SoundEvents.FLINTANDSTEEL_USE;
            this.level().playSound(player, this.getX(), this.getY(), this.getZ(), soundEvent, this.getSoundSource(), 1.0f, super.random.nextFloat() * 0.4f + 0.8f);
            if (!this.level().isClientSide()) {
                this.entityIgniter = player;
                this.ignite();
                if (itemInHand.getMaxDamage() == 0) {
                    itemInHand.shrink(1);
                }
                else {
                    itemInHand.hurtAndBreak(1, player, hand.asEquipmentSlot());
                }
            }
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }
    
    public void explodeCreeper() {
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            final float f = this.isPowered() ? 2.0f : 1.0f;
            final ExplosionPrimeEvent event = CraftEventFactory.callExplosionPrimeEvent(this, this.explosionRadius * f, false);
            if (!event.isCancelled()) {
                super.dead = true;
                serverLevel.explode(this, this.getX(), this.getY(), this.getZ(), event.getRadius(), event.getFire(), Level.ExplosionInteraction.MOB);
                this.spawnLingeringCloud();
                this.triggerOnDeathMobEffects(serverLevel, RemovalReason.KILLED);
                this.discard(EntityRemoveEvent.Cause.EXPLODE);
            }
            else {
                this.swell = 0;
                super.entityData.set(Creeper.DATA_IS_IGNITED, false);
            }
        }
    }
    
    private void spawnLingeringCloud() {
        final Collection<MobEffectInstance> activeEffects = this.getActiveEffects();
        if (!activeEffects.isEmpty() && !this.level().paperConfig().entities.behavior.disableCreeperLingeringEffect) {
            final AreaEffectCloud areaEffectCloud = new AreaEffectCloud(this.level(), this.getX(), this.getY(), this.getZ());
            areaEffectCloud.setOwner(this);
            areaEffectCloud.setRadius(2.5f);
            areaEffectCloud.setRadiusOnUse(-0.5f);
            areaEffectCloud.setWaitTime(10);
            areaEffectCloud.setDuration(300);
            areaEffectCloud.setPotionDurationScale(0.25f);
            areaEffectCloud.setRadiusPerTick(-areaEffectCloud.getRadius() / areaEffectCloud.getDuration());
            for (final MobEffectInstance mobEffectInstance : activeEffects) {
                areaEffectCloud.addEffect(new MobEffectInstance(mobEffectInstance));
            }
            this.level().addFreshEntity(areaEffectCloud, CreatureSpawnEvent.SpawnReason.EXPLOSION);
        }
    }
    
    public void setIgnited(final boolean ignited) {
        if (this.isIgnited() != ignited) {
            final CreeperIgniteEvent event = new CreeperIgniteEvent((org.bukkit.entity.Creeper)this.getBukkitEntity(), ignited);
            if (event.callEvent()) {
                super.entityData.set(Creeper.DATA_IS_IGNITED, event.isIgnited());
            }
        }
    }
    
    public boolean isIgnited() {
        return super.entityData.get(Creeper.DATA_IS_IGNITED);
    }
    
    public void ignite() {
        this.setIgnited(true);
    }
    
    static {
        DATA_SWELL_DIR = SynchedEntityData.defineId(Creeper.class, EntityDataSerializers.INT);
        DATA_IS_POWERED = SynchedEntityData.defineId(Creeper.class, EntityDataSerializers.BOOLEAN);
        DATA_IS_IGNITED = SynchedEntityData.defineId(Creeper.class, EntityDataSerializers.BOOLEAN);
    }
}
