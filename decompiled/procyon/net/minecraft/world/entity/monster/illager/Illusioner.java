// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.monster.illager;

import org.bukkit.event.entity.EntityPotionEffectEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.Difficulty;
import org.bukkit.event.entity.EntityShootBowEvent;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.RangedBowAttackGoal;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.monster.creaking.Creaking;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.monster.RangedAttackMob;

public class Illusioner extends SpellcasterIllager implements RangedAttackMob
{
    private static final int NUM_ILLUSIONS = 4;
    private static final int ILLUSION_TRANSITION_TICKS = 3;
    public static final int ILLUSION_SPREAD = 3;
    private int clientSideIllusionTicks;
    private final Vec3[][] clientSideIllusionOffsets;
    
    public Illusioner(final EntityType<? extends Illusioner> type, final Level level) {
        super(type, level);
        super.xpReward = 5;
        this.clientSideIllusionOffsets = new Vec3[2][4];
        for (int i = 0; i < 4; ++i) {
            this.clientSideIllusionOffsets[0][i] = Vec3.ZERO;
            this.clientSideIllusionOffsets[1][i] = Vec3.ZERO;
        }
    }
    
    @Override
    protected void registerGoals() {
        super.registerGoals();
        super.goalSelector.addGoal(0, new FloatGoal(this));
        super.goalSelector.addGoal(1, new SpellcasterCastingSpellGoal());
        super.goalSelector.addGoal(3, new AvoidEntityGoal<Object>(this, Creaking.class, 8.0f, 1.0, 1.2));
        super.goalSelector.addGoal(4, new IllusionerMirrorSpellGoal());
        super.goalSelector.addGoal(5, new IllusionerBlindnessSpellGoal());
        super.goalSelector.addGoal(6, new RangedBowAttackGoal<Object>(this, 0.5, 20, 15.0f));
        super.goalSelector.addGoal(8, new RandomStrollGoal(this, 0.6));
        super.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 3.0f, 1.0f));
        super.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Mob.class, 8.0f));
        super.targetSelector.addGoal(1, new HurtByTargetGoal(this, (Class<?>[])new Class[] { Raider.class }).setAlertOthers((Class<?>[])new Class[0]));
        super.targetSelector.addGoal(2, new NearestAttackableTargetGoal<Object>(this, Player.class, true).setUnseenMemoryTicks(300));
        super.targetSelector.addGoal(3, new NearestAttackableTargetGoal<Object>(this, AbstractVillager.class, false).setUnseenMemoryTicks(300));
        super.targetSelector.addGoal(3, new NearestAttackableTargetGoal<Object>(this, IronGolem.class, false).setUnseenMemoryTicks(300));
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MOVEMENT_SPEED, 0.5).add(Attributes.FOLLOW_RANGE, 18.0).add(Attributes.MAX_HEALTH, 32.0);
    }
    
    @Override
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, final SpawnGroupData spawnGroupData) {
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
        return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
    }
    
    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide() && this.isInvisible()) {
            --this.clientSideIllusionTicks;
            if (this.clientSideIllusionTicks < 0) {
                this.clientSideIllusionTicks = 0;
            }
            if (super.hurtTime == 1 || super.tickCount % 1200 == 0) {
                this.clientSideIllusionTicks = 3;
                final float f = -6.0f;
                final int i = 13;
                for (int i2 = 0; i2 < 4; ++i2) {
                    this.clientSideIllusionOffsets[0][i2] = this.clientSideIllusionOffsets[1][i2];
                    this.clientSideIllusionOffsets[1][i2] = new Vec3((-6.0f + super.random.nextInt(13)) * 0.5, Math.max(0, super.random.nextInt(6) - 4), (-6.0f + super.random.nextInt(13)) * 0.5);
                }
                for (int i2 = 0; i2 < 16; ++i2) {
                    this.level().addParticle(ParticleTypes.CLOUD, this.getRandomX(0.5), this.getRandomY(), this.getZ(0.5), 0.0, 0.0, 0.0);
                }
                this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.ILLUSIONER_MIRROR_MOVE, this.getSoundSource(), 1.0f, 1.0f, false);
            }
            else if (super.hurtTime == super.hurtDuration - 1) {
                this.clientSideIllusionTicks = 3;
                for (int i3 = 0; i3 < 4; ++i3) {
                    this.clientSideIllusionOffsets[0][i3] = this.clientSideIllusionOffsets[1][i3];
                    this.clientSideIllusionOffsets[1][i3] = new Vec3(0.0, 0.0, 0.0);
                }
            }
        }
    }
    
    @Override
    public SoundEvent getCelebrateSound() {
        return SoundEvents.ILLUSIONER_AMBIENT;
    }
    
    public Vec3[] getIllusionOffsets(final float partialTick) {
        if (this.clientSideIllusionTicks <= 0) {
            return this.clientSideIllusionOffsets[1];
        }
        double d = (this.clientSideIllusionTicks - partialTick) / 3.0f;
        d = Math.pow(d, 0.25);
        final Vec3[] vec3s = new Vec3[4];
        for (int i = 0; i < 4; ++i) {
            vec3s[i] = this.clientSideIllusionOffsets[1][i].scale(1.0 - d).add(this.clientSideIllusionOffsets[0][i].scale(d));
        }
        return vec3s;
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return SoundEvents.ILLUSIONER_AMBIENT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.ILLUSIONER_DEATH;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.ILLUSIONER_HURT;
    }
    
    @Override
    protected SoundEvent getCastingSoundEvent() {
        return SoundEvents.ILLUSIONER_CAST_SPELL;
    }
    
    @Override
    public void applyRaidBuffs(final ServerLevel level, final int wave, final boolean flag) {
    }
    
    @Override
    public void performRangedAttack(final LivingEntity target, final float distanceFactor) {
        final InteractionHand hand = ProjectileUtil.getWeaponHoldingHand(this, Items.BOW);
        final ItemStack itemInHand = this.getItemInHand(hand);
        final ItemStack projectile = this.getProjectile(itemInHand);
        final AbstractArrow mobArrow = ProjectileUtil.getMobArrow(this, projectile, distanceFactor, itemInHand);
        final double d = target.getX() - this.getX();
        final double d2 = target.getY(0.3333333333333333) - mobArrow.getY();
        final double d3 = target.getZ() - this.getZ();
        final double squareRoot = Math.sqrt(d * d + d3 * d3);
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            final Projectile.Delayed<AbstractArrow> delayedEntity = Projectile.spawnProjectileUsingShootDelayed(mobArrow, serverLevel, projectile, d, d2 + squareRoot * 0.20000000298023224, d3, 1.6f, (float)(14 - serverLevel.getDifficulty().getId() * 4));
            final EntityShootBowEvent event = CraftEventFactory.callEntityShootBowEvent(this, itemInHand, mobArrow.getPickupItem(), mobArrow, hand, distanceFactor, true);
            if (event.isCancelled()) {
                event.getProjectile().remove();
                return;
            }
            if (event.getProjectile() == mobArrow.getBukkitEntity()) {
                delayedEntity.spawn();
            }
        }
        this.playSound(SoundEvents.SKELETON_SHOOT, 1.0f, 1.0f / (this.getRandom().nextFloat() * 0.4f + 0.8f));
    }
    
    @Override
    public IllagerArmPose getArmPose() {
        if (this.isCastingSpell()) {
            return IllagerArmPose.SPELLCASTING;
        }
        return this.isAggressive() ? IllagerArmPose.BOW_AND_ARROW : IllagerArmPose.CROSSED;
    }
    
    class IllusionerBlindnessSpellGoal extends SpellcasterUseSpellGoal
    {
        private int lastTargetId;
        
        @Override
        public boolean canUse() {
            return super.canUse() && Illusioner.this.getTarget() != null && Illusioner.this.getTarget().getId() != this.lastTargetId && Goal.getServerLevel(Illusioner.this).getCurrentDifficultyAt(Illusioner.this.blockPosition()).isHarderThan((float)Difficulty.NORMAL.ordinal());
        }
        
        @Override
        public void start() {
            super.start();
            final LivingEntity target = Illusioner.this.getTarget();
            if (target != null) {
                this.lastTargetId = target.getId();
            }
        }
        
        @Override
        protected int getCastingTime() {
            return 20;
        }
        
        @Override
        protected int getCastingInterval() {
            return 180;
        }
        
        @Override
        protected void performSpellCasting() {
            Illusioner.this.getTarget().addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 400), Illusioner.this, EntityPotionEffectEvent.Cause.ATTACK);
        }
        
        @Override
        protected SoundEvent getSpellPrepareSound() {
            return SoundEvents.ILLUSIONER_PREPARE_BLINDNESS;
        }
        
        @Override
        protected IllagerSpell getSpell() {
            return IllagerSpell.BLINDNESS;
        }
    }
    
    class IllusionerMirrorSpellGoal extends SpellcasterUseSpellGoal
    {
        @Override
        public boolean canUse() {
            return super.canUse() && !Illusioner.this.hasEffect(MobEffects.INVISIBILITY);
        }
        
        @Override
        protected int getCastingTime() {
            return 20;
        }
        
        @Override
        protected int getCastingInterval() {
            return 340;
        }
        
        @Override
        protected void performSpellCasting() {
            Illusioner.this.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 1200), EntityPotionEffectEvent.Cause.ILLUSION);
        }
        
        @Override
        protected SoundEvent getSpellPrepareSound() {
            return SoundEvents.ILLUSIONER_PREPARE_MIRROR;
        }
        
        @Override
        protected IllagerSpell getSpell() {
            return IllagerSpell.DISAPPEAR;
        }
    }
}
