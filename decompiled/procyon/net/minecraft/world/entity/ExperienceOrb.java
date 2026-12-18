// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity;

import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.sounds.SoundSource;
import org.bukkit.event.player.PlayerItemMendEvent;
import java.util.Optional;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import org.bukkit.event.player.PlayerExpCooldownChangeEvent;
import com.destroystokyo.paper.event.player.PlayerPickupExperienceEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.damagesource.DamageSource;
import com.destroystokyo.paper.event.entity.ExperienceOrbMergeEvent;
import java.util.List;
import io.papermc.paper.configuration.GlobalConfiguration;
import java.util.Iterator;
import java.util.function.Predicate;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import org.bukkit.event.entity.EntityTargetLivingEntityEvent;
import org.bukkit.craftbukkit.entity.CraftLivingEntity;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.event.entity.EntityTargetEvent;
import org.bukkit.event.entity.EntityRemoveEvent;
import net.minecraft.tags.FluidTags;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import io.papermc.paper.annotation.DoNotUse;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.storage.ValueInput;
import java.util.UUID;
import net.minecraft.world.entity.player.Player;
import net.minecraft.network.syncher.EntityDataAccessor;

public class ExperienceOrb extends Entity
{
    public static final EntityDataAccessor<Integer> DATA_VALUE;
    private static final int LIFETIME = 6000;
    private static final int ENTITY_SCAN_PERIOD = 20;
    private static final int MAX_FOLLOW_DIST = 8;
    private static final int ORB_GROUPS_PER_AREA = 40;
    private static final double ORB_MERGE_DISTANCE = 0.5;
    private static final short DEFAULT_HEALTH = 5;
    private static final short DEFAULT_AGE = 0;
    private static final short DEFAULT_VALUE = 0;
    private static final int DEFAULT_COUNT = 1;
    private int age;
    private int health;
    public int count;
    private Player followingPlayer;
    private final InterpolationHandler interpolation;
    public UUID sourceEntityId;
    public UUID triggerEntityId;
    public org.bukkit.entity.ExperienceOrb.SpawnReason spawnReason;
    
    private void loadPaperNBT(final ValueInput input) {
        input.read("Paper.ExpData", CompoundTag.CODEC).ifPresent(expData -> {
            this.sourceEntityId = expData.read("source", UUIDUtil.CODEC).orElse(null);
            this.triggerEntityId = expData.read("trigger", UUIDUtil.CODEC).orElse(null);
            expData.getString("reason").ifPresent(reason -> {
                try {
                    this.spawnReason = org.bukkit.entity.ExperienceOrb.SpawnReason.valueOf(reason);
                }
                catch (final Exception e) {
                    this.level().getCraftServer().getLogger().warning("Invalid spawnReason set for experience orb: " + e.getMessage() + " - " + reason);
                }
            });
        });
    }
    
    private void savePaperNBT(final ValueOutput output) {
        final CompoundTag expData = new CompoundTag();
        expData.storeNullable("source", UUIDUtil.CODEC, this.sourceEntityId);
        expData.storeNullable("trigger", UUIDUtil.CODEC, this.triggerEntityId);
        if (this.spawnReason != org.bukkit.entity.ExperienceOrb.SpawnReason.UNKNOWN) {
            expData.putString("reason", this.spawnReason.name());
        }
        output.store("Paper.ExpData", CompoundTag.CODEC, expData);
    }
    
    @Deprecated
    @DoNotUse
    public ExperienceOrb(final Level level, final double x, final double y, final double z, final int value) {
        this(level, x, y, z, value, null, null, null);
    }
    
    public ExperienceOrb(final Level level, final double x, final double y, final double z, final int value, final org.bukkit.entity.ExperienceOrb.SpawnReason reason, final Entity triggerId, final Entity sourceId) {
        this(level, new Vec3(x, y, z), Vec3.ZERO, value, reason, triggerId, sourceId);
    }
    
    @Deprecated
    @DoNotUse
    public ExperienceOrb(final Level level, final Vec3 pos, final Vec3 direction, final int value) {
        this(level, pos, direction, value, null, null, null);
    }
    
    public ExperienceOrb(final Level level, final Vec3 pos, final Vec3 direction, final int value, final org.bukkit.entity.ExperienceOrb.SpawnReason reason, final Entity triggerId, final Entity sourceId) {
        this(EntityType.EXPERIENCE_ORB, level);
        this.sourceEntityId = ((sourceId != null) ? sourceId.getUUID() : null);
        this.triggerEntityId = ((triggerId != null) ? triggerId.getUUID() : null);
        this.spawnReason = ((reason != null) ? reason : org.bukkit.entity.ExperienceOrb.SpawnReason.UNKNOWN);
        this.setPos(pos);
        if (!level.isClientSide()) {
            this.setYRot(super.random.nextFloat() * 360.0f);
            Vec3 vec3 = new Vec3((super.random.nextDouble() * 0.2 - 0.1) * 2.0, super.random.nextDouble() * 0.2 * 2.0, (super.random.nextDouble() * 0.2 - 0.1) * 2.0);
            if (direction.lengthSqr() > 0.0 && direction.dot(vec3) < 0.0) {
                vec3 = vec3.scale(-1.0);
            }
            final double size = this.getBoundingBox().getSize();
            this.setPos(pos.add(direction.normalize().scale(size * 0.5)));
            this.setDeltaMovement(vec3);
            if (!level.noCollision(this.getBoundingBox())) {
                this.unstuckIfPossible(size);
            }
        }
        this.setValue(value);
    }
    
    public ExperienceOrb(final EntityType<? extends ExperienceOrb> type, final Level level) {
        super(type, level);
        this.age = 0;
        this.health = 5;
        this.count = 1;
        this.interpolation = new InterpolationHandler(this);
        this.spawnReason = org.bukkit.entity.ExperienceOrb.SpawnReason.UNKNOWN;
    }
    
    protected void unstuckIfPossible(final double size) {
        final Vec3 vec3 = this.position().add(0.0, this.getBbHeight() / 2.0, 0.0);
        final VoxelShape voxelShape = Shapes.create(AABB.ofSize(vec3, size, size, size));
        this.level().findFreePosition(this, voxelShape, vec3, this.getBbWidth(), this.getBbHeight(), this.getBbWidth()).ifPresent(vec31 -> this.setPos(vec31.add(0.0, -this.getBbHeight() / 2.0, 0.0)));
    }
    
    @Override
    protected MovementEmission getMovementEmission() {
        return MovementEmission.NONE;
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        builder.define(ExperienceOrb.DATA_VALUE, 0);
    }
    
    @Override
    protected double getDefaultGravity() {
        return 0.03;
    }
    
    @Override
    public void tick() {
        this.interpolation.interpolate();
        if (super.firstTick && this.level().isClientSide()) {
            super.firstTick = false;
        }
        else {
            super.tick();
            final boolean flag = !this.level().noCollision(this.getBoundingBox());
            if (super.isEyeInWater) {
                this.setUnderwaterMovement();
            }
            else if (!flag) {
                this.applyGravity();
            }
            if (this.level().getFluidState(this.blockPosition()).is(FluidTags.LAVA)) {
                this.setDeltaMovement((super.random.nextFloat() - super.random.nextFloat()) * 0.2f, 0.20000000298023224, (super.random.nextFloat() - super.random.nextFloat()) * 0.2f);
            }
            if (super.tickCount % 20 == 1) {
                this.scanForMerges();
            }
            this.followNearbyPlayer();
            if (this.followingPlayer == null && !this.level().isClientSide() && flag) {
                final boolean flag2 = !this.level().noCollision(this.getBoundingBox().move(this.getDeltaMovement()));
                if (flag2) {
                    this.moveTowardsClosestSpace(this.getX(), (this.getBoundingBox().minY + this.getBoundingBox().maxY) / 2.0, this.getZ());
                    super.needsSync = true;
                }
            }
            final double d = this.getDeltaMovement().y;
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.applyEffectsFromBlocks();
            float f = 0.98f;
            if (this.onGround()) {
                f = this.level().getBlockState(this.getBlockPosBelowThatAffectsMyMovement()).getBlock().getFriction() * 0.98f;
            }
            this.setDeltaMovement(this.getDeltaMovement().scale(f));
            if (super.verticalCollisionBelow && d < -this.getGravity()) {
                this.setDeltaMovement(new Vec3(this.getDeltaMovement().x, -d * 0.4, this.getDeltaMovement().z));
            }
            ++this.age;
            if (this.age >= 6000) {
                this.discard(EntityRemoveEvent.Cause.DESPAWN);
            }
        }
    }
    
    private void followNearbyPlayer() {
        final Player prevTarget = this.followingPlayer;
        if (this.followingPlayer == null || this.followingPlayer.isSpectator() || this.followingPlayer.distanceToSqr(this) > 64.0) {
            final Player nearestPlayer = this.level().getNearestPlayer(this, 8.0);
            if (nearestPlayer != null && !nearestPlayer.isSpectator() && !nearestPlayer.isDeadOrDying()) {
                this.followingPlayer = nearestPlayer;
            }
            else {
                this.followingPlayer = null;
            }
        }
        boolean cancelled = false;
        if (this.followingPlayer != prevTarget) {
            final EntityTargetLivingEntityEvent event = CraftEventFactory.callEntityTargetLivingEvent(this, this.followingPlayer, (this.followingPlayer != null) ? EntityTargetEvent.TargetReason.CLOSEST_PLAYER : EntityTargetEvent.TargetReason.FORGOT_TARGET);
            final LivingEntity target = (event.getTarget() == null) ? null : ((CraftLivingEntity)event.getTarget()).getHandle();
            cancelled = event.isCancelled();
            if (cancelled) {
                this.followingPlayer = prevTarget;
            }
            else {
                this.followingPlayer = ((target instanceof Player) ? ((Player)target) : null);
            }
        }
        if (this.followingPlayer != null && !cancelled) {
            final Vec3 vec3 = new Vec3(this.followingPlayer.getX() - this.getX(), this.followingPlayer.getY() + this.followingPlayer.getEyeHeight() / 2.0 - this.getY(), this.followingPlayer.getZ() - this.getZ());
            final double d = vec3.lengthSqr();
            final double d2 = 1.0 - Math.sqrt(d) / 8.0;
            this.setDeltaMovement(this.getDeltaMovement().add(vec3.normalize().scale(d2 * d2 * 0.1)));
        }
    }
    
    @Override
    public BlockPos getBlockPosBelowThatAffectsMyMovement() {
        return this.getOnPos(0.999999f);
    }
    
    private void scanForMerges() {
        if (this.level() instanceof ServerLevel) {
            for (final ExperienceOrb experienceOrb : this.level().getEntities((EntityTypeTest<Entity, ExperienceOrb>)EntityTypeTest.forClass((Class<T>)ExperienceOrb.class), this.getBoundingBox().inflate(0.5), this::canMerge)) {
                this.merge(experienceOrb);
            }
        }
    }
    
    public static void award(final ServerLevel level, final Vec3 pos, final int amount) {
        awardWithDirection(level, pos, Vec3.ZERO, amount);
    }
    
    public static void awardWithDirection(final ServerLevel level, final Vec3 pos, final Vec3 direction, final int amount) {
        awardWithDirection(level, pos, direction, amount, null, null, null);
    }
    
    public static void awardWithDirection(final ServerLevel level, final Vec3 pos, final Vec3 direction, int amount, final org.bukkit.entity.ExperienceOrb.SpawnReason reason, final Entity triggerId, final Entity sourceId) {
        while (amount > 0) {
            final int experienceValue = getExperienceValue(amount);
            amount -= experienceValue;
            if (!tryMergeToExisting(level, pos, experienceValue)) {
                level.addFreshEntity(new ExperienceOrb(level, pos, direction, experienceValue, reason, triggerId, sourceId));
            }
        }
    }
    
    private static boolean tryMergeToExisting(final ServerLevel level, final Vec3 pos, final int amount) {
        final AABB aabb = AABB.ofSize(pos, 1.0, 1.0, 1.0);
        final int randomInt = level.getRandom().nextInt(GlobalConfiguration.get().misc.xpOrbGroupsPerArea.or(40));
        final List<ExperienceOrb> entities = level.getEntities((EntityTypeTest<Entity, ExperienceOrb>)EntityTypeTest.forClass((Class<T>)ExperienceOrb.class), aabb, experienceOrb1 -> canMerge(experienceOrb1, randomInt, amount));
        if (!entities.isEmpty()) {
            final ExperienceOrb experienceOrb2;
            final ExperienceOrb experienceOrb = experienceOrb2 = entities.get(0);
            ++experienceOrb2.count;
            experienceOrb.age = 0;
            return true;
        }
        return false;
    }
    
    private boolean canMerge(final ExperienceOrb orb) {
        return orb != this && canMerge(orb, this.getId(), this.getValue());
    }
    
    private static boolean canMerge(final ExperienceOrb orb, final int amount, final int other) {
        return !orb.isRemoved() && (orb.getId() - amount) % GlobalConfiguration.get().misc.xpOrbGroupsPerArea.or(40) == 0 && orb.getValue() == other;
    }
    
    private void merge(final ExperienceOrb orb) {
        if (!new ExperienceOrbMergeEvent((org.bukkit.entity.ExperienceOrb)this.getBukkitEntity(), (org.bukkit.entity.ExperienceOrb)orb.getBukkitEntity()).callEvent()) {
            return;
        }
        this.count += orb.count;
        this.age = Math.min(this.age, orb.age);
        orb.discard(EntityRemoveEvent.Cause.MERGE);
    }
    
    private void setUnderwaterMovement() {
        final Vec3 deltaMovement = this.getDeltaMovement();
        this.setDeltaMovement(deltaMovement.x * 0.9900000095367432, Math.min(deltaMovement.y + 5.000000237487257E-4, 0.05999999865889549), deltaMovement.z * 0.9900000095367432);
    }
    
    @Override
    protected void doWaterSplashEffect() {
    }
    
    @Override
    public final boolean hurtClient(final DamageSource damageSource) {
        return !this.isInvulnerableToBase(damageSource);
    }
    
    @Override
    public final boolean hurtServer(final ServerLevel level, final DamageSource damageSource, final float amount) {
        if (this.isInvulnerableToBase(damageSource)) {
            return false;
        }
        this.markHurt();
        this.health -= (int)amount;
        if (this.health <= 0) {
            this.discard(EntityRemoveEvent.Cause.DEATH);
        }
        return true;
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        output.putShort("Health", (short)this.health);
        output.putShort("Age", (short)this.age);
        output.putInt("Value", this.getValue());
        output.putInt("Count", this.count);
        this.savePaperNBT(output);
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        this.health = input.getShortOr("Health", (short)5);
        this.age = input.getShortOr("Age", (short)0);
        this.setValue(input.getIntOr("Value", 0));
        this.count = input.read("Count", ExtraCodecs.POSITIVE_INT).orElse(1);
        this.loadPaperNBT(input);
    }
    
    @Override
    public void playerTouch(final Player entity) {
        if (entity instanceof final ServerPlayer serverPlayer) {
            if (entity.takeXpDelay == 0 && new PlayerPickupExperienceEvent(serverPlayer.getBukkitEntity(), (org.bukkit.entity.ExperienceOrb)this.getBukkitEntity()).callEvent()) {
                entity.takeXpDelay = CraftEventFactory.callPlayerXpCooldownEvent(entity, 2, PlayerExpCooldownChangeEvent.ChangeReason.PICKUP_ORB).getNewCooldown();
                entity.take(this, 1);
                final int i = this.repairPlayerItems(serverPlayer, this.getValue());
                if (i > 0) {
                    entity.giveExperiencePoints(CraftEventFactory.callPlayerExpChangeEvent(entity, this, i).getAmount());
                }
                --this.count;
                if (this.count == 0) {
                    this.discard(EntityRemoveEvent.Cause.PICKUP);
                }
            }
        }
    }
    
    private int repairPlayerItems(final ServerPlayer player, final int value) {
        final Optional<EnchantedItemInUse> randomItemWith = EnchantmentHelper.getRandomItemWith(EnchantmentEffectComponents.REPAIR_WITH_XP, player, ItemStack::isDamaged);
        if (!randomItemWith.isPresent()) {
            return value;
        }
        final ItemStack itemStack = randomItemWith.get().itemStack();
        final int i = EnchantmentHelper.modifyDurabilityToRepairFromXp(player.level(), itemStack, value);
        int min = Math.min(i, itemStack.getDamageValue());
        final int consumedExperience = (min > 0) ? (min * value / i) : 0;
        final PlayerItemMendEvent event = CraftEventFactory.callPlayerItemMendEvent(player, this, itemStack, randomItemWith.get().inSlot(), min, consumedExperience);
        min = event.getRepairAmount();
        if (event.isCancelled()) {
            return value;
        }
        itemStack.setDamageValue(itemStack.getDamageValue() - min);
        if (min > 0) {
            final int i2 = value - min * value / i;
            if (i2 > 0) {
                return this.repairPlayerItems(player, i2);
            }
        }
        return 0;
    }
    
    public int getValue() {
        return super.entityData.get(ExperienceOrb.DATA_VALUE);
    }
    
    public void setValue(final int value) {
        super.entityData.set(ExperienceOrb.DATA_VALUE, value);
    }
    
    public int getIcon() {
        final int value = this.getValue();
        if (value >= 2477) {
            return 10;
        }
        if (value >= 1237) {
            return 9;
        }
        if (value >= 617) {
            return 8;
        }
        if (value >= 307) {
            return 7;
        }
        if (value >= 149) {
            return 6;
        }
        if (value >= 73) {
            return 5;
        }
        if (value >= 37) {
            return 4;
        }
        if (value >= 17) {
            return 3;
        }
        if (value >= 7) {
            return 2;
        }
        return (value >= 3) ? 1 : 0;
    }
    
    public static int getExperienceValue(final int expValue) {
        if (expValue > 162670129) {
            return expValue - 100000;
        }
        if (expValue > 81335063) {
            return 81335063;
        }
        if (expValue > 40667527) {
            return 40667527;
        }
        if (expValue > 20333759) {
            return 20333759;
        }
        if (expValue > 10166857) {
            return 10166857;
        }
        if (expValue > 5083423) {
            return 5083423;
        }
        if (expValue > 2541701) {
            return 2541701;
        }
        if (expValue > 1270849) {
            return 1270849;
        }
        if (expValue > 635413) {
            return 635413;
        }
        if (expValue > 317701) {
            return 317701;
        }
        if (expValue > 158849) {
            return 158849;
        }
        if (expValue > 79423) {
            return 79423;
        }
        if (expValue > 39709) {
            return 39709;
        }
        if (expValue > 19853) {
            return 19853;
        }
        if (expValue > 9923) {
            return 9923;
        }
        if (expValue > 4957) {
            return 4957;
        }
        if (expValue >= 2477) {
            return 2477;
        }
        if (expValue >= 1237) {
            return 1237;
        }
        if (expValue >= 617) {
            return 617;
        }
        if (expValue >= 307) {
            return 307;
        }
        if (expValue >= 149) {
            return 149;
        }
        if (expValue >= 73) {
            return 73;
        }
        if (expValue >= 37) {
            return 37;
        }
        if (expValue >= 17) {
            return 17;
        }
        if (expValue >= 7) {
            return 7;
        }
        return (expValue >= 3) ? 3 : 1;
    }
    
    @Override
    public boolean isAttackable() {
        return false;
    }
    
    @Override
    public SoundSource getSoundSource() {
        return SoundSource.AMBIENT;
    }
    
    @Override
    public InterpolationHandler getInterpolation() {
        return this.interpolation;
    }
    
    static {
        DATA_VALUE = SynchedEntityData.defineId(ExperienceOrb.class, EntityDataSerializers.INT);
    }
}
