// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity;

import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.util.debug.DebugBrainDump;
import com.destroystokyo.paper.entity.ai.PaperCustomGoal;
import net.minecraft.util.debug.DebugGoalInfo;
import net.minecraft.util.debug.DebugPathInfo;
import net.minecraft.util.debug.DebugSubscriptions;
import net.minecraft.util.debug.DebugValueSource;
import com.google.common.annotations.VisibleForTesting;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.item.component.AttackRange;
import org.bukkit.event.entity.EntityUnleashEvent;
import net.minecraft.world.entity.monster.Enemy;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityTransformEvent;
import net.minecraft.core.Position;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.item.component.UseRemainder;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import java.util.Objects;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.item.enchantment.providers.VanillaEnchantmentProviders;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.DifficultyInstance;
import java.util.Map;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.LootParams;
import java.util.HashSet;
import java.util.function.Predicate;
import org.bukkit.Location;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.craftbukkit.entity.CraftHumanEntity;
import java.util.Arrays;
import java.util.ArrayList;
import org.bukkit.entity.HumanEntity;
import net.minecraft.world.ticks.ContainerSingleItem;
import net.minecraft.world.Container;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.item.enchantment.Enchantment;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.Set;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.tags.TagKey;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.entity.player.Player;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.event.entity.EntityRemoveEvent;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.item.Item;
import java.util.Iterator;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.gamerules.GameRules;
import io.papermc.paper.util.PaperCodecs;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.item.ItemStack;
import org.bukkit.event.entity.EntityTargetLivingEntityEvent;
import org.bukkit.craftbukkit.entity.CraftLivingEntity;
import org.bukkit.event.entity.EntityTargetEvent;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import io.papermc.paper.configuration.WorldConfiguration;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.Level;
import io.papermc.paper.configuration.type.DespawnRange;
import net.kyori.adventure.util.TriState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.resources.ResourceKey;
import java.util.Optional;
import net.minecraft.world.entity.ai.sensing.Sensing;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.control.JumpControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.resources.Identifier;
import java.util.List;
import net.minecraft.core.Vec3i;
import net.minecraft.network.syncher.EntityDataAccessor;

public abstract class Mob extends LivingEntity implements EquipmentUser, Leashable, Targeting
{
    public static final EntityDataAccessor<Byte> DATA_MOB_FLAGS_ID;
    private static final int MOB_FLAG_NO_AI = 1;
    private static final int MOB_FLAG_LEFTHANDED = 2;
    private static final int MOB_FLAG_AGGRESSIVE = 4;
    protected static final int PICKUP_REACH = 1;
    private static final Vec3i ITEM_PICKUP_REACH;
    private static final List<EquipmentSlot> EQUIPMENT_POPULATION_ORDER;
    public static final float MAX_WEARING_ARMOR_CHANCE = 0.15f;
    public static final float WEARING_ARMOR_UPGRADE_MATERIAL_CHANCE = 0.1087f;
    public static final float WEARING_ARMOR_UPGRADE_MATERIAL_ATTEMPTS = 3.0f;
    public static final float MAX_PICKUP_LOOT_CHANCE = 0.55f;
    public static final float MAX_ENCHANTED_ARMOR_CHANCE = 0.5f;
    public static final float MAX_ENCHANTED_WEAPON_CHANCE = 0.25f;
    public static final int UPDATE_GOAL_SELECTOR_EVERY_N_TICKS = 2;
    private static final double DEFAULT_ATTACK_REACH;
    private static final boolean DEFAULT_CAN_PICK_UP_LOOT = false;
    private static final boolean DEFAULT_PERSISTENCE_REQUIRED = false;
    private static final boolean DEFAULT_LEFT_HANDED = false;
    private static final boolean DEFAULT_NO_AI = false;
    protected static final Identifier RANDOM_SPAWN_BONUS_ID;
    public static final String TAG_DROP_CHANCES = "drop_chances";
    public static final String TAG_LEFT_HANDED = "LeftHanded";
    public static final String TAG_CAN_PICK_UP_LOOT = "CanPickUpLoot";
    public static final String TAG_NO_AI = "NoAI";
    public int ambientSoundTime;
    protected int xpReward;
    protected LookControl lookControl;
    protected MoveControl moveControl;
    protected JumpControl jumpControl;
    private final BodyRotationControl bodyRotationControl;
    protected PathNavigation navigation;
    public GoalSelector goalSelector;
    public FloatGoal goalFloat;
    public GoalSelector targetSelector;
    private LivingEntity target;
    private final Sensing sensing;
    private DropChances dropChances;
    private boolean canPickUpLoot;
    private boolean persistenceRequired;
    private final float[] pathfindingMalus;
    public Optional<ResourceKey<LootTable>> lootTable;
    public long lootTableSeed;
    private LeashData leashData;
    private BlockPos homePosition;
    private int homeRadius;
    public boolean aware;
    public TriState despawnInPeacefulOverride;
    public final DespawnRange cachedHardDespawnRange;
    public final DespawnRange cachedSoftDespawnRange;
    int inactiveTickDisableCounter;
    private int homeRadiusSquared;
    
    protected Mob(final EntityType<? extends Mob> type, final Level level) {
        super(type, level);
        this.dropChances = DropChances.DEFAULT;
        this.canPickUpLoot = false;
        this.persistenceRequired = false;
        this.pathfindingMalus = new float[PathType.VALUES.length];
        for (int itr = 0, len = this.pathfindingMalus.length; itr < len; ++itr) {
            this.pathfindingMalus[itr] = PathType.VALUES[itr].getMalus();
        }
        this.lootTable = Optional.empty();
        this.homePosition = BlockPos.ZERO;
        this.homeRadius = -1;
        this.aware = true;
        this.despawnInPeacefulOverride = TriState.NOT_SET;
        this.inactiveTickDisableCounter = 0;
        this.goalSelector = new GoalSelector();
        this.targetSelector = new GoalSelector();
        this.lookControl = new LookControl(this);
        this.moveControl = new MoveControl(this);
        this.jumpControl = new JumpControl(this);
        this.bodyRotationControl = this.createBodyControl();
        this.navigation = this.createNavigation(level);
        this.sensing = new Sensing(this);
        if (level instanceof ServerLevel && (type == null || !type.disableGoals)) {
            this.registerGoals();
        }
        final WorldConfiguration.Entities.Spawning.DespawnRangePair cachedDespawnRange = level.paperConfig().entities.spawning.despawnRanges.get((type == null) ? MobCategory.CREATURE : type.getCategory());
        this.cachedHardDespawnRange = cachedDespawnRange.hard();
        this.cachedSoftDespawnRange = cachedDespawnRange.soft();
    }
    
    public void setPersistenceRequired(final boolean persistenceRequired) {
        this.persistenceRequired = persistenceRequired;
    }
    
    protected void registerGoals() {
    }
    
    public static AttributeSupplier.Builder createMobAttributes() {
        return LivingEntity.createLivingAttributes().add(Attributes.FOLLOW_RANGE, 16.0);
    }
    
    protected PathNavigation createNavigation(final Level level) {
        return new GroundPathNavigation(this, level);
    }
    
    protected boolean shouldPassengersInheritMalus() {
        return false;
    }
    
    public float getPathfindingMalus(final PathType pathType) {
        final Entity controlledVehicle = this.getControlledVehicle();
        if (controlledVehicle instanceof final Mob mob) {
            if (mob.shouldPassengersInheritMalus()) {
                final Mob mob2 = mob;
                return mob2.pathfindingMalus[pathType.ordinal()];
            }
        }
        final Mob mob2 = this;
        return mob2.pathfindingMalus[pathType.ordinal()];
    }
    
    public void setPathfindingMalus(final PathType pathType, final float malus) {
        this.pathfindingMalus[pathType.ordinal()] = malus;
    }
    
    public void onPathfindingStart() {
    }
    
    public void onPathfindingDone() {
    }
    
    protected BodyRotationControl createBodyControl() {
        return new BodyRotationControl(this);
    }
    
    public LookControl getLookControl() {
        return this.lookControl;
    }
    
    @Override
    public void inactiveTick() {
        super.inactiveTick();
        final int priority = UniverseConfig.enableDAB ? Math.min(super.activatedPriority, 3) : 3;
        if (UniverseConfig.throttleInactiveGoalSelector && this.inactiveTickDisableCounter++ % 20 != 0 && this.goalSelector.inactiveTick(priority)) {
            this.goalSelector.tick();
        }
        if (this.targetSelector.inactiveTick(priority)) {
            this.targetSelector.tick();
        }
    }
    
    public MoveControl getMoveControl() {
        final Entity controlledVehicle = this.getControlledVehicle();
        MoveControl moveControl;
        if (controlledVehicle instanceof final Mob mob) {
            moveControl = mob.getMoveControl();
        }
        else {
            moveControl = this.moveControl;
        }
        return moveControl;
    }
    
    public JumpControl getJumpControl() {
        return this.jumpControl;
    }
    
    public PathNavigation getNavigation() {
        final Entity controlledVehicle = this.getControlledVehicle();
        PathNavigation pathNavigation;
        if (controlledVehicle instanceof final Mob mob) {
            pathNavigation = mob.getNavigation();
        }
        else {
            pathNavigation = this.navigation;
        }
        return pathNavigation;
    }
    
    @Override
    public LivingEntity getControllingPassenger() {
        final Entity firstPassenger = this.getFirstPassenger();
        if (!this.isNoAi() && firstPassenger instanceof Mob) {
            final Mob mob = (Mob)firstPassenger;
            if (firstPassenger.canControlVehicle()) {
                return mob;
            }
        }
        return null;
    }
    
    @Override
    public boolean hasControllingPassenger() {
        final Entity firstPassenger;
        return !this.isNoAi() && (firstPassenger = this.getFirstPassenger()) instanceof Mob && firstPassenger.canControlVehicle();
    }
    
    public Sensing getSensing() {
        return this.sensing;
    }
    
    @Override
    public LivingEntity getTarget() {
        return this.target;
    }
    
    protected final LivingEntity getTargetFromBrain() {
        return this.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).orElse(null);
    }
    
    public void setTarget(final LivingEntity target) {
        this.setTarget(target, EntityTargetEvent.TargetReason.UNKNOWN);
    }
    
    public boolean setTarget(LivingEntity target, EntityTargetEvent.TargetReason reason) {
        if (this.getTarget() == target) {
            return false;
        }
        if (reason != null) {
            if (reason == EntityTargetEvent.TargetReason.UNKNOWN && this.getTarget() != null && target == null) {
                reason = (this.getTarget().isAlive() ? EntityTargetEvent.TargetReason.FORGOT_TARGET : EntityTargetEvent.TargetReason.TARGET_DIED);
            }
            if (reason == EntityTargetEvent.TargetReason.UNKNOWN) {
                this.level().getCraftServer().getLogger().log(java.util.logging.Level.WARNING, "Unknown target reason, please report on the issue tracker", new Exception());
            }
            CraftLivingEntity ctarget = null;
            if (target != null) {
                ctarget = (CraftLivingEntity)target.getBukkitEntity();
            }
            final EntityTargetLivingEntityEvent event = new EntityTargetLivingEntityEvent(this.getBukkitEntity(), ctarget, reason);
            if (!event.callEvent()) {
                return false;
            }
            if (event.getTarget() != null) {
                target = ((CraftLivingEntity)event.getTarget()).getHandle();
            }
            else {
                target = null;
            }
        }
        this.target = target;
        return true;
    }
    
    @Override
    public boolean canAttackType(final EntityType<?> type) {
        return type != EntityType.GHAST;
    }
    
    public boolean canUseNonMeleeWeapon(final ItemStack stack) {
        return false;
    }
    
    public void ate() {
        this.gameEvent(GameEvent.EAT);
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(Mob.DATA_MOB_FLAGS_ID, (Byte)0);
    }
    
    public int getAmbientSoundInterval() {
        return 80;
    }
    
    public void playAmbientSound() {
        this.makeSound(this.getAmbientSound());
    }
    
    @Override
    public void baseTick() {
        super.baseTick();
        if (this.isAlive() && super.random.nextInt(1000) < this.ambientSoundTime++) {
            this.resetAmbientSoundTime();
            this.playAmbientSound();
        }
    }
    
    @Override
    protected void playHurtSound(final DamageSource damageSource) {
        this.resetAmbientSoundTime();
        super.playHurtSound(damageSource);
    }
    
    private void resetAmbientSoundTime() {
        this.ambientSoundTime = -this.getAmbientSoundInterval();
    }
    
    @Override
    protected int getBaseExperienceReward(final ServerLevel level) {
        if (this.xpReward > 0) {
            int i = this.xpReward;
            for (final EquipmentSlot equipmentSlot : EquipmentSlot.VALUES) {
                if (equipmentSlot.canIncreaseExperience()) {
                    final ItemStack itemBySlot = this.getItemBySlot(equipmentSlot);
                    if (!itemBySlot.isEmpty() && this.dropChances.byEquipment(equipmentSlot) <= 1.0f) {
                        i += 1 + super.random.nextInt(3);
                    }
                }
            }
            return i;
        }
        return this.xpReward;
    }
    
    public void spawnAnim() {
        if (this.level().isClientSide()) {
            this.makePoofParticles();
        }
        else {
            this.level().broadcastEntityEvent(this, (byte)20);
        }
    }
    
    @Override
    public void handleEntityEvent(final byte id) {
        if (id == 20) {
            this.spawnAnim();
        }
        else {
            super.handleEntityEvent(id);
        }
    }
    
    @Override
    public void tick() {
        super.tick();
        if (super.tickCount % 5 == 0) {
            this.updateControlFlags();
        }
    }
    
    protected void updateControlFlags() {
        final boolean flag = !(this.getControllingPassenger() instanceof Mob);
        final boolean flag2 = !(this.getVehicle() instanceof AbstractBoat);
        this.goalSelector.setControlFlag(Goal.Flag.MOVE, flag);
        this.goalSelector.setControlFlag(Goal.Flag.JUMP, flag && flag2);
        this.goalSelector.setControlFlag(Goal.Flag.LOOK, flag);
    }
    
    @Override
    protected void tickHeadTurn(final float yBodyRot) {
        this.bodyRotationControl.clientTick();
    }
    
    public SoundEvent getAmbientSound() {
        return null;
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("CanPickUpLoot", this.canPickUpLoot());
        output.putBoolean("PersistenceRequired", this.persistenceRequired);
        if (!this.dropChances.equals(DropChances.DEFAULT)) {
            output.store("drop_chances", DropChances.CODEC, this.dropChances);
        }
        this.writeLeashData(output, this.leashData);
        if (this.hasHome()) {
            output.putInt("home_radius", this.homeRadius);
            output.store("home_pos", BlockPos.CODEC, this.homePosition);
        }
        output.putBoolean("LeftHanded", this.isLeftHanded());
        this.lootTable.ifPresent(resourceKey -> output.store("DeathLootTable", LootTable.KEY_CODEC, resourceKey));
        if (this.lootTableSeed != 0L) {
            output.putLong("DeathLootTableSeed", this.lootTableSeed);
        }
        if (this.isNoAi()) {
            output.putBoolean("NoAI", this.isNoAi());
        }
        output.putBoolean("Bukkit.Aware", this.aware);
        if (this.despawnInPeacefulOverride != TriState.NOT_SET) {
            output.putString("Paper.DespawnInPeacefulOverride", this.despawnInPeacefulOverride.name());
        }
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        final boolean canPickUpLoot = input.getBooleanOr("CanPickUpLoot", false);
        if (Entity.isLevelAtLeast(input, 1) || canPickUpLoot) {
            this.setCanPickUpLoot(canPickUpLoot);
        }
        final boolean persistenceRequired = input.getBooleanOr("PersistenceRequired", false);
        if (Entity.isLevelAtLeast(input, 1) || persistenceRequired) {
            this.persistenceRequired = persistenceRequired;
        }
        this.dropChances = input.read("drop_chances", DropChances.CODEC).orElse(DropChances.DEFAULT);
        this.readLeashData(input);
        this.homeRadius = input.getIntOr("home_radius", -1);
        if (this.homeRadius >= 0) {
            this.homePosition = input.read("home_pos", BlockPos.CODEC).orElse(BlockPos.ZERO);
            this.homeRadiusSquared = this.homeRadius * this.homeRadius;
        }
        this.setLeftHanded(input.getBooleanOr("LeftHanded", false));
        this.lootTable = input.read("DeathLootTable", LootTable.KEY_CODEC);
        this.lootTableSeed = input.getLongOr("DeathLootTableSeed", 0L);
        this.setNoAi(input.getBooleanOr("NoAI", false));
        this.aware = input.getBooleanOr("Bukkit.Aware", true);
        this.despawnInPeacefulOverride = readDespawnInPeacefulOverride(input);
    }
    
    public static TriState readDespawnInPeacefulOverride(final ValueInput input) {
        return input.read("Paper.DespawnInPeacefulOverride", PaperCodecs.TRI_STATE_CODEC).orElse(TriState.NOT_SET);
    }
    
    @Override
    protected void dropFromLootTable(final ServerLevel level, final DamageSource damageSource, final boolean playerKill) {
        super.dropFromLootTable(level, damageSource, playerKill);
        this.lootTable = Optional.empty();
    }
    
    @Override
    public final Optional<ResourceKey<LootTable>> getLootTable() {
        return this.lootTable.isPresent() ? this.lootTable : super.getLootTable();
    }
    
    @Override
    public long getLootTableSeed() {
        return this.lootTableSeed;
    }
    
    public void setZza(final float amount) {
        super.zza = amount;
    }
    
    public void setYya(final float amount) {
        super.yya = amount;
    }
    
    public void setXxa(final float amount) {
        super.xxa = amount;
    }
    
    @Override
    public void setSpeed(final float speed) {
        super.setSpeed(speed);
        this.setZza(speed);
    }
    
    public void stopInPlace() {
        this.getNavigation().stop();
        this.setXxa(0.0f);
        this.setYya(0.0f);
        this.setSpeed(0.0f);
        this.setDeltaMovement(0.0, 0.0, 0.0);
        this.resetAngularLeashMomentum();
    }
    
    @Override
    public void aiStep() {
        super.aiStep();
        if (this.getType().canBurnInDayLight) {
            this.burnUndead();
        }
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            if (this.canPickUpLoot() && this.isAlive() && !super.dead && serverLevel.getGameRules().get(GameRules.MOB_GRIEFING)) {
                final Vec3i pickupReach = this.getPickupReach();
                for (final ItemEntity itemEntity : this.level().getEntitiesOfClass(ItemEntity.class, this.getBoundingBox().inflate(pickupReach.getX(), pickupReach.getY(), pickupReach.getZ()))) {
                    if (!itemEntity.isRemoved() && !itemEntity.getItem().isEmpty() && !itemEntity.hasPickUpDelay() && this.wantsToPickUp(serverLevel, itemEntity.getItem())) {
                        if (!itemEntity.canMobPickup) {
                            continue;
                        }
                        this.pickUpItem(serverLevel, itemEntity);
                    }
                }
            }
        }
    }
    
    protected EquipmentSlot sunProtectionSlot() {
        return EquipmentSlot.HEAD;
    }
    
    private void burnUndead() {
        if (this.isAlive() && this.isSunBurnTick()) {
            final EquipmentSlot equipmentSlot = this.sunProtectionSlot();
            final ItemStack itemBySlot = this.getItemBySlot(equipmentSlot);
            if (!itemBySlot.isEmpty()) {
                if (itemBySlot.isDamageableItem()) {
                    final Item item = itemBySlot.getItem();
                    itemBySlot.setDamageValue(itemBySlot.getDamageValue() + super.random.nextInt(2));
                    if (itemBySlot.getDamageValue() >= itemBySlot.getMaxDamage()) {
                        this.onEquippedItemBroken(item, equipmentSlot);
                        this.setItemSlot(equipmentSlot, ItemStack.EMPTY);
                    }
                }
            }
            else {
                this.igniteForSeconds(8.0f);
            }
        }
    }
    
    public boolean isSunBurnTick() {
        final boolean flag = this.isInWaterOrRain() || super.isInPowderSnow || super.wasInPowderSnow;
        if (!flag && this.level().environmentAttributes().getValue(EnvironmentAttributes.MONSTERS_BURN, this.position())) {
            final float lightLevelDependentMagicValue = this.getLightLevelDependentMagicValue();
            if (lightLevelDependentMagicValue > 0.5f && super.random.nextFloat() * 30.0f < (lightLevelDependentMagicValue - 0.4f) * 2.0f && this.level().canSeeSky(BlockPos.containing(this.getX(), this.getEyeY(), this.getZ()))) {
                return true;
            }
        }
        return false;
    }
    
    protected Vec3i getPickupReach() {
        return Mob.ITEM_PICKUP_REACH;
    }
    
    protected void pickUpItem(final ServerLevel level, final ItemEntity entity) {
        final ItemStack item = entity.getItem();
        final ItemStack itemStack = this.equipItemIfPossible(level, item.copy(), entity);
        if (!itemStack.isEmpty()) {
            this.onItemPickup(entity);
            this.take(entity, itemStack.getCount());
            item.shrink(itemStack.getCount());
            if (item.isEmpty()) {
                entity.discard(EntityRemoveEvent.Cause.PICKUP);
            }
        }
    }
    
    public ItemStack equipItemIfPossible(final ServerLevel level, final ItemStack stack) {
        return this.equipItemIfPossible(level, stack, null);
    }
    
    public ItemStack equipItemIfPossible(final ServerLevel level, final ItemStack stack, final ItemEntity entity) {
        EquipmentSlot equipmentSlotForItem = this.getEquipmentSlotForItem(stack);
        if (!this.isEquippableInSlot(stack, equipmentSlotForItem)) {
            return ItemStack.EMPTY;
        }
        ItemStack itemBySlot = this.getItemBySlot(equipmentSlotForItem);
        boolean canReplaceCurrentItem = this.canReplaceCurrentItem(stack, itemBySlot, equipmentSlotForItem);
        if (equipmentSlotForItem.isArmor() && !canReplaceCurrentItem) {
            equipmentSlotForItem = EquipmentSlot.MAINHAND;
            itemBySlot = this.getItemBySlot(equipmentSlotForItem);
            canReplaceCurrentItem = itemBySlot.isEmpty();
        }
        boolean canPickup = canReplaceCurrentItem && this.canHoldItem(stack);
        if (entity != null) {
            canPickup = !CraftEventFactory.callEntityPickupItemEvent(this, entity, 0, !canPickup).isCancelled();
        }
        if (canPickup) {
            final double d = this.dropChances.byEquipment(equipmentSlotForItem);
            if (!itemBySlot.isEmpty() && Math.max(super.random.nextFloat() - 0.1f, 0.0f) < d) {
                super.forceDrops = true;
                this.spawnAtLocation(level, itemBySlot);
                super.forceDrops = false;
            }
            final ItemStack itemStack = equipmentSlotForItem.limit(stack);
            this.setItemSlotAndDropWhenKilled(equipmentSlotForItem, itemStack);
            return itemStack;
        }
        return ItemStack.EMPTY;
    }
    
    protected void setItemSlotAndDropWhenKilled(final EquipmentSlot slot, final ItemStack stack) {
        this.setItemSlot(slot, stack);
        this.setGuaranteedDrop(slot);
        this.persistenceRequired = true;
    }
    
    protected boolean canShearEquipment(final Player player) {
        return !this.isVehicle();
    }
    
    public void setGuaranteedDrop(final EquipmentSlot slot) {
        this.dropChances = this.dropChances.withGuaranteedDrop(slot);
    }
    
    protected boolean canReplaceCurrentItem(final ItemStack newItem, final ItemStack currentItem, final EquipmentSlot slot) {
        return currentItem.isEmpty() || (slot.isArmor() ? this.compareArmor(newItem, currentItem, slot) : (slot == EquipmentSlot.MAINHAND && this.compareWeapons(newItem, currentItem, slot)));
    }
    
    private boolean compareArmor(final ItemStack newItem, final ItemStack currentItem, final EquipmentSlot slot) {
        if (EnchantmentHelper.has(currentItem, EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE)) {
            return false;
        }
        final double approximateAttributeWith = this.getApproximateAttributeWith(newItem, Attributes.ARMOR, slot);
        final double approximateAttributeWith2 = this.getApproximateAttributeWith(currentItem, Attributes.ARMOR, slot);
        final double approximateAttributeWith3 = this.getApproximateAttributeWith(newItem, Attributes.ARMOR_TOUGHNESS, slot);
        final double approximateAttributeWith4 = this.getApproximateAttributeWith(currentItem, Attributes.ARMOR_TOUGHNESS, slot);
        if (approximateAttributeWith != approximateAttributeWith2) {
            return approximateAttributeWith > approximateAttributeWith2;
        }
        return (approximateAttributeWith3 != approximateAttributeWith4) ? (approximateAttributeWith3 > approximateAttributeWith4) : this.canReplaceEqualItem(newItem, currentItem);
    }
    
    private boolean compareWeapons(final ItemStack newItem, final ItemStack currentItem, final EquipmentSlot slot) {
        final TagKey<Item> preferredWeaponType = this.getPreferredWeaponType();
        if (preferredWeaponType != null) {
            if (currentItem.is(preferredWeaponType) && !newItem.is(preferredWeaponType)) {
                return false;
            }
            if (!currentItem.is(preferredWeaponType) && newItem.is(preferredWeaponType)) {
                return true;
            }
        }
        final double approximateAttributeWith = this.getApproximateAttributeWith(newItem, Attributes.ATTACK_DAMAGE, slot);
        final double approximateAttributeWith2 = this.getApproximateAttributeWith(currentItem, Attributes.ATTACK_DAMAGE, slot);
        return (approximateAttributeWith != approximateAttributeWith2) ? (approximateAttributeWith > approximateAttributeWith2) : this.canReplaceEqualItem(newItem, currentItem);
    }
    
    private double getApproximateAttributeWith(final ItemStack item, final Holder<Attribute> attribute, final EquipmentSlot slot) {
        final double d = this.getAttributes().hasAttribute(attribute) ? this.getAttributeBaseValue(attribute) : 0.0;
        final ItemAttributeModifiers itemAttributeModifiers = item.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        return itemAttributeModifiers.compute(attribute, d, slot);
    }
    
    public boolean canReplaceEqualItem(final ItemStack candidate, final ItemStack existing) {
        final Set<Object2IntMap.Entry<Holder<Enchantment>>> set = existing.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY).entrySet();
        final Set<Object2IntMap.Entry<Holder<Enchantment>>> set2 = candidate.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY).entrySet();
        if (set2.size() != set.size()) {
            return set2.size() > set.size();
        }
        final int damageValue = candidate.getDamageValue();
        final int damageValue2 = existing.getDamageValue();
        return (damageValue != damageValue2) ? (damageValue < damageValue2) : (candidate.has(DataComponents.CUSTOM_NAME) && !existing.has(DataComponents.CUSTOM_NAME));
    }
    
    public boolean canHoldItem(final ItemStack stack) {
        return true;
    }
    
    public boolean wantsToPickUp(final ServerLevel level, final ItemStack stack) {
        return this.canHoldItem(stack);
    }
    
    public TagKey<Item> getPreferredWeaponType() {
        return null;
    }
    
    public boolean removeWhenFarAway(final double distanceToClosestPlayer) {
        return true;
    }
    
    public boolean requiresCustomPersistence() {
        return this.isPassenger();
    }
    
    public final boolean shouldDespawnInPeaceful() {
        return this.despawnInPeacefulOverride.toBooleanOrElse(!this.getType().isTypeAllowedInPeaceful());
    }
    
    @Override
    public void checkDespawn() {
        if (this.level().getDifficulty() == Difficulty.PEACEFUL && this.shouldDespawnInPeaceful()) {
            this.discard(EntityRemoveEvent.Cause.DESPAWN);
        }
        else if (!this.isPersistenceRequired() && !this.requiresCustomPersistence()) {
            this.level().despawnMap.checkDespawn(this);
        }
        else {
            super.noActionTime = 0;
        }
    }
    
    @Override
    protected final void serverAiStep() {
        ++super.noActionTime;
        if (!this.aware || UniverseConfig.disableEntityAI) {
            if (this.goalFloat != null) {
                if (this.goalFloat.canUse()) {
                    this.goalFloat.tick();
                }
                this.getJumpControl().tick();
            }
            return;
        }
        this.sensing.tick();
        final int i = super.tickCount + this.getId();
        if (i % 2 != 0 && super.tickCount > 1) {
            if (this.targetSelector.inactiveTick(super.activatedPriority)) {
                this.targetSelector.tickRunningGoals(false);
            }
            if (this.goalSelector.inactiveTick(super.activatedPriority)) {
                this.goalSelector.tickRunningGoals(false);
            }
        }
        else {
            if (this.targetSelector.inactiveTick(super.activatedPriority)) {
                this.targetSelector.tick();
            }
            if (this.goalSelector.inactiveTick(super.activatedPriority)) {
                this.goalSelector.tick();
            }
        }
        this.navigation.tick();
        this.customServerAiStep((ServerLevel)this.level());
        this.moveControl.tick();
        this.lookControl.tick();
        this.jumpControl.tick();
    }
    
    protected void customServerAiStep(final ServerLevel level) {
    }
    
    public int getMaxHeadXRot() {
        return 40;
    }
    
    public int getMaxHeadYRot() {
        return 75;
    }
    
    protected void clampHeadRotationToBody() {
        final float f = (float)this.getMaxHeadYRot();
        final float yHeadRot = this.getYHeadRot();
        final float f2 = Mth.wrapDegrees(super.yBodyRot - yHeadRot);
        final float f3 = Mth.clamp(Mth.wrapDegrees(super.yBodyRot - yHeadRot), -f, f);
        final float f4 = yHeadRot + f2 - f3;
        this.setYHeadRot(f4);
    }
    
    public int getHeadRotSpeed() {
        return 10;
    }
    
    public void lookAt(final Entity entity, final float maxYRotIncrease, final float maxXRotIncrease) {
        final double d = entity.getX() - this.getX();
        final double d2 = entity.getZ() - this.getZ();
        double d3;
        if (entity instanceof final LivingEntity livingEntity) {
            d3 = livingEntity.getEyeY() - this.getEyeY();
        }
        else {
            d3 = (entity.getBoundingBox().minY + entity.getBoundingBox().maxY) / 2.0 - this.getEyeY();
        }
        final double squareRoot = Math.sqrt(d * d + d2 * d2);
        final float f = (float)(Mth.atan2(d2, d) * 180.0 / 3.1415927410125732) - 90.0f;
        final float f2 = (float)(-(Mth.atan2(d3, squareRoot) * 180.0 / 3.1415927410125732));
        this.setXRot(this.rotlerp(this.getXRot(), f2, maxXRotIncrease));
        this.setYRot(this.rotlerp(this.getYRot(), f, maxYRotIncrease));
    }
    
    private float rotlerp(final float angle, final float targetAngle, final float maxIncrease) {
        float f = Mth.wrapDegrees(targetAngle - angle);
        if (f > maxIncrease) {
            f = maxIncrease;
        }
        if (f < -maxIncrease) {
            f = -maxIncrease;
        }
        return angle + f;
    }
    
    public static boolean checkMobSpawnRules(final EntityType<? extends Mob> entityType, final LevelAccessor level, final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
        final BlockPos blockPos = pos.below();
        return EntitySpawnReason.isSpawner(spawnReason) || level.getBlockState(blockPos).isValidSpawn(level, blockPos, entityType);
    }
    
    public boolean checkSpawnRules(final LevelAccessor level, final EntitySpawnReason spawnReason) {
        return true;
    }
    
    public boolean checkSpawnObstruction(final LevelReader level) {
        return !level.containsAnyLiquid(this.getBoundingBox()) && level.isUnobstructed(this);
    }
    
    public int getMaxSpawnClusterSize() {
        return 4;
    }
    
    public boolean isMaxGroupSizeReached(final int size) {
        return false;
    }
    
    @Override
    public int getMaxFallDistance() {
        if (this.getTarget() == null) {
            return this.getComfortableFallDistance(0.0f);
        }
        int i = (int)(this.getHealth() - this.getMaxHealth() * 0.33f);
        i -= (3 - this.level().getDifficulty().getId()) * 4;
        if (i < 0) {
            i = 0;
        }
        return this.getComfortableFallDistance((float)i);
    }
    
    public ItemStack getBodyArmorItem() {
        return this.getItemBySlot(EquipmentSlot.BODY);
    }
    
    public boolean isSaddled() {
        return this.hasValidEquippableItemForSlot(EquipmentSlot.SADDLE);
    }
    
    public boolean isWearingBodyArmor() {
        return this.hasValidEquippableItemForSlot(EquipmentSlot.BODY);
    }
    
    private boolean hasValidEquippableItemForSlot(final EquipmentSlot slot) {
        return this.hasItemInSlot(slot) && this.isEquippableInSlot(this.getItemBySlot(slot), slot);
    }
    
    public void setBodyArmorItem(final ItemStack stack) {
        this.setItemSlotAndDropWhenKilled(EquipmentSlot.BODY, stack);
    }
    
    public Container createEquipmentSlotContainer(final EquipmentSlot slot) {
        return new ContainerSingleItem() {
            private final List<HumanEntity> viewers = new ArrayList<HumanEntity>();
            private int maxStackSize = 99;
            
            @Override
            public ItemStack getTheItem() {
                return Mob.this.getItemBySlot(slot);
            }
            
            @Override
            public void setTheItem(final ItemStack item) {
                Mob.this.setItemSlot(slot, item);
                if (!item.isEmpty()) {
                    Mob.this.setGuaranteedDrop(slot);
                    Mob.this.setPersistenceRequired();
                }
            }
            
            @Override
            public void setChanged() {
            }
            
            @Override
            public boolean stillValid(final Player player) {
                return player.getVehicle() == Mob.this || player.isWithinEntityInteractionRange(Mob.this, 4.0);
            }
            
            @Override
            public boolean stillValid() {
                return !Mob.this.isRemoved();
            }
            
            @Override
            public int getMaxStackSize() {
                return this.maxStackSize;
            }
            
            @Override
            public List<ItemStack> getContents() {
                return Arrays.asList(this.getTheItem());
            }
            
            @Override
            public void onOpen(final CraftHumanEntity player) {
                this.viewers.add(player);
            }
            
            @Override
            public void onClose(final CraftHumanEntity player) {
                this.viewers.remove(player);
            }
            
            @Override
            public List<HumanEntity> getViewers() {
                return this.viewers;
            }
            
            @Override
            public InventoryHolder getOwner() {
                final CraftEntity bukkitEntity = Mob.this.getBukkitEntity();
                if (bukkitEntity instanceof final InventoryHolder inventoryHolder) {
                    return inventoryHolder;
                }
                return null;
            }
            
            @Override
            public void setMaxStackSize(final int size) {
                this.maxStackSize = size;
            }
            
            @Override
            public Location getLocation() {
                return Mob.this.getBukkitEntity().getLocation();
            }
        };
    }
    
    protected boolean shouldSkipLoot(final EquipmentSlot slot) {
        return false;
    }
    
    @Override
    protected void dropCustomDeathLoot(final ServerLevel level, final DamageSource damageSource, final boolean recentlyHit) {
        super.dropCustomDeathLoot(level, damageSource, recentlyHit);
        for (final EquipmentSlot equipmentSlot : EquipmentSlot.VALUES) {
            if (!this.shouldSkipLoot(equipmentSlot)) {
                final ItemStack itemBySlot = this.getItemBySlot(equipmentSlot);
                float f = this.dropChances.byEquipment(equipmentSlot);
                if (f != 0.0f) {
                    final boolean isPreserved = this.dropChances.isPreserved(equipmentSlot);
                    final Entity entity = damageSource.getEntity();
                    if (entity instanceof final LivingEntity livingEntity) {
                        final Level level2 = this.level();
                        if (level2 instanceof final ServerLevel serverLevel) {
                            f = EnchantmentHelper.processEquipmentDropChance(serverLevel, livingEntity, damageSource, f);
                        }
                    }
                    if (!itemBySlot.isEmpty() && !EnchantmentHelper.has(itemBySlot, EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP) && (recentlyHit || isPreserved) && super.random.nextFloat() < f) {
                        if (!isPreserved && itemBySlot.isDamageableItem()) {
                            itemBySlot.setDamageValue(itemBySlot.getMaxDamage() - super.random.nextInt(1 + super.random.nextInt(Math.max(itemBySlot.getMaxDamage() - 3, 1))));
                        }
                        this.spawnAtLocation(level, itemBySlot);
                        if (super.clearEquipmentSlots) {
                            this.setItemSlot(equipmentSlot, ItemStack.EMPTY);
                        }
                        else {
                            super.clearedEquipmentSlots.add(equipmentSlot);
                        }
                    }
                }
            }
        }
    }
    
    public DropChances getDropChances() {
        return this.dropChances;
    }
    
    public void dropPreservedEquipment(final ServerLevel level) {
        this.dropPreservedEquipment(level, itemStack -> true);
    }
    
    public Set<EquipmentSlot> dropPreservedEquipment(final ServerLevel level, final Predicate<ItemStack> filter) {
        final Set<EquipmentSlot> set = new HashSet<EquipmentSlot>();
        for (final EquipmentSlot equipmentSlot : EquipmentSlot.VALUES) {
            final ItemStack itemBySlot = this.getItemBySlot(equipmentSlot);
            if (!itemBySlot.isEmpty()) {
                if (!filter.test(itemBySlot)) {
                    set.add(equipmentSlot);
                }
                else if (this.dropChances.isPreserved(equipmentSlot)) {
                    this.setItemSlot(equipmentSlot, ItemStack.EMPTY);
                    super.forceDrops = true;
                    this.spawnAtLocation(level, itemBySlot);
                    super.forceDrops = false;
                }
            }
        }
        return set;
    }
    
    private LootParams createEquipmentParams(final ServerLevel level) {
        return new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, this.position()).withParameter(LootContextParams.THIS_ENTITY, this).create(LootContextParamSets.EQUIPMENT);
    }
    
    public void equip(final EquipmentTable equipmentTable) {
        this.equip(equipmentTable.lootTable(), equipmentTable.slotDropChances());
    }
    
    public void equip(final ResourceKey<LootTable> equipmentLootTable, final Map<EquipmentSlot, Float> slotDropChances) {
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            this.equip(equipmentLootTable, this.createEquipmentParams(serverLevel), slotDropChances);
        }
    }
    
    protected void populateDefaultEquipmentSlots(final RandomSource random, final DifficultyInstance difficulty) {
        if (random.nextFloat() < 0.15f * difficulty.getSpecialMultiplier()) {
            int randomInt = random.nextInt(3);
            for (int i = 1; i <= 3.0f; ++i) {
                if (random.nextFloat() < 0.1087f) {
                    ++randomInt;
                }
            }
            final float f = (this.level().getDifficulty() == Difficulty.HARD) ? 0.1f : 0.25f;
            boolean flag = true;
            for (final EquipmentSlot equipmentSlot : Mob.EQUIPMENT_POPULATION_ORDER) {
                final ItemStack itemBySlot = this.getItemBySlot(equipmentSlot);
                if (!flag && random.nextFloat() < f) {
                    break;
                }
                flag = false;
                if (!itemBySlot.isEmpty()) {
                    continue;
                }
                final Item equipmentForSlot = getEquipmentForSlot(equipmentSlot, randomInt);
                if (equipmentForSlot == null) {
                    continue;
                }
                this.setItemSlot(equipmentSlot, new ItemStack(equipmentForSlot));
            }
        }
    }
    
    public static Item getEquipmentForSlot(final EquipmentSlot slot, final int chance) {
        switch (slot) {
            case HEAD: {
                if (chance == 0) {
                    return Items.LEATHER_HELMET;
                }
                if (chance == 1) {
                    return Items.COPPER_HELMET;
                }
                if (chance == 2) {
                    return Items.GOLDEN_HELMET;
                }
                if (chance == 3) {
                    return Items.CHAINMAIL_HELMET;
                }
                if (chance == 4) {
                    return Items.IRON_HELMET;
                }
                if (chance == 5) {
                    return Items.DIAMOND_HELMET;
                }
            }
            case CHEST: {
                if (chance == 0) {
                    return Items.LEATHER_CHESTPLATE;
                }
                if (chance == 1) {
                    return Items.COPPER_CHESTPLATE;
                }
                if (chance == 2) {
                    return Items.GOLDEN_CHESTPLATE;
                }
                if (chance == 3) {
                    return Items.CHAINMAIL_CHESTPLATE;
                }
                if (chance == 4) {
                    return Items.IRON_CHESTPLATE;
                }
                if (chance == 5) {
                    return Items.DIAMOND_CHESTPLATE;
                }
            }
            case LEGS: {
                if (chance == 0) {
                    return Items.LEATHER_LEGGINGS;
                }
                if (chance == 1) {
                    return Items.COPPER_LEGGINGS;
                }
                if (chance == 2) {
                    return Items.GOLDEN_LEGGINGS;
                }
                if (chance == 3) {
                    return Items.CHAINMAIL_LEGGINGS;
                }
                if (chance == 4) {
                    return Items.IRON_LEGGINGS;
                }
                if (chance == 5) {
                    return Items.DIAMOND_LEGGINGS;
                }
            }
            case FEET: {
                if (chance == 0) {
                    return Items.LEATHER_BOOTS;
                }
                if (chance == 1) {
                    return Items.COPPER_BOOTS;
                }
                if (chance == 2) {
                    return Items.GOLDEN_BOOTS;
                }
                if (chance == 3) {
                    return Items.CHAINMAIL_BOOTS;
                }
                if (chance == 4) {
                    return Items.IRON_BOOTS;
                }
                if (chance == 5) {
                    return Items.DIAMOND_BOOTS;
                }
                break;
            }
        }
        return null;
    }
    
    protected void populateDefaultEquipmentEnchantments(final ServerLevelAccessor level, final RandomSource random, final DifficultyInstance difficulty) {
        this.enchantSpawnedWeapon(level, random, difficulty);
        for (final EquipmentSlot equipmentSlot : EquipmentSlot.VALUES) {
            if (equipmentSlot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR) {
                this.enchantSpawnedArmor(level, random, equipmentSlot, difficulty);
            }
        }
    }
    
    protected void enchantSpawnedWeapon(final ServerLevelAccessor level, final RandomSource random, final DifficultyInstance difficulty) {
        this.enchantSpawnedEquipment(level, EquipmentSlot.MAINHAND, random, 0.25f, difficulty);
    }
    
    protected void enchantSpawnedArmor(final ServerLevelAccessor level, final RandomSource random, final EquipmentSlot slot, final DifficultyInstance difficulty) {
        this.enchantSpawnedEquipment(level, slot, random, 0.5f, difficulty);
    }
    
    private void enchantSpawnedEquipment(final ServerLevelAccessor level, final EquipmentSlot slot, final RandomSource random, final float enchantChance, final DifficultyInstance difficulty) {
        final ItemStack itemBySlot = this.getItemBySlot(slot);
        if (!itemBySlot.isEmpty() && random.nextFloat() < enchantChance * difficulty.getSpecialMultiplier()) {
            EnchantmentHelper.enchantItemFromProvider(itemBySlot, level.registryAccess(), VanillaEnchantmentProviders.MOB_SPAWN_EQUIPMENT, difficulty, random);
            this.setItemSlot(slot, itemBySlot);
        }
    }
    
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, final SpawnGroupData spawnGroupData) {
        final RandomSource random = level.getRandom();
        final AttributeInstance attributeInstance = Objects.requireNonNull(this.getAttribute(Attributes.FOLLOW_RANGE));
        if (!attributeInstance.hasModifier(Mob.RANDOM_SPAWN_BONUS_ID)) {
            attributeInstance.addPermanentModifier(new AttributeModifier(Mob.RANDOM_SPAWN_BONUS_ID, random.triangle(0.0, 0.11485000000000001), AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        }
        this.setLeftHanded(random.nextFloat() < 0.05f);
        return spawnGroupData;
    }
    
    public void setPersistenceRequired() {
        this.persistenceRequired = true;
    }
    
    @Override
    public void setDropChance(final EquipmentSlot slot, final float chance) {
        this.dropChances = this.dropChances.withEquipmentChance(slot, chance);
    }
    
    @Override
    public boolean canPickUpLoot() {
        return this.canPickUpLoot;
    }
    
    public void setCanPickUpLoot(final boolean canPickUpLoot) {
        this.canPickUpLoot = canPickUpLoot;
    }
    
    @Override
    protected boolean canDispenserEquipIntoSlot(final EquipmentSlot slot) {
        return this.canPickUpLoot();
    }
    
    public boolean isPersistenceRequired() {
        return this.persistenceRequired;
    }
    
    @Override
    public InteractionResult interact(final Player player, final InteractionHand hand) {
        if (!this.isAlive()) {
            return InteractionResult.PASS;
        }
        InteractionResult interactionResult = this.checkAndHandleImportantInteractions(player, hand);
        if (interactionResult.consumesAction()) {
            this.gameEvent(GameEvent.ENTITY_INTERACT, player);
            return interactionResult;
        }
        final InteractionResult interactionResult2 = super.interact(player, hand);
        if (interactionResult2 != InteractionResult.PASS) {
            return interactionResult2;
        }
        interactionResult = this.mobInteract(player, hand);
        if (interactionResult.consumesAction()) {
            this.gameEvent(GameEvent.ENTITY_INTERACT, player);
            return interactionResult;
        }
        return InteractionResult.PASS;
    }
    
    private InteractionResult checkAndHandleImportantInteractions(final Player player, final InteractionHand hand) {
        final ItemStack itemInHand = player.getItemInHand(hand);
        if (itemInHand.is(Items.NAME_TAG)) {
            final InteractionResult interactionResult = itemInHand.interactLivingEntity(player, this, hand);
            if (interactionResult.consumesAction()) {
                return interactionResult;
            }
        }
        final Item item = itemInHand.getItem();
        if (item instanceof final SpawnEggItem spawnEggItem) {
            if (this.level() instanceof final ServerLevel serverLevel) {
                final Optional<Mob> optional = spawnEggItem.spawnOffspringFromSpawnEgg(player, this, (EntityType<? extends Mob>)this.getType(), serverLevel, this.position(), itemInHand);
                optional.ifPresent(mob -> this.onOffspringSpawnedFromEgg(player, mob));
                if (optional.isEmpty()) {
                    return InteractionResult.PASS;
                }
            }
            return InteractionResult.SUCCESS_SERVER;
        }
        return InteractionResult.PASS;
    }
    
    protected void onOffspringSpawnedFromEgg(final Player player, final Mob child) {
    }
    
    protected InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        return InteractionResult.PASS;
    }
    
    protected void usePlayerItem(final Player player, final InteractionHand hand, final ItemStack stack) {
        final int count = stack.getCount();
        final UseRemainder useRemainder = stack.get((DataComponentType<? extends UseRemainder>)DataComponents.USE_REMAINDER);
        stack.consume(1, player);
        if (useRemainder != null) {
            final UseRemainder useRemainder2 = useRemainder;
            final int count2 = count;
            final boolean hasInfiniteMaterials = player.hasInfiniteMaterials();
            Objects.requireNonNull(player);
            final ItemStack itemStack = useRemainder2.convertIntoRemainder(stack, count2, hasInfiniteMaterials, player::handleExtraItemsCreatedOnUse);
            player.setItemInHand(hand, itemStack);
        }
    }
    
    public boolean isWithinHome() {
        return this.isWithinHome(this.blockPosition());
    }
    
    public boolean isWithinHome(final BlockPos pos) {
        return this.homeRadius == -1 || this.homePosition.distSqr(pos) < this.homeRadiusSquared;
    }
    
    public boolean isWithinHome(final Vec3 pos) {
        return this.homeRadius == -1 || this.homePosition.distToCenterSqr(pos) < this.homeRadiusSquared;
    }
    
    public void setHomeTo(final BlockPos pos, final int radius) {
        this.homePosition = pos;
        this.homeRadius = radius;
        this.homeRadiusSquared = radius * radius;
    }
    
    public BlockPos getHomePosition() {
        return this.homePosition;
    }
    
    public int getHomeRadius() {
        return this.homeRadius;
    }
    
    public void clearHome() {
        this.homeRadius = -1;
    }
    
    public boolean hasHome() {
        return this.homeRadius != -1;
    }
    
    public <T extends Mob> T convertTo(final EntityType<T> entityType, final ConversionParams conversionParams, final EntitySpawnReason spawnReason, final ConversionParams.AfterConversion<T> afterConversion) {
        return this.convertTo(entityType, conversionParams, spawnReason, afterConversion, EntityTransformEvent.TransformReason.UNKNOWN, CreatureSpawnEvent.SpawnReason.DEFAULT);
    }
    
    public <T extends Mob> T convertTo(final EntityType<T> entityType, final ConversionParams conversionParams, final EntitySpawnReason spawnReason, final ConversionParams.AfterConversion<T> afterConversion, final EntityTransformEvent.TransformReason transformReason, final CreatureSpawnEvent.SpawnReason creatureSpawnReason) {
        return this.convertTo(entityType, conversionParams, spawnReason, e -> {
            afterConversion.finalizeConversion(e);
            return true;
        }, transformReason, creatureSpawnReason);
    }
    
    public <T extends Mob> T convertTo(final EntityType<T> entityType, final ConversionParams conversionParams, final EntitySpawnReason spawnReason, final ConversionParams.CancellingAfterConversion<T> afterConversion, final EntityTransformEvent.TransformReason transformReason, final CreatureSpawnEvent.SpawnReason creatureSpawnReason) {
        if (this.isRemoved()) {
            return null;
        }
        final T mob = entityType.create(this.level(), spawnReason);
        if (mob == null) {
            return null;
        }
        conversionParams.type().convert(this, mob, conversionParams);
        if (!afterConversion.finalizeConversionOrCancel(mob)) {
            return null;
        }
        if (transformReason == null) {
            return mob;
        }
        if (CraftEventFactory.callEntityTransformEvent(this, mob, transformReason).isCancelled()) {
            return null;
        }
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            serverLevel.addFreshEntity(mob, creatureSpawnReason);
        }
        if (conversionParams.type().shouldDiscardAfterConversion()) {
            this.discard(EntityRemoveEvent.Cause.TRANSFORMATION);
        }
        return mob;
    }
    
    public <T extends Mob> T convertTo(final EntityType<T> entityType, final ConversionParams conversionParams, final ConversionParams.AfterConversion<T> afterConversion) {
        return this.convertTo(entityType, conversionParams, afterConversion, EntityTransformEvent.TransformReason.UNKNOWN, CreatureSpawnEvent.SpawnReason.DEFAULT);
    }
    
    public <T extends Mob> T convertTo(final EntityType<T> entityType, final ConversionParams conversionParams, final ConversionParams.AfterConversion<T> afterConversion, final EntityTransformEvent.TransformReason transformReason, final CreatureSpawnEvent.SpawnReason creatureSpawnReason) {
        return this.convertTo(entityType, conversionParams, e -> {
            afterConversion.finalizeConversion(e);
            return true;
        }, transformReason, creatureSpawnReason);
    }
    
    public <T extends Mob> T convertTo(final EntityType<T> entityType, final ConversionParams conversionParams, final ConversionParams.CancellingAfterConversion<T> afterConversion, final EntityTransformEvent.TransformReason transformReason, final CreatureSpawnEvent.SpawnReason creatureSpawnReason) {
        return this.convertTo(entityType, conversionParams, EntitySpawnReason.CONVERSION, afterConversion, transformReason, creatureSpawnReason);
    }
    
    @Override
    public LeashData getLeashData() {
        return this.leashData;
    }
    
    private void resetAngularLeashMomentum() {
        if (this.leashData != null) {
            this.leashData.angularMomentum = 0.0;
        }
    }
    
    @Override
    public void setLeashData(final LeashData leashData) {
        this.leashData = leashData;
    }
    
    @Override
    public void onLeashRemoved() {
        if (this.getLeashData() == null) {
            this.clearHome();
        }
    }
    
    @Override
    public void leashTooFarBehaviour() {
        super.leashTooFarBehaviour();
        this.goalSelector.disableControlFlag(Goal.Flag.MOVE);
    }
    
    @Override
    public boolean canBeLeashed() {
        return !(this instanceof Enemy);
    }
    
    @Override
    public boolean startRiding(final Entity entity, final boolean force, final boolean triggerEvents) {
        final boolean flag = super.startRiding(entity, force, triggerEvents);
        if (flag && this.isLeashed()) {
            final EntityUnleashEvent event = new EntityUnleashEvent(this.getBukkitEntity(), EntityUnleashEvent.UnleashReason.UNKNOWN, true);
            if (!event.callEvent()) {
                return flag;
            }
            if (event.isDropLeash()) {
                this.dropLeash();
            }
            else {
                this.removeLeash();
            }
        }
        return flag;
    }
    
    @Override
    public boolean isEffectiveAi() {
        return super.isEffectiveAi() && !this.isNoAi();
    }
    
    public void setNoAi(final boolean noAi) {
        final byte b = super.entityData.get(Mob.DATA_MOB_FLAGS_ID);
        super.entityData.set(Mob.DATA_MOB_FLAGS_ID, noAi ? ((byte)(b | 0x1)) : ((byte)(b & 0xFFFFFFFE)));
    }
    
    public void setLeftHanded(final boolean leftHanded) {
        final byte b = super.entityData.get(Mob.DATA_MOB_FLAGS_ID);
        super.entityData.set(Mob.DATA_MOB_FLAGS_ID, leftHanded ? ((byte)(b | 0x2)) : ((byte)(b & 0xFFFFFFFD)));
    }
    
    public void setAggressive(final boolean aggressive) {
        final byte b = super.entityData.get(Mob.DATA_MOB_FLAGS_ID);
        super.entityData.set(Mob.DATA_MOB_FLAGS_ID, aggressive ? ((byte)(b | 0x4)) : ((byte)(b & 0xFFFFFFFB)));
    }
    
    public boolean isNoAi() {
        return (super.entityData.get(Mob.DATA_MOB_FLAGS_ID) & 0x1) != 0x0;
    }
    
    public boolean isLeftHanded() {
        return (super.entityData.get(Mob.DATA_MOB_FLAGS_ID) & 0x2) != 0x0;
    }
    
    public boolean isAggressive() {
        return (super.entityData.get(Mob.DATA_MOB_FLAGS_ID) & 0x4) != 0x0;
    }
    
    public void setBaby(final boolean baby) {
    }
    
    @Override
    public HumanoidArm getMainArm() {
        return this.isLeftHanded() ? HumanoidArm.LEFT : HumanoidArm.RIGHT;
    }
    
    public boolean isWithinMeleeAttackRange(final LivingEntity entity) {
        final AttackRange attackRange = this.getActiveItem().get((DataComponentType<? extends AttackRange>)DataComponents.ATTACK_RANGE);
        double d;
        double d2;
        if (attackRange == null) {
            d = Mob.DEFAULT_ATTACK_REACH;
            d2 = 0.0;
        }
        else {
            d = attackRange.effectiveMaxRange(this);
            d2 = attackRange.effectiveMinRange(this);
        }
        final AABB hitbox = entity.getHitbox();
        return this.getAttackBoundingBox(d).intersects(hitbox) && (d2 <= 0.0 || !this.getAttackBoundingBox(d2).intersects(hitbox));
    }
    
    protected AABB getAttackBoundingBox(final double horizontalExpansion) {
        final Entity vehicle = this.getVehicle();
        AABB aabb;
        if (vehicle != null) {
            final AABB boundingBox = vehicle.getBoundingBox();
            final AABB boundingBox2 = this.getBoundingBox();
            aabb = new AABB(Math.min(boundingBox2.minX, boundingBox.minX), boundingBox2.minY, Math.min(boundingBox2.minZ, boundingBox.minZ), Math.max(boundingBox2.maxX, boundingBox.maxX), boundingBox2.maxY, Math.max(boundingBox2.maxZ, boundingBox.maxZ));
        }
        else {
            aabb = this.getBoundingBox();
        }
        return aabb.inflate(horizontalExpansion, 0.0, horizontalExpansion);
    }
    
    @Override
    public boolean doHurtTarget(final ServerLevel level, final Entity target) {
        float f = (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE);
        final ItemStack weaponItem = this.getWeaponItem();
        final DamageSource damageSource = weaponItem.getDamageSource(this, () -> this.damageSources().mobAttack(this));
        f = EnchantmentHelper.modifyDamage(level, weaponItem, target, damageSource, f);
        f += weaponItem.getItem().getAttackDamageBonus(target, f, damageSource);
        final Vec3 deltaMovement = target.getDeltaMovement();
        final boolean flag = target.hurtServer(level, damageSource, f);
        if (flag) {
            this.causeExtraKnockback(target, this.getKnockback(target, damageSource), deltaMovement);
            if (target instanceof final LivingEntity livingEntity) {
                weaponItem.hurtEnemy(livingEntity, this);
            }
            EnchantmentHelper.doPostAttackEffects(level, target, damageSource);
            this.setLastHurtMob(target);
            this.playAttackSound();
        }
        this.lungeForwardMaybe();
        return flag;
    }
    
    @Override
    protected void jumpInLiquid(final TagKey<Fluid> fluidTag) {
        if (this.getNavigation().canFloat()) {
            super.jumpInLiquid(fluidTag);
        }
        else {
            this.setDeltaMovement(this.getDeltaMovement().add(0.0, 0.3, 0.0));
        }
    }
    
    @VisibleForTesting
    public void removeFreeWill() {
        this.removeAllGoals(goal -> true);
        this.getBrain().removeAllBehaviors();
    }
    
    public void removeAllGoals(final Predicate<Goal> filter) {
        this.goalSelector.removeAllGoals(filter);
    }
    
    @Override
    protected void removeAfterChangingDimensions() {
        super.removeAfterChangingDimensions();
        for (final EquipmentSlot equipmentSlot : EquipmentSlot.VALUES) {
            final ItemStack itemBySlot = this.getItemBySlot(equipmentSlot);
            if (!itemBySlot.isEmpty()) {
                itemBySlot.setCount(0);
            }
        }
    }
    
    @Override
    public ItemStack getPickResult() {
        final SpawnEggItem spawnEggItem = SpawnEggItem.byId(this.getType());
        return (spawnEggItem == null) ? null : new ItemStack(spawnEggItem);
    }
    
    @Override
    protected void onAttributeUpdated(final Holder<Attribute> attribute) {
        super.onAttributeUpdated(attribute);
        if (attribute.is(Attributes.FOLLOW_RANGE) || attribute.is(Attributes.TEMPT_RANGE)) {
            this.getNavigation().updatePathfinderMaxVisitedNodes();
        }
    }
    
    @Override
    public void registerDebugValues(final ServerLevel level, final DebugValueSource.Registration registrar) {
        registrar.register(DebugSubscriptions.ENTITY_PATHS, () -> {
            final Path path = this.getNavigation().getPath();
            Object o2 = null;
            if (path != null && path.debugData() != null) {
                new(net.minecraft.util.debug.DebugPathInfo.class)();
                new DebugPathInfo(path.copy(), this.getNavigation().getMaxDistanceToWaypoint());
            }
            else {
                o2 = null;
            }
            return o2;
        });
        registrar.register(DebugSubscriptions.GOAL_SELECTORS, () -> {
            final Set<WrappedGoal> availableGoals = this.goalSelector.getAvailableGoals();
            final ArrayList list = new ArrayList<DebugGoalInfo.DebugGoal>(availableGoals.size());
            availableGoals.forEach(wrappedGoal -> {
                new(net.minecraft.util.debug.DebugGoalInfo.DebugGoal.class)();
                wrappedGoal.getPriority();
                wrappedGoal.isRunning();
                final Goal patt0$temp = wrappedGoal.getGoal();
                String simpleName;
                if (patt0$temp instanceof PaperCustomGoal) {
                    final PaperCustomGoal<?> customGoal = (PaperCustomGoal<?>)patt0$temp;
                    simpleName = customGoal.getHandle().getClass().getSimpleName();
                }
                else {
                    simpleName = wrappedGoal.getGoal().getClass().getSimpleName();
                }
                final int priority;
                final boolean isRunning;
                new DebugGoalInfo.DebugGoal(priority, isRunning, simpleName);
                final DebugGoalInfo.DebugGoal debugGoal;
                list.add(debugGoal);
                return;
            });
            return new DebugGoalInfo((List<DebugGoalInfo.DebugGoal>)list);
        });
        if (!super.brain.isBrainDead()) {
            registrar.register(DebugSubscriptions.BRAINS, () -> DebugBrainDump.takeBrainDump(level, this));
        }
    }
    
    public float chargeSpeedModifier() {
        return 1.0f;
    }
    
    static {
        DATA_MOB_FLAGS_ID = SynchedEntityData.defineId(Mob.class, EntityDataSerializers.BYTE);
        ITEM_PICKUP_REACH = new Vec3i(1, 0, 1);
        EQUIPMENT_POPULATION_ORDER = List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET);
        DEFAULT_ATTACK_REACH = Math.sqrt(2.0399999618530273) - 0.6000000238418579;
        RANDOM_SPAWN_BONUS_ID = Identifier.withDefaultNamespace("random_spawn_bonus");
    }
}
