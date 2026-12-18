// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.rabbit;

import net.minecraft.world.level.block.state.StateHolder;
import com.mojang.serialization.codecs.PrimitiveCodec;
import net.minecraft.network.codec.ByteBufCodecs;
import java.util.function.Function;
import java.util.Objects;
import net.minecraft.util.ByIdMap;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import java.util.function.IntFunction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.CarrotBlock;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.entity.ai.control.JumpControl;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.Holder;
import net.minecraft.tags.BiomeTags;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.util.Mth;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import java.util.function.Predicate;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import io.papermc.paper.entity.temptation.GlobalTemptationLookup;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.ClimbOnTopOfPowderSnowGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.resources.Identifier;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.animal.Animal;

public class Rabbit extends Animal
{
    public static final double STROLL_SPEED_MOD = 0.6;
    public static final double BREED_SPEED_MOD = 0.8;
    public static final double FOLLOW_SPEED_MOD = 1.0;
    public static final double FLEE_SPEED_MOD = 2.2;
    public static final double ATTACK_SPEED_MOD = 1.4;
    public static final EntityDataAccessor<Integer> DATA_TYPE_ID;
    private static final int DEFAULT_MORE_CARROT_TICKS = 0;
    private static final Identifier KILLER_BUNNY;
    private static final int DEFAULT_ATTACK_POWER = 3;
    private static final int EVIL_ATTACK_POWER_INCREMENT = 5;
    private static final Identifier EVIL_ATTACK_POWER_MODIFIER;
    private static final int EVIL_ARMOR_VALUE = 8;
    private static final int MORE_CARROTS_DELAY = 40;
    private int jumpTicks;
    private int jumpDuration;
    private boolean wasOnGround;
    private int jumpDelayTicks;
    public int moreCarrotTicks;
    
    public Rabbit(final EntityType<? extends Rabbit> type, final Level level) {
        super(type, level);
        this.moreCarrotTicks = 0;
        super.jumpControl = new RabbitJumpControl(this);
        super.moveControl = new RabbitMoveControl(this);
    }
    
    public void registerGoals() {
        super.goalSelector.addGoal(1, new FloatGoal(this));
        super.goalSelector.addGoal(1, new ClimbOnTopOfPowderSnowGoal(this, this.level()));
        super.goalSelector.addGoal(1, new RabbitPanicGoal(this, 2.2));
        super.goalSelector.addGoal(2, new BreedGoal(this, 0.8));
        super.goalSelector.addGoal(3, new TemptGoal(this, 1.0, GlobalTemptationLookup.RABBIT_FOOD, false));
        super.goalSelector.addGoal(4, new RabbitAvoidEntityGoal<Object>(this, Player.class, 8.0f, 2.2, 2.2));
        super.goalSelector.addGoal(4, new RabbitAvoidEntityGoal<Object>(this, Wolf.class, 10.0f, 2.2, 2.2));
        super.goalSelector.addGoal(4, new RabbitAvoidEntityGoal<Object>(this, Monster.class, 4.0f, 2.2, 2.2));
        super.goalSelector.addGoal(5, new RaidGardenGoal(this));
        super.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.6));
        super.goalSelector.addGoal(11, new LookAtPlayerGoal(this, Player.class, 10.0f));
    }
    
    @Override
    protected float getJumpPower() {
        float f = 0.3f;
        if (super.moveControl.getSpeedModifier() <= 0.6) {
            f = 0.2f;
        }
        final Path path = super.navigation.getPath();
        if (path != null && !path.isDone()) {
            final Vec3 nextEntityPos = path.getNextEntityPos(this);
            if (nextEntityPos.y > this.getY() + 0.5) {
                f = 0.5f;
            }
        }
        if (super.horizontalCollision || (super.jumping && super.moveControl.getWantedY() > this.getY() + 0.5)) {
            f = 0.5f;
        }
        return super.getJumpPower(f / 0.42f);
    }
    
    @Override
    public void jumpFromGround() {
        super.jumpFromGround();
        final double speedModifier = super.moveControl.getSpeedModifier();
        if (speedModifier > 0.0) {
            final double d = this.getDeltaMovement().horizontalDistanceSqr();
            if (d < 0.01) {
                this.moveRelative(0.1f, new Vec3(0.0, 0.0, 1.0));
            }
        }
        if (!this.level().isClientSide()) {
            this.level().broadcastEntityEvent(this, (byte)1);
        }
    }
    
    public float getJumpCompletion(final float partialTick) {
        return (this.jumpDuration == 0) ? 0.0f : ((this.jumpTicks + partialTick) / this.jumpDuration);
    }
    
    public void setSpeedModifier(final double speedModifier) {
        this.getNavigation().setSpeedModifier(speedModifier);
        super.moveControl.setWantedPosition(super.moveControl.getWantedX(), super.moveControl.getWantedY(), super.moveControl.getWantedZ(), speedModifier);
    }
    
    @Override
    public void setJumping(final boolean jumping) {
        super.setJumping(jumping);
        if (jumping) {
            this.playSound(this.getJumpSound(), this.getSoundVolume(), ((super.random.nextFloat() - super.random.nextFloat()) * 0.2f + 1.0f) * 0.8f);
        }
    }
    
    public void startJumping() {
        this.setJumping(true);
        this.jumpDuration = 10;
        this.jumpTicks = 0;
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(Rabbit.DATA_TYPE_ID, Variant.DEFAULT.id);
    }
    
    public void customServerAiStep(final ServerLevel level) {
        if (this.jumpDelayTicks > 0) {
            --this.jumpDelayTicks;
        }
        if (this.moreCarrotTicks > 0) {
            this.moreCarrotTicks -= super.random.nextInt(3);
            if (this.moreCarrotTicks < 0) {
                this.moreCarrotTicks = 0;
            }
        }
        if (this.onGround()) {
            if (!this.wasOnGround) {
                this.setJumping(false);
                this.checkLandingDelay();
            }
            if (this.getVariant() == Variant.EVIL && this.jumpDelayTicks == 0) {
                final LivingEntity target = this.getTarget();
                if (target != null && this.distanceToSqr(target) < 16.0) {
                    this.facePoint(target.getX(), target.getZ());
                    super.moveControl.setWantedPosition(target.getX(), target.getY(), target.getZ(), super.moveControl.getSpeedModifier());
                    this.startJumping();
                    this.wasOnGround = true;
                }
            }
            final RabbitJumpControl rabbitJumpControl = (RabbitJumpControl)super.jumpControl;
            if (!rabbitJumpControl.wantJump()) {
                if (super.moveControl.hasWanted() && this.jumpDelayTicks == 0) {
                    final Path path = super.navigation.getPath();
                    Vec3 vec3 = new Vec3(super.moveControl.getWantedX(), super.moveControl.getWantedY(), super.moveControl.getWantedZ());
                    if (path != null && !path.isDone()) {
                        vec3 = path.getNextEntityPos(this);
                    }
                    this.facePoint(vec3.x, vec3.z);
                    this.startJumping();
                }
            }
            else if (!rabbitJumpControl.canJump()) {
                this.enableJumpControl();
            }
        }
        this.wasOnGround = this.onGround();
    }
    
    @Override
    public boolean canSpawnSprintParticle() {
        return false;
    }
    
    private void facePoint(final double x, final double z) {
        this.setYRot((float)(Mth.atan2(z - this.getZ(), x - this.getX()) * 180.0 / 3.1415927410125732) - 90.0f);
    }
    
    private void enableJumpControl() {
        ((RabbitJumpControl)super.jumpControl).setCanJump(true);
    }
    
    private void disableJumpControl() {
        ((RabbitJumpControl)super.jumpControl).setCanJump(false);
    }
    
    private void setLandingDelay() {
        if (super.moveControl.getSpeedModifier() < 2.2) {
            this.jumpDelayTicks = 10;
        }
        else {
            this.jumpDelayTicks = 1;
        }
    }
    
    private void checkLandingDelay() {
        this.setLandingDelay();
        this.disableJumpControl();
    }
    
    @Override
    public void aiStep() {
        super.aiStep();
        if (this.jumpTicks != this.jumpDuration) {
            ++this.jumpTicks;
        }
        else if (this.jumpDuration != 0) {
            this.jumpTicks = 0;
            this.jumpDuration = 0;
            this.setJumping(false);
        }
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 3.0).add(Attributes.MOVEMENT_SPEED, 0.30000001192092896).add(Attributes.ATTACK_DAMAGE, 3.0);
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("RabbitType", Variant.LEGACY_CODEC, this.getVariant());
        output.putInt("MoreCarrotTicks", this.moreCarrotTicks);
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setVariant(input.read("RabbitType", Variant.LEGACY_CODEC).orElse(Variant.DEFAULT));
        this.moreCarrotTicks = input.getIntOr("MoreCarrotTicks", 0);
    }
    
    protected SoundEvent getJumpSound() {
        return SoundEvents.RABBIT_JUMP;
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return SoundEvents.RABBIT_AMBIENT;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.RABBIT_HURT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.RABBIT_DEATH;
    }
    
    public void playAttackSound() {
        if (this.getVariant() == Variant.EVIL) {
            this.playSound(SoundEvents.RABBIT_ATTACK, 1.0f, (super.random.nextFloat() - super.random.nextFloat()) * 0.2f + 1.0f);
        }
    }
    
    @Override
    public SoundSource getSoundSource() {
        return (this.getVariant() == Variant.EVIL) ? SoundSource.HOSTILE : SoundSource.NEUTRAL;
    }
    
    @Override
    public Rabbit getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        final Rabbit rabbit = EntityType.RABBIT.create(level, EntitySpawnReason.BREEDING);
        if (rabbit != null) {
            Variant randomRabbitVariant = getRandomRabbitVariant(level, this.blockPosition());
            Label_0083: {
                if (super.random.nextInt(20) != 0) {
                    if (partner instanceof final Rabbit rabbit2) {
                        if (super.random.nextBoolean()) {
                            randomRabbitVariant = rabbit2.getVariant();
                            break Label_0083;
                        }
                    }
                    randomRabbitVariant = this.getVariant();
                }
            }
            rabbit.setVariant(randomRabbitVariant);
        }
        return rabbit;
    }
    
    @Override
    public boolean isFood(final ItemStack stack) {
        return stack.is(ItemTags.RABBIT_FOOD);
    }
    
    public Variant getVariant() {
        return Variant.byId(super.entityData.get(Rabbit.DATA_TYPE_ID));
    }
    
    public void setVariant(final Variant variant) {
        if (variant == Variant.EVIL) {
            this.getAttribute(Attributes.ARMOR).setBaseValue(8.0);
            super.goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.4, true));
            super.targetSelector.addGoal(1, new HurtByTargetGoal(this, (Class<?>[])new Class[0]).setAlertOthers((Class<?>[])new Class[0]));
            super.targetSelector.addGoal(2, new NearestAttackableTargetGoal<Object>(this, Player.class, true));
            super.targetSelector.addGoal(2, new NearestAttackableTargetGoal<Object>(this, Wolf.class, true));
            this.getAttribute(Attributes.ATTACK_DAMAGE).addOrUpdateTransientModifier(new AttributeModifier(Rabbit.EVIL_ATTACK_POWER_MODIFIER, 5.0, AttributeModifier.Operation.ADD_VALUE));
            if (!this.hasCustomName()) {
                this.setCustomName(Component.translatable(Util.makeDescriptionId("entity", Rabbit.KILLER_BUNNY)));
            }
        }
        else {
            this.getAttribute(Attributes.ATTACK_DAMAGE).removeModifier(Rabbit.EVIL_ATTACK_POWER_MODIFIER);
        }
        super.entityData.set(Rabbit.DATA_TYPE_ID, variant.id);
    }
    
    @Override
    public <T> T get(final DataComponentType<? extends T> component) {
        return (component == DataComponents.RABBIT_VARIANT) ? Entity.castComponentValue((DataComponentType<T>)component, this.getVariant()) : super.get(component);
    }
    
    @Override
    protected void applyImplicitComponents(final DataComponentGetter componentGetter) {
        this.applyImplicitComponentIfPresent(componentGetter, DataComponents.RABBIT_VARIANT);
        super.applyImplicitComponents(componentGetter);
    }
    
    @Override
    protected <T> boolean applyImplicitComponent(final DataComponentType<T> component, final T value) {
        if (component == DataComponents.RABBIT_VARIANT) {
            this.setVariant(Entity.castComponentValue(DataComponents.RABBIT_VARIANT, value));
            return true;
        }
        return super.applyImplicitComponent(component, value);
    }
    
    @Override
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, SpawnGroupData spawnGroupData) {
        Variant randomRabbitVariant = getRandomRabbitVariant(level, this.blockPosition());
        if (spawnGroupData instanceof final RabbitGroupData rabbitGroupData) {
            randomRabbitVariant = rabbitGroupData.variant;
        }
        else {
            spawnGroupData = new RabbitGroupData(randomRabbitVariant);
        }
        this.setVariant(randomRabbitVariant);
        return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
    }
    
    private static Variant getRandomRabbitVariant(final LevelAccessor level, final BlockPos pos) {
        final Holder<Biome> biome = level.getBiome(pos);
        final int randomInt = level.getRandom().nextInt(100);
        if (biome.is(BiomeTags.SPAWNS_WHITE_RABBITS)) {
            return (randomInt < 80) ? Variant.WHITE : Variant.WHITE_SPLOTCHED;
        }
        if (biome.is(BiomeTags.SPAWNS_GOLD_RABBITS)) {
            return Variant.GOLD;
        }
        return (randomInt < 50) ? Variant.BROWN : ((randomInt < 90) ? Variant.SALT : Variant.BLACK);
    }
    
    public static boolean checkRabbitSpawnRules(final EntityType<Rabbit> entityType, final LevelAccessor level, final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
        return level.getBlockState(pos.below()).is(BlockTags.RABBITS_SPAWNABLE_ON) && Animal.isBrightEnoughToSpawn(level, pos);
    }
    
    boolean wantsMoreFood() {
        return this.moreCarrotTicks <= 0;
    }
    
    @Override
    public void handleEntityEvent(final byte id) {
        if (id == 1) {
            this.spawnSprintParticle();
            this.jumpDuration = 10;
            this.jumpTicks = 0;
        }
        else {
            super.handleEntityEvent(id);
        }
    }
    
    @Override
    public Vec3 getLeashOffset() {
        return new Vec3(0.0, 0.6f * this.getEyeHeight(), this.getBbWidth() * 0.4f);
    }
    
    static {
        DATA_TYPE_ID = SynchedEntityData.defineId(Rabbit.class, EntityDataSerializers.INT);
        KILLER_BUNNY = Identifier.withDefaultNamespace("killer_bunny");
        EVIL_ATTACK_POWER_MODIFIER = Identifier.withDefaultNamespace("evil");
    }
    
    static class RabbitAvoidEntityGoal<T extends LivingEntity> extends AvoidEntityGoal<T>
    {
        private final Rabbit rabbit;
        
        public RabbitAvoidEntityGoal(final Rabbit rabbit, final Class<T> avoidClass, final float maxDist, final double walkSpeedModifier, final double sprintSpeedModifier) {
            super(rabbit, avoidClass, maxDist, walkSpeedModifier, sprintSpeedModifier);
            this.rabbit = rabbit;
        }
        
        @Override
        public boolean canUse() {
            return this.rabbit.getVariant() != Variant.EVIL && super.canUse();
        }
    }
    
    public static class RabbitGroupData extends AgeableMobGroupData
    {
        public final Variant variant;
        
        public RabbitGroupData(final Variant variant) {
            super(1.0f);
            this.variant = variant;
        }
    }
    
    public static class RabbitJumpControl extends JumpControl
    {
        private final Rabbit rabbit;
        private boolean canJump;
        
        public RabbitJumpControl(final Rabbit mob) {
            super(mob);
            this.rabbit = mob;
        }
        
        public boolean wantJump() {
            return super.jump;
        }
        
        public boolean canJump() {
            return this.canJump;
        }
        
        public void setCanJump(final boolean canJump) {
            this.canJump = canJump;
        }
        
        @Override
        public void tick() {
            if (super.jump) {
                this.rabbit.startJumping();
                super.jump = false;
            }
        }
    }
    
    static class RabbitMoveControl extends MoveControl
    {
        private final Rabbit rabbit;
        private double nextJumpSpeed;
        
        public RabbitMoveControl(final Rabbit mob) {
            super(mob);
            this.rabbit = mob;
        }
        
        @Override
        public void tick() {
            if (UniverseConfig.enableAsynchronousPathfinding) {
                final Path path = this.rabbit.getNavigation().getPath();
                if (path != null && !path.isProcessed()) {
                    return;
                }
            }
            if (this.rabbit.onGround() && !this.rabbit.jumping && !((RabbitJumpControl)this.rabbit.jumpControl).wantJump()) {
                this.rabbit.setSpeedModifier(0.0);
            }
            else if (this.hasWanted() || super.operation == Operation.JUMPING) {
                this.rabbit.setSpeedModifier(this.nextJumpSpeed);
            }
            super.tick();
        }
        
        @Override
        public void setWantedPosition(final double x, final double y, final double z, double speedModifier) {
            if (this.rabbit.isInWater()) {
                speedModifier = 1.5;
            }
            super.setWantedPosition(x, y, z, speedModifier);
            if (speedModifier > 0.0) {
                this.nextJumpSpeed = speedModifier;
            }
        }
    }
    
    static class RabbitPanicGoal extends PanicGoal
    {
        private final Rabbit rabbit;
        
        public RabbitPanicGoal(final Rabbit rabbit, final double speedModifier) {
            super(rabbit, speedModifier);
            this.rabbit = rabbit;
        }
        
        @Override
        public void tick() {
            super.tick();
            this.rabbit.setSpeedModifier(super.speedModifier);
        }
    }
    
    static class RaidGardenGoal extends MoveToBlockGoal
    {
        private final Rabbit rabbit;
        private boolean wantsToRaid;
        private boolean canRaid;
        
        public RaidGardenGoal(final Rabbit rabbit) {
            super(rabbit, 0.699999988079071, 16);
            this.rabbit = rabbit;
        }
        
        @Override
        public boolean canUse() {
            if (super.nextStartTick <= 0) {
                if (!Goal.getServerLevel(this.rabbit).getGameRules().get(GameRules.MOB_GRIEFING)) {
                    return false;
                }
                this.canRaid = false;
                this.wantsToRaid = this.rabbit.wantsMoreFood();
            }
            return super.canUse();
        }
        
        @Override
        public boolean canContinueToUse() {
            return this.canRaid && super.canContinueToUse();
        }
        
        @Override
        public void tick() {
            super.tick();
            this.rabbit.getLookControl().setLookAt(super.blockPos.getX() + 0.5, super.blockPos.getY() + 1, super.blockPos.getZ() + 0.5, 10.0f, (float)this.rabbit.getMaxHeadXRot());
            if (this.isReachedTarget()) {
                final Level level = this.rabbit.level();
                final BlockPos blockPos = super.blockPos.above();
                final BlockState blockState = level.getBlockState(blockPos);
                final Block block = blockState.getBlock();
                if (this.canRaid && block instanceof CarrotBlock) {
                    final int ageValue = blockState.getValue((Property<Integer>)CropBlock.AGE);
                    if (ageValue == 0) {
                        if (!CraftEventFactory.callEntityChangeBlockEvent(this.rabbit, blockPos, blockState.getFluidState().createLegacyBlock())) {
                            return;
                        }
                        level.setBlock(blockPos, Blocks.AIR.defaultBlockState(), 2);
                        level.destroyBlock(blockPos, true, this.rabbit);
                    }
                    else {
                        if (!CraftEventFactory.callEntityChangeBlockEvent(this.rabbit, blockPos, ((StateHolder<O, BlockState>)blockState).setValue((Property<Comparable>)CropBlock.AGE, ageValue - 1))) {
                            return;
                        }
                        level.setBlock(blockPos, ((StateHolder<O, BlockState>)blockState).setValue((Property<Comparable>)CropBlock.AGE, ageValue - 1), 2);
                        level.gameEvent(GameEvent.BLOCK_CHANGE, blockPos, GameEvent.Context.of(this.rabbit));
                        level.levelEvent(2001, blockPos, Block.getId(blockState));
                    }
                    this.rabbit.moreCarrotTicks = 40;
                }
                this.canRaid = false;
                super.nextStartTick = 10;
            }
        }
        
        @Override
        protected boolean isValidTarget(final LevelReader level, final BlockPos pos) {
            final ChunkAccess chunk = level.getChunkIfLoadedImmediately(pos.getX() >> 4, pos.getZ() >> 4);
            if (chunk == null) {
                return false;
            }
            BlockState blockState = chunk.getBlockState(pos);
            if (blockState.is(Blocks.FARMLAND) && this.wantsToRaid && !this.canRaid) {
                blockState = chunk.getBlockState(pos.above());
                if (blockState.getBlock() instanceof CarrotBlock && ((CarrotBlock)blockState.getBlock()).isMaxAge(blockState)) {
                    return this.canRaid = true;
                }
            }
            return false;
        }
    }
    
    public enum Variant implements StringRepresentable
    {
        BROWN(0, "brown"), 
        WHITE(1, "white"), 
        BLACK(2, "black"), 
        WHITE_SPLOTCHED(3, "white_splotched"), 
        GOLD(4, "gold"), 
        SALT(5, "salt"), 
        EVIL(99, "evil");
        
        public static final Variant DEFAULT;
        private static final IntFunction<Variant> BY_ID;
        public static final Codec<Variant> CODEC;
        @Deprecated
        public static final Codec<Variant> LEGACY_CODEC;
        public static final StreamCodec<ByteBuf, Variant> STREAM_CODEC;
        final int id;
        private final String name;
        
        private Variant(final int id, final String name) {
            this.id = id;
            this.name = name;
        }
        
        @Override
        public String getSerializedName() {
            return this.name;
        }
        
        public int id() {
            return this.id;
        }
        
        public static Variant byId(final int id) {
            return Variant.BY_ID.apply(id);
        }
        
        static {
            DEFAULT = Variant.BROWN;
            BY_ID = ByIdMap.sparse(Variant::id, values(), Variant.DEFAULT);
            CODEC = StringRepresentable.fromEnum(Variant::values);
            final PrimitiveCodec<Integer> int1 = Codec.INT;
            final IntFunction<Variant> by_ID = Variant.BY_ID;
            Objects.requireNonNull(by_ID);
            LEGACY_CODEC = int1.xmap((Function<? super Object, ?>)by_ID::apply, (Function<? super Object, ?>)Variant::id);
            STREAM_CODEC = ByteBufCodecs.idMapper(Variant.BY_ID, Variant::id);
        }
    }
}
