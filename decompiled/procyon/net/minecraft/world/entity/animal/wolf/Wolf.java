// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.wolf;

import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.util.TimeUtil;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.tags.ItemTags;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.item.Item;
import org.bukkit.event.entity.EntityTargetEvent;
import io.papermc.paper.event.entity.EntityDyeEvent;
import net.minecraft.world.item.DyeItem;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.Crackiness;
import net.minecraft.world.entity.EquipmentSlot;
import org.bukkit.event.entity.EntityDamageEvent;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.server.level.ServerLevel;
import com.universeprojects.ticklimiter.manager.TLManager;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.variant.SpawnContext;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.level.ServerLevelAccessor;
import java.util.function.Consumer;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.Objects;
import net.minecraft.world.entity.variant.VariantUtils;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.goal.target.ResetUniversalAngerTargetGoal;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.entity.animal.turtle.Turtle;
import net.minecraft.world.entity.ai.goal.target.NonTameRandomTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.goal.BegGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.animal.equine.Llama;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.core.Holder;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.TamableAnimal;

public class Wolf extends TamableAnimal implements NeutralMob
{
    public static final EntityDataAccessor<Boolean> DATA_INTERESTED_ID;
    public static final EntityDataAccessor<Integer> DATA_COLLAR_COLOR;
    public static final EntityDataAccessor<Long> DATA_ANGER_END_TIME;
    public static final EntityDataAccessor<Holder<WolfVariant>> DATA_VARIANT_ID;
    public static final EntityDataAccessor<Holder<WolfSoundVariant>> DATA_SOUND_VARIANT_ID;
    public static final TargetingConditions.Selector PREY_SELECTOR;
    private static final float START_HEALTH = 8.0f;
    private static final float TAME_HEALTH = 40.0f;
    private static final float ARMOR_REPAIR_UNIT = 0.125f;
    public static final float DEFAULT_TAIL_ANGLE = 0.62831855f;
    private static final DyeColor DEFAULT_COLLAR_COLOR;
    private float interestedAngle;
    private float interestedAngleO;
    public boolean isWet;
    private boolean isShaking;
    private float shakeAnim;
    private float shakeAnimO;
    private static final UniformInt PERSISTENT_ANGER_TIME;
    private EntityReference<LivingEntity> persistentAngerTarget;
    
    public Wolf(final EntityType<? extends Wolf> type, final Level level) {
        super(type, level);
        this.setTame(false, false);
        this.setPathfindingMalus(PathType.POWDER_SNOW, -1.0f);
        this.setPathfindingMalus(PathType.DANGER_POWDER_SNOW, -1.0f);
    }
    
    @Override
    protected void registerGoals() {
        super.goalSelector.addGoal(1, new FloatGoal(this));
        super.goalSelector.addGoal(1, new TamableAnimalPanicGoal(1.5, DamageTypeTags.PANIC_ENVIRONMENTAL_CAUSES));
        super.goalSelector.addGoal(2, new SitWhenOrderedToGoal(this));
        super.goalSelector.addGoal(3, new WolfAvoidEntityGoal<Object>(this, Llama.class, 24.0f, 1.5, 1.5));
        super.goalSelector.addGoal(4, new LeapAtTargetGoal(this, 0.4f));
        super.goalSelector.addGoal(5, new MeleeAttackGoal(this, 1.0, true));
        super.goalSelector.addGoal(6, new FollowOwnerGoal(this, 1.0, 10.0f, 2.0f));
        super.goalSelector.addGoal(7, new BreedGoal(this, 1.0));
        super.goalSelector.addGoal(8, new WaterAvoidingRandomStrollGoal(this, 1.0));
        super.goalSelector.addGoal(9, new BegGoal(this, 8.0f));
        super.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Player.class, 8.0f));
        super.goalSelector.addGoal(10, new RandomLookAroundGoal(this));
        super.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        super.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
        super.targetSelector.addGoal(3, new HurtByTargetGoal(this, (Class<?>[])new Class[0]).setAlertOthers((Class<?>[])new Class[0]));
        super.targetSelector.addGoal(4, new NearestAttackableTargetGoal<Object>(this, Player.class, 10, true, false, this::isAngryAt));
        super.targetSelector.addGoal(5, new NonTameRandomTargetGoal<Object>(this, Animal.class, false, Wolf.PREY_SELECTOR));
        super.targetSelector.addGoal(6, new NonTameRandomTargetGoal<Object>(this, Turtle.class, false, Turtle.BABY_ON_LAND_SELECTOR));
        super.targetSelector.addGoal(7, new NearestAttackableTargetGoal<Object>(this, AbstractSkeleton.class, false));
        super.targetSelector.addGoal(8, new ResetUniversalAngerTargetGoal<Object>(this, true));
    }
    
    public Identifier getTexture() {
        final WolfVariant wolfVariant = this.getVariant().value();
        if (this.isTame()) {
            return wolfVariant.assetInfo().tame().texturePath();
        }
        return this.isAngry() ? wolfVariant.assetInfo().angry().texturePath() : wolfVariant.assetInfo().wild().texturePath();
    }
    
    public Holder<WolfVariant> getVariant() {
        return super.entityData.get(Wolf.DATA_VARIANT_ID);
    }
    
    public void setVariant(final Holder<WolfVariant> variant) {
        super.entityData.set(Wolf.DATA_VARIANT_ID, variant);
    }
    
    public Holder<WolfSoundVariant> getSoundVariant() {
        return super.entityData.get(Wolf.DATA_SOUND_VARIANT_ID);
    }
    
    public void setSoundVariant(final Holder<WolfSoundVariant> soundVariant) {
        super.entityData.set(Wolf.DATA_SOUND_VARIANT_ID, soundVariant);
    }
    
    @Override
    public <T> T get(final DataComponentType<? extends T> component) {
        if (component == DataComponents.WOLF_VARIANT) {
            return Entity.castComponentValue((DataComponentType<T>)component, this.getVariant());
        }
        if (component == DataComponents.WOLF_SOUND_VARIANT) {
            return Entity.castComponentValue((DataComponentType<T>)component, this.getSoundVariant());
        }
        return (component == DataComponents.WOLF_COLLAR) ? Entity.castComponentValue((DataComponentType<T>)component, this.getCollarColor()) : super.get(component);
    }
    
    @Override
    protected void applyImplicitComponents(final DataComponentGetter componentGetter) {
        this.applyImplicitComponentIfPresent(componentGetter, DataComponents.WOLF_VARIANT);
        this.applyImplicitComponentIfPresent(componentGetter, DataComponents.WOLF_SOUND_VARIANT);
        this.applyImplicitComponentIfPresent(componentGetter, DataComponents.WOLF_COLLAR);
        super.applyImplicitComponents(componentGetter);
    }
    
    @Override
    protected <T> boolean applyImplicitComponent(final DataComponentType<T> component, final T value) {
        if (component == DataComponents.WOLF_VARIANT) {
            this.setVariant(Entity.castComponentValue(DataComponents.WOLF_VARIANT, value));
            return true;
        }
        if (component == DataComponents.WOLF_SOUND_VARIANT) {
            this.setSoundVariant(Entity.castComponentValue(DataComponents.WOLF_SOUND_VARIANT, value));
            return true;
        }
        if (component == DataComponents.WOLF_COLLAR) {
            this.setCollarColor(Entity.castComponentValue(DataComponents.WOLF_COLLAR, value));
            return true;
        }
        return super.applyImplicitComponent(component, value);
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes().add(Attributes.MOVEMENT_SPEED, 0.30000001192092896).add(Attributes.MAX_HEALTH, 8.0).add(Attributes.ATTACK_DAMAGE, 4.0);
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        final Registry<WolfSoundVariant> registry = this.registryAccess().lookupOrThrow((ResourceKey<? extends Registry<? extends WolfSoundVariant>>)Registries.WOLF_SOUND_VARIANT);
        builder.define(Wolf.DATA_VARIANT_ID, VariantUtils.getDefaultOrAny(this.registryAccess(), WolfVariants.DEFAULT));
        final EntityDataAccessor<Holder<WolfSoundVariant>> data_SOUND_VARIANT_ID = Wolf.DATA_SOUND_VARIANT_ID;
        final Optional<Holder.Reference<WolfSoundVariant>> value = registry.get(WolfSoundVariants.CLASSIC);
        final Registry<WolfSoundVariant> obj = registry;
        Objects.requireNonNull(obj);
        builder.define((EntityDataAccessor<Object>)data_SOUND_VARIANT_ID, value.or(obj::getAny).orElseThrow());
        builder.define(Wolf.DATA_INTERESTED_ID, false);
        builder.define(Wolf.DATA_COLLAR_COLOR, Wolf.DEFAULT_COLLAR_COLOR.getId());
        builder.define(Wolf.DATA_ANGER_END_TIME, -1L);
    }
    
    @Override
    protected void playStepSound(final BlockPos pos, final BlockState state) {
        this.playSound(SoundEvents.WOLF_STEP, 0.15f, 1.0f);
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("CollarColor", DyeColor.LEGACY_ID_CODEC, this.getCollarColor());
        VariantUtils.writeVariant(output, this.getVariant());
        this.addPersistentAngerSaveData(output);
        this.getSoundVariant().unwrapKey().ifPresent(resourceKey -> output.store("sound_variant", ResourceKey.codec((ResourceKey<? extends Registry<Object>>)Registries.WOLF_SOUND_VARIANT), resourceKey));
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        VariantUtils.readVariant(input, (ResourceKey<? extends Registry<Object>>)Registries.WOLF_VARIANT).ifPresent(this::setVariant);
        this.setCollarColor(input.read("CollarColor", DyeColor.LEGACY_ID_CODEC).orElse(Wolf.DEFAULT_COLLAR_COLOR));
        this.readPersistentAngerSaveData(this.level(), input);
        input.read("sound_variant", ResourceKey.codec((ResourceKey<? extends Registry<Object>>)Registries.WOLF_SOUND_VARIANT)).flatMap(resourceKey -> this.registryAccess().lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.WOLF_SOUND_VARIANT).get(resourceKey)).ifPresent((Consumer<? super Object>)this::setSoundVariant);
    }
    
    @Override
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, SpawnGroupData spawnGroupData) {
        if (spawnGroupData instanceof final WolfPackData wolfPackData) {
            this.setVariant(wolfPackData.type);
        }
        else {
            final Optional<? extends Holder<WolfVariant>> optional = VariantUtils.selectVariantToSpawn(SpawnContext.create(level, this.blockPosition()), Registries.WOLF_VARIANT);
            if (optional.isPresent()) {
                this.setVariant((Holder<WolfVariant>)optional.get());
                spawnGroupData = new WolfPackData((Holder<WolfVariant>)optional.get());
            }
        }
        this.setSoundVariant(WolfSoundVariants.pickRandomSoundVariant(this.registryAccess(), level.getRandom()));
        return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        if (this.isAngry()) {
            return this.getSoundVariant().value().growlSound().value();
        }
        if (super.random.nextInt(3) == 0) {
            return (this.isTame() && this.getHealth() < 20.0f) ? this.getSoundVariant().value().whineSound().value() : this.getSoundVariant().value().pantSound().value();
        }
        return this.getSoundVariant().value().ambientSound().value();
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return this.canArmorAbsorb(damageSource) ? SoundEvents.WOLF_ARMOR_DAMAGE : this.getSoundVariant().value().hurtSound().value();
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return this.getSoundVariant().value().deathSound().value();
    }
    
    @Override
    public float getSoundVolume() {
        return 0.4f;
    }
    
    @Override
    public void aiStep() {
        if (TLManager.getTickLimiter().doTick(super.tickCount, super.ticksToSkip)) {
            super.aiStep();
        }
        if (!this.level().isClientSide() && this.isWet && !this.isShaking && !this.isPathFinding() && this.onGround()) {
            this.isShaking = true;
            this.shakeAnim = 0.0f;
            this.shakeAnimO = 0.0f;
            this.level().broadcastEntityEvent(this, (byte)8);
        }
        if (!this.level().isClientSide()) {
            this.updatePersistentAnger((ServerLevel)this.level(), true);
        }
    }
    
    @Override
    public void tick() {
        super.tick();
        if (this.isAlive()) {
            this.interestedAngleO = this.interestedAngle;
            if (this.isInterested()) {
                this.interestedAngle += (1.0f - this.interestedAngle) * 0.4f;
            }
            else {
                this.interestedAngle += (0.0f - this.interestedAngle) * 0.4f;
            }
            if (this.isInWaterOrRain()) {
                this.isWet = true;
                if (this.isShaking && !this.level().isClientSide()) {
                    this.level().broadcastEntityEvent(this, (byte)56);
                    this.cancelShake();
                }
            }
            else if ((this.isWet || this.isShaking) && this.isShaking) {
                if (this.shakeAnim == 0.0f) {
                    this.playSound(SoundEvents.WOLF_SHAKE, this.getSoundVolume(), (super.random.nextFloat() - super.random.nextFloat()) * 0.2f + 1.0f);
                    this.gameEvent(GameEvent.ENTITY_ACTION);
                }
                this.shakeAnimO = this.shakeAnim;
                this.shakeAnim += 0.05f;
                if (this.shakeAnimO >= 2.0f) {
                    this.isWet = false;
                    this.isShaking = false;
                    this.shakeAnimO = 0.0f;
                    this.shakeAnim = 0.0f;
                }
                if (this.shakeAnim > 0.4f) {
                    final float f = (float)this.getY();
                    final int i = (int)(Mth.sin((this.shakeAnim - 0.4f) * 3.1415927f) * 7.0f);
                    final Vec3 deltaMovement = this.getDeltaMovement();
                    for (int i2 = 0; i2 < i; ++i2) {
                        final float f2 = (super.random.nextFloat() * 2.0f - 1.0f) * this.getBbWidth() * 0.5f;
                        final float f3 = (super.random.nextFloat() * 2.0f - 1.0f) * this.getBbWidth() * 0.5f;
                        this.level().addParticle(ParticleTypes.SPLASH, this.getX() + f2, f + 0.8f, this.getZ() + f3, deltaMovement.x, deltaMovement.y, deltaMovement.z);
                    }
                }
            }
        }
    }
    
    private void cancelShake() {
        this.isShaking = false;
        this.shakeAnim = 0.0f;
        this.shakeAnimO = 0.0f;
    }
    
    @Override
    public void die(final DamageSource damageSource) {
        this.isWet = false;
        this.isShaking = false;
        this.shakeAnimO = 0.0f;
        this.shakeAnim = 0.0f;
        super.die(damageSource);
    }
    
    public float getWetShade(final float partialTick) {
        return this.isWet ? Math.min(0.75f + Mth.lerp(partialTick, this.shakeAnimO, this.shakeAnim) / 2.0f * 0.25f, 1.0f) : 1.0f;
    }
    
    public float getShakeAnim(final float partialTick) {
        return Mth.lerp(partialTick, this.shakeAnimO, this.shakeAnim);
    }
    
    public float getHeadRollAngle(final float partialTick) {
        return Mth.lerp(partialTick, this.interestedAngleO, this.interestedAngle) * 0.15f * 3.1415927f;
    }
    
    @Override
    public int getMaxHeadXRot() {
        return this.isInSittingPose() ? 20 : super.getMaxHeadXRot();
    }
    
    @Override
    public boolean hurtServer(final ServerLevel level, final DamageSource damageSource, final float amount) {
        if (this.isInvulnerableTo(level, damageSource)) {
            return false;
        }
        if (!super.hurtServer(level, damageSource, amount)) {
            return false;
        }
        this.setOrderedToSit(false);
        return true;
    }
    
    @Override
    public boolean actuallyHurt(final ServerLevel level, final DamageSource damageSource, final float amount, final EntityDamageEvent event) {
        if (!this.canArmorAbsorb(damageSource)) {
            return super.actuallyHurt(level, damageSource, amount, event);
        }
        if (event.isCancelled()) {
            return false;
        }
        final ItemStack bodyArmorItem = this.getBodyArmorItem();
        final int damageValue = bodyArmorItem.getDamageValue();
        final int maxDamage = bodyArmorItem.getMaxDamage();
        bodyArmorItem.hurtAndBreak(Mth.ceil(amount), this, EquipmentSlot.BODY);
        if (Crackiness.WOLF_ARMOR.byDamage(damageValue, maxDamage) != Crackiness.WOLF_ARMOR.byDamage(this.getBodyArmorItem())) {
            this.playSound(SoundEvents.WOLF_ARMOR_CRACK);
            level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, Items.ARMADILLO_SCUTE.getDefaultInstance()), this.getX(), this.getY() + 1.0, this.getZ(), 20, 0.2, 0.1, 0.2, 0.1);
        }
        return true;
    }
    
    private boolean canArmorAbsorb(final DamageSource damageSource) {
        return this.getBodyArmorItem().is(Items.WOLF_ARMOR) && !damageSource.is(DamageTypeTags.BYPASSES_WOLF_ARMOR);
    }
    
    @Override
    protected void applyTamingSideEffects() {
        if (this.isTame()) {
            this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(40.0);
            this.setHealth(this.getMaxHealth());
        }
        else {
            this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(8.0);
        }
    }
    
    @Override
    protected void hurtArmor(final DamageSource damageSource, final float damageAmount) {
        this.doHurtEquipment(damageSource, damageAmount, EquipmentSlot.BODY);
    }
    
    @Override
    protected boolean canShearEquipment(final Player player) {
        return this.isOwnedBy(player);
    }
    
    @Override
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        final ItemStack itemInHand = player.getItemInHand(hand);
        final Item item = itemInHand.getItem();
        if (this.isTame()) {
            if (this.isFood(itemInHand) && this.getHealth() < this.getMaxHealth()) {
                this.usePlayerItem(player, hand, itemInHand);
                final FoodProperties foodProperties = itemInHand.get((DataComponentType<? extends FoodProperties>)DataComponents.FOOD);
                final float f = (foodProperties != null) ? ((float)foodProperties.nutrition()) : 1.0f;
                this.heal(2.0f * f, EntityRegainHealthEvent.RegainReason.EATING);
                return InteractionResult.SUCCESS;
            }
            if (item instanceof final DyeItem dyeItem) {
                if (this.isOwnedBy(player)) {
                    DyeColor dyeColor = dyeItem.getDyeColor();
                    if (dyeColor == this.getCollarColor()) {
                        return super.mobInteract(player, hand);
                    }
                    final EntityDyeEvent event = new EntityDyeEvent(this.getBukkitEntity(), org.bukkit.DyeColor.getByWoolData((byte)dyeColor.getId()), (org.bukkit.entity.Player)player.getBukkitEntity());
                    if (!event.callEvent()) {
                        return InteractionResult.FAIL;
                    }
                    dyeColor = DyeColor.byId(event.getColor().getWoolData());
                    this.setCollarColor(dyeColor);
                    itemInHand.consume(1, player);
                    return InteractionResult.SUCCESS;
                }
            }
            if (this.isEquippableInSlot(itemInHand, EquipmentSlot.BODY) && !this.isWearingBodyArmor() && this.isOwnedBy(player) && !this.isBaby()) {
                this.setBodyArmorItem(itemInHand.copyWithCount(1));
                itemInHand.consume(1, player);
                return InteractionResult.SUCCESS;
            }
            if (this.isInSittingPose() && this.isWearingBodyArmor() && this.isOwnedBy(player) && this.getBodyArmorItem().isDamaged() && this.getBodyArmorItem().isValidRepairItem(itemInHand)) {
                itemInHand.shrink(1);
                this.playSound(SoundEvents.WOLF_ARMOR_REPAIR);
                final ItemStack bodyArmorItem = this.getBodyArmorItem();
                final int i = (int)(bodyArmorItem.getMaxDamage() * 0.125f);
                bodyArmorItem.setDamageValue(Math.max(0, bodyArmorItem.getDamageValue() - i));
                return InteractionResult.SUCCESS;
            }
            final InteractionResult interactionResult = super.mobInteract(player, hand);
            if (!interactionResult.consumesAction() && this.isOwnedBy(player)) {
                this.setOrderedToSit(!this.isOrderedToSit());
                super.jumping = false;
                super.navigation.stop();
                this.setTarget(null, EntityTargetEvent.TargetReason.FORGOT_TARGET);
                return InteractionResult.SUCCESS.withoutItem();
            }
            return interactionResult;
        }
        else if (!this.level().isClientSide() && itemInHand.is(Items.BONE) && !this.isAngry()) {
            itemInHand.consume(1, player);
            this.tryToTame(player);
            return InteractionResult.SUCCESS_SERVER;
        }
        return super.mobInteract(player, hand);
    }
    
    private void tryToTame(final Player player) {
        if (super.random.nextInt(3) == 0 && !CraftEventFactory.callEntityTameEvent(this, player).isCancelled()) {
            this.tame(player);
            super.navigation.stop();
            this.setTarget(null);
            this.setOrderedToSit(true);
            this.level().broadcastEntityEvent(this, (byte)7);
        }
        else {
            this.level().broadcastEntityEvent(this, (byte)6);
        }
    }
    
    @Override
    public void handleEntityEvent(final byte id) {
        if (id == 8) {
            this.isShaking = true;
            this.shakeAnim = 0.0f;
            this.shakeAnimO = 0.0f;
        }
        else if (id == 56) {
            this.cancelShake();
        }
        else {
            super.handleEntityEvent(id);
        }
    }
    
    public float getTailAngle() {
        if (this.isAngry()) {
            return 1.5393804f;
        }
        if (this.isTame()) {
            final float maxHealth = this.getMaxHealth();
            final float f = (maxHealth - this.getHealth()) / maxHealth;
            return (0.55f - f * 0.4f) * 3.1415927f;
        }
        return 0.62831855f;
    }
    
    @Override
    public boolean isFood(final ItemStack stack) {
        return stack.is(ItemTags.WOLF_FOOD);
    }
    
    @Override
    public int getMaxSpawnClusterSize() {
        return 8;
    }
    
    @Override
    public long getPersistentAngerEndTime() {
        return super.entityData.get(Wolf.DATA_ANGER_END_TIME);
    }
    
    @Override
    public void setPersistentAngerEndTime(final long absoluteTime) {
        super.entityData.set(Wolf.DATA_ANGER_END_TIME, absoluteTime);
    }
    
    @Override
    public void startPersistentAngerTimer() {
        this.setTimeToRemainAngry(Wolf.PERSISTENT_ANGER_TIME.sample(super.random));
    }
    
    @Override
    public EntityReference<LivingEntity> getPersistentAngerTarget() {
        return this.persistentAngerTarget;
    }
    
    @Override
    public void setPersistentAngerTarget(final EntityReference<LivingEntity> target) {
        this.persistentAngerTarget = target;
    }
    
    public DyeColor getCollarColor() {
        return DyeColor.byId(super.entityData.get(Wolf.DATA_COLLAR_COLOR));
    }
    
    public void setCollarColor(final DyeColor color) {
        super.entityData.set(Wolf.DATA_COLLAR_COLOR, color.getId());
    }
    
    @Override
    public Wolf getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        final Wolf wolf = EntityType.WOLF.create(level, EntitySpawnReason.BREEDING);
        if (wolf != null && partner instanceof Wolf) {
            final Wolf wolf2 = (Wolf)partner;
            if (super.random.nextBoolean()) {
                wolf.setVariant(this.getVariant());
            }
            else {
                wolf.setVariant(wolf2.getVariant());
            }
            if (this.isTame()) {
                wolf.setOwnerReference(this.getOwnerReference());
                wolf.setTame(true, true);
                final DyeColor collarColor = this.getCollarColor();
                final DyeColor collarColor2 = wolf2.getCollarColor();
                wolf.setCollarColor(DyeColor.getMixedColor(level, collarColor, collarColor2));
            }
            wolf.setSoundVariant(WolfSoundVariants.pickRandomSoundVariant(this.registryAccess(), super.random));
        }
        return wolf;
    }
    
    public void setIsInterested(final boolean isInterested) {
        super.entityData.set(Wolf.DATA_INTERESTED_ID, isInterested);
    }
    
    @Override
    public boolean canMate(final Animal otherAnimal) {
        if (otherAnimal != this && this.isTame() && otherAnimal instanceof Wolf) {
            final Wolf wolf = (Wolf)otherAnimal;
            if (wolf.isTame() && !wolf.isInSittingPose() && this.isInLove() && wolf.isInLove()) {
                return true;
            }
        }
        return false;
    }
    
    public boolean isInterested() {
        return super.entityData.get(Wolf.DATA_INTERESTED_ID);
    }
    
    @Override
    public boolean wantsToAttack(final LivingEntity target, final LivingEntity owner) {
        if (target instanceof Creeper || target instanceof Ghast || target instanceof ArmorStand) {
            return false;
        }
        boolean b;
        if (target instanceof final Wolf wolf) {
            b = (!wolf.isTame() || wolf.getOwner() != owner);
        }
        else {
            Label_0141: {
                if (target instanceof final Player player) {
                    if (owner instanceof final Player player2) {
                        if (!player2.canHarmPlayer(player)) {
                            break Label_0141;
                        }
                    }
                }
                if (target instanceof final AbstractHorse abstractHorse) {
                    if (abstractHorse.isTamed()) {
                        break Label_0141;
                    }
                }
                if (target instanceof final TamableAnimal tamableAnimal) {
                    if (tamableAnimal.isTame()) {
                        break Label_0141;
                    }
                }
                b = true;
                return b;
            }
            b = false;
        }
        return b;
    }
    
    @Override
    public boolean canBeLeashed() {
        return !this.isAngry();
    }
    
    @Override
    public Vec3 getLeashOffset() {
        return new Vec3(0.0, 0.6f * this.getEyeHeight(), this.getBbWidth() * 0.4f);
    }
    
    public static boolean checkWolfSpawnRules(final EntityType<Wolf> entityType, final LevelAccessor level, final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
        return level.getBlockState(pos.below()).is(BlockTags.WOLVES_SPAWNABLE_ON) && Animal.isBrightEnoughToSpawn(level, pos);
    }
    
    static {
        DATA_INTERESTED_ID = SynchedEntityData.defineId(Wolf.class, EntityDataSerializers.BOOLEAN);
        DATA_COLLAR_COLOR = SynchedEntityData.defineId(Wolf.class, EntityDataSerializers.INT);
        DATA_ANGER_END_TIME = SynchedEntityData.defineId(Wolf.class, EntityDataSerializers.LONG);
        DATA_VARIANT_ID = SynchedEntityData.defineId(Wolf.class, EntityDataSerializers.WOLF_VARIANT);
        DATA_SOUND_VARIANT_ID = SynchedEntityData.defineId(Wolf.class, EntityDataSerializers.WOLF_SOUND_VARIANT);
        PREY_SELECTOR = ((entity, level) -> {
            final EntityType<?> type = entity.getType();
            return type == EntityType.SHEEP || type == EntityType.RABBIT || type == EntityType.FOX;
        });
        DEFAULT_COLLAR_COLOR = DyeColor.RED;
        PERSISTENT_ANGER_TIME = TimeUtil.rangeOfSeconds(20, 39);
    }
    
    class WolfAvoidEntityGoal<T extends LivingEntity> extends AvoidEntityGoal<T>
    {
        private final Wolf wolf;
        
        public WolfAvoidEntityGoal(final Wolf wolf, final Class<T> avoidClass, final float maxDistance, final double walkSpeedModifier, final double sprintSpeedModifier) {
            super(wolf, avoidClass, maxDistance, walkSpeedModifier, sprintSpeedModifier);
            this.wolf = wolf;
        }
        
        @Override
        public boolean canUse() {
            return super.canUse() && super.toAvoid instanceof Llama && !this.wolf.isTame() && this.avoidLlama((Llama)super.toAvoid);
        }
        
        private boolean avoidLlama(final Llama llama) {
            return llama.getStrength() >= Wolf.this.random.nextInt(5);
        }
        
        @Override
        public void start() {
            Wolf.this.setTarget(null);
            super.start();
        }
        
        @Override
        public void tick() {
            Wolf.this.setTarget(null);
            super.tick();
        }
    }
    
    public static class WolfPackData extends AgeableMobGroupData
    {
        public final Holder<WolfVariant> type;
        
        public WolfPackData(final Holder<WolfVariant> type) {
            super(false);
            this.type = type;
        }
    }
}
