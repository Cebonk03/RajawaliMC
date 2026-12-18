// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.monster.zombie;

import com.universeprojects.util.pos.PositionUtil;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.ai.goal.RemoveBlockGoal;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.util.SpecialDates;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import org.bukkit.event.entity.EntityCombustByEntityEvent;
import org.bukkit.event.entity.EntityTargetEvent;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.core.BlockPos;
import com.google.common.annotations.VisibleForTesting;
import net.minecraft.world.entity.npc.villager.Villager;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityTransformEvent;
import net.minecraft.world.entity.ConversionParams;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.animal.turtle.Turtle;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.MoveThroughVillageGoal;
import net.minecraft.world.entity.ai.goal.ZombieAttackGoal;
import net.minecraft.world.entity.ai.goal.SpearUseGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Mob;
import com.google.common.base.Predicates;
import java.util.List;
import java.util.Collection;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.BreakDoorGoal;
import net.minecraft.world.Difficulty;
import java.util.function.Predicate;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.monster.Monster;

public class Zombie extends Monster
{
    private static final Identifier SPEED_MODIFIER_BABY_ID;
    private final AttributeModifier babyModifier;
    private static final Identifier REINFORCEMENT_CALLER_CHARGE_ID;
    private static final AttributeModifier ZOMBIE_REINFORCEMENT_CALLEE_CHARGE;
    private static final Identifier LEADER_ZOMBIE_BONUS_ID;
    private static final Identifier ZOMBIE_RANDOM_SPAWN_BONUS_ID;
    public static final EntityDataAccessor<Boolean> DATA_BABY_ID;
    public static final EntityDataAccessor<Integer> DATA_SPECIAL_TYPE_ID;
    public static final EntityDataAccessor<Boolean> DATA_DROWNED_CONVERSION_ID;
    public static final float ZOMBIE_LEADER_CHANCE = 0.05f;
    public static final int REINFORCEMENT_ATTEMPTS = 50;
    public static final int REINFORCEMENT_RANGE_MAX = 40;
    public static final int REINFORCEMENT_RANGE_MIN = 7;
    private static final int NOT_CONVERTING = -1;
    private static final EntityDimensions BABY_DIMENSIONS;
    private static final float BREAK_DOOR_CHANCE = 0.1f;
    public static final Predicate<Difficulty> DOOR_BREAKING_PREDICATE;
    private static final boolean DEFAULT_BABY = false;
    private static final boolean DEFAULT_CAN_BREAK_DOORS = false;
    private static final int DEFAULT_IN_WATER_TIME = 0;
    private final BreakDoorGoal breakDoorGoal;
    private boolean canBreakDoors;
    private int inWaterTime;
    public int conversionTime;
    private boolean shouldBurnInDay;
    public boolean isZombifiedPiglin;
    
    public Zombie(final EntityType<? extends Zombie> type, final Level level) {
        super(type, level);
        this.babyModifier = new AttributeModifier(Zombie.SPEED_MODIFIER_BABY_ID, this.level().paperConfig().entities.behavior.babyZombieMovementModifier, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        this.canBreakDoors = false;
        this.inWaterTime = 0;
        this.shouldBurnInDay = true;
        this.isZombifiedPiglin = false;
        this.breakDoorGoal = new BreakDoorGoal(this, (Predicate<Difficulty>)Predicates.in((Collection<?>)level.paperConfig().entities.behavior.doorBreakingDifficulty.getOrDefault(type, level.paperConfig().entities.behavior.doorBreakingDifficulty.get(EntityType.ZOMBIE))));
    }
    
    public Zombie(final Level level) {
        this(EntityType.ZOMBIE, level);
    }
    
    @Override
    protected void registerGoals() {
        if (this.level().paperConfig().entities.behavior.zombiesTargetTurtleEggs) {
            super.goalSelector.addGoal(4, new ZombieAttackTurtleEggGoal(this, 1.0, 3));
        }
        super.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0f));
        super.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.addBehaviourGoals();
    }
    
    protected void addBehaviourGoals() {
        super.goalSelector.addGoal(2, new SpearUseGoal<Object>(this, 1.0, 1.0, 10.0f, 2.0f));
        super.goalSelector.addGoal(3, new ZombieAttackGoal(this, 1.0, false));
        super.goalSelector.addGoal(6, new MoveThroughVillageGoal(this, 1.0, true, 4, this::canBreakDoors));
        super.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 1.0));
        super.targetSelector.addGoal(1, new HurtByTargetGoal(this, (Class<?>[])new Class[0]).setAlertOthers(ZombifiedPiglin.class));
        super.targetSelector.addGoal(2, new NearestAttackableTargetGoal<Object>(this, Player.class, true));
        if (this.level().spigotConfig.zombieAggressiveTowardsVillager) {
            super.targetSelector.addGoal(3, new NearestAttackableTargetGoal<Object>(this, AbstractVillager.class, false));
        }
        super.targetSelector.addGoal(3, new NearestAttackableTargetGoal<Object>(this, IronGolem.class, true));
        super.targetSelector.addGoal(5, new NearestAttackableTargetGoal<Object>(this, Turtle.class, 10, true, false, Turtle.BABY_ON_LAND_SELECTOR));
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.FOLLOW_RANGE, 35.0).add(Attributes.MOVEMENT_SPEED, 0.23000000417232513).add(Attributes.ATTACK_DAMAGE, 3.0).add(Attributes.ARMOR, 2.0).add(Attributes.SPAWN_REINFORCEMENTS_CHANCE);
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(Zombie.DATA_BABY_ID, false);
        builder.define(Zombie.DATA_SPECIAL_TYPE_ID, 0);
        builder.define(Zombie.DATA_DROWNED_CONVERSION_ID, false);
    }
    
    public boolean isUnderWaterConverting() {
        return this.getEntityData().get(Zombie.DATA_DROWNED_CONVERSION_ID);
    }
    
    public boolean canBreakDoors() {
        return this.canBreakDoors;
    }
    
    public void setCanBreakDoors(final boolean canBreakDoors) {
        if (super.navigation.canNavigateGround()) {
            if (this.canBreakDoors != canBreakDoors) {
                this.canBreakDoors = canBreakDoors;
                super.navigation.setCanOpenDoors(canBreakDoors);
                if (canBreakDoors) {
                    super.goalSelector.addGoal(1, this.breakDoorGoal);
                }
                else {
                    super.goalSelector.removeGoal(this.breakDoorGoal);
                }
            }
        }
        else if (this.canBreakDoors) {
            super.goalSelector.removeGoal(this.breakDoorGoal);
            this.canBreakDoors = false;
        }
    }
    
    @Override
    public boolean isBaby() {
        return this.getEntityData().get(Zombie.DATA_BABY_ID);
    }
    
    @Override
    protected int getBaseExperienceReward(final ServerLevel level) {
        final int previousReward = super.xpReward;
        if (this.isBaby()) {
            super.xpReward *= (int)2.5;
        }
        final int reward = super.getBaseExperienceReward(level);
        super.xpReward = previousReward;
        return reward;
    }
    
    @Override
    public void setBaby(final boolean childZombie) {
        this.getEntityData().set(Zombie.DATA_BABY_ID, childZombie);
        final AttributeInstance attribute = this.getAttribute(Attributes.MOVEMENT_SPEED);
        attribute.removeModifier(this.babyModifier.id());
        if (childZombie) {
            attribute.addTransientModifier(this.babyModifier);
        }
    }
    
    @Override
    public void onSyncedDataUpdated(final EntityDataAccessor<?> key) {
        if (Zombie.DATA_BABY_ID.equals(key)) {
            this.refreshDimensions();
        }
        super.onSyncedDataUpdated(key);
    }
    
    protected boolean convertsInWater() {
        return true;
    }
    
    @Override
    public void tick() {
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            if (this.isAlive() && !this.isNoAi()) {
                if (this.isUnderWaterConverting()) {
                    --this.conversionTime;
                    if (this.conversionTime < 0) {
                        this.doUnderWaterConversion(serverLevel);
                    }
                }
                else if (this.convertsInWater()) {
                    if (super.isEyeInWater) {
                        ++this.inWaterTime;
                        if (this.inWaterTime >= 600) {
                            this.startUnderWaterConversion(300);
                        }
                    }
                    else {
                        this.inWaterTime = -1;
                    }
                }
            }
        }
        super.tick();
    }
    
    public void stopDrowning() {
        this.conversionTime = -1;
        this.getEntityData().set(Zombie.DATA_DROWNED_CONVERSION_ID, false);
    }
    
    public void startUnderWaterConversion(final int conversionTime) {
        this.conversionTime = conversionTime;
        this.getEntityData().set(Zombie.DATA_DROWNED_CONVERSION_ID, true);
    }
    
    protected void doUnderWaterConversion(final ServerLevel level) {
        this.convertToZombieType(level, EntityType.DROWNED);
        if (!this.isSilent()) {
            level.levelEvent(null, 1040, this.blockPosition(), 0);
        }
    }
    
    protected void convertToZombieType(final ServerLevel level, final EntityType<? extends Zombie> entityType) {
        final Zombie converted = this.convertTo((EntityType<Zombie>)entityType, ConversionParams.single(this, true, true), zombie -> zombie.handleAttributes(level.getCurrentDifficultyAt(zombie.blockPosition()).getSpecialMultiplier()), EntityTransformEvent.TransformReason.DROWNED, CreatureSpawnEvent.SpawnReason.DROWNED);
        if (converted == null) {
            ((org.bukkit.entity.Zombie)this.getBukkitEntity()).setConversionTime(-1);
        }
    }
    
    @VisibleForTesting
    public boolean convertVillagerToZombieVillager(final ServerLevel level, final Villager villager) {
        return convertVillagerToZombieVillager(level, villager, this.blockPosition(), this.isSilent(), EntityTransformEvent.TransformReason.INFECTION, CreatureSpawnEvent.SpawnReason.INFECTION) != null;
    }
    
    public static ZombieVillager convertVillagerToZombieVillager(final ServerLevel level, final Villager villager, final BlockPos blockPosition, final boolean silent, final EntityTransformEvent.TransformReason transformReason, final CreatureSpawnEvent.SpawnReason creatureSpawnReason) {
        final ZombieVillager zombieVillager = villager.convertTo(EntityType.ZOMBIE_VILLAGER, ConversionParams.single(villager, true, true), mob -> {
            mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), EntitySpawnReason.CONVERSION, new ZombieGroupData(false, true));
            mob.setVillagerData(villager.getVillagerData());
            mob.setGossips(villager.getGossips().copy());
            mob.setTradeOffers(villager.getOffers().copy());
            mob.setVillagerXp(villager.getVillagerXp());
            if (!silent) {
                level.levelEvent(null, 1026, blockPosition, 0);
            }
            return;
        }, transformReason, creatureSpawnReason);
        return zombieVillager;
    }
    
    public boolean isSunSensitive() {
        return this.shouldBurnInDay;
    }
    
    public void setShouldBurnInDay(final boolean shouldBurnInDay) {
        this.shouldBurnInDay = shouldBurnInDay;
    }
    
    @Override
    public boolean hurtServer(final ServerLevel level, final DamageSource damageSource, final float amount) {
        if (!super.hurtServer(level, damageSource, amount)) {
            return false;
        }
        LivingEntity target = this.getTarget();
        if (target == null && damageSource.getEntity() instanceof LivingEntity) {
            target = (LivingEntity)damageSource.getEntity();
        }
        if (target != null && level.getDifficulty() == Difficulty.HARD && super.random.nextFloat() < this.getAttributeValue(Attributes.SPAWN_REINFORCEMENTS_CHANCE) && level.isSpawningMonsters()) {
            final int floor = Mth.floor(this.getX());
            final int floor2 = Mth.floor(this.getY());
            final int floor3 = Mth.floor(this.getZ());
            final EntityType<? extends Zombie> type = this.getType();
            final Zombie zombie = (Zombie)type.create(level, EntitySpawnReason.REINFORCEMENT);
            if (zombie == null) {
                return true;
            }
            for (int i = 0; i < 50; ++i) {
                final int i2 = floor + Mth.nextInt(super.random, 7, 40) * Mth.nextInt(super.random, -1, 1);
                final int i3 = floor2 + Mth.nextInt(super.random, 7, 40) * Mth.nextInt(super.random, -1, 1);
                final int i4 = floor3 + Mth.nextInt(super.random, 7, 40) * Mth.nextInt(super.random, -1, 1);
                final BlockPos blockPos = new BlockPos(i2, i3, i4);
                if (SpawnPlacements.isSpawnPositionOk(type, level, blockPos) && SpawnPlacements.checkSpawnRules(type, level, EntitySpawnReason.REINFORCEMENT, blockPos, level.random)) {
                    zombie.setPos(i2, i3, i4);
                    if (!level.hasNearbyAlivePlayerThatAffectsSpawningForZombie(i2, i3, i4, 7.0) && level.isUnobstructed(zombie) && level.noCollision(zombie) && (zombie.canSpawnInLiquids() || !level.containsAnyLiquid(zombie.getBoundingBox()))) {
                        zombie.setTarget(target, EntityTargetEvent.TargetReason.REINFORCEMENT_TARGET);
                        zombie.finalizeSpawn(level, level.getCurrentDifficultyAt(zombie.blockPosition()), EntitySpawnReason.REINFORCEMENT, null);
                        level.addFreshEntityWithPassengers(zombie, CreatureSpawnEvent.SpawnReason.REINFORCEMENTS);
                        final AttributeInstance attribute = this.getAttribute(Attributes.SPAWN_REINFORCEMENTS_CHANCE);
                        final AttributeModifier modifier = attribute.getModifier(Zombie.REINFORCEMENT_CALLER_CHARGE_ID);
                        final double d = (modifier != null) ? modifier.amount() : 0.0;
                        attribute.removeModifier(Zombie.REINFORCEMENT_CALLER_CHARGE_ID);
                        attribute.addPermanentModifier(new AttributeModifier(Zombie.REINFORCEMENT_CALLER_CHARGE_ID, d - 0.05, AttributeModifier.Operation.ADD_VALUE));
                        zombie.getAttribute(Attributes.SPAWN_REINFORCEMENTS_CHANCE).addPermanentModifier(Zombie.ZOMBIE_REINFORCEMENT_CALLEE_CHARGE);
                        break;
                    }
                }
            }
        }
        return true;
    }
    
    @Override
    public boolean doHurtTarget(final ServerLevel level, final Entity target) {
        final boolean flag = super.doHurtTarget(level, target);
        if (flag) {
            final float effectiveDifficulty = level.getCurrentDifficultyAt(this.blockPosition()).getEffectiveDifficulty();
            if (this.getMainHandItem().isEmpty() && this.isOnFire() && super.random.nextFloat() < effectiveDifficulty * 0.3f) {
                final EntityCombustByEntityEvent event = new EntityCombustByEntityEvent(this.getBukkitEntity(), target.getBukkitEntity(), (float)(2 * (int)effectiveDifficulty));
                if (event.callEvent()) {
                    target.igniteForSeconds(event.getDuration(), false);
                }
            }
        }
        return flag;
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return SoundEvents.ZOMBIE_AMBIENT;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.ZOMBIE_HURT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.ZOMBIE_DEATH;
    }
    
    protected SoundEvent getStepSound() {
        return SoundEvents.ZOMBIE_STEP;
    }
    
    @Override
    protected void playStepSound(final BlockPos pos, final BlockState block) {
        this.playSound(this.getStepSound(), 0.15f, 1.0f);
    }
    
    @Override
    public EntityType<? extends Zombie> getType() {
        return (EntityType<? extends Zombie>)super.getType();
    }
    
    protected boolean canSpawnInLiquids() {
        return false;
    }
    
    @Override
    protected void populateDefaultEquipmentSlots(final RandomSource random, final DifficultyInstance difficulty) {
        super.populateDefaultEquipmentSlots(random, difficulty);
        if (random.nextFloat() < ((this.level().getDifficulty() == Difficulty.HARD) ? 0.05f : 0.01f)) {
            final int randomInt = random.nextInt(6);
            if (randomInt == 0) {
                this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
            }
            else if (randomInt == 1) {
                this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SPEAR));
            }
            else {
                this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SHOVEL));
            }
        }
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("IsBaby", this.isBaby());
        output.putBoolean("CanBreakDoors", this.canBreakDoors());
        output.putInt("InWaterTime", this.isInWater() ? this.inWaterTime : -1);
        output.putInt("DrownedConversionTime", this.isUnderWaterConverting() ? this.conversionTime : -1);
        output.putBoolean("Paper.ShouldBurnInDay", this.shouldBurnInDay);
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setBaby(input.getBooleanOr("IsBaby", false));
        this.setCanBreakDoors(input.getBooleanOr("CanBreakDoors", false));
        this.inWaterTime = input.getIntOr("InWaterTime", 0);
        final int intOr = input.getIntOr("DrownedConversionTime", -1);
        if (intOr != -1) {
            this.startUnderWaterConversion(intOr);
        }
        else {
            this.getEntityData().set(Zombie.DATA_DROWNED_CONVERSION_ID, false);
        }
        this.shouldBurnInDay = input.getBooleanOr("Paper.ShouldBurnInDay", true);
    }
    
    @Override
    public boolean killedEntity(final ServerLevel level, final LivingEntity entity, final DamageSource damageSource) {
        boolean flag = super.killedEntity(level, entity, damageSource);
        final double fallbackChance = (level.getDifficulty() == Difficulty.HARD) ? 100.0 : ((level.getDifficulty() == Difficulty.NORMAL) ? 50.0 : 0.0);
        if (super.random.nextDouble() * 100.0 < level.paperConfig().entities.behavior.zombieVillagerInfectionChance.or(fallbackChance) && entity instanceof Villager) {
            final Villager villager = (Villager)entity;
            if (this.convertVillagerToZombieVillager(level, villager)) {
                flag = false;
            }
        }
        return flag;
    }
    
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        return this.isBaby() ? Zombie.BABY_DIMENSIONS : super.getDefaultDimensions(pose);
    }
    
    @Override
    public boolean canHoldItem(final ItemStack stack) {
        return (!stack.is(ItemTags.EGGS) || !this.isBaby() || !this.isPassenger()) && super.canHoldItem(stack);
    }
    
    @Override
    public boolean wantsToPickUp(final ServerLevel level, final ItemStack stack) {
        return !stack.is(Items.GLOW_INK_SAC) && super.wantsToPickUp(level, stack);
    }
    
    @Override
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, SpawnGroupData spawnGroupData) {
        final RandomSource random = level.getRandom();
        spawnGroupData = super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
        final float specialMultiplier = difficulty.getSpecialMultiplier();
        if (spawnReason != EntitySpawnReason.CONVERSION) {
            this.setCanPickUpLoot(this.level().paperConfig().entities.behavior.mobsCanAlwaysPickUpLoot.zombies || random.nextFloat() < 0.55f * specialMultiplier);
        }
        if (spawnGroupData == null) {
            spawnGroupData = new ZombieGroupData(getSpawnAsBabyOdds(random), true);
        }
        if (spawnGroupData instanceof final ZombieGroupData zombieGroupData) {
            if (zombieGroupData.isBaby) {
                this.setBaby(true);
                if (zombieGroupData.canSpawnJockey) {
                    if (random.nextFloat() < 0.05) {
                        final List<Chicken> entitiesOfClass = level.getEntitiesOfClass(Chicken.class, this.getBoundingBox().inflate(5.0, 3.0, 5.0), EntitySelector.ENTITY_NOT_BEING_RIDDEN);
                        if (!entitiesOfClass.isEmpty()) {
                            final Chicken chicken = entitiesOfClass.get(0);
                            chicken.setChickenJockey(true);
                            this.startRiding(chicken, false, false);
                        }
                    }
                    else if (random.nextFloat() < 0.05) {
                        final Chicken chicken2 = EntityType.CHICKEN.create(this.level(), EntitySpawnReason.JOCKEY);
                        if (chicken2 != null) {
                            chicken2.snapTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), 0.0f);
                            chicken2.finalizeSpawn(level, difficulty, EntitySpawnReason.JOCKEY, null);
                            chicken2.setChickenJockey(true);
                            this.startRiding(chicken2, false, false);
                            level.addFreshEntity(chicken2, CreatureSpawnEvent.SpawnReason.MOUNT);
                        }
                    }
                }
            }
            this.setCanBreakDoors(random.nextFloat() < specialMultiplier * 0.1f);
            if (spawnReason != EntitySpawnReason.CONVERSION && !super.disableDefaultEquipmentPopulation) {
                this.populateDefaultEquipmentSlots(random, difficulty);
                this.populateDefaultEquipmentEnchantments(level, random, difficulty);
            }
        }
        if (this.getItemBySlot(EquipmentSlot.HEAD).isEmpty() && SpecialDates.isHalloween() && random.nextFloat() < 0.25f) {
            this.setItemSlot(EquipmentSlot.HEAD, new ItemStack((random.nextFloat() < 0.1f) ? Blocks.JACK_O_LANTERN : Blocks.CARVED_PUMPKIN));
            this.setDropChance(EquipmentSlot.HEAD, 0.0f);
        }
        this.handleAttributes(specialMultiplier);
        return spawnGroupData;
    }
    
    @VisibleForTesting
    public void setInWaterTime(final int inWaterTime) {
        this.inWaterTime = inWaterTime;
    }
    
    @VisibleForTesting
    public void setConversionTime(final int conversionTime) {
        this.conversionTime = conversionTime;
    }
    
    public static boolean getSpawnAsBabyOdds(final RandomSource random) {
        return random.nextFloat() < 0.05f;
    }
    
    protected void handleAttributes(final float difficulty) {
        this.randomizeReinforcementsChance();
        this.getAttribute(Attributes.KNOCKBACK_RESISTANCE).addOrReplacePermanentModifier(new AttributeModifier(Mob.RANDOM_SPAWN_BONUS_ID, super.random.nextDouble() * 0.05000000074505806, AttributeModifier.Operation.ADD_VALUE));
        final double d = super.random.nextDouble() * 1.5 * difficulty;
        if (d > 1.0) {
            this.getAttribute(Attributes.FOLLOW_RANGE).addOrReplacePermanentModifier(new AttributeModifier(Zombie.ZOMBIE_RANDOM_SPAWN_BONUS_ID, d, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
        if (super.random.nextFloat() < difficulty * 0.05f) {
            this.getAttribute(Attributes.SPAWN_REINFORCEMENTS_CHANCE).addOrReplacePermanentModifier(new AttributeModifier(Zombie.LEADER_ZOMBIE_BONUS_ID, super.random.nextDouble() * 0.25 + 0.5, AttributeModifier.Operation.ADD_VALUE));
            this.getAttribute(Attributes.MAX_HEALTH).addOrReplacePermanentModifier(new AttributeModifier(Zombie.LEADER_ZOMBIE_BONUS_ID, super.random.nextDouble() * 3.0 + 1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            this.setCanBreakDoors(true);
        }
    }
    
    protected void randomizeReinforcementsChance() {
        this.getAttribute(Attributes.SPAWN_REINFORCEMENTS_CHANCE).setBaseValue(super.random.nextDouble() * 0.10000000149011612);
    }
    
    static {
        SPEED_MODIFIER_BABY_ID = Identifier.withDefaultNamespace("baby");
        REINFORCEMENT_CALLER_CHARGE_ID = Identifier.withDefaultNamespace("reinforcement_caller_charge");
        ZOMBIE_REINFORCEMENT_CALLEE_CHARGE = new AttributeModifier(Identifier.withDefaultNamespace("reinforcement_callee_charge"), -0.05000000074505806, AttributeModifier.Operation.ADD_VALUE);
        LEADER_ZOMBIE_BONUS_ID = Identifier.withDefaultNamespace("leader_zombie_bonus");
        ZOMBIE_RANDOM_SPAWN_BONUS_ID = Identifier.withDefaultNamespace("zombie_random_spawn_bonus");
        DATA_BABY_ID = SynchedEntityData.defineId(Zombie.class, EntityDataSerializers.BOOLEAN);
        DATA_SPECIAL_TYPE_ID = SynchedEntityData.defineId(Zombie.class, EntityDataSerializers.INT);
        DATA_DROWNED_CONVERSION_ID = SynchedEntityData.defineId(Zombie.class, EntityDataSerializers.BOOLEAN);
        BABY_DIMENSIONS = EntityType.ZOMBIE.getDimensions().scale(0.5f).withEyeHeight(0.93f);
        DOOR_BREAKING_PREDICATE = (difficulty -> difficulty == Difficulty.HARD);
    }
    
    class ZombieAttackTurtleEggGoal extends RemoveBlockGoal
    {
        ZombieAttackTurtleEggGoal(final PathfinderMob mob, final double speedModifier, final int verticalSearchRange) {
            super(Blocks.TURTLE_EGG, mob, speedModifier, verticalSearchRange);
        }
        
        @Override
        public void playDestroyProgressSound(final LevelAccessor level, final BlockPos pos) {
            level.playSound(null, pos, SoundEvents.ZOMBIE_DESTROY_EGG, SoundSource.HOSTILE, 0.5f, 0.9f + Zombie.this.random.nextFloat() * 0.2f);
        }
        
        @Override
        public void playBreakSound(final Level level, final BlockPos pos) {
            level.playSound(null, pos, SoundEvents.TURTLE_EGG_BREAK, SoundSource.BLOCKS, 0.7f, 0.9f + level.random.nextFloat() * 0.2f);
        }
        
        @Override
        public double acceptedDistance() {
            return 1.14;
        }
        
        @Override
        protected boolean findNearestBlock() {
            final BlockPos blockPos = super.mob.blockPosition();
            final Level level = super.mob.level();
            final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
            for (final BlockPos offset : PositionUtil.ZOMBIE_MOVE_TO_BLOCK_GOAL_OFFSETS) {
                mutableBlockPos.set(blockPos.getX() + offset.getX(), blockPos.getY() + offset.getY(), blockPos.getZ() + offset.getZ());
                if (super.mob.isWithinHome(mutableBlockPos) && this.isValidTarget(level, mutableBlockPos)) {
                    super.blockPos = mutableBlockPos;
                    super.mob.movingTarget = ((mutableBlockPos == BlockPos.ZERO) ? null : mutableBlockPos.immutable());
                    return true;
                }
            }
            return false;
        }
    }
    
    public static class ZombieGroupData implements SpawnGroupData
    {
        public final boolean isBaby;
        public final boolean canSpawnJockey;
        
        public ZombieGroupData(final boolean isBaby, final boolean canSpawnJockey) {
            this.isBaby = isBaby;
            this.canSpawnJockey = canSpawnJockey;
        }
    }
}
