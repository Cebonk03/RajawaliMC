// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.feline;

import net.minecraft.util.RandomSource;
import org.bukkit.event.entity.EntityDropItemEvent;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Vec3i;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import net.minecraft.world.food.FoodProperties;
import io.papermc.paper.event.entity.EntityDyeEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.variant.SpawnContext;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.util.Mth;
import java.util.Iterator;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Pose;
import net.minecraft.server.level.ServerLevel;
import java.util.function.Consumer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.entity.variant.VariantUtils;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.entity.animal.turtle.Turtle;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.ai.goal.target.NonTameRandomTargetGoal;
import net.minecraft.world.entity.animal.rabbit.Rabbit;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.OcelotAttackGoal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.CatSitOnBlockGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.CatLieOnBedGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.item.ItemStack;
import java.util.function.Predicate;
import io.papermc.paper.entity.temptation.GlobalTemptationLookup;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.Holder;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.TamableAnimal;

public class Cat extends TamableAnimal
{
    public static final double TEMPT_SPEED_MOD = 0.6;
    public static final double WALK_SPEED_MOD = 0.8;
    public static final double SPRINT_SPEED_MOD = 1.33;
    public static final EntityDataAccessor<Holder<CatVariant>> DATA_VARIANT_ID;
    public static final EntityDataAccessor<Boolean> IS_LYING;
    public static final EntityDataAccessor<Boolean> RELAX_STATE_ONE;
    public static final EntityDataAccessor<Integer> DATA_COLLAR_COLOR;
    private static final ResourceKey<CatVariant> DEFAULT_VARIANT;
    private static final DyeColor DEFAULT_COLLAR_COLOR;
    private CatAvoidEntityGoal<Player> avoidPlayersGoal;
    private TemptGoal temptGoal;
    private float lieDownAmount;
    private float lieDownAmountO;
    private float lieDownAmountTail;
    private float lieDownAmountOTail;
    private boolean isLyingOnTopOfSleepingPlayer;
    private float relaxStateOneAmount;
    private float relaxStateOneAmountO;
    
    public Cat(final EntityType<? extends Cat> type, final Level level) {
        super(type, level);
        this.reassessTameGoals();
    }
    
    @Override
    protected void registerGoals() {
        this.temptGoal = new CatTemptGoal(this, 0.6, GlobalTemptationLookup.CAT_FOOD, true);
        super.goalSelector.addGoal(1, new FloatGoal(this));
        super.goalSelector.addGoal(1, new TamableAnimalPanicGoal(1.5));
        super.goalSelector.addGoal(2, new SitWhenOrderedToGoal(this));
        super.goalSelector.addGoal(3, new CatRelaxOnOwnerGoal(this));
        super.goalSelector.addGoal(4, this.temptGoal);
        super.goalSelector.addGoal(5, new CatLieOnBedGoal(this, 1.1, 8));
        super.goalSelector.addGoal(6, new FollowOwnerGoal(this, 1.0, 10.0f, 5.0f));
        super.goalSelector.addGoal(7, new CatSitOnBlockGoal(this, 0.8));
        super.goalSelector.addGoal(8, new LeapAtTargetGoal(this, 0.3f));
        super.goalSelector.addGoal(9, new OcelotAttackGoal(this));
        super.goalSelector.addGoal(10, new BreedGoal(this, 0.8));
        super.goalSelector.addGoal(11, new WaterAvoidingRandomStrollGoal(this, 0.8, 1.0000001E-5f));
        super.goalSelector.addGoal(12, new LookAtPlayerGoal(this, Player.class, 10.0f));
        super.targetSelector.addGoal(1, new NonTameRandomTargetGoal<Object>(this, Rabbit.class, false, null));
        super.targetSelector.addGoal(1, new NonTameRandomTargetGoal<Object>(this, Turtle.class, false, Turtle.BABY_ON_LAND_SELECTOR));
    }
    
    public Holder<CatVariant> getVariant() {
        return super.entityData.get(Cat.DATA_VARIANT_ID);
    }
    
    public void setVariant(final Holder<CatVariant> variant) {
        super.entityData.set(Cat.DATA_VARIANT_ID, variant);
    }
    
    @Override
    public <T> T get(final DataComponentType<? extends T> component) {
        if (component == DataComponents.CAT_VARIANT) {
            return Entity.castComponentValue((DataComponentType<T>)component, this.getVariant());
        }
        return (component == DataComponents.CAT_COLLAR) ? Entity.castComponentValue((DataComponentType<T>)component, this.getCollarColor()) : super.get(component);
    }
    
    @Override
    protected void applyImplicitComponents(final DataComponentGetter componentGetter) {
        this.applyImplicitComponentIfPresent(componentGetter, DataComponents.CAT_VARIANT);
        this.applyImplicitComponentIfPresent(componentGetter, DataComponents.CAT_COLLAR);
        super.applyImplicitComponents(componentGetter);
    }
    
    @Override
    protected <T> boolean applyImplicitComponent(final DataComponentType<T> component, final T value) {
        if (component == DataComponents.CAT_VARIANT) {
            this.setVariant(Entity.castComponentValue(DataComponents.CAT_VARIANT, value));
            return true;
        }
        if (component == DataComponents.CAT_COLLAR) {
            this.setCollarColor(Entity.castComponentValue(DataComponents.CAT_COLLAR, value));
            return true;
        }
        return super.applyImplicitComponent(component, value);
    }
    
    public void setLying(final boolean lying) {
        super.entityData.set(Cat.IS_LYING, lying);
    }
    
    public boolean isLying() {
        return super.entityData.get(Cat.IS_LYING);
    }
    
    public void setRelaxStateOne(final boolean relaxStateOne) {
        super.entityData.set(Cat.RELAX_STATE_ONE, relaxStateOne);
    }
    
    public boolean isRelaxStateOne() {
        return super.entityData.get(Cat.RELAX_STATE_ONE);
    }
    
    public DyeColor getCollarColor() {
        return DyeColor.byId(super.entityData.get(Cat.DATA_COLLAR_COLOR));
    }
    
    public void setCollarColor(final DyeColor color) {
        super.entityData.set(Cat.DATA_COLLAR_COLOR, color.getId());
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(Cat.DATA_VARIANT_ID, VariantUtils.getDefaultOrAny(this.registryAccess(), Cat.DEFAULT_VARIANT));
        builder.define(Cat.IS_LYING, false);
        builder.define(Cat.RELAX_STATE_ONE, false);
        builder.define(Cat.DATA_COLLAR_COLOR, Cat.DEFAULT_COLLAR_COLOR.getId());
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        VariantUtils.writeVariant(output, this.getVariant());
        output.store("CollarColor", DyeColor.LEGACY_ID_CODEC, this.getCollarColor());
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        VariantUtils.readVariant(input, (ResourceKey<? extends Registry<Object>>)Registries.CAT_VARIANT).ifPresent(this::setVariant);
        this.setCollarColor(input.read("CollarColor", DyeColor.LEGACY_ID_CODEC).orElse(Cat.DEFAULT_COLLAR_COLOR));
    }
    
    public void customServerAiStep(final ServerLevel level) {
        if (this.getMoveControl().hasWanted()) {
            final double speedModifier = this.getMoveControl().getSpeedModifier();
            if (speedModifier == 0.6) {
                this.setPose(Pose.CROUCHING);
                this.setSprinting(false);
            }
            else if (speedModifier == 1.33) {
                this.setPose(Pose.STANDING);
                this.setSprinting(true);
            }
            else {
                this.setPose(Pose.STANDING);
                this.setSprinting(false);
            }
        }
        else {
            this.setPose(Pose.STANDING);
            this.setSprinting(false);
        }
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        if (!this.isTame()) {
            return SoundEvents.CAT_STRAY_AMBIENT;
        }
        if (this.isInLove()) {
            return SoundEvents.CAT_PURR;
        }
        return (super.random.nextInt(4) == 0) ? SoundEvents.CAT_PURREOW : SoundEvents.CAT_AMBIENT;
    }
    
    @Override
    public int getAmbientSoundInterval() {
        return 120;
    }
    
    public void hiss() {
        this.makeSound(SoundEvents.CAT_HISS);
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.CAT_HURT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.CAT_DEATH;
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 10.0).add(Attributes.MOVEMENT_SPEED, 0.30000001192092896).add(Attributes.ATTACK_DAMAGE, 3.0);
    }
    
    @Override
    protected void playEatingSound() {
        this.playSound(SoundEvents.CAT_EAT, 1.0f, 1.0f);
    }
    
    @Override
    public void tick() {
        super.tick();
        if (this.temptGoal != null && this.temptGoal.isRunning() && !this.isTame() && super.tickCount % 100 == 0) {
            this.playSound(SoundEvents.CAT_BEG_FOR_FOOD, 1.0f, 1.0f);
        }
        this.handleLieDown();
    }
    
    private void handleLieDown() {
        if ((this.isLying() || this.isRelaxStateOne()) && super.tickCount % 5 == 0) {
            this.playSound(SoundEvents.CAT_PURR, 0.6f + 0.4f * (super.random.nextFloat() - super.random.nextFloat()), 1.0f);
        }
        this.updateLieDownAmount();
        this.updateRelaxStateOneAmount();
        this.isLyingOnTopOfSleepingPlayer = false;
        if (this.isLying()) {
            final BlockPos blockPos = this.blockPosition();
            for (final Player player : this.level().getEntitiesOfClass(Player.class, new AABB(blockPos).inflate(2.0, 2.0, 2.0))) {
                if (player.isSleeping()) {
                    this.isLyingOnTopOfSleepingPlayer = true;
                    break;
                }
            }
        }
    }
    
    public boolean isLyingOnTopOfSleepingPlayer() {
        return this.isLyingOnTopOfSleepingPlayer;
    }
    
    private void updateLieDownAmount() {
        this.lieDownAmountO = this.lieDownAmount;
        this.lieDownAmountOTail = this.lieDownAmountTail;
        if (this.isLying()) {
            this.lieDownAmount = Math.min(1.0f, this.lieDownAmount + 0.15f);
            this.lieDownAmountTail = Math.min(1.0f, this.lieDownAmountTail + 0.08f);
        }
        else {
            this.lieDownAmount = Math.max(0.0f, this.lieDownAmount - 0.22f);
            this.lieDownAmountTail = Math.max(0.0f, this.lieDownAmountTail - 0.13f);
        }
    }
    
    private void updateRelaxStateOneAmount() {
        this.relaxStateOneAmountO = this.relaxStateOneAmount;
        if (this.isRelaxStateOne()) {
            this.relaxStateOneAmount = Math.min(1.0f, this.relaxStateOneAmount + 0.1f);
        }
        else {
            this.relaxStateOneAmount = Math.max(0.0f, this.relaxStateOneAmount - 0.13f);
        }
    }
    
    public float getLieDownAmount(final float partialTick) {
        return Mth.lerp(partialTick, this.lieDownAmountO, this.lieDownAmount);
    }
    
    public float getLieDownAmountTail(final float partialTick) {
        return Mth.lerp(partialTick, this.lieDownAmountOTail, this.lieDownAmountTail);
    }
    
    public float getRelaxStateOneAmount(final float partialTick) {
        return Mth.lerp(partialTick, this.relaxStateOneAmountO, this.relaxStateOneAmount);
    }
    
    @Override
    public Cat getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        final Cat cat = EntityType.CAT.create(level, EntitySpawnReason.BREEDING);
        if (cat != null && partner instanceof Cat) {
            final Cat cat2 = (Cat)partner;
            if (super.random.nextBoolean()) {
                cat.setVariant(this.getVariant());
            }
            else {
                cat.setVariant(cat2.getVariant());
            }
            if (this.isTame()) {
                cat.setOwnerReference(this.getOwnerReference());
                cat.setTame(true, true);
                final DyeColor collarColor = this.getCollarColor();
                final DyeColor collarColor2 = cat2.getCollarColor();
                cat.setCollarColor(DyeColor.getMixedColor(level, collarColor, collarColor2));
            }
        }
        return cat;
    }
    
    @Override
    public boolean canMate(final Animal otherAnimal) {
        if (this.isTame() && otherAnimal instanceof Cat) {
            final Cat cat = (Cat)otherAnimal;
            if (cat.isTame() && super.canMate(otherAnimal)) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, SpawnGroupData spawnGroupData) {
        spawnGroupData = super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
        VariantUtils.selectVariantToSpawn(SpawnContext.create(level, this.blockPosition()), Registries.CAT_VARIANT).ifPresent(this::setVariant);
        return spawnGroupData;
    }
    
    @Override
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        final ItemStack itemInHand = player.getItemInHand(hand);
        final Item item = itemInHand.getItem();
        if (this.isTame()) {
            if (this.isOwnedBy(player)) {
                if (item instanceof final DyeItem dyeItem) {
                    DyeColor dyeColor = dyeItem.getDyeColor();
                    if (dyeColor != this.getCollarColor()) {
                        final EntityDyeEvent event = new EntityDyeEvent(this.getBukkitEntity(), org.bukkit.DyeColor.getByWoolData((byte)dyeColor.getId()), ((ServerPlayer)player).getBukkitEntity());
                        if (!event.callEvent()) {
                            return InteractionResult.FAIL;
                        }
                        dyeColor = DyeColor.byId(event.getColor().getWoolData());
                        if (!this.level().isClientSide()) {
                            this.setCollarColor(dyeColor);
                            itemInHand.consume(1, player);
                            this.setPersistenceRequired();
                        }
                        return InteractionResult.SUCCESS;
                    }
                }
                else if (this.isFood(itemInHand) && this.getHealth() < this.getMaxHealth()) {
                    if (!this.level().isClientSide()) {
                        this.usePlayerItem(player, hand, itemInHand);
                        final FoodProperties foodProperties = itemInHand.get((DataComponentType<? extends FoodProperties>)DataComponents.FOOD);
                        this.heal((foodProperties != null) ? ((float)foodProperties.nutrition()) : 1.0f, EntityRegainHealthEvent.RegainReason.EATING);
                        this.playEatingSound();
                    }
                    return InteractionResult.SUCCESS;
                }
                final InteractionResult interactionResult = super.mobInteract(player, hand);
                if (!interactionResult.consumesAction()) {
                    this.setOrderedToSit(!this.isOrderedToSit());
                    return InteractionResult.SUCCESS;
                }
                return interactionResult;
            }
        }
        else if (this.isFood(itemInHand)) {
            if (!this.level().isClientSide()) {
                this.usePlayerItem(player, hand, itemInHand);
                this.tryToTame(player);
                this.setPersistenceRequired();
                this.playEatingSound();
            }
            return InteractionResult.SUCCESS;
        }
        final InteractionResult interactionResult = super.mobInteract(player, hand);
        if (interactionResult.consumesAction()) {
            this.setPersistenceRequired();
        }
        return interactionResult;
    }
    
    @Override
    public boolean isFood(final ItemStack stack) {
        return stack.is(ItemTags.CAT_FOOD);
    }
    
    @Override
    public boolean removeWhenFarAway(final double distanceToClosestPlayer) {
        return !this.isTame() && super.tickCount > 2400;
    }
    
    @Override
    public void setTame(final boolean tame, final boolean applyTamingSideEffects) {
        super.setTame(tame, applyTamingSideEffects);
        this.reassessTameGoals();
    }
    
    protected void reassessTameGoals() {
        if (this.avoidPlayersGoal == null) {
            this.avoidPlayersGoal = new CatAvoidEntityGoal<Player>(this, Player.class, 16.0f, 0.8, 1.33);
        }
        super.goalSelector.removeGoal(this.avoidPlayersGoal);
        if (!this.isTame()) {
            super.goalSelector.addGoal(4, this.avoidPlayersGoal);
        }
    }
    
    private void tryToTame(final Player player) {
        if (super.random.nextInt(3) == 0 && !CraftEventFactory.callEntityTameEvent(this, player).isCancelled()) {
            this.tame(player);
            this.setOrderedToSit(true);
            this.level().broadcastEntityEvent(this, (byte)7);
        }
        else {
            this.level().broadcastEntityEvent(this, (byte)6);
        }
    }
    
    @Override
    public boolean isSteppingCarefully() {
        return this.isCrouching() || super.isSteppingCarefully();
    }
    
    static {
        DATA_VARIANT_ID = SynchedEntityData.defineId(Cat.class, EntityDataSerializers.CAT_VARIANT);
        IS_LYING = SynchedEntityData.defineId(Cat.class, EntityDataSerializers.BOOLEAN);
        RELAX_STATE_ONE = SynchedEntityData.defineId(Cat.class, EntityDataSerializers.BOOLEAN);
        DATA_COLLAR_COLOR = SynchedEntityData.defineId(Cat.class, EntityDataSerializers.INT);
        DEFAULT_VARIANT = CatVariants.BLACK;
        DEFAULT_COLLAR_COLOR = DyeColor.RED;
    }
    
    static class CatAvoidEntityGoal<T extends LivingEntity> extends AvoidEntityGoal<T>
    {
        private final Cat cat;
        
        public CatAvoidEntityGoal(final Cat cat, final Class<T> avoidClass, final float maxDist, final double walkSpeedModifier, final double sprintSpeedModifier) {
            super(cat, avoidClass, maxDist, walkSpeedModifier, sprintSpeedModifier, EntitySelector.NO_CREATIVE_OR_SPECTATOR);
            this.cat = cat;
        }
        
        @Override
        public boolean canUse() {
            return !this.cat.isTame() && super.canUse();
        }
        
        @Override
        public boolean canContinueToUse() {
            return !this.cat.isTame() && super.canContinueToUse();
        }
    }
    
    static class CatRelaxOnOwnerGoal extends Goal
    {
        private final Cat cat;
        private Player ownerPlayer;
        private BlockPos goalPos;
        private int onBedTicks;
        
        public CatRelaxOnOwnerGoal(final Cat cat) {
            this.cat = cat;
        }
        
        @Override
        public boolean canUse() {
            if (!this.cat.isTame()) {
                return false;
            }
            if (this.cat.isOrderedToSit()) {
                return false;
            }
            final LivingEntity owner = this.cat.getOwner();
            if (owner instanceof final Player player) {
                this.ownerPlayer = player;
                if (!owner.isSleeping()) {
                    return false;
                }
                if (this.cat.distanceToSqr(this.ownerPlayer) > 100.0) {
                    return false;
                }
                final BlockPos blockPos = this.ownerPlayer.blockPosition();
                final BlockState blockState = this.cat.level().getBlockState(blockPos);
                if (blockState.is(BlockTags.BEDS)) {
                    this.goalPos = blockState.getOptionalValue(HorizontalDirectionalBlock.FACING).map(pos -> blockPos.relative(pos.getOpposite())).orElseGet(() -> new BlockPos(blockPos));
                    return !this.spaceIsOccupied();
                }
            }
            return false;
        }
        
        private boolean spaceIsOccupied() {
            for (final Cat cat : this.cat.level().getEntitiesOfClass(Cat.class, new AABB(this.goalPos).inflate(2.0))) {
                if (cat != this.cat && (cat.isLying() || cat.isRelaxStateOne())) {
                    return true;
                }
            }
            return false;
        }
        
        @Override
        public boolean canContinueToUse() {
            return this.cat.isTame() && !this.cat.isOrderedToSit() && this.ownerPlayer != null && this.ownerPlayer.isSleeping() && this.goalPos != null && !this.spaceIsOccupied();
        }
        
        @Override
        public void start() {
            if (this.goalPos != null) {
                this.cat.setInSittingPose(false);
                this.cat.getNavigation().moveTo(this.goalPos.getX(), this.goalPos.getY(), this.goalPos.getZ(), 1.100000023841858);
            }
        }
        
        @Override
        public void stop() {
            this.cat.setLying(false);
            if (this.ownerPlayer.getSleepTimer() >= 100 && this.cat.level().getRandom().nextFloat() < this.cat.level().environmentAttributes().getValue(EnvironmentAttributes.CAT_WAKING_UP_GIFT_CHANCE, this.cat.position())) {
                this.giveMorningGift();
            }
            this.onBedTicks = 0;
            this.cat.setRelaxStateOne(false);
            this.cat.getNavigation().stop();
        }
        
        private void giveMorningGift() {
            final RandomSource random = this.cat.getRandom();
            final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
            mutableBlockPos.set(this.cat.isLeashed() ? this.cat.getLeashHolder().blockPosition() : this.cat.blockPosition());
            this.cat.randomTeleport(mutableBlockPos.getX() + random.nextInt(11) - 5, mutableBlockPos.getY() + random.nextInt(5) - 2, mutableBlockPos.getZ() + random.nextInt(11) - 5, false);
            mutableBlockPos.set(this.cat.blockPosition());
            this.cat.dropFromGiftLootTable(Goal.getServerLevel(this.cat), BuiltInLootTables.CAT_MORNING_GIFT, (level, stack) -> {
                final ItemEntity item = new ItemEntity(level, mutableBlockPos.getX() - (double)Mth.sin(this.cat.yBodyRot * 0.017453292f), mutableBlockPos.getY(), mutableBlockPos.getZ() + (double)Mth.cos(this.cat.yBodyRot * 0.017453292f), stack);
                final EntityDropItemEvent event = new EntityDropItemEvent(this.cat.getBukkitEntity(), (org.bukkit.entity.Item)item.getBukkitEntity());
                if (!(!event.callEvent())) {
                    level.addFreshEntity(item);
                }
            });
        }
        
        @Override
        public void tick() {
            if (this.ownerPlayer != null && this.goalPos != null) {
                this.cat.setInSittingPose(false);
                this.cat.getNavigation().moveTo(this.goalPos.getX(), this.goalPos.getY(), this.goalPos.getZ(), 1.100000023841858);
                if (this.cat.distanceToSqr(this.ownerPlayer) < 2.5) {
                    ++this.onBedTicks;
                    if (this.onBedTicks > this.adjustedTickDelay(16)) {
                        this.cat.setLying(true);
                        this.cat.setRelaxStateOne(false);
                    }
                    else {
                        this.cat.lookAt(this.ownerPlayer, 45.0f, 45.0f);
                        this.cat.setRelaxStateOne(true);
                    }
                }
                else {
                    this.cat.setLying(false);
                }
            }
        }
    }
    
    static class CatTemptGoal extends TemptGoal
    {
        private LivingEntity selectedPlayer;
        private final Cat cat;
        
        public CatTemptGoal(final Cat cat, final double speedModifier, final Predicate<ItemStack> items, final boolean canScare) {
            super(cat, speedModifier, items, canScare);
            this.cat = cat;
        }
        
        @Override
        public void tick() {
            super.tick();
            if (this.selectedPlayer == null && super.mob.getRandom().nextInt(this.adjustedTickDelay(600)) == 0) {
                this.selectedPlayer = super.player;
            }
            else if (super.mob.getRandom().nextInt(this.adjustedTickDelay(500)) == 0) {
                this.selectedPlayer = null;
            }
        }
        
        @Override
        protected boolean canScare() {
            return (this.selectedPlayer == null || !this.selectedPlayer.equals(super.player)) && super.canScare();
        }
        
        @Override
        public boolean canUse() {
            return super.canUse() && !this.cat.isTame();
        }
    }
}
