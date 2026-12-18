// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.panda;

import java.util.EnumSet;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.control.MoveControl;
import java.util.List;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import org.bukkit.event.entity.EntityTargetEvent;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.Vec3i;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.util.ByIdMap;
import java.util.function.IntFunction;
import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.EntityAttachments;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.damagesource.DamageSource;
import org.bukkit.event.entity.EntityRemoveEvent;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.entity.item.ItemEntity;
import java.util.Iterator;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.gamerules.GameRules;
import com.destroystokyo.paper.event.entity.EntityJumpEvent;
import net.minecraft.util.Mth;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.tags.ItemTags;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import java.util.function.Predicate;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import io.papermc.paper.entity.temptation.GlobalTemptationLookup;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.syncher.SynchedEntityData;
import org.bukkit.entity.Entity;
import io.papermc.paper.event.entity.EntityToggleSitEvent;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.animal.Animal;

public class Panda extends Animal
{
    public static final EntityDataAccessor<Integer> UNHAPPY_COUNTER;
    public static final EntityDataAccessor<Integer> SNEEZE_COUNTER;
    public static final EntityDataAccessor<Integer> EAT_COUNTER;
    public static final EntityDataAccessor<Byte> MAIN_GENE_ID;
    public static final EntityDataAccessor<Byte> HIDDEN_GENE_ID;
    public static final EntityDataAccessor<Byte> DATA_ID_FLAGS;
    static final TargetingConditions BREED_TARGETING;
    private static final EntityDimensions BABY_DIMENSIONS;
    private static final int FLAG_SNEEZE = 2;
    private static final int FLAG_ROLL = 4;
    private static final int FLAG_SIT = 8;
    private static final int FLAG_ON_BACK = 16;
    private static final int EAT_TICK_INTERVAL = 5;
    public static final int TOTAL_ROLL_STEPS = 32;
    private static final int TOTAL_UNHAPPY_TIME = 32;
    boolean gotBamboo;
    boolean didBite;
    public int rollCounter;
    private Vec3 rollDelta;
    private float sitAmount;
    private float sitAmountO;
    private float onBackAmount;
    private float onBackAmountO;
    private float rollAmount;
    private float rollAmountO;
    PandaLookAtPlayerGoal lookAtPlayerGoal;
    
    public Panda(final EntityType<? extends Panda> type, final Level level) {
        super(type, level);
        super.moveControl = new PandaMoveControl(this);
        if (!this.isBaby()) {
            this.setCanPickUpLoot(true);
        }
    }
    
    @Override
    protected boolean canDispenserEquipIntoSlot(final EquipmentSlot slot) {
        return slot == EquipmentSlot.MAINHAND && this.canPickUpLoot();
    }
    
    public int getUnhappyCounter() {
        return super.entityData.get(Panda.UNHAPPY_COUNTER);
    }
    
    public void setUnhappyCounter(final int unhappyCounter) {
        super.entityData.set(Panda.UNHAPPY_COUNTER, unhappyCounter);
    }
    
    public boolean isSneezing() {
        return this.getFlag(2);
    }
    
    public boolean isSitting() {
        return this.getFlag(8);
    }
    
    public void sit(final boolean sitting) {
        if (!new EntityToggleSitEvent(this.getBukkitEntity(), sitting).callEvent()) {
            return;
        }
        this.setFlag(8, sitting);
    }
    
    public boolean isOnBack() {
        return this.getFlag(16);
    }
    
    public void setOnBack(final boolean onBack) {
        this.setFlag(16, onBack);
    }
    
    public boolean isEating() {
        return super.entityData.get(Panda.EAT_COUNTER) > 0;
    }
    
    public void eat(final boolean eating) {
        super.entityData.set(Panda.EAT_COUNTER, eating ? 1 : 0);
    }
    
    public int getEatCounter() {
        return super.entityData.get(Panda.EAT_COUNTER);
    }
    
    public void setEatCounter(final int eatCounter) {
        super.entityData.set(Panda.EAT_COUNTER, eatCounter);
    }
    
    public void sneeze(final boolean sneezing) {
        this.setFlag(2, sneezing);
        if (!sneezing) {
            this.setSneezeCounter(0);
        }
    }
    
    public int getSneezeCounter() {
        return super.entityData.get(Panda.SNEEZE_COUNTER);
    }
    
    public void setSneezeCounter(final int sneezeCounter) {
        super.entityData.set(Panda.SNEEZE_COUNTER, sneezeCounter);
    }
    
    public Gene getMainGene() {
        return Gene.byId(super.entityData.get(Panda.MAIN_GENE_ID));
    }
    
    public void setMainGene(Gene pandaType) {
        if (pandaType.getId() > 6) {
            pandaType = Gene.getRandom(super.random);
        }
        super.entityData.set(Panda.MAIN_GENE_ID, (byte)pandaType.getId());
    }
    
    public Gene getHiddenGene() {
        return Gene.byId(super.entityData.get(Panda.HIDDEN_GENE_ID));
    }
    
    public void setHiddenGene(Gene pandaType) {
        if (pandaType.getId() > 6) {
            pandaType = Gene.getRandom(super.random);
        }
        super.entityData.set(Panda.HIDDEN_GENE_ID, (byte)pandaType.getId());
    }
    
    public boolean isRolling() {
        return this.getFlag(4);
    }
    
    public void roll(final boolean rolling) {
        this.setFlag(4, rolling);
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(Panda.UNHAPPY_COUNTER, 0);
        builder.define(Panda.SNEEZE_COUNTER, 0);
        builder.define(Panda.MAIN_GENE_ID, (Byte)0);
        builder.define(Panda.HIDDEN_GENE_ID, (Byte)0);
        builder.define(Panda.DATA_ID_FLAGS, (Byte)0);
        builder.define(Panda.EAT_COUNTER, 0);
    }
    
    private boolean getFlag(final int flag) {
        return (super.entityData.get(Panda.DATA_ID_FLAGS) & flag) != 0x0;
    }
    
    private void setFlag(final int flagId, final boolean value) {
        final byte b = super.entityData.get(Panda.DATA_ID_FLAGS);
        if (value) {
            super.entityData.set(Panda.DATA_ID_FLAGS, (byte)(b | flagId));
        }
        else {
            super.entityData.set(Panda.DATA_ID_FLAGS, (byte)(b & ~flagId));
        }
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("MainGene", Gene.CODEC, this.getMainGene());
        output.store("HiddenGene", Gene.CODEC, this.getHiddenGene());
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setMainGene(input.read("MainGene", Gene.CODEC).orElse(Gene.NORMAL));
        this.setHiddenGene(input.read("HiddenGene", Gene.CODEC).orElse(Gene.NORMAL));
    }
    
    @Override
    public AgeableMob getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        final Panda panda = EntityType.PANDA.create(level, EntitySpawnReason.BREEDING);
        if (panda != null) {
            if (partner instanceof final Panda panda2) {
                panda.setGeneFromParents(this, panda2);
            }
            panda.setAttributes();
        }
        return panda;
    }
    
    @Override
    protected void registerGoals() {
        super.goalSelector.addGoal(0, new FloatGoal(this));
        super.goalSelector.addGoal(2, new PandaPanicGoal(this, 2.0));
        super.goalSelector.addGoal(2, new PandaBreedGoal(this, 1.0));
        super.goalSelector.addGoal(3, new PandaAttackGoal(this, 1.2000000476837158, true));
        super.goalSelector.addGoal(4, new TemptGoal(this, 1.0, GlobalTemptationLookup.PANDA_FOOD, false));
        super.goalSelector.addGoal(6, new PandaAvoidGoal<Object>(this, Player.class, 8.0f, 2.0, 2.0));
        super.goalSelector.addGoal(6, new PandaAvoidGoal<Object>(this, Monster.class, 4.0f, 2.0, 2.0));
        super.goalSelector.addGoal(7, new PandaSitGoal());
        super.goalSelector.addGoal(8, new PandaLieOnBackGoal(this));
        super.goalSelector.addGoal(8, new PandaSneezeGoal(this));
        this.lookAtPlayerGoal = new PandaLookAtPlayerGoal(this, Player.class, 6.0f);
        super.goalSelector.addGoal(9, this.lookAtPlayerGoal);
        super.goalSelector.addGoal(10, new RandomLookAroundGoal(this));
        super.goalSelector.addGoal(12, new PandaRollGoal(this));
        super.goalSelector.addGoal(13, new FollowParentGoal(this, 1.25));
        super.goalSelector.addGoal(14, new WaterAvoidingRandomStrollGoal(this, 1.0));
        super.targetSelector.addGoal(1, new PandaHurtByTargetGoal(this, (Class<?>[])new Class[0]).setAlertOthers((Class<?>[])new Class[0]));
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes().add(Attributes.MOVEMENT_SPEED, 0.15000000596046448).add(Attributes.ATTACK_DAMAGE, 6.0);
    }
    
    public Gene getVariant() {
        return Gene.getVariantFromGenes(this.getMainGene(), this.getHiddenGene());
    }
    
    public boolean isLazy() {
        return this.getVariant() == Gene.LAZY;
    }
    
    public boolean isWorried() {
        return this.getVariant() == Gene.WORRIED;
    }
    
    public boolean isPlayful() {
        return this.getVariant() == Gene.PLAYFUL;
    }
    
    public boolean isBrown() {
        return this.getVariant() == Gene.BROWN;
    }
    
    public boolean isWeak() {
        return this.getVariant() == Gene.WEAK;
    }
    
    @Override
    public boolean isAggressive() {
        return this.getVariant() == Gene.AGGRESSIVE;
    }
    
    @Override
    public boolean canBeLeashed() {
        return false;
    }
    
    @Override
    public boolean doHurtTarget(final ServerLevel level, final Entity target) {
        if (!this.isAggressive()) {
            this.didBite = true;
        }
        return super.doHurtTarget(level, target);
    }
    
    public void playAttackSound() {
        this.playSound(SoundEvents.PANDA_BITE, 1.0f, 1.0f);
    }
    
    @Override
    public void tick() {
        super.tick();
        if (this.isWorried()) {
            if (this.level().isThundering() && !this.isInWater()) {
                this.sit(true);
                this.eat(false);
            }
            else if (!this.isEating()) {
                this.sit(false);
            }
        }
        final LivingEntity target = this.getTarget();
        if (target == null) {
            this.gotBamboo = false;
            this.didBite = false;
        }
        if (this.getUnhappyCounter() > 0) {
            if (target != null) {
                this.lookAt(target, 90.0f, 90.0f);
            }
            if (this.getUnhappyCounter() == 29 || this.getUnhappyCounter() == 14) {
                this.playSound(SoundEvents.PANDA_CANT_BREED, 1.0f, 1.0f);
            }
            this.setUnhappyCounter(this.getUnhappyCounter() - 1);
        }
        if (this.isSneezing()) {
            this.setSneezeCounter(this.getSneezeCounter() + 1);
            if (this.getSneezeCounter() > 20) {
                this.sneeze(false);
                this.afterSneeze();
            }
            else if (this.getSneezeCounter() == 1) {
                this.playSound(SoundEvents.PANDA_PRE_SNEEZE, 1.0f, 1.0f);
            }
        }
        if (this.isRolling()) {
            this.handleRoll();
        }
        else {
            this.rollCounter = 0;
        }
        if (this.isSitting()) {
            this.setXRot(0.0f);
        }
        this.updateSitAmount();
        this.handleEating();
        this.updateOnBackAnimation();
        this.updateRollAmount();
    }
    
    public boolean isScared() {
        return this.isWorried() && this.level().isThundering();
    }
    
    private void handleEating() {
        if (!this.isEating() && this.isSitting() && !this.isScared() && !this.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty() && super.random.nextInt(80) == 1) {
            this.eat(true);
        }
        else if (this.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty() || !this.isSitting()) {
            this.eat(false);
        }
        if (this.isEating()) {
            this.addEatingParticles();
            if (!this.level().isClientSide() && this.getEatCounter() > 80 && super.random.nextInt(20) == 1) {
                if (this.getEatCounter() > 100 && this.getItemBySlot(EquipmentSlot.MAINHAND).is(ItemTags.PANDA_EATS_FROM_GROUND)) {
                    if (!this.level().isClientSide()) {
                        this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
                        this.gameEvent(GameEvent.EAT);
                    }
                    this.sit(false);
                }
                this.eat(false);
                return;
            }
            this.setEatCounter(this.getEatCounter() + 1);
        }
    }
    
    private void addEatingParticles() {
        if (this.getEatCounter() % 5 == 0) {
            this.playSound(SoundEvents.PANDA_EAT, 0.5f + 0.5f * super.random.nextInt(2), (super.random.nextFloat() - super.random.nextFloat()) * 0.2f + 1.0f);
            for (int i = 0; i < 6; ++i) {
                Vec3 vec3 = new Vec3((super.random.nextFloat() - 0.5) * 0.1, super.random.nextFloat() * 0.1 + 0.1, (super.random.nextFloat() - 0.5) * 0.1);
                vec3 = vec3.xRot(-this.getXRot() * 0.017453292f);
                vec3 = vec3.yRot(-this.getYRot() * 0.017453292f);
                final double d = -super.random.nextFloat() * 0.6 - 0.3;
                Vec3 vec4 = new Vec3((super.random.nextFloat() - 0.5) * 0.8, d, 1.0 + (super.random.nextFloat() - 0.5) * 0.4);
                vec4 = vec4.yRot(-super.yBodyRot * 0.017453292f);
                vec4 = vec4.add(this.getX(), this.getEyeY() + 1.0, this.getZ());
                this.level().addParticle(new ItemParticleOption(ParticleTypes.ITEM, this.getItemBySlot(EquipmentSlot.MAINHAND)), vec4.x, vec4.y, vec4.z, vec3.x, vec3.y + 0.05, vec3.z);
            }
        }
    }
    
    private void updateSitAmount() {
        this.sitAmountO = this.sitAmount;
        if (this.isSitting()) {
            this.sitAmount = Math.min(1.0f, this.sitAmount + 0.15f);
        }
        else {
            this.sitAmount = Math.max(0.0f, this.sitAmount - 0.19f);
        }
    }
    
    private void updateOnBackAnimation() {
        this.onBackAmountO = this.onBackAmount;
        if (this.isOnBack()) {
            this.onBackAmount = Math.min(1.0f, this.onBackAmount + 0.15f);
        }
        else {
            this.onBackAmount = Math.max(0.0f, this.onBackAmount - 0.19f);
        }
    }
    
    private void updateRollAmount() {
        this.rollAmountO = this.rollAmount;
        if (this.isRolling()) {
            this.rollAmount = Math.min(1.0f, this.rollAmount + 0.15f);
        }
        else {
            this.rollAmount = Math.max(0.0f, this.rollAmount - 0.19f);
        }
    }
    
    public float getSitAmount(final float partialTick) {
        return Mth.lerp(partialTick, this.sitAmountO, this.sitAmount);
    }
    
    public float getLieOnBackAmount(final float partialTick) {
        return Mth.lerp(partialTick, this.onBackAmountO, this.onBackAmount);
    }
    
    public float getRollAmount(final float partialTick) {
        return Mth.lerp(partialTick, this.rollAmountO, this.rollAmount);
    }
    
    private void handleRoll() {
        ++this.rollCounter;
        if (this.rollCounter > 32) {
            this.roll(false);
        }
        else if (!this.level().isClientSide()) {
            final Vec3 deltaMovement = this.getDeltaMovement();
            if (this.rollCounter == 1) {
                final float f = this.getYRot() * 0.017453292f;
                final float f2 = this.isBaby() ? 0.1f : 0.2f;
                this.rollDelta = new Vec3(deltaMovement.x + -Mth.sin(f) * f2, 0.0, deltaMovement.z + Mth.cos(f) * f2);
                this.setDeltaMovement(this.rollDelta.add(0.0, 0.27, 0.0));
            }
            else if (this.rollCounter != 7.0f && this.rollCounter != 15.0f && this.rollCounter != 23.0f) {
                this.setDeltaMovement(this.rollDelta.x, deltaMovement.y, this.rollDelta.z);
            }
            else {
                this.setDeltaMovement(0.0, this.onGround() ? 0.27 : deltaMovement.y, 0.0);
            }
        }
    }
    
    private void afterSneeze() {
        final Vec3 deltaMovement = this.getDeltaMovement();
        final Level level = this.level();
        level.addParticle(ParticleTypes.SNEEZE, this.getX() - (this.getBbWidth() + 1.0f) * 0.5 * Mth.sin(super.yBodyRot * 0.017453292f), this.getEyeY() - 0.10000000149011612, this.getZ() + (this.getBbWidth() + 1.0f) * 0.5 * Mth.cos(super.yBodyRot * 0.017453292f), deltaMovement.x, 0.0, deltaMovement.z);
        this.playSound(SoundEvents.PANDA_SNEEZE, 1.0f, 1.0f);
        for (final Panda panda : level.getEntitiesOfClass(Panda.class, this.getBoundingBox().inflate(10.0))) {
            if (!panda.isBaby() && panda.onGround() && !panda.isInWater() && panda.canPerformAction()) {
                if (new EntityJumpEvent(this.getBukkitLivingEntity()).callEvent()) {
                    panda.jumpFromGround();
                }
                else {
                    this.setJumping(false);
                }
            }
        }
        final Level level2 = this.level();
        if (level2 instanceof final ServerLevel serverLevel) {
            if (serverLevel.getGameRules().get(GameRules.MOB_DROPS)) {
                super.forceDrops = true;
                this.dropFromGiftLootTable(serverLevel, BuiltInLootTables.PANDA_SNEEZE, this::spawnAtLocation);
                super.forceDrops = false;
            }
        }
    }
    
    @Override
    protected void pickUpItem(final ServerLevel level, final ItemEntity entity) {
        if (!CraftEventFactory.callEntityPickupItemEvent(this, entity, 0, !this.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty() || !canPickUpAndEat(entity)).isCancelled()) {
            this.onItemPickup(entity);
            final ItemStack item = entity.getItem();
            this.setItemSlot(EquipmentSlot.MAINHAND, item);
            this.setGuaranteedDrop(EquipmentSlot.MAINHAND);
            this.take(entity, item.getCount());
            entity.discard(EntityRemoveEvent.Cause.PICKUP);
        }
    }
    
    @Override
    public boolean hurtServer(final ServerLevel level, final DamageSource damageSource, final float amount) {
        this.sit(false);
        return super.hurtServer(level, damageSource, amount);
    }
    
    @Override
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, SpawnGroupData spawnGroupData) {
        final RandomSource random = level.getRandom();
        this.setMainGene(Gene.getRandom(random));
        this.setHiddenGene(Gene.getRandom(random));
        this.setAttributes();
        if (spawnGroupData == null) {
            spawnGroupData = new AgeableMobGroupData(0.2f);
        }
        return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
    }
    
    public void setGeneFromParents(final Panda father, final Panda mother) {
        if (mother == null) {
            if (super.random.nextBoolean()) {
                this.setMainGene(father.getOneOfGenesRandomly());
                this.setHiddenGene(Gene.getRandom(super.random));
            }
            else {
                this.setMainGene(Gene.getRandom(super.random));
                this.setHiddenGene(father.getOneOfGenesRandomly());
            }
        }
        else if (super.random.nextBoolean()) {
            this.setMainGene(father.getOneOfGenesRandomly());
            this.setHiddenGene(mother.getOneOfGenesRandomly());
        }
        else {
            this.setMainGene(mother.getOneOfGenesRandomly());
            this.setHiddenGene(father.getOneOfGenesRandomly());
        }
        if (super.random.nextInt(32) == 0) {
            this.setMainGene(Gene.getRandom(super.random));
        }
        if (super.random.nextInt(32) == 0) {
            this.setHiddenGene(Gene.getRandom(super.random));
        }
    }
    
    private Gene getOneOfGenesRandomly() {
        return super.random.nextBoolean() ? this.getMainGene() : this.getHiddenGene();
    }
    
    public void setAttributes() {
        if (this.isWeak()) {
            this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(10.0);
        }
        if (this.isLazy()) {
            this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.07000000029802322);
        }
    }
    
    void tryToSit() {
        if (!this.isInWater()) {
            this.setZza(0.0f);
            this.getNavigation().stop();
            this.sit(true);
        }
    }
    
    @Override
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        final ItemStack itemInHand = player.getItemInHand(hand);
        if (this.isScared()) {
            return InteractionResult.PASS;
        }
        if (this.isOnBack()) {
            this.setOnBack(false);
            return InteractionResult.SUCCESS;
        }
        if (this.isFood(itemInHand)) {
            if (this.getTarget() != null) {
                this.gotBamboo = true;
            }
            if (this.isBaby()) {
                this.usePlayerItem(player, hand, itemInHand);
                this.ageUp((int)(-this.getAge() / 20 * 0.1f), true);
            }
            else {
                if (this.level().isClientSide() || this.getAge() != 0 || !this.canFallInLove()) {
                    final Level level = this.level();
                    if (level instanceof final ServerLevel serverLevel) {
                        if (!this.isSitting() && !this.isInWater()) {
                            this.tryToSit();
                            this.eat(true);
                            final ItemStack itemBySlot = this.getItemBySlot(EquipmentSlot.MAINHAND);
                            if (!itemBySlot.isEmpty() && !player.hasInfiniteMaterials()) {
                                super.forceDrops = true;
                                this.spawnAtLocation(serverLevel, itemBySlot);
                                super.forceDrops = false;
                            }
                            this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(itemInHand.getItem(), 1));
                            this.usePlayerItem(player, hand, itemInHand);
                            return InteractionResult.SUCCESS_SERVER;
                        }
                    }
                    return InteractionResult.PASS;
                }
                final ItemStack breedCopy = itemInHand.copy();
                this.usePlayerItem(player, hand, itemInHand);
                this.setInLove(player, breedCopy);
            }
            return InteractionResult.SUCCESS_SERVER;
        }
        return InteractionResult.PASS;
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        if (this.isAggressive()) {
            return SoundEvents.PANDA_AGGRESSIVE_AMBIENT;
        }
        return this.isWorried() ? SoundEvents.PANDA_WORRIED_AMBIENT : SoundEvents.PANDA_AMBIENT;
    }
    
    @Override
    protected void playStepSound(final BlockPos pos, final BlockState block) {
        this.playSound(SoundEvents.PANDA_STEP, 0.15f, 1.0f);
    }
    
    @Override
    public boolean isFood(final ItemStack stack) {
        return stack.is(ItemTags.PANDA_FOOD);
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.PANDA_DEATH;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.PANDA_HURT;
    }
    
    public boolean canPerformAction() {
        return !this.isOnBack() && !this.isScared() && !this.isEating() && !this.isRolling() && !this.isSitting();
    }
    
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        return this.isBaby() ? Panda.BABY_DIMENSIONS : super.getDefaultDimensions(pose);
    }
    
    private static boolean canPickUpAndEat(final ItemEntity itemEntity) {
        return itemEntity.getItem().is(ItemTags.PANDA_EATS_FROM_GROUND) && itemEntity.isAlive() && !itemEntity.hasPickUpDelay();
    }
    
    static {
        UNHAPPY_COUNTER = SynchedEntityData.defineId(Panda.class, EntityDataSerializers.INT);
        SNEEZE_COUNTER = SynchedEntityData.defineId(Panda.class, EntityDataSerializers.INT);
        EAT_COUNTER = SynchedEntityData.defineId(Panda.class, EntityDataSerializers.INT);
        MAIN_GENE_ID = SynchedEntityData.defineId(Panda.class, EntityDataSerializers.BYTE);
        HIDDEN_GENE_ID = SynchedEntityData.defineId(Panda.class, EntityDataSerializers.BYTE);
        DATA_ID_FLAGS = SynchedEntityData.defineId(Panda.class, EntityDataSerializers.BYTE);
        BREED_TARGETING = TargetingConditions.forNonCombat().range(8.0);
        BABY_DIMENSIONS = EntityType.PANDA.getDimensions().scale(0.5f).withAttachments(EntityAttachments.builder().attach(EntityAttachment.PASSENGER, 0.0f, 0.40625f, 0.0f));
    }
    
    public enum Gene implements StringRepresentable
    {
        NORMAL(0, "normal", false), 
        LAZY(1, "lazy", false), 
        WORRIED(2, "worried", false), 
        PLAYFUL(3, "playful", false), 
        BROWN(4, "brown", true), 
        WEAK(5, "weak", true), 
        AGGRESSIVE(6, "aggressive", false);
        
        public static final Codec<Gene> CODEC;
        private static final IntFunction<Gene> BY_ID;
        private static final int MAX_GENE = 6;
        private final int id;
        private final String name;
        private final boolean isRecessive;
        
        private Gene(final int id, final String name, final boolean isRecessive) {
            this.id = id;
            this.name = name;
            this.isRecessive = isRecessive;
        }
        
        public int getId() {
            return this.id;
        }
        
        @Override
        public String getSerializedName() {
            return this.name;
        }
        
        public boolean isRecessive() {
            return this.isRecessive;
        }
        
        static Gene getVariantFromGenes(final Gene mainGene, final Gene hiddenGene) {
            if (mainGene.isRecessive()) {
                return (mainGene == hiddenGene) ? mainGene : Gene.NORMAL;
            }
            return mainGene;
        }
        
        public static Gene byId(final int id) {
            return Gene.BY_ID.apply(id);
        }
        
        public static Gene getRandom(final RandomSource random) {
            final int randomInt = random.nextInt(16);
            if (randomInt == 0) {
                return Gene.LAZY;
            }
            if (randomInt == 1) {
                return Gene.WORRIED;
            }
            if (randomInt == 2) {
                return Gene.PLAYFUL;
            }
            if (randomInt == 4) {
                return Gene.AGGRESSIVE;
            }
            if (randomInt < 9) {
                return Gene.WEAK;
            }
            return (randomInt < 11) ? Gene.BROWN : Gene.NORMAL;
        }
        
        static {
            CODEC = StringRepresentable.fromEnum(Gene::values);
            BY_ID = ByIdMap.continuous(Gene::getId, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
        }
    }
    
    static class PandaAttackGoal extends MeleeAttackGoal
    {
        private final Panda panda;
        
        public PandaAttackGoal(final Panda panda, final double speedModifier, final boolean followingTargetEvenIfNotSeen) {
            super(panda, speedModifier, followingTargetEvenIfNotSeen);
            this.panda = panda;
        }
        
        @Override
        public boolean canUse() {
            return this.panda.canPerformAction() && super.canUse();
        }
    }
    
    static class PandaAvoidGoal<T extends LivingEntity> extends AvoidEntityGoal<T>
    {
        private final Panda panda;
        
        public PandaAvoidGoal(final Panda panda, final Class<T> avoidClass, final float maxDist, final double walkSpeedModifier, final double sprintSpeedModifier) {
            super(panda, avoidClass, maxDist, walkSpeedModifier, sprintSpeedModifier, EntitySelector.NO_SPECTATORS);
            this.panda = panda;
        }
        
        @Override
        public boolean canUse() {
            return this.panda.isWorried() && this.panda.canPerformAction() && super.canUse();
        }
    }
    
    static class PandaBreedGoal extends BreedGoal
    {
        private final Panda panda;
        private int unhappyCooldown;
        
        public PandaBreedGoal(final Panda panda, final double speedModifier) {
            super(panda, speedModifier);
            this.panda = panda;
        }
        
        @Override
        public boolean canUse() {
            if (!super.canUse() || this.panda.getUnhappyCounter() != 0) {
                return false;
            }
            if (!this.canFindBamboo()) {
                if (this.unhappyCooldown <= this.panda.tickCount) {
                    this.panda.setUnhappyCounter(32);
                    this.unhappyCooldown = this.panda.tickCount + 600;
                    if (this.panda.isEffectiveAi()) {
                        final Player nearestPlayer = super.level.getNearestPlayer(Panda.BREED_TARGETING, this.panda);
                        this.panda.lookAtPlayerGoal.setTarget(nearestPlayer);
                    }
                }
                return false;
            }
            return true;
        }
        
        private boolean canFindBamboo() {
            final BlockPos blockPos = this.panda.blockPosition();
            final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
            for (int i = 0; i < 3; ++i) {
                for (int i2 = 0; i2 < 8; ++i2) {
                    for (int i3 = 0; i3 <= i2; i3 = ((i3 > 0) ? (-i3) : (1 - i3))) {
                        for (int i4 = (i3 < i2 && i3 > -i2) ? i2 : 0; i4 <= i2; i4 = ((i4 > 0) ? (-i4) : (1 - i4))) {
                            mutableBlockPos.setWithOffset(blockPos, i3, i, i4);
                            if (super.level.getBlockState(mutableBlockPos).is(Blocks.BAMBOO)) {
                                return true;
                            }
                        }
                    }
                }
            }
            return false;
        }
    }
    
    static class PandaHurtByTargetGoal extends HurtByTargetGoal
    {
        private final Panda panda;
        
        public PandaHurtByTargetGoal(final Panda panda, final Class<?>... toIgnoreDamage) {
            super(panda, toIgnoreDamage);
            this.panda = panda;
        }
        
        @Override
        public boolean canContinueToUse() {
            if (!this.panda.gotBamboo && !this.panda.didBite) {
                return super.canContinueToUse();
            }
            this.panda.setTarget(null);
            return false;
        }
        
        @Override
        protected void alertOther(final Mob mob, final LivingEntity target) {
            if (mob instanceof Panda && mob.isAggressive()) {
                mob.setTarget(target, EntityTargetEvent.TargetReason.TARGET_ATTACKED_ENTITY);
            }
        }
    }
    
    static class PandaLieOnBackGoal extends Goal
    {
        private final Panda panda;
        private int cooldown;
        
        public PandaLieOnBackGoal(final Panda panda) {
            this.panda = panda;
        }
        
        @Override
        public boolean canUse() {
            return this.cooldown < this.panda.tickCount && this.panda.isLazy() && this.panda.canPerformAction() && this.panda.random.nextInt(Goal.reducedTickDelay(400)) == 1;
        }
        
        @Override
        public boolean canContinueToUse() {
            return !this.panda.isInWater() && (this.panda.isLazy() || this.panda.random.nextInt(Goal.reducedTickDelay(600)) != 1) && this.panda.random.nextInt(Goal.reducedTickDelay(2000)) != 1;
        }
        
        @Override
        public void start() {
            this.panda.setOnBack(true);
            this.cooldown = 0;
        }
        
        @Override
        public void stop() {
            this.panda.setOnBack(false);
            this.cooldown = this.panda.tickCount + 200;
        }
    }
    
    static class PandaLookAtPlayerGoal extends LookAtPlayerGoal
    {
        private final Panda panda;
        
        public PandaLookAtPlayerGoal(final Panda panda, final Class<? extends LivingEntity> lookAtType, final float lookDistance) {
            super(panda, lookAtType, lookDistance);
            this.panda = panda;
        }
        
        public void setTarget(final LivingEntity lookAt) {
            super.lookAt = lookAt;
        }
        
        @Override
        public boolean canContinueToUse() {
            return super.lookAt != null && super.canContinueToUse();
        }
        
        @Override
        public boolean canUse() {
            if (super.mob.getRandom().nextFloat() >= super.probability) {
                return false;
            }
            if (super.lookAt == null) {
                final ServerLevel serverLevel = Goal.getServerLevel(super.mob);
                if (super.lookAtType == Player.class) {
                    super.lookAt = serverLevel.getNearestPlayer(super.lookAtContext, super.mob, super.mob.getX(), super.mob.getEyeY(), super.mob.getZ());
                }
                else {
                    super.lookAt = serverLevel.getNearestEntity((List<? extends Entity>)super.mob.level().getEntitiesOfClass((Class<? extends LivingEntity>)super.lookAtType, super.mob.getBoundingBox().inflate(super.lookDistance, 3.0, super.lookDistance), entity -> true), super.lookAtContext, (LivingEntity)super.mob, super.mob.getX(), super.mob.getEyeY(), super.mob.getZ());
                }
            }
            return this.panda.canPerformAction() && super.lookAt != null;
        }
        
        @Override
        public void tick() {
            if (super.lookAt != null) {
                super.tick();
            }
        }
    }
    
    static class PandaMoveControl extends MoveControl
    {
        private final Panda panda;
        
        public PandaMoveControl(final Panda mob) {
            super(mob);
            this.panda = mob;
        }
        
        @Override
        public void tick() {
            if (this.panda.canPerformAction()) {
                super.tick();
            }
        }
    }
    
    static class PandaPanicGoal extends PanicGoal
    {
        private final Panda panda;
        
        public PandaPanicGoal(final Panda panda, final double speedModifier) {
            super(panda, speedModifier, DamageTypeTags.PANIC_ENVIRONMENTAL_CAUSES);
            this.panda = panda;
        }
        
        @Override
        public boolean canContinueToUse() {
            if (this.panda.isSitting()) {
                this.panda.getNavigation().stop();
                return false;
            }
            return super.canContinueToUse();
        }
    }
    
    static class PandaRollGoal extends Goal
    {
        private final Panda panda;
        
        public PandaRollGoal(final Panda panda) {
            this.panda = panda;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
        }
        
        @Override
        public boolean canUse() {
            if ((!this.panda.isBaby() && !this.panda.isPlayful()) || !this.panda.onGround()) {
                return false;
            }
            if (!this.panda.canPerformAction()) {
                return false;
            }
            final float f = this.panda.getYRot() * 0.017453292f;
            final float f2 = -Mth.sin(f);
            final float cos = Mth.cos(f);
            final int i = (Math.abs(f2) > 0.5) ? Mth.sign(f2) : 0;
            final int i2 = (Math.abs(cos) > 0.5) ? Mth.sign(cos) : 0;
            return this.panda.level().getBlockState(this.panda.blockPosition().offset(i, -1, i2)).isAir() || (this.panda.isPlayful() && this.panda.random.nextInt(Goal.reducedTickDelay(60)) == 1) || this.panda.random.nextInt(Goal.reducedTickDelay(500)) == 1;
        }
        
        @Override
        public boolean canContinueToUse() {
            return false;
        }
        
        @Override
        public void start() {
            this.panda.roll(true);
        }
        
        @Override
        public boolean isInterruptable() {
            return false;
        }
    }
    
    class PandaSitGoal extends Goal
    {
        private int cooldown;
        
        public PandaSitGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE));
        }
        
        @Override
        public boolean canUse() {
            return this.cooldown <= Panda.this.tickCount && !Panda.this.isBaby() && !Panda.this.isInWater() && Panda.this.canPerformAction() && Panda.this.getUnhappyCounter() <= 0 && (!Panda.this.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty() || !Panda.this.level().getEntitiesOfClass(ItemEntity.class, Panda.this.getBoundingBox().inflate(6.0, 6.0, 6.0), (Predicate<? super ItemEntity>)Panda::canPickUpAndEat).isEmpty());
        }
        
        @Override
        public boolean canContinueToUse() {
            return !Panda.this.isInWater() && (Panda.this.isLazy() || Panda.this.random.nextInt(Goal.reducedTickDelay(600)) != 1) && Panda.this.random.nextInt(Goal.reducedTickDelay(2000)) != 1;
        }
        
        @Override
        public void tick() {
            if (!Panda.this.isSitting() && !Panda.this.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty()) {
                Panda.this.tryToSit();
            }
        }
        
        @Override
        public void start() {
            if (Panda.this.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty()) {
                final List<ItemEntity> entitiesOfClass = Panda.this.level().getEntitiesOfClass(ItemEntity.class, Panda.this.getBoundingBox().inflate(8.0, 8.0, 8.0), (Predicate<? super ItemEntity>)Panda::canPickUpAndEat);
                if (!entitiesOfClass.isEmpty()) {
                    Panda.this.getNavigation().moveTo(entitiesOfClass.getFirst(), 1.2000000476837158);
                }
            }
            else {
                Panda.this.tryToSit();
            }
            this.cooldown = 0;
        }
        
        @Override
        public void stop() {
            final ItemStack itemBySlot = Panda.this.getItemBySlot(EquipmentSlot.MAINHAND);
            if (!itemBySlot.isEmpty()) {
                Panda.this.forceDrops = true;
                Panda.this.spawnAtLocation(Goal.getServerLevel(Panda.this.level()), itemBySlot);
                Panda.this.forceDrops = false;
                Panda.this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
                final int i = Panda.this.isLazy() ? (Panda.this.random.nextInt(50) + 10) : (Panda.this.random.nextInt(150) + 10);
                this.cooldown = Panda.this.tickCount + i * 20;
            }
            Panda.this.sit(false);
        }
    }
    
    static class PandaSneezeGoal extends Goal
    {
        private final Panda panda;
        
        public PandaSneezeGoal(final Panda panda) {
            this.panda = panda;
        }
        
        @Override
        public boolean canUse() {
            return this.panda.isBaby() && this.panda.canPerformAction() && ((this.panda.isWeak() && this.panda.random.nextInt(Goal.reducedTickDelay(500)) == 1) || this.panda.random.nextInt(Goal.reducedTickDelay(6000)) == 1);
        }
        
        @Override
        public boolean canContinueToUse() {
            return false;
        }
        
        @Override
        public void start() {
            this.panda.sneeze(true);
        }
    }
}
