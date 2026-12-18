// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.monster.illager;

import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.item.enchantment.providers.EnchantmentProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.SlotAccess;
import org.bukkit.event.entity.EntityRemoveEvent;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.providers.VanillaEnchantmentProviders;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.RangedCrossbowAttackGoal;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.monster.creaking.Creaking;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.SimpleContainer;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.npc.InventoryCarrier;
import net.minecraft.world.entity.monster.CrossbowAttackMob;

public class Pillager extends AbstractIllager implements CrossbowAttackMob, InventoryCarrier
{
    public static final EntityDataAccessor<Boolean> IS_CHARGING_CROSSBOW;
    private static final int INVENTORY_SIZE = 5;
    private static final int SLOT_OFFSET = 300;
    public final SimpleContainer inventory;
    
    public Pillager(final EntityType<? extends Pillager> type, final Level level) {
        super(type, level);
        this.inventory = new SimpleContainer(5);
    }
    
    @Override
    protected void registerGoals() {
        super.registerGoals();
        super.goalSelector.addGoal(0, new FloatGoal(this));
        super.goalSelector.addGoal(1, new AvoidEntityGoal<Object>(this, Creaking.class, 8.0f, 1.0, 1.2));
        super.goalSelector.addGoal(2, new HoldGroundAttackGoal(this, 10.0f));
        super.goalSelector.addGoal(3, new RangedCrossbowAttackGoal<Object>(this, 1.0, 8.0f));
        super.goalSelector.addGoal(8, new RandomStrollGoal(this, 0.6));
        super.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 15.0f, 1.0f));
        super.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Mob.class, 15.0f));
        super.targetSelector.addGoal(1, new HurtByTargetGoal(this, (Class<?>[])new Class[] { Raider.class }).setAlertOthers((Class<?>[])new Class[0]));
        super.targetSelector.addGoal(2, new NearestAttackableTargetGoal<Object>(this, Player.class, true));
        super.targetSelector.addGoal(3, new NearestAttackableTargetGoal<Object>(this, AbstractVillager.class, false));
        super.targetSelector.addGoal(3, new NearestAttackableTargetGoal<Object>(this, IronGolem.class, true));
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MOVEMENT_SPEED, 0.3499999940395355).add(Attributes.MAX_HEALTH, 24.0).add(Attributes.ATTACK_DAMAGE, 5.0).add(Attributes.FOLLOW_RANGE, 32.0);
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(Pillager.IS_CHARGING_CROSSBOW, false);
    }
    
    @Override
    public boolean canUseNonMeleeWeapon(final ItemStack stack) {
        return stack.getItem() == Items.CROSSBOW;
    }
    
    public boolean isChargingCrossbow() {
        return super.entityData.get(Pillager.IS_CHARGING_CROSSBOW);
    }
    
    @Override
    public void setChargingCrossbow(final boolean isCharging) {
        super.entityData.set(Pillager.IS_CHARGING_CROSSBOW, isCharging);
    }
    
    @Override
    public void onCrossbowAttackPerformed() {
        super.noActionTime = 0;
    }
    
    @Override
    public TagKey<Item> getPreferredWeaponType() {
        return ItemTags.PILLAGER_PREFERRED_WEAPONS;
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        this.writeInventoryToTag(output);
    }
    
    @Override
    public IllagerArmPose getArmPose() {
        if (this.isChargingCrossbow()) {
            return IllagerArmPose.CROSSBOW_CHARGE;
        }
        if (this.isHolding(Items.CROSSBOW)) {
            return IllagerArmPose.CROSSBOW_HOLD;
        }
        return this.isAggressive() ? IllagerArmPose.ATTACKING : IllagerArmPose.NEUTRAL;
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.readInventoryFromTag(input);
        this.setCanPickUpLoot(true);
    }
    
    @Override
    public float getWalkTargetValue(final BlockPos pos, final LevelReader level) {
        return 0.0f;
    }
    
    @Override
    public int getMaxSpawnClusterSize() {
        return 1;
    }
    
    @Override
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, final SpawnGroupData spawnGroupData) {
        final RandomSource random = level.getRandom();
        if (!super.disableDefaultEquipmentPopulation) {
            this.populateDefaultEquipmentSlots(random, difficulty);
            this.populateDefaultEquipmentEnchantments(level, random, difficulty);
        }
        return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
    }
    
    @Override
    protected void populateDefaultEquipmentSlots(final RandomSource random, final DifficultyInstance difficulty) {
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.CROSSBOW));
    }
    
    @Override
    protected void enchantSpawnedWeapon(final ServerLevelAccessor level, final RandomSource random, final DifficultyInstance difficulty) {
        super.enchantSpawnedWeapon(level, random, difficulty);
        if (random.nextInt(300) == 0) {
            final ItemStack mainHandItem = this.getMainHandItem();
            if (mainHandItem.is(Items.CROSSBOW)) {
                EnchantmentHelper.enchantItemFromProvider(mainHandItem, level.registryAccess(), VanillaEnchantmentProviders.PILLAGER_SPAWN_CROSSBOW, difficulty, random);
            }
        }
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return SoundEvents.PILLAGER_AMBIENT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.PILLAGER_DEATH;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.PILLAGER_HURT;
    }
    
    @Override
    public void performRangedAttack(final LivingEntity target, final float distanceFactor) {
        this.performCrossbowAttack(this, 1.6f);
    }
    
    @Override
    public SimpleContainer getInventory() {
        return this.inventory;
    }
    
    @Override
    protected void pickUpItem(final ServerLevel level, final ItemEntity entity) {
        final ItemStack item = entity.getItem();
        if (item.getItem() instanceof BannerItem) {
            super.pickUpItem(level, entity);
        }
        else if (this.wantsItem(item)) {
            this.onItemPickup(entity);
            final ItemStack itemStack = this.inventory.addItem(item);
            if (itemStack.isEmpty()) {
                entity.discard(EntityRemoveEvent.Cause.PICKUP);
            }
            else {
                item.setCount(itemStack.getCount());
            }
        }
    }
    
    private boolean wantsItem(final ItemStack item) {
        return this.hasActiveRaid() && item.is(Items.WHITE_BANNER);
    }
    
    @Override
    public SlotAccess getSlot(final int slot) {
        final int i = slot - 300;
        return (i >= 0 && i < this.inventory.getContainerSize()) ? this.inventory.getSlot(i) : super.getSlot(slot);
    }
    
    @Override
    public void applyRaidBuffs(final ServerLevel level, final int wave, final boolean flag) {
        final Raid currentRaid = this.getCurrentRaid();
        final boolean flag2 = super.random.nextFloat() <= currentRaid.getEnchantOdds();
        if (flag2) {
            final ItemStack itemStack = new ItemStack(Items.CROSSBOW);
            ResourceKey<EnchantmentProvider> resourceKey;
            if (wave > currentRaid.getNumGroups(Difficulty.NORMAL)) {
                resourceKey = VanillaEnchantmentProviders.RAID_PILLAGER_POST_WAVE_5;
            }
            else if (wave > currentRaid.getNumGroups(Difficulty.EASY)) {
                resourceKey = VanillaEnchantmentProviders.RAID_PILLAGER_POST_WAVE_3;
            }
            else {
                resourceKey = null;
            }
            if (resourceKey != null) {
                EnchantmentHelper.enchantItemFromProvider(itemStack, level.registryAccess(), resourceKey, level.getCurrentDifficultyAt(this.blockPosition()), this.getRandom());
                this.setItemSlot(EquipmentSlot.MAINHAND, itemStack);
            }
        }
    }
    
    @Override
    public SoundEvent getCelebrateSound() {
        return SoundEvents.PILLAGER_CELEBRATE;
    }
    
    static {
        IS_CHARGING_CROSSBOW = SynchedEntityData.defineId(Pillager.class, EntityDataSerializers.BOOLEAN);
    }
}
