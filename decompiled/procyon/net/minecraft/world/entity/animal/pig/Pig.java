// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.pig;

import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.entity.variant.SpawnContext;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.phys.Vec3;
import org.bukkit.event.entity.EntityRemoveEvent;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityTransformEvent;
import net.minecraft.world.entity.ConversionParams;
import net.minecraft.world.entity.monster.zombie.ZombifiedPiglin;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import java.util.function.Consumer;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.entity.variant.VariantUtils;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.item.ItemStack;
import java.util.function.Predicate;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import io.papermc.paper.entity.temptation.GlobalTemptationLookup;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ItemBasedSteering;
import net.minecraft.core.Holder;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.ItemSteerable;
import net.minecraft.world.entity.animal.Animal;

public class Pig extends Animal implements ItemSteerable
{
    public static final EntityDataAccessor<Integer> DATA_BOOST_TIME;
    public static final EntityDataAccessor<Holder<PigVariant>> DATA_VARIANT_ID;
    public final ItemBasedSteering steering;
    
    public Pig(final EntityType<? extends Pig> type, final Level level) {
        super(type, level);
        this.steering = new ItemBasedSteering(super.entityData, Pig.DATA_BOOST_TIME);
    }
    
    @Override
    protected void registerGoals() {
        super.goalSelector.addGoal(0, new FloatGoal(this));
        super.goalSelector.addGoal(1, new PanicGoal(this, 1.25));
        super.goalSelector.addGoal(3, new BreedGoal(this, 1.0));
        super.goalSelector.addGoal(4, new TemptGoal(this, 1.2, GlobalTemptationLookup.PIG_CARROT_ON_A_STICK, false));
        super.goalSelector.addGoal(4, new TemptGoal(this, 1.2, GlobalTemptationLookup.PIG, false));
        super.goalSelector.addGoal(5, new FollowParentGoal(this, 1.1));
        super.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 1.0));
        super.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6.0f));
        super.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 10.0).add(Attributes.MOVEMENT_SPEED, 0.25);
    }
    
    @Override
    public LivingEntity getControllingPassenger() {
        if (this.isSaddled()) {
            final Entity firstPassenger = this.getFirstPassenger();
            if (firstPassenger instanceof final Player player) {
                if (player.isHolding(Items.CARROT_ON_A_STICK)) {
                    return player;
                }
            }
        }
        return super.getControllingPassenger();
    }
    
    @Override
    public boolean hasControllingPassenger() {
        if (this.isSaddled()) {
            final Entity firstPassenger = this.getFirstPassenger();
            if (firstPassenger instanceof final Player player) {
                if (player.isHolding(Items.CARROT_ON_A_STICK)) {
                    return true;
                }
            }
        }
        if (!super.hasControllingPassenger()) {
            return false;
        }
        return true;
    }
    
    @Override
    public void onSyncedDataUpdated(final EntityDataAccessor<?> key) {
        if (Pig.DATA_BOOST_TIME.equals(key) && this.level().isClientSide()) {
            this.steering.onSynced();
        }
        super.onSyncedDataUpdated(key);
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(Pig.DATA_BOOST_TIME, 0);
        builder.define(Pig.DATA_VARIANT_ID, VariantUtils.getDefaultOrAny(this.registryAccess(), PigVariants.DEFAULT));
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        VariantUtils.writeVariant(output, this.getVariant());
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        VariantUtils.readVariant(input, (ResourceKey<? extends Registry<Object>>)Registries.PIG_VARIANT).ifPresent(this::setVariant);
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return SoundEvents.PIG_AMBIENT;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.PIG_HURT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.PIG_DEATH;
    }
    
    @Override
    protected void playStepSound(final BlockPos pos, final BlockState block) {
        this.playSound(SoundEvents.PIG_STEP, 0.15f, 1.0f);
    }
    
    @Override
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        final boolean isFood = this.isFood(player.getItemInHand(hand));
        if (!isFood && this.isSaddled() && !this.isVehicle() && !player.isSecondaryUseActive()) {
            if (!this.level().isClientSide()) {
                player.startRiding(this);
            }
            return InteractionResult.SUCCESS;
        }
        final InteractionResult interactionResult = super.mobInteract(player, hand);
        if (!interactionResult.consumesAction()) {
            final ItemStack itemInHand = player.getItemInHand(hand);
            return this.isEquippableInSlot(itemInHand, EquipmentSlot.SADDLE) ? itemInHand.interactLivingEntity(player, this, hand) : InteractionResult.PASS;
        }
        return interactionResult;
    }
    
    @Override
    public boolean canUseSlot(final EquipmentSlot slot) {
        return (slot != EquipmentSlot.SADDLE) ? super.canUseSlot(slot) : (this.isAlive() && !this.isBaby());
    }
    
    @Override
    protected boolean canDispenserEquipIntoSlot(final EquipmentSlot slot) {
        return slot == EquipmentSlot.SADDLE || super.canDispenserEquipIntoSlot(slot);
    }
    
    @Override
    protected Holder<SoundEvent> getEquipSound(final EquipmentSlot slot, final ItemStack stack, final Equippable equippable) {
        return (slot == EquipmentSlot.SADDLE) ? SoundEvents.PIG_SADDLE : super.getEquipSound(slot, stack, equippable);
    }
    
    @Override
    public void thunderHit(final ServerLevel level, final LightningBolt lightning) {
        if (level.getDifficulty() != Difficulty.PEACEFUL) {
            final ZombifiedPiglin zombifiedPiglin = this.convertTo(EntityType.ZOMBIFIED_PIGLIN, ConversionParams.single(this, false, true), mob -> {
                if (!super.disableDefaultEquipmentPopulation) {
                    mob.populateDefaultEquipmentSlots(this.getRandom(), level.getCurrentDifficultyAt(this.blockPosition()));
                }
                mob.setPersistenceRequired();
                return;
            }, null, null);
            if (CraftEventFactory.callPigZapEvent(this, lightning, zombifiedPiglin).isCancelled()) {
                return;
            }
            level.addFreshEntity(zombifiedPiglin, CreatureSpawnEvent.SpawnReason.LIGHTNING);
            this.discard(EntityRemoveEvent.Cause.TRANSFORMATION);
            if (zombifiedPiglin == null) {
                super.thunderHit(level, lightning);
            }
        }
        else {
            super.thunderHit(level, lightning);
        }
    }
    
    @Override
    protected void tickRidden(final Player player, final Vec3 travelVector) {
        super.tickRidden(player, travelVector);
        this.setRot(player.getYRot(), player.getXRot() * 0.5f);
        final float yRot = this.getYRot();
        super.yHeadRot = yRot;
        super.yBodyRot = yRot;
        super.yRotO = yRot;
        this.steering.tickBoost();
    }
    
    @Override
    protected Vec3 getRiddenInput(final Player player, final Vec3 travelVector) {
        return new Vec3(0.0, 0.0, 1.0);
    }
    
    @Override
    protected float getRiddenSpeed(final Player player) {
        return (float)(this.getAttributeValue(Attributes.MOVEMENT_SPEED) * 0.225 * this.steering.boostFactor());
    }
    
    @Override
    public boolean boost() {
        return this.steering.boost(this.getRandom());
    }
    
    @Override
    public Pig getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        final Pig pig = EntityType.PIG.create(level, EntitySpawnReason.BREEDING);
        if (pig != null && partner instanceof Pig) {
            final Pig pig2 = (Pig)partner;
            pig.setVariant(super.random.nextBoolean() ? this.getVariant() : pig2.getVariant());
        }
        return pig;
    }
    
    @Override
    public boolean isFood(final ItemStack stack) {
        return stack.is(ItemTags.PIG_FOOD);
    }
    
    @Override
    public Vec3 getLeashOffset() {
        return new Vec3(0.0, 0.6f * this.getEyeHeight(), this.getBbWidth() * 0.4f);
    }
    
    public void setVariant(final Holder<PigVariant> variant) {
        super.entityData.set(Pig.DATA_VARIANT_ID, variant);
    }
    
    public Holder<PigVariant> getVariant() {
        return super.entityData.get(Pig.DATA_VARIANT_ID);
    }
    
    @Override
    public <T> T get(final DataComponentType<? extends T> component) {
        return (component == DataComponents.PIG_VARIANT) ? Entity.castComponentValue((DataComponentType<T>)component, this.getVariant()) : super.get(component);
    }
    
    @Override
    protected void applyImplicitComponents(final DataComponentGetter componentGetter) {
        this.applyImplicitComponentIfPresent(componentGetter, DataComponents.PIG_VARIANT);
        super.applyImplicitComponents(componentGetter);
    }
    
    @Override
    protected <T> boolean applyImplicitComponent(final DataComponentType<T> component, final T value) {
        if (component == DataComponents.PIG_VARIANT) {
            this.setVariant(Entity.castComponentValue(DataComponents.PIG_VARIANT, value));
            return true;
        }
        return super.applyImplicitComponent(component, value);
    }
    
    @Override
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, final SpawnGroupData spawnGroupData) {
        VariantUtils.selectVariantToSpawn(SpawnContext.create(level, this.blockPosition()), Registries.PIG_VARIANT).ifPresent(this::setVariant);
        return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
    }
    
    static {
        DATA_BOOST_TIME = SynchedEntityData.defineId(Pig.class, EntityDataSerializers.INT);
        DATA_VARIANT_ID = SynchedEntityData.defineId(Pig.class, EntityDataSerializers.PIG_VARIANT);
    }
}
