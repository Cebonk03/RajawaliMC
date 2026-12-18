// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.monster.piglin;

import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.ai.behavior.PositionTracker;
import net.minecraft.world.entity.ai.sensing.NearestLivingEntitySensor;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import java.util.List;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import com.mojang.serialization.Dynamic;
import java.util.Collection;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.VisibleForDebug;
import java.util.function.Supplier;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import java.util.HashSet;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import com.mojang.serialization.Codec;
import net.minecraft.world.item.Item;
import java.util.Set;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import com.google.common.collect.ImmutableList;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.resources.Identifier;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.npc.InventoryCarrier;
import net.minecraft.world.entity.monster.CrossbowAttackMob;

public class Piglin extends AbstractPiglin implements CrossbowAttackMob, InventoryCarrier
{
    public static final EntityDataAccessor<Boolean> DATA_BABY_ID;
    public static final EntityDataAccessor<Boolean> DATA_IS_CHARGING_CROSSBOW;
    public static final EntityDataAccessor<Boolean> DATA_IS_DANCING;
    private static final Identifier SPEED_MODIFIER_BABY_ID;
    private static final AttributeModifier SPEED_MODIFIER_BABY;
    private static final int MAX_HEALTH = 16;
    private static final float MOVEMENT_SPEED_WHEN_FIGHTING = 0.35f;
    private static final int ATTACK_DAMAGE = 5;
    private static final float CHANCE_OF_WEARING_EACH_ARMOUR_ITEM = 0.1f;
    private static final int MAX_PASSENGERS_ON_ONE_HOGLIN = 3;
    private static final float PROBABILITY_OF_SPAWNING_AS_BABY = 0.2f;
    private static final EntityDimensions BABY_DIMENSIONS;
    private static final double PROBABILITY_OF_SPAWNING_WITH_CROSSBOW_INSTEAD_OF_SWORD = 0.5;
    private static final boolean DEFAULT_IS_BABY = false;
    private static final boolean DEFAULT_CANNOT_HUNT = false;
    public final SimpleContainer inventory;
    public boolean cannotHunt;
    protected static final ImmutableList<SensorType<? extends Sensor<? super Piglin>>> SENSOR_TYPES;
    protected static final ImmutableList<MemoryModuleType<?>> MEMORY_TYPES;
    public Set<Item> allowedBarterItems;
    public Set<Item> interestItems;
    private static final Codec<Set<Item>> ITEM_SET_CODEC;
    
    public Piglin(final EntityType<? extends AbstractPiglin> type, final Level level) {
        super(type, level);
        this.inventory = new SimpleContainer(8);
        this.cannotHunt = false;
        this.allowedBarterItems = new HashSet<Item>();
        this.interestItems = new HashSet<Item>();
        super.xpReward = 5;
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("IsBaby", this.isBaby());
        output.putBoolean("CannotHunt", this.cannotHunt);
        this.writeInventoryToTag(output);
        output.store("Bukkit.BarterList", Piglin.ITEM_SET_CODEC, this.allowedBarterItems);
        output.store("Bukkit.InterestList", Piglin.ITEM_SET_CODEC, this.interestItems);
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setBaby(input.getBooleanOr("IsBaby", false));
        this.setCannotHunt(input.getBooleanOr("CannotHunt", false));
        this.readInventoryFromTag(input);
        this.allowedBarterItems = input.read("Bukkit.BarterList", Piglin.ITEM_SET_CODEC).orElseGet(HashSet::new);
        this.interestItems = input.read("Bukkit.InterestList", Piglin.ITEM_SET_CODEC).orElseGet(HashSet::new);
    }
    
    @VisibleForDebug
    @Override
    public SimpleContainer getInventory() {
        return this.inventory;
    }
    
    @Override
    protected void dropCustomDeathLoot(final ServerLevel level, final DamageSource damageSource, final boolean recentlyHit) {
        super.dropCustomDeathLoot(level, damageSource, recentlyHit);
        this.inventory.removeAllItems().forEach(itemStack -> this.spawnAtLocation(level, itemStack));
    }
    
    protected ItemStack addToInventory(final ItemStack stack) {
        return this.inventory.addItem(stack);
    }
    
    protected boolean canAddToInventory(final ItemStack stack) {
        return this.inventory.canAddItem(stack);
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(Piglin.DATA_BABY_ID, false);
        builder.define(Piglin.DATA_IS_CHARGING_CROSSBOW, false);
        builder.define(Piglin.DATA_IS_DANCING, false);
    }
    
    @Override
    public void onSyncedDataUpdated(final EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (Piglin.DATA_BABY_ID.equals(key)) {
            this.refreshDimensions();
        }
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 16.0).add(Attributes.MOVEMENT_SPEED, 0.3499999940395355).add(Attributes.ATTACK_DAMAGE, 5.0);
    }
    
    public static boolean checkPiglinSpawnRules(final EntityType<Piglin> entityType, final LevelAccessor level, final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
        return !level.getBlockState(pos.below()).is(Blocks.NETHER_WART_BLOCK);
    }
    
    @Override
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, final SpawnGroupData spawnGroupData) {
        final RandomSource random = level.getRandom();
        if (spawnReason != EntitySpawnReason.STRUCTURE) {
            if (random.nextFloat() < 0.2f) {
                this.setBaby(true);
            }
            else if (this.isAdult()) {
                this.setItemSlot(EquipmentSlot.MAINHAND, this.createSpawnWeapon());
            }
        }
        PiglinAi.initMemories(this, level.getRandom());
        if (!super.disableDefaultEquipmentPopulation) {
            this.populateDefaultEquipmentSlots(random, difficulty);
            this.populateDefaultEquipmentEnchantments(level, random, difficulty);
        }
        return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
    }
    
    @Override
    public boolean removeWhenFarAway(final double distanceToClosestPlayer) {
        return !this.isPersistenceRequired();
    }
    
    @Override
    protected void populateDefaultEquipmentSlots(final RandomSource random, final DifficultyInstance difficulty) {
        if (this.isAdult()) {
            this.maybeWearArmor(EquipmentSlot.HEAD, new ItemStack(Items.GOLDEN_HELMET), random);
            this.maybeWearArmor(EquipmentSlot.CHEST, new ItemStack(Items.GOLDEN_CHESTPLATE), random);
            this.maybeWearArmor(EquipmentSlot.LEGS, new ItemStack(Items.GOLDEN_LEGGINGS), random);
            this.maybeWearArmor(EquipmentSlot.FEET, new ItemStack(Items.GOLDEN_BOOTS), random);
        }
    }
    
    private void maybeWearArmor(final EquipmentSlot slot, final ItemStack stack, final RandomSource random) {
        if (random.nextFloat() < 0.1f) {
            this.setItemSlot(slot, stack);
        }
    }
    
    @Override
    protected Brain.Provider<Piglin> brainProvider() {
        return Brain.provider((Collection<? extends MemoryModuleType<?>>)Piglin.MEMORY_TYPES, (Collection<? extends SensorType<? extends Sensor<? super Piglin>>>)Piglin.SENSOR_TYPES);
    }
    
    @Override
    protected Brain<?> makeBrain(final Dynamic<?> dynamic) {
        return PiglinAi.makeBrain(this, this.brainProvider().makeBrain(dynamic));
    }
    
    @Override
    public Brain<Piglin> getBrain() {
        return (Brain<Piglin>)super.getBrain();
    }
    
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        final InteractionResult interactionResult = super.mobInteract(player, hand);
        if (interactionResult.consumesAction()) {
            return interactionResult;
        }
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            return PiglinAi.mobInteract(serverLevel, this, player, hand);
        }
        final boolean flag = PiglinAi.canAdmire(this, player.getItemInHand(hand)) && this.getArmPose() != PiglinArmPose.ADMIRING_ITEM;
        return flag ? InteractionResult.SUCCESS : InteractionResult.PASS;
    }
    
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        return this.isBaby() ? Piglin.BABY_DIMENSIONS : super.getDefaultDimensions(pose);
    }
    
    @Override
    public void setBaby(final boolean childZombie) {
        this.getEntityData().set(Piglin.DATA_BABY_ID, childZombie);
        if (!this.level().isClientSide()) {
            final AttributeInstance attribute = this.getAttribute(Attributes.MOVEMENT_SPEED);
            attribute.removeModifier(Piglin.SPEED_MODIFIER_BABY.id());
            if (childZombie) {
                attribute.addTransientModifier(Piglin.SPEED_MODIFIER_BABY);
            }
        }
    }
    
    @Override
    public boolean isBaby() {
        return this.getEntityData().get(Piglin.DATA_BABY_ID);
    }
    
    private void setCannotHunt(final boolean cannotHunt) {
        this.cannotHunt = cannotHunt;
    }
    
    @Override
    protected boolean canHunt() {
        return !this.cannotHunt;
    }
    
    @Override
    protected void customServerAiStep(final ServerLevel level) {
        this.getBrain().tick(level, this);
        PiglinAi.updateActivity(this);
        super.customServerAiStep(level);
    }
    
    @Override
    protected int getBaseExperienceReward(final ServerLevel level) {
        return super.xpReward;
    }
    
    @Override
    protected void finishConversion(final ServerLevel level) {
        PiglinAi.cancelAdmiring(level, this);
        super.forceDrops = true;
        this.inventory.removeAllItems().forEach(itemStack -> this.spawnAtLocation(level, itemStack));
        super.forceDrops = false;
        super.finishConversion(level);
    }
    
    private ItemStack createSpawnWeapon() {
        return (super.random.nextFloat() < 0.5) ? new ItemStack(Items.CROSSBOW) : new ItemStack((super.random.nextInt(10) == 0) ? Items.GOLDEN_SPEAR : Items.GOLDEN_SWORD);
    }
    
    @Override
    public TagKey<Item> getPreferredWeaponType() {
        return this.isBaby() ? null : ItemTags.PIGLIN_PREFERRED_WEAPONS;
    }
    
    public boolean isChargingCrossbow() {
        return super.entityData.get(Piglin.DATA_IS_CHARGING_CROSSBOW);
    }
    
    @Override
    public void setChargingCrossbow(final boolean isCharging) {
        super.entityData.set(Piglin.DATA_IS_CHARGING_CROSSBOW, isCharging);
    }
    
    @Override
    public void onCrossbowAttackPerformed() {
        super.noActionTime = 0;
    }
    
    @Override
    public PiglinArmPose getArmPose() {
        if (this.isDancing()) {
            return PiglinArmPose.DANCING;
        }
        if (PiglinAi.isLovedItem(this.getOffhandItem())) {
            return PiglinArmPose.ADMIRING_ITEM;
        }
        if (this.isAggressive() && this.isHoldingMeleeWeapon()) {
            return PiglinArmPose.ATTACKING_WITH_MELEE_WEAPON;
        }
        if (this.isChargingCrossbow()) {
            return PiglinArmPose.CROSSBOW_CHARGE;
        }
        return (this.isHolding(Items.CROSSBOW) && CrossbowItem.isCharged(this.getWeaponItem())) ? PiglinArmPose.CROSSBOW_HOLD : PiglinArmPose.DEFAULT;
    }
    
    public boolean isDancing() {
        return super.entityData.get(Piglin.DATA_IS_DANCING);
    }
    
    public void setDancing(final boolean dancing) {
        super.entityData.set(Piglin.DATA_IS_DANCING, dancing);
    }
    
    @Override
    public boolean hurtServer(final ServerLevel level, final DamageSource damageSource, final float amount) {
        final boolean flag = super.hurtServer(level, damageSource, amount);
        if (flag) {
            final Entity entity = damageSource.getEntity();
            if (entity instanceof final LivingEntity livingEntity) {
                PiglinAi.wasHurtBy(level, this, livingEntity);
            }
        }
        return flag;
    }
    
    @Override
    public void performRangedAttack(final LivingEntity target, final float distanceFactor) {
        this.performCrossbowAttack(this, 1.6f);
    }
    
    @Override
    public boolean canUseNonMeleeWeapon(final ItemStack stack) {
        return stack.getItem() == Items.CROSSBOW || stack.has(DataComponents.KINETIC_WEAPON);
    }
    
    protected void holdInMainHand(final ItemStack stack) {
        this.setItemSlotAndDropWhenKilled(EquipmentSlot.MAINHAND, stack);
    }
    
    protected void holdInOffHand(final ItemStack stack) {
        if (stack.is(PiglinAi.BARTERING_ITEM) || this.allowedBarterItems.contains(stack.getItem())) {
            this.setItemSlot(EquipmentSlot.OFFHAND, stack);
            this.setGuaranteedDrop(EquipmentSlot.OFFHAND);
        }
        else {
            this.setItemSlotAndDropWhenKilled(EquipmentSlot.OFFHAND, stack);
        }
    }
    
    @Override
    public boolean wantsToPickUp(final ServerLevel level, final ItemStack stack) {
        return level.getGameRules().get(GameRules.MOB_GRIEFING) && this.canPickUpLoot() && PiglinAi.wantsToPickup(this, stack);
    }
    
    protected boolean canReplaceCurrentItem(final ItemStack candidate) {
        final EquipmentSlot equipmentSlotForItem = this.getEquipmentSlotForItem(candidate);
        final ItemStack itemBySlot = this.getItemBySlot(equipmentSlotForItem);
        return this.canReplaceCurrentItem(candidate, itemBySlot, equipmentSlotForItem);
    }
    
    @Override
    protected boolean canReplaceCurrentItem(final ItemStack newItem, final ItemStack currentItem, final EquipmentSlot slot) {
        if (EnchantmentHelper.has(currentItem, EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE)) {
            return false;
        }
        final TagKey<Item> preferredWeaponType = this.getPreferredWeaponType();
        final boolean flag = PiglinAi.isLovedItem(newItem, this) || (preferredWeaponType != null && newItem.is(preferredWeaponType));
        final boolean flag2 = PiglinAi.isLovedItem(currentItem, this) || (preferredWeaponType != null && currentItem.is(preferredWeaponType));
        return (flag && !flag2) || ((flag || !flag2) && super.canReplaceCurrentItem(newItem, currentItem, slot));
    }
    
    @Override
    protected void pickUpItem(final ServerLevel level, final ItemEntity entity) {
        PiglinAi.pickUpItem(level, this, entity);
    }
    
    @Override
    public boolean startRiding(Entity entity, final boolean force, final boolean triggerEvents) {
        if (this.isBaby() && entity.getType() == EntityType.HOGLIN) {
            entity = this.getTopPassenger(entity, 3);
        }
        return super.startRiding(entity, force, triggerEvents);
    }
    
    private Entity getTopPassenger(final Entity vehicle, final int maxPosition) {
        final List<Entity> passengers = vehicle.getPassengers();
        return (maxPosition != 1 && !passengers.isEmpty()) ? this.getTopPassenger(passengers.getFirst(), maxPosition - 1) : vehicle;
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return this.level().isClientSide() ? null : PiglinAi.getSoundForCurrentActivity(this).orElse(null);
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.PIGLIN_HURT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.PIGLIN_DEATH;
    }
    
    @Override
    protected void playStepSound(final BlockPos pos, final BlockState block) {
        this.playSound(SoundEvents.PIGLIN_STEP, 0.15f, 1.0f);
    }
    
    @Override
    protected void playConvertedSound() {
        this.makeSound(SoundEvents.PIGLIN_CONVERTED_TO_ZOMBIFIED);
    }
    
    static {
        DATA_BABY_ID = SynchedEntityData.defineId(Piglin.class, EntityDataSerializers.BOOLEAN);
        DATA_IS_CHARGING_CROSSBOW = SynchedEntityData.defineId(Piglin.class, EntityDataSerializers.BOOLEAN);
        DATA_IS_DANCING = SynchedEntityData.defineId(Piglin.class, EntityDataSerializers.BOOLEAN);
        SPEED_MODIFIER_BABY_ID = Identifier.withDefaultNamespace("baby");
        SPEED_MODIFIER_BABY = new AttributeModifier(Piglin.SPEED_MODIFIER_BABY_ID, 0.20000000298023224, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        BABY_DIMENSIONS = EntityType.PIGLIN.getDimensions().scale(0.5f).withEyeHeight(0.97f);
        SENSOR_TYPES = ImmutableList.of(SensorType.NEAREST_LIVING_ENTITIES, (SensorType<NearestLivingEntitySensor<LivingEntity>>)SensorType.NEAREST_PLAYERS, (SensorType<NearestLivingEntitySensor<LivingEntity>>)SensorType.NEAREST_ITEMS, (SensorType<NearestLivingEntitySensor<LivingEntity>>)SensorType.HURT_BY, (SensorType<NearestLivingEntitySensor<LivingEntity>>)SensorType.PIGLIN_SPECIFIC_SENSOR);
        MEMORY_TYPES = ImmutableList.of(MemoryModuleType.LOOK_TARGET, (MemoryModuleType<PositionTracker>)MemoryModuleType.DOORS_TO_CLOSE, (MemoryModuleType<PositionTracker>)MemoryModuleType.NEAREST_LIVING_ENTITIES, (MemoryModuleType<PositionTracker>)MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, (MemoryModuleType<PositionTracker>)MemoryModuleType.NEAREST_VISIBLE_PLAYER, (MemoryModuleType<PositionTracker>)MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER, (MemoryModuleType<PositionTracker>)MemoryModuleType.NEAREST_VISIBLE_ADULT_PIGLINS, (MemoryModuleType<PositionTracker>)MemoryModuleType.NEARBY_ADULT_PIGLINS, (MemoryModuleType<PositionTracker>)MemoryModuleType.NEAREST_VISIBLE_WANTED_ITEM, (MemoryModuleType<PositionTracker>)MemoryModuleType.ITEM_PICKUP_COOLDOWN_TICKS, (MemoryModuleType<PositionTracker>)MemoryModuleType.HURT_BY, (MemoryModuleType<PositionTracker>)MemoryModuleType.HURT_BY_ENTITY, MemoryModuleType.WALK_TARGET, MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE, MemoryModuleType.ATTACK_TARGET, MemoryModuleType.ATTACK_COOLING_DOWN, MemoryModuleType.INTERACTION_TARGET, MemoryModuleType.PATH, MemoryModuleType.ANGRY_AT, MemoryModuleType.UNIVERSAL_ANGER, MemoryModuleType.AVOID_TARGET, MemoryModuleType.ADMIRING_ITEM, MemoryModuleType.TIME_TRYING_TO_REACH_ADMIRE_ITEM, MemoryModuleType.ADMIRING_DISABLED, MemoryModuleType.DISABLE_WALK_TO_ADMIRE_ITEM, MemoryModuleType.CELEBRATE_LOCATION, MemoryModuleType.DANCING, MemoryModuleType.HUNTED_RECENTLY, MemoryModuleType.NEAREST_VISIBLE_BABY_HOGLIN, MemoryModuleType.NEAREST_VISIBLE_NEMESIS, MemoryModuleType.NEAREST_VISIBLE_ZOMBIFIED, MemoryModuleType.RIDE_TARGET, MemoryModuleType.VISIBLE_ADULT_PIGLIN_COUNT, MemoryModuleType.VISIBLE_ADULT_HOGLIN_COUNT, MemoryModuleType.NEAREST_VISIBLE_HUNTABLE_HOGLIN, MemoryModuleType.NEAREST_TARGETABLE_PLAYER_NOT_WEARING_GOLD, MemoryModuleType.NEAREST_PLAYER_HOLDING_WANTED_ITEM, MemoryModuleType.ATE_RECENTLY, MemoryModuleType.NEAREST_REPELLENT, MemoryModuleType.SPEAR_FLEEING_TIME, MemoryModuleType.SPEAR_FLEEING_POSITION, MemoryModuleType.SPEAR_CHARGE_POSITION, MemoryModuleType.SPEAR_ENGAGE_TIME, MemoryModuleType.SPEAR_STATUS);
        ITEM_SET_CODEC = BuiltInRegistries.ITEM.byNameCodec().listOf().xmap((Function<? super List<Object>, ? extends Set<Item>>)HashSet::new, (Function<? super Set<Item>, ? extends List<Object>>)List::copyOf);
    }
}
