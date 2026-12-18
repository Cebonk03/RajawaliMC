// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.monster.zombie;

import net.minecraft.util.TimeUtil;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.Difficulty;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.event.entity.PigZombieAngerEvent;
import org.bukkit.entity.PigZombie;
import net.minecraft.sounds.SoundEvents;
import java.util.List;
import org.bukkit.event.entity.EntityTargetEvent;
import java.util.function.Predicate;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.target.ResetUniversalAngerTargetGoal;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.ZombieAttackGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.SpearUseGoal;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.NeutralMob;

public class ZombifiedPiglin extends Zombie implements NeutralMob
{
    private static final EntityDimensions BABY_DIMENSIONS;
    private static final Identifier SPEED_MODIFIER_ATTACKING_ID;
    private static final AttributeModifier SPEED_MODIFIER_ATTACKING;
    private static final UniformInt FIRST_ANGER_SOUND_DELAY;
    private int playFirstAngerSoundIn;
    private static final UniformInt PERSISTENT_ANGER_TIME;
    private long persistentAngerEndTime;
    private EntityReference<LivingEntity> persistentAngerTarget;
    private static final int ALERT_RANGE_Y = 10;
    private static final UniformInt ALERT_INTERVAL;
    private int ticksUntilNextAlert;
    private HurtByTargetGoal hurtByTargetGoal;
    
    public ZombifiedPiglin(final EntityType<? extends ZombifiedPiglin> type, final Level level) {
        super(type, level);
        this.setPathfindingMalus(PathType.LAVA, 8.0f);
        super.isZombifiedPiglin = true;
    }
    
    @Override
    protected void addBehaviourGoals() {
        super.goalSelector.addGoal(1, new SpearUseGoal<Object>(this, 1.0, 1.0, 10.0f, 2.0f));
        super.goalSelector.addGoal(2, new ZombieAttackGoal(this, 1.0, false));
        super.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 1.0));
        super.targetSelector.addGoal(1, this.hurtByTargetGoal = new HurtByTargetGoal(this, (Class<?>[])new Class[0]).setAlertOthers((Class<?>[])new Class[0]));
        super.targetSelector.addGoal(2, new NearestAttackableTargetGoal<Object>(this, Player.class, 10, true, false, this::isAngryAt));
        super.targetSelector.addGoal(3, new ResetUniversalAngerTargetGoal<Object>(this, true));
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return Zombie.createAttributes().add(Attributes.SPAWN_REINFORCEMENTS_CHANCE, 0.0).add(Attributes.MOVEMENT_SPEED, 0.23000000417232513).add(Attributes.ATTACK_DAMAGE, 5.0);
    }
    
    @Override
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        return this.isBaby() ? ZombifiedPiglin.BABY_DIMENSIONS : super.getDefaultDimensions(pose);
    }
    
    @Override
    protected boolean convertsInWater() {
        return false;
    }
    
    @Override
    protected void customServerAiStep(final ServerLevel level) {
        final AttributeInstance attribute = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (this.isAngry()) {
            if (!this.isBaby() && !attribute.hasModifier(ZombifiedPiglin.SPEED_MODIFIER_ATTACKING_ID)) {
                attribute.addTransientModifier(ZombifiedPiglin.SPEED_MODIFIER_ATTACKING);
            }
            if (!UniverseConfig.disablePiglinAngerSound) {
                this.maybePlayFirstAngerSound();
            }
        }
        else if (attribute.hasModifier(ZombifiedPiglin.SPEED_MODIFIER_ATTACKING_ID)) {
            attribute.removeModifier(ZombifiedPiglin.SPEED_MODIFIER_ATTACKING_ID);
        }
        this.updatePersistentAnger(level, true);
        if (this.getTarget() != null) {
            this.maybeAlertOthers();
        }
        super.customServerAiStep(level);
    }
    
    private void maybePlayFirstAngerSound() {
        if (this.playFirstAngerSoundIn > 0) {
            --this.playFirstAngerSoundIn;
            if (this.playFirstAngerSoundIn == 0) {
                this.playAngerSound();
            }
        }
    }
    
    private void maybeAlertOthers() {
        if (this.ticksUntilNextAlert > 0) {
            --this.ticksUntilNextAlert;
        }
        else {
            if (this.getSensing().hasLineOfSight(this.getTarget())) {
                this.alertOthers();
            }
            this.ticksUntilNextAlert = ZombifiedPiglin.ALERT_INTERVAL.sample(super.random);
        }
    }
    
    private void alertOthers() {
        final double attributeValue = this.getAttributeValue(Attributes.FOLLOW_RANGE);
        final AABB aabb = AABB.unitCubeFromLowerCorner(this.position()).inflate(attributeValue, 10.0, attributeValue);
        final List<ZombifiedPiglin> piglins = this.level().getEntitiesOfClass(ZombifiedPiglin.class, aabb, (Predicate<? super ZombifiedPiglin>)EntitySelector.NO_SPECTATORS);
        final LivingEntity target = this.getTarget();
        for (int itr = 0, len = piglins.size(); itr < len; ++itr) {
            final ZombifiedPiglin piglin = piglins.get(itr);
            if (piglin != this && piglin.getTarget() == null) {
                if (!piglin.isAlliedTo(target)) {
                    piglin.setTarget(target, EntityTargetEvent.TargetReason.TARGET_ATTACKED_NEARBY_ENTITY);
                }
            }
        }
    }
    
    private void playAngerSound() {
        this.playSound(SoundEvents.ZOMBIFIED_PIGLIN_ANGRY, this.getSoundVolume() * 2.0f, this.getVoicePitch() * 1.8f);
    }
    
    @Override
    public boolean setTarget(final LivingEntity target, final EntityTargetEvent.TargetReason reason) {
        if (this.getTarget() == null && target != null) {
            this.playFirstAngerSoundIn = ZombifiedPiglin.FIRST_ANGER_SOUND_DELAY.sample(super.random);
            this.ticksUntilNextAlert = ZombifiedPiglin.ALERT_INTERVAL.sample(super.random);
        }
        return super.setTarget(target, reason);
    }
    
    @Override
    public void startPersistentAngerTimer() {
        final Entity entity = EntityReference.getLivingEntity(this.getPersistentAngerTarget(), this.level());
        final PigZombieAngerEvent event = new PigZombieAngerEvent((PigZombie)this.getBukkitEntity(), (entity == null) ? null : entity.getBukkitEntity(), ZombifiedPiglin.PERSISTENT_ANGER_TIME.sample(super.random));
        if (!event.callEvent()) {
            this.setPersistentAngerTarget(null);
            this.hurtByTargetGoal.stop();
            return;
        }
        this.setTimeToRemainAngry(event.getNewAnger());
    }
    
    public static boolean checkZombifiedPiglinSpawnRules(final EntityType<ZombifiedPiglin> entityType, final LevelAccessor level, final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
        return level.getDifficulty() != Difficulty.PEACEFUL && !level.getBlockState(pos.below()).is(Blocks.NETHER_WART_BLOCK);
    }
    
    @Override
    public boolean checkSpawnObstruction(final LevelReader level) {
        return level.isUnobstructed(this) && !level.containsAnyLiquid(this.getBoundingBox());
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        this.addPersistentAngerSaveData(output);
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.readPersistentAngerSaveData(this.level(), input);
    }
    
    @Override
    public void setPersistentAngerEndTime(final long absoluteTime) {
        this.persistentAngerEndTime = absoluteTime;
    }
    
    @Override
    public long getPersistentAngerEndTime() {
        return this.persistentAngerEndTime;
    }
    
    @Override
    public void setPersistentAngerTarget(final EntityReference<LivingEntity> target) {
        this.persistentAngerTarget = target;
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return this.isAngry() ? SoundEvents.ZOMBIFIED_PIGLIN_ANGRY : SoundEvents.ZOMBIFIED_PIGLIN_AMBIENT;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.ZOMBIFIED_PIGLIN_HURT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.ZOMBIFIED_PIGLIN_DEATH;
    }
    
    public void populateDefaultEquipmentSlots(final RandomSource random, final DifficultyInstance difficulty) {
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack((random.nextInt(20) == 0) ? Items.GOLDEN_SPEAR : Items.GOLDEN_SWORD));
    }
    
    @Override
    protected void randomizeReinforcementsChance() {
        this.getAttribute(Attributes.SPAWN_REINFORCEMENTS_CHANCE).setBaseValue(0.0);
    }
    
    @Override
    public EntityReference<LivingEntity> getPersistentAngerTarget() {
        return this.persistentAngerTarget;
    }
    
    @Override
    public boolean isPreventingPlayerRest(final ServerLevel level, final Player player) {
        return this.isAngryAt(player, level);
    }
    
    @Override
    public boolean wantsToPickUp(final ServerLevel level, final ItemStack stack) {
        return this.canHoldItem(stack);
    }
    
    static {
        BABY_DIMENSIONS = EntityType.ZOMBIFIED_PIGLIN.getDimensions().scale(0.5f).withEyeHeight(0.97f);
        SPEED_MODIFIER_ATTACKING_ID = Identifier.withDefaultNamespace("attacking");
        SPEED_MODIFIER_ATTACKING = new AttributeModifier(ZombifiedPiglin.SPEED_MODIFIER_ATTACKING_ID, 0.05, AttributeModifier.Operation.ADD_VALUE);
        FIRST_ANGER_SOUND_DELAY = TimeUtil.rangeOfSeconds(0, 1);
        PERSISTENT_ANGER_TIME = TimeUtil.rangeOfSeconds(20, 39);
        ALERT_INTERVAL = TimeUtil.rangeOfSeconds(4, 6);
    }
}
