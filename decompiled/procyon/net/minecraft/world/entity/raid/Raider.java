// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.raid;

import net.minecraft.core.Holder;
import java.util.Objects;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Position;
import java.util.Optional;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.pathfinder.Path;
import it.unimi.dsi.fastutil.ints.Int2LongOpenHashMap;
import java.util.Iterator;
import org.bukkit.event.entity.EntityTargetEvent;
import java.util.EnumSet;
import net.minecraft.world.entity.monster.illager.AbstractIllager;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.level.ServerLevelAccessor;
import org.bukkit.event.entity.EntityRemoveEvent;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.level.block.entity.BannerPattern;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.entity.Entity;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.player.Player;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.ai.goal.PathfindToRaidGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import java.util.function.Predicate;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.monster.PatrollingMonster;

public abstract class Raider extends PatrollingMonster
{
    public static final EntityDataAccessor<Boolean> IS_CELEBRATING;
    static final Predicate<ItemEntity> ALLOWED_ITEMS;
    private static final int DEFAULT_WAVE = 0;
    private static final boolean DEFAULT_CAN_JOIN_RAID = false;
    protected Raid raid;
    private int wave;
    private boolean canJoinRaid;
    private int ticksOutsideRaid;
    
    protected Raider(final EntityType<? extends Raider> type, final Level level) {
        super(type, level);
        this.wave = 0;
        this.canJoinRaid = false;
    }
    
    @Override
    protected void registerGoals() {
        super.registerGoals();
        super.goalSelector.addGoal(1, new ObtainRaidLeaderBannerGoal<Object>(this));
        super.goalSelector.addGoal(3, new PathfindToRaidGoal<Object>(this));
        super.goalSelector.addGoal(4, new RaiderMoveThroughVillageGoal(this, 1.0499999523162842, 1));
        super.goalSelector.addGoal(5, new RaiderCelebration(this));
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(Raider.IS_CELEBRATING, false);
    }
    
    public abstract void applyRaidBuffs(final ServerLevel p0, final int p1, final boolean p2);
    
    public boolean canJoinRaid() {
        return this.canJoinRaid;
    }
    
    public void setCanJoinRaid(final boolean canJoinRaid) {
        this.canJoinRaid = canJoinRaid;
    }
    
    @Override
    public void aiStep() {
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            if (this.isAlive()) {
                final Raid currentRaid = this.getCurrentRaid();
                if (this.canJoinRaid()) {
                    if (currentRaid == null) {
                        if (this.level().getGameTime() % 20L == 0L) {
                            final Raid raidAt = serverLevel.getRaidAt(this.blockPosition());
                            if (raidAt != null && Raids.canJoinRaid(this)) {
                                raidAt.joinRaid(serverLevel, raidAt.getGroupsSpawned(), this, null, true);
                            }
                        }
                    }
                    else {
                        final LivingEntity target = this.getTarget();
                        if (target != null && (target.getType() == EntityType.PLAYER || target.getType() == EntityType.IRON_GOLEM)) {
                            super.noActionTime = 0;
                        }
                    }
                }
            }
        }
        super.aiStep();
    }
    
    @Override
    protected void updateNoActionTime() {
        super.noActionTime += 2;
    }
    
    @Override
    public void die(final DamageSource damageSource) {
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            final Entity entity = damageSource.getEntity();
            final Raid currentRaid = this.getCurrentRaid();
            if (currentRaid != null) {
                if (this.isPatrolLeader()) {
                    currentRaid.removeLeader(this.getWave());
                }
                if (entity != null && entity.getType() == EntityType.PLAYER) {
                    currentRaid.addHeroOfTheVillage(entity);
                }
                currentRaid.removeFromRaid(serverLevel, this, false);
            }
            else if (UniverseConfig.oldRaidBehavior && this.isPatrolLeader() && serverLevel.getRaidAt(this.blockPosition()) == null) {
                Player entityhuman = null;
                if (entity instanceof final Player player4) {
                    final Player player = entityhuman = player4;
                }
                else if (entity instanceof final Wolf wolf) {
                    if (wolf.isTame()) {
                        final LivingEntity owner = wolf.getOwner();
                        if (owner instanceof final Player player3) {
                            final Player player2 = entityhuman = player3;
                        }
                    }
                }
                final ItemStack itemstack;
                if (entityhuman != null && !(itemstack = this.getItemBySlot(EquipmentSlot.HEAD)).isEmpty() && ItemStack.matches(itemstack, Raid.RAID_OMINOUS_BANNER_ITEM)) {
                    final MobEffectInstance currentBadOmenEffect = entityhuman.getEffect(MobEffects.BAD_OMEN);
                    int effectAmplifier = 0;
                    if (currentBadOmenEffect != null) {
                        effectAmplifier = Mth.clamp(1 + currentBadOmenEffect.getAmplifier(), 0, 4);
                        entityhuman.removeEffectNoUpdate(MobEffects.BAD_OMEN);
                    }
                    if (serverLevel.getGameRules().get(GameRules.RAIDS)) {
                        entityhuman.addEffect(new MobEffectInstance(MobEffects.BAD_OMEN, 120000, effectAmplifier, false, false, true), EntityPotionEffectEvent.Cause.PATROL_CAPTAIN);
                    }
                }
            }
        }
        super.die(damageSource);
    }
    
    @Override
    public boolean canJoinPatrol() {
        return !this.hasActiveRaid();
    }
    
    public void setCurrentRaid(final Raid raid) {
        this.raid = raid;
    }
    
    public Raid getCurrentRaid() {
        return this.raid;
    }
    
    public boolean isCaptain() {
        final ItemStack itemBySlot = this.isPatrolLeader() ? this.getItemBySlot(EquipmentSlot.HEAD) : null;
        return itemBySlot != null && !itemBySlot.isEmpty() && ItemStack.matches(itemBySlot, Raid.RAID_OMINOUS_BANNER_ITEM);
    }
    
    public boolean hasRaid() {
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            if (this.getCurrentRaid() != null || serverLevel.getRaidAt(this.blockPosition()) != null) {
                return true;
            }
        }
        return false;
    }
    
    public boolean hasActiveRaid() {
        return this.getCurrentRaid() != null && this.getCurrentRaid().isActive();
    }
    
    public void setWave(final int wave) {
        this.wave = wave;
    }
    
    public int getWave() {
        return this.wave;
    }
    
    public boolean isCelebrating() {
        return super.entityData.get(Raider.IS_CELEBRATING);
    }
    
    public void setCelebrating(final boolean celebrating) {
        super.entityData.set(Raider.IS_CELEBRATING, celebrating);
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("Wave", this.wave);
        output.putBoolean("CanJoinRaid", this.canJoinRaid);
        if (this.raid != null) {
            final Level level = this.level();
            if (level instanceof final ServerLevel serverLevel) {
                serverLevel.getRaids().getId(this.raid).ifPresent(i -> output.putInt("RaidId", i));
            }
        }
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.wave = input.getIntOr("Wave", 0);
        this.canJoinRaid = input.getBooleanOr("CanJoinRaid", false);
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            input.getInt("RaidId").ifPresent(integer -> {
                this.raid = serverLevel.getRaids().get(integer);
                if (this.raid != null) {
                    this.raid.addWaveMob(serverLevel, this.wave, this, false);
                    if (this.isPatrolLeader()) {
                        this.raid.setLeader(this.wave, this);
                    }
                }
            });
        }
    }
    
    @Override
    protected void pickUpItem(final ServerLevel level, final ItemEntity entity) {
        final ItemStack item = entity.getItem();
        final boolean flag = this.hasActiveRaid() && this.getCurrentRaid().getLeader(this.getWave()) != null;
        if (this.hasActiveRaid() && !flag && ItemStack.matches(item, Raid.getOminousBannerInstance((HolderGetter<BannerPattern>)this.registryAccess().lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.BANNER_PATTERN)))) {
            if (CraftEventFactory.callEntityPickupItemEvent(this, entity, 0).isCancelled()) {
                return;
            }
            final EquipmentSlot equipmentSlot = EquipmentSlot.HEAD;
            final ItemStack itemBySlot = this.getItemBySlot(equipmentSlot);
            final double d = this.getDropChances().byEquipment(equipmentSlot);
            if (!itemBySlot.isEmpty() && Math.max(super.random.nextFloat() - 0.1f, 0.0f) < d) {
                super.forceDrops = true;
                this.spawnAtLocation(level, itemBySlot);
                super.forceDrops = false;
            }
            this.onItemPickup(entity);
            this.setItemSlot(equipmentSlot, item);
            this.take(entity, item.getCount());
            entity.discard(EntityRemoveEvent.Cause.PICKUP);
            this.getCurrentRaid().setLeader(this.getWave(), this);
            this.setPatrolLeader(true);
        }
        else {
            super.pickUpItem(level, entity);
        }
    }
    
    @Override
    public boolean removeWhenFarAway(final double distanceToClosestPlayer) {
        return this.getCurrentRaid() == null && super.removeWhenFarAway(distanceToClosestPlayer);
    }
    
    @Override
    public boolean requiresCustomPersistence() {
        return super.requiresCustomPersistence() || this.getCurrentRaid() != null;
    }
    
    public int getTicksOutsideRaid() {
        return this.ticksOutsideRaid;
    }
    
    public void setTicksOutsideRaid(final int ticksOutsideRaid) {
        this.ticksOutsideRaid = ticksOutsideRaid;
    }
    
    @Override
    public boolean hurtServer(final ServerLevel level, final DamageSource damageSource, final float amount) {
        if (this.hasActiveRaid()) {
            this.getCurrentRaid().updateBossbar();
        }
        return super.hurtServer(level, damageSource, amount);
    }
    
    @Override
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, final SpawnGroupData spawnGroupData) {
        this.setCanJoinRaid(this.getType() != EntityType.WITCH || spawnReason != EntitySpawnReason.NATURAL);
        return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
    }
    
    public abstract SoundEvent getCelebrateSound();
    
    static {
        IS_CELEBRATING = SynchedEntityData.defineId(Raider.class, EntityDataSerializers.BOOLEAN);
        ALLOWED_ITEMS = (item -> !item.hasPickUpDelay() && item.isAlive() && ItemStack.matches(item.getItem(), Raid.RAID_OMINOUS_BANNER_ITEM));
    }
    
    public static class HoldGroundAttackGoal extends Goal
    {
        private final Raider mob;
        private final float hostileRadiusSqr;
        public final TargetingConditions shoutTargeting;
        
        public HoldGroundAttackGoal(final AbstractIllager mob, final float radius) {
            this.shoutTargeting = TargetingConditions.forNonCombat().range(8.0).ignoreLineOfSight().ignoreInvisibilityTesting();
            this.mob = mob;
            this.hostileRadiusSqr = radius * radius;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }
        
        @Override
        public boolean canUse() {
            final LivingEntity lastHurtByMob = this.mob.getLastHurtByMob();
            return this.mob.getCurrentRaid() == null && this.mob.isPatrolling() && this.mob.getTarget() != null && !this.mob.isAggressive() && (lastHurtByMob == null || lastHurtByMob.getType() != EntityType.PLAYER);
        }
        
        @Override
        public void start() {
            super.start();
            this.mob.getNavigation().stop();
            for (final Raider raider : Goal.getServerLevel(this.mob).getNearbyEntities(Raider.class, this.shoutTargeting, this.mob, this.mob.getBoundingBox().inflate(8.0, 8.0, 8.0))) {
                raider.setTarget(this.mob.getTarget(), EntityTargetEvent.TargetReason.FOLLOW_LEADER);
            }
        }
        
        @Override
        public void stop() {
            super.stop();
            final LivingEntity target = this.mob.getTarget();
            if (target != null) {
                for (final Raider raider : Goal.getServerLevel(this.mob).getNearbyEntities(Raider.class, this.shoutTargeting, this.mob, this.mob.getBoundingBox().inflate(8.0, 8.0, 8.0))) {
                    raider.setTarget(target, EntityTargetEvent.TargetReason.FOLLOW_LEADER);
                    raider.setAggressive(true);
                }
                this.mob.setAggressive(true);
            }
        }
        
        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }
        
        @Override
        public void tick() {
            final LivingEntity target = this.mob.getTarget();
            if (target != null) {
                if (this.mob.distanceToSqr(target) > this.hostileRadiusSqr) {
                    this.mob.getLookControl().setLookAt(target, 30.0f, 30.0f);
                    if (this.mob.random.nextInt(50) == 0) {
                        this.mob.playAmbientSound();
                    }
                }
                else {
                    this.mob.setAggressive(true);
                }
                super.tick();
            }
        }
    }
    
    public class ObtainRaidLeaderBannerGoal<T extends Raider> extends Goal
    {
        private final T mob;
        private Int2LongOpenHashMap unreachableBannerCache;
        private Path pathToBanner;
        private ItemEntity pursuedBannerItemEntity;
        
        public ObtainRaidLeaderBannerGoal(final T mob) {
            this.unreachableBannerCache = new Int2LongOpenHashMap();
            this.mob = mob;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }
        
        @Override
        public boolean canUse() {
            if (this.cannotPickUpBanner()) {
                return false;
            }
            final Int2LongOpenHashMap map = new Int2LongOpenHashMap();
            final double attributeValue = Raider.this.getAttributeValue(Attributes.FOLLOW_RANGE);
            for (final ItemEntity itemEntity : this.mob.level().getEntitiesOfClass(ItemEntity.class, this.mob.getBoundingBox().inflate(attributeValue, 8.0, attributeValue), (Predicate<? super ItemEntity>)Raider.ALLOWED_ITEMS)) {
                final long orDefault = this.unreachableBannerCache.getOrDefault(itemEntity.getId(), Long.MIN_VALUE);
                if (Raider.this.level().getGameTime() < orDefault) {
                    map.put(itemEntity.getId(), orDefault);
                }
                else {
                    final Path path = this.mob.getNavigation().createPath(itemEntity, 1);
                    if (path != null && path.canReach()) {
                        this.pathToBanner = path;
                        this.pursuedBannerItemEntity = itemEntity;
                        return true;
                    }
                    map.put(itemEntity.getId(), Raider.this.level().getGameTime() + 600L);
                }
            }
            this.unreachableBannerCache = map;
            return false;
        }
        
        @Override
        public boolean canContinueToUse() {
            return this.pursuedBannerItemEntity != null && this.pathToBanner != null && !this.pursuedBannerItemEntity.isRemoved() && !this.pathToBanner.isDone() && !this.cannotPickUpBanner();
        }
        
        private boolean cannotPickUpBanner() {
            if (!Goal.getServerLevel(this.mob).getGameRules().get(GameRules.MOB_GRIEFING)) {
                return true;
            }
            if (!this.mob.hasActiveRaid()) {
                return true;
            }
            if (this.mob.getCurrentRaid().isOver()) {
                return true;
            }
            if (!this.mob.canBeLeader()) {
                return true;
            }
            if (ItemStack.matches(this.mob.getItemBySlot(EquipmentSlot.HEAD), Raid.RAID_OMINOUS_BANNER_ITEM)) {
                return true;
            }
            final Raider leader = Raider.this.raid.getLeader(this.mob.getWave());
            return leader != null && leader.isAlive();
        }
        
        @Override
        public void start() {
            this.mob.getNavigation().moveTo(this.pathToBanner, 1.149999976158142);
        }
        
        @Override
        public void stop() {
            this.pathToBanner = null;
            this.pursuedBannerItemEntity = null;
        }
        
        @Override
        public void tick() {
            if (this.pursuedBannerItemEntity != null && this.pursuedBannerItemEntity.closerThan(this.mob, 1.414)) {
                this.mob.pickUpItem(Goal.getServerLevel(Raider.this.level()), this.pursuedBannerItemEntity);
            }
        }
    }
    
    public class RaiderCelebration extends Goal
    {
        private final Raider mob;
        
        RaiderCelebration(final Raider mob) {
            this.mob = mob;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }
        
        @Override
        public boolean canUse() {
            final Raid currentRaid = this.mob.getCurrentRaid();
            return this.mob.isAlive() && this.mob.getTarget() == null && currentRaid != null && currentRaid.isLoss();
        }
        
        @Override
        public void start() {
            this.mob.setCelebrating(true);
            super.start();
        }
        
        @Override
        public void stop() {
            this.mob.setCelebrating(false);
            super.stop();
        }
        
        @Override
        public void tick() {
            if (!this.mob.isSilent() && this.mob.random.nextInt(this.adjustedTickDelay(100)) == 0) {
                Raider.this.makeSound(Raider.this.getCelebrateSound());
            }
            if (!this.mob.isPassenger() && this.mob.random.nextInt(this.adjustedTickDelay(50)) == 0) {
                this.mob.getJumpControl().jump();
            }
            super.tick();
        }
    }
    
    static class RaiderMoveThroughVillageGoal extends Goal
    {
        private final Raider raider;
        private final double speedModifier;
        private BlockPos poiPos;
        private final List<BlockPos> visited;
        private final int distanceToPoi;
        private boolean stuck;
        
        public RaiderMoveThroughVillageGoal(final Raider raider, final double speedModifier, final int distanceToPoi) {
            this.visited = (List<BlockPos>)Lists.newArrayList();
            this.raider = raider;
            this.speedModifier = speedModifier;
            this.distanceToPoi = distanceToPoi;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }
        
        @Override
        public boolean canUse() {
            this.updateVisited();
            return this.isValidRaid() && this.hasSuitablePoi() && this.raider.getTarget() == null;
        }
        
        private boolean isValidRaid() {
            return this.raider.hasActiveRaid() && !this.raider.getCurrentRaid().isOver();
        }
        
        private boolean hasSuitablePoi() {
            final ServerLevel serverLevel = (ServerLevel)this.raider.level();
            final BlockPos blockPos = this.raider.blockPosition();
            final Optional<BlockPos> random = serverLevel.getPoiManager().getRandom(poi -> poi.is(PoiTypes.HOME), this::hasNotVisited, PoiManager.Occupancy.ANY, blockPos, 48, this.raider.random);
            if (random.isEmpty()) {
                return false;
            }
            this.poiPos = random.get().immutable();
            return true;
        }
        
        @Override
        public boolean canContinueToUse() {
            return !this.raider.getNavigation().isDone() && this.raider.getTarget() == null && !this.poiPos.closerToCenterThan(this.raider.position(), this.raider.getBbWidth() + this.distanceToPoi) && !this.stuck;
        }
        
        @Override
        public void stop() {
            if (this.poiPos.closerToCenterThan(this.raider.position(), this.distanceToPoi)) {
                this.visited.add(this.poiPos);
            }
        }
        
        @Override
        public void start() {
            super.start();
            this.raider.setNoActionTime(0);
            this.raider.getNavigation().moveTo(this.poiPos.getX(), this.poiPos.getY(), this.poiPos.getZ(), this.speedModifier);
            this.stuck = false;
        }
        
        @Override
        public void tick() {
            if (this.raider.getNavigation().isDone()) {
                final Vec3 vec3 = Vec3.atBottomCenterOf(this.poiPos);
                Vec3 posTowards = DefaultRandomPos.getPosTowards(this.raider, 16, 7, vec3, 0.3141592741012573);
                if (posTowards == null) {
                    posTowards = DefaultRandomPos.getPosTowards(this.raider, 8, 7, vec3, 1.5707963705062866);
                }
                if (posTowards == null) {
                    this.stuck = true;
                    return;
                }
                this.raider.getNavigation().moveTo(posTowards.x, posTowards.y, posTowards.z, this.speedModifier);
            }
        }
        
        private boolean hasNotVisited(final BlockPos pos) {
            for (final BlockPos blockPos : this.visited) {
                if (Objects.equals(pos, blockPos)) {
                    return false;
                }
            }
            return true;
        }
        
        private void updateVisited() {
            if (this.visited.size() > 2) {
                this.visited.remove(0);
            }
        }
    }
}
