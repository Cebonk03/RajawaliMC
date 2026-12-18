// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.monster;

import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.util.RandomSource;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.util.Mth;
import net.minecraft.world.level.gamerules.GameRules;
import java.util.EnumSet;
import net.minecraft.util.TimeUtil;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.projectile.throwableitemprojectile.AbstractThrownPotion;
import java.util.Iterator;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.providers.VanillaEnchantmentProviders;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.tags.FluidTags;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import com.destroystokyo.paper.event.entity.EndermanAttackPlayerEvent;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import org.bukkit.event.entity.EntityTargetEvent;
import org.bukkit.entity.Enderman;
import org.bukkit.craftbukkit.entity.CraftEnderman;
import com.destroystokyo.paper.event.entity.EndermanEscapeEvent;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.LevelReader;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.target.ResetUniversalAngerTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.state.BlockState;
import java.util.Optional;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.NeutralMob;

public class EnderMan extends Monster implements NeutralMob
{
    private static final Identifier SPEED_MODIFIER_ATTACKING_ID;
    private static final AttributeModifier SPEED_MODIFIER_ATTACKING;
    private static final int DELAY_BETWEEN_CREEPY_STARE_SOUND = 400;
    private static final int MIN_DEAGGRESSION_TIME = 600;
    public static final EntityDataAccessor<Optional<BlockState>> DATA_CARRY_STATE;
    public static final EntityDataAccessor<Boolean> DATA_CREEPY;
    public static final EntityDataAccessor<Boolean> DATA_STARED_AT;
    private int lastStareSound;
    private int targetChangeTime;
    private static final UniformInt PERSISTENT_ANGER_TIME;
    private long persistentAngerEndTime;
    private EntityReference<LivingEntity> persistentAngerTarget;
    
    public EnderMan(final EntityType<? extends EnderMan> type, final Level level) {
        super(type, level);
        this.lastStareSound = Integer.MIN_VALUE;
        this.setPathfindingMalus(PathType.WATER, -1.0f);
    }
    
    @Override
    protected void registerGoals() {
        super.goalSelector.addGoal(0, new FloatGoal(this));
        super.goalSelector.addGoal(1, new EndermanFreezeWhenLookedAt(this));
        super.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, false));
        super.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 1.0, 0.0f));
        super.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0f));
        super.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        super.goalSelector.addGoal(10, new EndermanLeaveBlockGoal(this));
        super.goalSelector.addGoal(11, new EndermanTakeBlockGoal(this));
        super.targetSelector.addGoal(1, new EndermanLookForPlayerGoal(this, this::isAngryAt));
        super.targetSelector.addGoal(2, new HurtByTargetGoal(this, (Class<?>[])new Class[0]));
        super.targetSelector.addGoal(3, new NearestAttackableTargetGoal<Object>(this, Endermite.class, true, false));
        super.targetSelector.addGoal(4, new ResetUniversalAngerTargetGoal<Object>(this, false));
    }
    
    @Override
    public float getWalkTargetValue(final BlockPos pos, final LevelReader level) {
        return 0.0f;
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 40.0).add(Attributes.MOVEMENT_SPEED, 0.30000001192092896).add(Attributes.ATTACK_DAMAGE, 7.0).add(Attributes.FOLLOW_RANGE, 64.0).add(Attributes.STEP_HEIGHT, 1.0);
    }
    
    private boolean tryEscape(final EndermanEscapeEvent.Reason reason) {
        return new EndermanEscapeEvent((Enderman)this.getBukkitEntity(), reason).callEvent();
    }
    
    @Override
    public boolean setTarget(LivingEntity target, final EntityTargetEvent.TargetReason reason) {
        if (!super.setTarget(target, reason)) {
            return false;
        }
        target = this.getTarget();
        final AttributeInstance attribute = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (target == null) {
            this.targetChangeTime = 0;
            super.entityData.set(EnderMan.DATA_CREEPY, false);
            super.entityData.set(EnderMan.DATA_STARED_AT, false);
            attribute.removeModifier(EnderMan.SPEED_MODIFIER_ATTACKING_ID);
        }
        else {
            this.targetChangeTime = super.tickCount;
            super.entityData.set(EnderMan.DATA_CREEPY, true);
            if (!attribute.hasModifier(EnderMan.SPEED_MODIFIER_ATTACKING_ID)) {
                attribute.addTransientModifier(EnderMan.SPEED_MODIFIER_ATTACKING);
            }
        }
        return true;
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(EnderMan.DATA_CARRY_STATE, Optional.empty());
        builder.define(EnderMan.DATA_CREEPY, false);
        builder.define(EnderMan.DATA_STARED_AT, false);
    }
    
    @Override
    public void startPersistentAngerTimer() {
        this.setTimeToRemainAngry(EnderMan.PERSISTENT_ANGER_TIME.sample(super.random));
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
    public EntityReference<LivingEntity> getPersistentAngerTarget() {
        return this.persistentAngerTarget;
    }
    
    public void playStareSound() {
        if (super.tickCount >= this.lastStareSound + 400) {
            this.lastStareSound = super.tickCount;
            if (!this.isSilent()) {
                this.level().playLocalSound(this.getX(), this.getEyeY(), this.getZ(), SoundEvents.ENDERMAN_STARE, this.getSoundSource(), 2.5f, 1.0f, false);
            }
        }
    }
    
    @Override
    public void onSyncedDataUpdated(final EntityDataAccessor<?> key) {
        if (EnderMan.DATA_CREEPY.equals(key) && this.hasBeenStaredAt() && this.level().isClientSide()) {
            this.playStareSound();
        }
        super.onSyncedDataUpdated(key);
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        final BlockState carriedBlock = this.getCarriedBlock();
        if (carriedBlock != null) {
            output.store("carriedBlockState", BlockState.CODEC, carriedBlock);
        }
        this.addPersistentAngerSaveData(output);
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setCarriedBlock(input.read("carriedBlockState", BlockState.CODEC).filter(blockState -> !blockState.isAir()).orElse(null));
        this.readPersistentAngerSaveData(this.level(), input);
    }
    
    boolean isBeingStaredBy(final Player player) {
        final boolean shouldAttack = this.isBeingStaredBy0(player);
        final EndermanAttackPlayerEvent event = new EndermanAttackPlayerEvent((Enderman)this.getBukkitEntity(), (org.bukkit.entity.Player)player.getBukkitEntity());
        event.setCancelled(!shouldAttack);
        return event.callEvent();
    }
    
    boolean isBeingStaredBy0(final Player player) {
        return !player.getItemBySlot(EquipmentSlot.HEAD).is(ItemTags.GAZE_DISGUISE_EQUIPMENT) && this.isLookingAtMe(player, 0.025, true, false, this.getEyeY());
    }
    
    @Override
    public void aiStep() {
        if (this.level().isClientSide()) {
            for (int i = 0; i < 2; ++i) {
                this.level().addParticle(ParticleTypes.PORTAL, this.getRandomX(0.5), this.getRandomY() - 0.25, this.getRandomZ(0.5), (super.random.nextDouble() - 0.5) * 2.0, -super.random.nextDouble(), (super.random.nextDouble() - 0.5) * 2.0);
            }
        }
        super.jumping = false;
        if (!this.level().isClientSide()) {
            this.updatePersistentAnger((ServerLevel)this.level(), true);
        }
        super.aiStep();
    }
    
    @Override
    public boolean isSensitiveToWater() {
        return true;
    }
    
    @Override
    protected void customServerAiStep(final ServerLevel level) {
        if (level.isBrightOutside() && super.tickCount >= this.targetChangeTime + 600) {
            final float lightLevelDependentMagicValue = this.getLightLevelDependentMagicValue();
            if (lightLevelDependentMagicValue > 0.5f && level.canSeeSky(this.blockPosition()) && super.random.nextFloat() * 30.0f < (lightLevelDependentMagicValue - 0.4f) * 2.0f && this.tryEscape(EndermanEscapeEvent.Reason.RUNAWAY)) {
                this.setTarget(null);
                this.teleport();
            }
        }
        super.customServerAiStep(level);
    }
    
    public boolean teleport() {
        if (!this.level().isClientSide() && this.isAlive()) {
            final double d = this.getX() + (super.random.nextDouble() - 0.5) * 64.0;
            final double d2 = this.getY() + (super.random.nextInt(64) - 32);
            final double d3 = this.getZ() + (super.random.nextDouble() - 0.5) * 64.0;
            return this.teleport(d, d2, d3);
        }
        return false;
    }
    
    public boolean teleportTowards(final Entity target) {
        Vec3 vec3 = new Vec3(this.getX() - target.getX(), this.getY(0.5) - target.getEyeY(), this.getZ() - target.getZ());
        vec3 = vec3.normalize();
        final double d = 16.0;
        final double d2 = this.getX() + (super.random.nextDouble() - 0.5) * 8.0 - vec3.x * 16.0;
        final double d3 = this.getY() + (super.random.nextInt(16) - 8) - vec3.y * 16.0;
        final double d4 = this.getZ() + (super.random.nextDouble() - 0.5) * 8.0 - vec3.z * 16.0;
        return this.teleport(d2, d3, d4);
    }
    
    private boolean teleport(final double x, final double y, final double z) {
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos(x, y, z);
        final LevelChunk chunk = this.level().getChunkIfLoaded(mutableBlockPos);
        if (chunk == null) {
            return false;
        }
        while (mutableBlockPos.getY() > this.level().getMinY() && !chunk.getBlockState(mutableBlockPos).blocksMotion()) {
            mutableBlockPos.move(Direction.DOWN);
        }
        final BlockState blockState = chunk.getBlockState(mutableBlockPos);
        final boolean flag = blockState.blocksMotion();
        final boolean isWater = blockState.getFluidState().is(FluidTags.WATER);
        if (flag && !isWater) {
            final Vec3 vec3 = this.position();
            final boolean flag2 = this.randomTeleport(x, y, z, true);
            if (flag2) {
                this.level().gameEvent(GameEvent.TELEPORT, vec3, GameEvent.Context.of(this));
                if (!this.isSilent()) {
                    this.level().playSound(null, super.xo, super.yo, super.zo, SoundEvents.ENDERMAN_TELEPORT, this.getSoundSource(), 1.0f, 1.0f);
                    this.playSound(SoundEvents.ENDERMAN_TELEPORT, 1.0f, 1.0f);
                }
            }
            return flag2;
        }
        return false;
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return this.isCreepy() ? SoundEvents.ENDERMAN_SCREAM : SoundEvents.ENDERMAN_AMBIENT;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.ENDERMAN_HURT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.ENDERMAN_DEATH;
    }
    
    @Override
    protected void dropCustomDeathLoot(final ServerLevel level, final DamageSource damageSource, final boolean recentlyHit) {
        super.dropCustomDeathLoot(level, damageSource, recentlyHit);
        final BlockState carriedBlock = this.getCarriedBlock();
        if (carriedBlock != null) {
            final ItemStack itemStack = new ItemStack(Items.DIAMOND_AXE);
            EnchantmentHelper.enchantItemFromProvider(itemStack, level.registryAccess(), VanillaEnchantmentProviders.ENDERMAN_LOOT_DROP, level.getCurrentDifficultyAt(this.blockPosition()), this.getRandom());
            final LootParams.Builder builder = new LootParams.Builder((ServerLevel)this.level()).withParameter(LootContextParams.ORIGIN, this.position()).withParameter(LootContextParams.TOOL, itemStack).withOptionalParameter(LootContextParams.THIS_ENTITY, this);
            for (final ItemStack itemStack2 : carriedBlock.getDrops(builder)) {
                this.spawnAtLocation(level, itemStack2);
            }
        }
    }
    
    public void setCarriedBlock(final BlockState state) {
        super.entityData.set(EnderMan.DATA_CARRY_STATE, Optional.ofNullable(state));
    }
    
    public BlockState getCarriedBlock() {
        return super.entityData.get(EnderMan.DATA_CARRY_STATE).orElse(null);
    }
    
    @Override
    public boolean hurtServer(final ServerLevel level, final DamageSource damageSource, final float amount) {
        if (this.isInvulnerableTo(level, damageSource)) {
            return false;
        }
        final Entity directEntity = damageSource.getDirectEntity();
        AbstractThrownPotion abstractThrownPotion3;
        if (directEntity instanceof final AbstractThrownPotion abstractThrownPotion4) {
            final AbstractThrownPotion abstractThrownPotion = abstractThrownPotion3 = abstractThrownPotion4;
        }
        else {
            abstractThrownPotion3 = null;
        }
        final AbstractThrownPotion abstractThrownPotion2 = abstractThrownPotion3;
        if (!damageSource.is(DamageTypeTags.IS_PROJECTILE) && abstractThrownPotion2 == null) {
            final boolean flag = super.hurtServer(level, damageSource, amount);
            if (!(damageSource.getEntity() instanceof LivingEntity) && super.random.nextInt(10) != 0 && this.tryEscape(damageSource.is(DamageTypeTags.IS_DROWNING) ? EndermanEscapeEvent.Reason.DROWN : EndermanEscapeEvent.Reason.CRITICAL_HIT)) {
                this.teleport();
            }
            return flag;
        }
        final boolean flag = abstractThrownPotion2 != null && this.hurtWithCleanWater(level, damageSource, abstractThrownPotion2, amount);
        if (this.tryEscape(EndermanEscapeEvent.Reason.INDIRECT)) {
            for (int i = 0; i < 64; ++i) {
                if (this.teleport()) {
                    return true;
                }
            }
        }
        return flag;
    }
    
    private boolean hurtWithCleanWater(final ServerLevel level, final DamageSource damageSource, final AbstractThrownPotion potion, final float damageAmount) {
        final ItemStack item = potion.getItem();
        final PotionContents potionContents = item.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
        return potionContents.is(Potions.WATER) && super.hurtServer(level, damageSource, damageAmount);
    }
    
    public boolean isCreepy() {
        return super.entityData.get(EnderMan.DATA_CREEPY);
    }
    
    public boolean hasBeenStaredAt() {
        return super.entityData.get(EnderMan.DATA_STARED_AT);
    }
    
    public void setBeingStaredAt() {
        super.entityData.set(EnderMan.DATA_STARED_AT, true);
    }
    
    public void setCreepy(final boolean creepy) {
        super.entityData.set(EnderMan.DATA_CREEPY, creepy);
    }
    
    public void setHasBeenStaredAt(final boolean hasBeenStaredAt) {
        super.entityData.set(EnderMan.DATA_STARED_AT, hasBeenStaredAt);
    }
    
    @Override
    public boolean requiresCustomPersistence() {
        return super.requiresCustomPersistence() || this.getCarriedBlock() != null;
    }
    
    static {
        SPEED_MODIFIER_ATTACKING_ID = Identifier.withDefaultNamespace("attacking");
        SPEED_MODIFIER_ATTACKING = new AttributeModifier(EnderMan.SPEED_MODIFIER_ATTACKING_ID, 0.15000000596046448, AttributeModifier.Operation.ADD_VALUE);
        DATA_CARRY_STATE = SynchedEntityData.defineId(EnderMan.class, EntityDataSerializers.OPTIONAL_BLOCK_STATE);
        DATA_CREEPY = SynchedEntityData.defineId(EnderMan.class, EntityDataSerializers.BOOLEAN);
        DATA_STARED_AT = SynchedEntityData.defineId(EnderMan.class, EntityDataSerializers.BOOLEAN);
        PERSISTENT_ANGER_TIME = TimeUtil.rangeOfSeconds(20, 39);
    }
    
    static class EndermanFreezeWhenLookedAt extends Goal
    {
        private final EnderMan enderman;
        private LivingEntity target;
        
        public EndermanFreezeWhenLookedAt(final EnderMan enderman) {
            this.enderman = enderman;
            this.setFlags(EnumSet.of(Flag.JUMP, Flag.MOVE));
        }
        
        @Override
        public boolean canUse() {
            this.target = this.enderman.getTarget();
            final LivingEntity target = this.target;
            if (target instanceof final Player player) {
                final double d = this.target.distanceToSqr(this.enderman);
                return d <= 256.0 && this.enderman.isBeingStaredBy(player);
            }
            return false;
        }
        
        @Override
        public void start() {
            this.enderman.getNavigation().stop();
        }
        
        @Override
        public void tick() {
            this.enderman.getLookControl().setLookAt(this.target.getX(), this.target.getEyeY(), this.target.getZ());
        }
    }
    
    static class EndermanLeaveBlockGoal extends Goal
    {
        private final EnderMan enderman;
        
        public EndermanLeaveBlockGoal(final EnderMan enderman) {
            this.enderman = enderman;
        }
        
        @Override
        public boolean canUse() {
            return this.enderman.getCarriedBlock() != null && Goal.getServerLevel(this.enderman).getGameRules().get(GameRules.MOB_GRIEFING) && this.enderman.getRandom().nextInt(Goal.reducedTickDelay(2000)) == 0;
        }
        
        @Override
        public void tick() {
            final RandomSource random = this.enderman.getRandom();
            final Level level = this.enderman.level();
            final int floor = Mth.floor(this.enderman.getX() - 1.0 + random.nextDouble() * 2.0);
            final int floor2 = Mth.floor(this.enderman.getY() + random.nextDouble() * 2.0);
            final int floor3 = Mth.floor(this.enderman.getZ() - 1.0 + random.nextDouble() * 2.0);
            final BlockPos blockPos = new BlockPos(floor, floor2, floor3);
            final BlockState blockState = level.getBlockStateIfLoaded(blockPos);
            if (blockState == null) {
                return;
            }
            final BlockPos blockPos2 = blockPos.below();
            final BlockState blockState2 = level.getBlockState(blockPos2);
            BlockState carriedBlock = this.enderman.getCarriedBlock();
            if (carriedBlock != null) {
                carriedBlock = Block.updateFromNeighbourShapes(carriedBlock, this.enderman.level(), blockPos);
                if (this.canPlaceBlock(level, blockPos, carriedBlock, blockState, blockState2, blockPos2) && CraftEventFactory.callEntityChangeBlockEvent(this.enderman, blockPos, carriedBlock)) {
                    level.setBlock(blockPos, carriedBlock, 3);
                    level.gameEvent(GameEvent.BLOCK_PLACE, blockPos, GameEvent.Context.of(this.enderman, carriedBlock));
                    this.enderman.setCarriedBlock(null);
                }
            }
        }
        
        private boolean canPlaceBlock(final Level level, final BlockPos destinationPos, final BlockState carriedState, final BlockState destinationState, final BlockState belowDestinationState, final BlockPos belowDestinationPos) {
            return destinationState.isAir() && !belowDestinationState.isAir() && !belowDestinationState.is(Blocks.BEDROCK) && belowDestinationState.isCollisionShapeFullBlock(level, belowDestinationPos) && carriedState.canSurvive(level, destinationPos) && level.getEntities(this.enderman, AABB.unitCubeFromLowerCorner(Vec3.atLowerCornerOf(destinationPos))).isEmpty();
        }
    }
    
    static class EndermanLookForPlayerGoal extends NearestAttackableTargetGoal<Player>
    {
        private final EnderMan enderman;
        private Player pendingTarget;
        private int aggroTime;
        private int teleportTime;
        private final TargetingConditions startAggroTargetConditions;
        private final TargetingConditions continueAggroTargetConditions;
        private final TargetingConditions.Selector isAngerInducing;
        
        public EndermanLookForPlayerGoal(final EnderMan enderman, final TargetingConditions.Selector selector) {
            super(enderman, Player.class, 10, false, false, selector);
            this.continueAggroTargetConditions = TargetingConditions.forCombat().ignoreLineOfSight();
            this.enderman = enderman;
            this.isAngerInducing = ((entity, level) -> (enderman.isBeingStaredBy((Player)entity) || enderman.isAngryAt(entity, level)) && !enderman.hasIndirectPassenger(entity));
            this.startAggroTargetConditions = TargetingConditions.forCombat().range(this.getFollowDistance()).selector(this.isAngerInducing);
        }
        
        @Override
        public boolean canUse() {
            this.pendingTarget = Goal.getServerLevel(this.enderman).getNearestPlayer(this.startAggroTargetConditions.range(this.getFollowDistance()), this.enderman);
            return this.pendingTarget != null;
        }
        
        @Override
        public void start() {
            this.aggroTime = this.adjustedTickDelay(5);
            this.teleportTime = 0;
            this.enderman.setBeingStaredAt();
        }
        
        @Override
        public void stop() {
            this.pendingTarget = null;
            super.stop();
        }
        
        @Override
        public boolean canContinueToUse() {
            if (this.pendingTarget == null) {
                if (super.target != null) {
                    if (this.enderman.hasIndirectPassenger(super.target)) {
                        return false;
                    }
                    if (this.continueAggroTargetConditions.test(Goal.getServerLevel(this.enderman), this.enderman, super.target)) {
                        return true;
                    }
                }
                return super.canContinueToUse();
            }
            if (!this.isAngerInducing.test(this.pendingTarget, Goal.getServerLevel(this.enderman))) {
                return false;
            }
            this.enderman.lookAt(this.pendingTarget, 10.0f, 10.0f);
            return true;
        }
        
        @Override
        public void tick() {
            if (this.enderman.getTarget() == null) {
                super.setTarget(null);
            }
            if (this.pendingTarget != null) {
                if (--this.aggroTime <= 0) {
                    super.target = this.pendingTarget;
                    this.pendingTarget = null;
                    super.start();
                }
            }
            else {
                if (super.target != null && !this.enderman.isPassenger()) {
                    if (this.enderman.isBeingStaredBy((Player)super.target)) {
                        if (super.target.distanceToSqr(this.enderman) < 16.0 && this.enderman.tryEscape(EndermanEscapeEvent.Reason.STARE)) {
                            this.enderman.teleport();
                        }
                        this.teleportTime = 0;
                    }
                    else if (super.target.distanceToSqr(this.enderman) > 256.0 && this.teleportTime++ >= this.adjustedTickDelay(30) && this.enderman.teleportTowards(super.target)) {
                        this.teleportTime = 0;
                    }
                }
                super.tick();
            }
        }
    }
    
    static class EndermanTakeBlockGoal extends Goal
    {
        private final EnderMan enderman;
        
        public EndermanTakeBlockGoal(final EnderMan enderman) {
            this.enderman = enderman;
        }
        
        @Override
        public boolean canUse() {
            return this.enderman.getCarriedBlock() == null && Goal.getServerLevel(this.enderman).getGameRules().get(GameRules.MOB_GRIEFING) && this.enderman.getRandom().nextInt(Goal.reducedTickDelay(20)) == 0;
        }
        
        @Override
        public void tick() {
            final RandomSource random = this.enderman.getRandom();
            final Level level = this.enderman.level();
            final int floor = Mth.floor(this.enderman.getX() - 2.0 + random.nextDouble() * 4.0);
            final int floor2 = Mth.floor(this.enderman.getY() + random.nextDouble() * 3.0);
            final int floor3 = Mth.floor(this.enderman.getZ() - 2.0 + random.nextDouble() * 4.0);
            final BlockPos blockPos = new BlockPos(floor, floor2, floor3);
            final BlockState blockState = level.getBlockStateIfLoaded(blockPos);
            if (blockState == null) {
                return;
            }
            final Vec3 vec3 = new Vec3(this.enderman.getBlockX() + 0.5, floor2 + 0.5, this.enderman.getBlockZ() + 0.5);
            final Vec3 vec4 = new Vec3(floor + 0.5, floor2 + 0.5, floor3 + 0.5);
            final BlockHitResult blockHitResult = level.clip(new ClipContext(vec3, vec4, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, this.enderman));
            final boolean flag = blockHitResult.getBlockPos().equals(blockPos);
            if (blockState.is(BlockTags.ENDERMAN_HOLDABLE) && flag && CraftEventFactory.callEntityChangeBlockEvent(this.enderman, blockPos, blockState.getFluidState().createLegacyBlock())) {
                level.removeBlock(blockPos, false);
                level.gameEvent(GameEvent.BLOCK_DESTROY, blockPos, GameEvent.Context.of(this.enderman, blockState));
                this.enderman.setCarriedBlock(blockState.getBlock().defaultBlockState());
            }
        }
    }
}
