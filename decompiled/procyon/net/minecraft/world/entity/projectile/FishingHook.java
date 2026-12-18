// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.projectile;

import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import com.mojang.logging.LogUtils;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.server.level.ServerEntity;
import java.util.List;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.stats.Stats;
import net.minecraft.tags.ItemTags;
import org.bukkit.entity.ExperienceOrb;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.LootParams;
import java.util.Collection;
import java.util.Collections;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.advancements.CriteriaTriggers;
import org.bukkit.craftbukkit.CraftEquipmentSlot;
import io.papermc.paper.annotation.DoNotUse;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import java.util.function.Function;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.block.Blocks;
import org.bukkit.event.player.PlayerFishEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.entity.item.ItemEntity;
import java.util.Iterator;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.EntityHitResult;
import java.util.function.Predicate;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.MoverType;
import io.papermc.paper.event.entity.FishHookStateChangeEvent;
import org.bukkit.entity.FishHook;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.tags.FluidTags;
import org.bukkit.event.entity.EntityRemoveEvent;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.Entity;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.util.RandomSource;
import org.slf4j.Logger;

public class FishingHook extends Projectile
{
    private static final Logger LOGGER;
    private final RandomSource syncronizedRandom;
    private boolean biting;
    public int outOfWaterTime;
    private static final int MAX_OUT_OF_WATER_TIME = 10;
    public static final EntityDataAccessor<Integer> DATA_HOOKED_ENTITY;
    public static final EntityDataAccessor<Boolean> DATA_BITING;
    private int life;
    private int nibble;
    public int timeUntilLured;
    public int timeUntilHooked;
    public float fishAngle;
    private boolean openWater;
    public Entity hookedIn;
    public FishHookState currentState;
    private final int luck;
    private final int lureSpeed;
    private final InterpolationHandler interpolationHandler;
    public int minWaitTime;
    public int maxWaitTime;
    public int minLureTime;
    public int maxLureTime;
    public float minLureAngle;
    public float maxLureAngle;
    public boolean applyLure;
    public boolean rainInfluenced;
    public boolean skyInfluenced;
    
    private FishingHook(final EntityType<? extends FishingHook> type, final Level level, final int luck, final int lureSpeed) {
        super(type, level);
        this.syncronizedRandom = RandomSource.create();
        this.openWater = true;
        this.currentState = FishHookState.FLYING;
        this.interpolationHandler = new InterpolationHandler(this);
        this.minWaitTime = 100;
        this.maxWaitTime = 600;
        this.minLureTime = 20;
        this.maxLureTime = 80;
        this.minLureAngle = 0.0f;
        this.maxLureAngle = 360.0f;
        this.applyLure = true;
        this.rainInfluenced = true;
        this.skyInfluenced = true;
        this.luck = Math.max(0, luck);
        this.lureSpeed = Math.max(0, lureSpeed);
        this.minWaitTime = level.paperConfig().fishingTimeRange.minimum;
        this.maxWaitTime = level.paperConfig().fishingTimeRange.maximum;
    }
    
    public FishingHook(final EntityType<? extends FishingHook> type, final Level level) {
        this(type, level, 0, 0);
    }
    
    public FishingHook(final Player owner, final Level level, final int luck, final int lureSpeed) {
        this(EntityType.FISHING_BOBBER, level, luck, lureSpeed);
        this.setOwner(owner);
        final float xRot = owner.getXRot();
        final float yRot = owner.getYRot();
        final float cos = Mth.cos(-yRot * 0.017453292f - 3.1415927f);
        final float sin = Mth.sin(-yRot * 0.017453292f - 3.1415927f);
        final float f = -Mth.cos(-xRot * 0.017453292f);
        final float sin2 = Mth.sin(-xRot * 0.017453292f);
        final double d = owner.getX() - sin * 0.3;
        final double eyeY = owner.getEyeY();
        final double d2 = owner.getZ() - cos * 0.3;
        this.snapTo(d, eyeY, d2, yRot, xRot);
        Vec3 vec3 = new Vec3(-sin, Mth.clamp(-(sin2 / f), -5.0f, 5.0f), -cos);
        final double len = vec3.length();
        vec3 = vec3.multiply(0.6 / len + super.random.triangle(0.5, 0.0103365), 0.6 / len + super.random.triangle(0.5, 0.0103365), 0.6 / len + super.random.triangle(0.5, 0.0103365));
        this.setDeltaMovement(vec3);
        this.setYRot((float)(Mth.atan2(vec3.x, vec3.z) * 180.0 / 3.1415927410125732));
        this.setXRot((float)(Mth.atan2(vec3.y, vec3.horizontalDistance()) * 180.0 / 3.1415927410125732));
        super.yRotO = this.getYRot();
        super.xRotO = this.getXRot();
    }
    
    @Override
    public InterpolationHandler getInterpolation() {
        return this.interpolationHandler;
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        builder.define(FishingHook.DATA_HOOKED_ENTITY, 0);
        builder.define(FishingHook.DATA_BITING, false);
    }
    
    @Override
    protected boolean shouldBounceOnWorldBorder() {
        return true;
    }
    
    @Override
    public void onSyncedDataUpdated(final EntityDataAccessor<?> key) {
        if (FishingHook.DATA_HOOKED_ENTITY.equals(key)) {
            final int i = this.getEntityData().get(FishingHook.DATA_HOOKED_ENTITY);
            this.hookedIn = ((i > 0) ? this.level().getEntity(i - 1) : null);
        }
        if (FishingHook.DATA_BITING.equals(key)) {
            this.biting = this.getEntityData().get(FishingHook.DATA_BITING);
            if (this.biting) {
                this.setDeltaMovement(this.getDeltaMovement().x, -0.4f * Mth.nextFloat(this.syncronizedRandom, 0.6f, 1.0f), this.getDeltaMovement().z);
            }
        }
        super.onSyncedDataUpdated(key);
    }
    
    @Override
    public boolean shouldRenderAtSqrDistance(final double distance) {
        final double d = 64.0;
        return distance < 4096.0;
    }
    
    @Override
    public void tick() {
        this.syncronizedRandom.setSeed(this.getUUID().getLeastSignificantBits() ^ this.level().getGameTime());
        this.getInterpolation().interpolate();
        super.tick();
        final Player playerOwner = this.getPlayerOwner();
        if (playerOwner == null) {
            this.discard(EntityRemoveEvent.Cause.DESPAWN);
        }
        else if (this.level().isClientSide() || !this.shouldStopFishing(playerOwner)) {
            if (this.onGround()) {
                ++this.life;
                if (this.life >= 1200) {
                    this.discard(EntityRemoveEvent.Cause.DESPAWN);
                    return;
                }
            }
            else {
                this.life = 0;
            }
            float f = 0.0f;
            final BlockPos blockPos = this.blockPosition();
            final FluidState fluidState = this.level().getFluidState(blockPos);
            if (fluidState.is(FluidTags.WATER)) {
                f = fluidState.getHeight(this.level(), blockPos);
            }
            final boolean flag = f > 0.0f;
            if (this.currentState == FishHookState.FLYING) {
                if (this.hookedIn != null) {
                    this.setDeltaMovement(Vec3.ZERO);
                    new FishHookStateChangeEvent((FishHook)this.getBukkitEntity(), FishHook.HookState.HOOKED_ENTITY).callEvent();
                    this.currentState = FishHookState.HOOKED_IN_ENTITY;
                    return;
                }
                if (flag) {
                    this.setDeltaMovement(this.getDeltaMovement().multiply(0.3, 0.2, 0.3));
                    new FishHookStateChangeEvent((FishHook)this.getBukkitEntity(), FishHook.HookState.BOBBING).callEvent();
                    this.currentState = FishHookState.BOBBING;
                    return;
                }
                this.checkCollision();
            }
            else {
                if (this.currentState == FishHookState.HOOKED_IN_ENTITY) {
                    if (this.hookedIn != null) {
                        if (!this.hookedIn.isRemoved() && this.hookedIn.canInteractWithLevel() && this.hookedIn.level().dimension() == this.level().dimension()) {
                            this.setPos(this.hookedIn.getX(), this.hookedIn.getY(0.8), this.hookedIn.getZ());
                        }
                        else {
                            this.setHookedEntity(null);
                            new FishHookStateChangeEvent((FishHook)this.getBukkitEntity(), FishHook.HookState.UNHOOKED).callEvent();
                            this.currentState = FishHookState.FLYING;
                        }
                    }
                    return;
                }
                if (this.currentState == FishHookState.BOBBING) {
                    final Vec3 deltaMovement = this.getDeltaMovement();
                    double d = this.getY() + deltaMovement.y - blockPos.getY() - f;
                    if (Math.abs(d) < 0.01) {
                        d += Math.signum(d) * 0.1;
                    }
                    this.setDeltaMovement(deltaMovement.x * 0.9, deltaMovement.y - d * super.random.nextFloat() * 0.2, deltaMovement.z * 0.9);
                    if (this.nibble <= 0 && this.timeUntilHooked <= 0) {
                        this.openWater = true;
                    }
                    else {
                        this.openWater = (this.openWater && this.outOfWaterTime < 10 && this.calculateOpenWater(blockPos));
                    }
                    if (flag) {
                        this.outOfWaterTime = Math.max(0, this.outOfWaterTime - 1);
                        if (this.biting) {
                            this.setDeltaMovement(this.getDeltaMovement().add(0.0, -0.1 * this.syncronizedRandom.nextFloat() * this.syncronizedRandom.nextFloat(), 0.0));
                        }
                        if (!this.level().isClientSide()) {
                            this.catchingFish(blockPos);
                        }
                    }
                    else {
                        this.outOfWaterTime = Math.min(10, this.outOfWaterTime + 1);
                    }
                }
            }
            if (!fluidState.is(FluidTags.WATER) && !this.onGround() && this.hookedIn == null) {
                this.setDeltaMovement(this.getDeltaMovement().add(0.0, -0.03, 0.0));
            }
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.applyEffectsFromBlocks();
            this.updateRotation();
            if (this.currentState == FishHookState.FLYING && (this.onGround() || super.horizontalCollision)) {
                this.setDeltaMovement(Vec3.ZERO);
            }
            final double d2 = 0.92;
            this.setDeltaMovement(this.getDeltaMovement().scale(0.92));
            this.reapplyPosition();
        }
    }
    
    private boolean shouldStopFishing(final Player player) {
        if (player.canInteractWithLevel()) {
            final ItemStack mainHandItem = player.getMainHandItem();
            final ItemStack offhandItem = player.getOffhandItem();
            final boolean isFishingRod = mainHandItem.is(Items.FISHING_ROD);
            final boolean isFishingRod2 = offhandItem.is(Items.FISHING_ROD);
            if ((isFishingRod || isFishingRod2) && this.distanceToSqr(player) <= 1024.0) {
                return false;
            }
        }
        this.discard(EntityRemoveEvent.Cause.DESPAWN);
        return true;
    }
    
    private void checkCollision() {
        final HitResult hitResultOnMoveVector = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        if (UniverseConfig.accurateProjectileCollisions) {
            this.hitTargetOrDeflectSelf(hitResultOnMoveVector);
            final Vec3 pos = this.position();
            final AABB searchBox = this.getBoundingBox().expandTowards(this.getDeltaMovement()).inflate(1.0);
            for (final Entity entity : this.level().getEntities(this, searchBox, this::canHitEntity)) {
                final AABB entityBox = entity.getBoundingBox().inflate(0.3);
                if (entityBox.contains(pos)) {
                    this.preHitTargetOrDeflectSelf(new EntityHitResult(entity, pos));
                    return;
                }
            }
            this.preHitTargetOrDeflectSelf(ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity));
            return;
        }
        this.preHitTargetOrDeflectSelf(hitResultOnMoveVector);
    }
    
    @Override
    protected boolean canHitEntity(final Entity target) {
        return super.canHitEntity(target) || (target.isAlive() && target instanceof ItemEntity);
    }
    
    @Override
    protected void onHitEntity(final EntityHitResult result) {
        super.onHitEntity(result);
        if (!this.level().isClientSide()) {
            this.setHookedEntity(result.getEntity());
        }
        if (UniverseConfig.fishingHooksDoKnockback) {
            result.getEntity().hurt(this.damageSources().thrown(this, this.getOwner()), 0.0f);
        }
    }
    
    @Override
    protected void onHitBlock(final BlockHitResult result) {
        super.onHitBlock(result);
        this.setDeltaMovement(this.getDeltaMovement().normalize().scale(result.distanceTo(this)));
    }
    
    public void setHookedEntity(final Entity hookedEntity) {
        this.hookedIn = hookedEntity;
        this.getEntityData().set(FishingHook.DATA_HOOKED_ENTITY, (hookedEntity == null) ? 0 : (hookedEntity.getId() + 1));
    }
    
    private void catchingFish(final BlockPos pos) {
        final ServerLevel serverLevel = (ServerLevel)this.level();
        int i = 1;
        final BlockPos blockPos = pos.above();
        if (this.rainInfluenced && super.random.nextFloat() < 0.25f && this.level().isRainingAt(blockPos)) {
            ++i;
        }
        if (this.skyInfluenced && super.random.nextFloat() < 0.5f && !this.level().canSeeSky(blockPos)) {
            --i;
        }
        if (this.nibble > 0) {
            --this.nibble;
            if (this.nibble <= 0) {
                this.timeUntilLured = 0;
                this.timeUntilHooked = 0;
                this.getEntityData().set(FishingHook.DATA_BITING, false);
                final PlayerFishEvent playerFishEvent = new PlayerFishEvent((org.bukkit.entity.Player)this.getPlayerOwner().getBukkitEntity(), null, (FishHook)this.getBukkitEntity(), PlayerFishEvent.State.FAILED_ATTEMPT);
                playerFishEvent.callEvent();
            }
        }
        else if (this.timeUntilHooked > 0) {
            this.timeUntilHooked -= i;
            if (this.timeUntilHooked > 0) {
                this.fishAngle += (float)super.random.triangle(0.0, 9.188);
                final float f = this.fishAngle * 0.017453292f;
                final float sin = Mth.sin(f);
                final float cos = Mth.cos(f);
                final double d = this.getX() + sin * this.timeUntilHooked * 0.1f;
                final double d2 = Mth.floor(this.getY()) + 1.0f;
                final double d3 = this.getZ() + cos * this.timeUntilHooked * 0.1f;
                final BlockState blockState = serverLevel.getBlockState(BlockPos.containing(d, d2 - 1.0, d3));
                if (blockState.is(Blocks.WATER)) {
                    if (super.random.nextFloat() < 0.15f) {
                        serverLevel.sendParticles(ParticleTypes.BUBBLE, d, d2 - 0.10000000149011612, d3, 1, sin, 0.1, cos, 0.0);
                    }
                    final float f2 = sin * 0.04f;
                    final float f3 = cos * 0.04f;
                    serverLevel.sendParticles(ParticleTypes.FISHING, d, d2, d3, 0, f3, 0.01, -f2, 1.0);
                    serverLevel.sendParticles(ParticleTypes.FISHING, d, d2, d3, 0, -f3, 0.01, f2, 1.0);
                }
            }
            else {
                final PlayerFishEvent playerFishEvent = new PlayerFishEvent((org.bukkit.entity.Player)this.getPlayerOwner().getBukkitEntity(), null, (FishHook)this.getBukkitEntity(), PlayerFishEvent.State.BITE);
                if (!playerFishEvent.callEvent()) {
                    return;
                }
                this.playSound(SoundEvents.FISHING_BOBBER_SPLASH, 0.25f, 1.0f + (super.random.nextFloat() - super.random.nextFloat()) * 0.4f);
                final double d4 = this.getY() + 0.5;
                serverLevel.sendParticles(ParticleTypes.BUBBLE, this.getX(), d4, this.getZ(), (int)(1.0f + this.getBbWidth() * 20.0f), this.getBbWidth(), 0.0, this.getBbWidth(), 0.20000000298023224);
                serverLevel.sendParticles(ParticleTypes.FISHING, this.getX(), d4, this.getZ(), (int)(1.0f + this.getBbWidth() * 20.0f), this.getBbWidth(), 0.0, this.getBbWidth(), 0.20000000298023224);
                this.nibble = Mth.nextInt(super.random, 20, 40);
                this.getEntityData().set(FishingHook.DATA_BITING, true);
            }
        }
        else if (this.timeUntilLured > 0) {
            this.timeUntilLured -= i;
            float f = 0.15f;
            if (this.timeUntilLured < 20) {
                f += (20 - this.timeUntilLured) * 0.05f;
            }
            else if (this.timeUntilLured < 40) {
                f += (40 - this.timeUntilLured) * 0.02f;
            }
            else if (this.timeUntilLured < 60) {
                f += (60 - this.timeUntilLured) * 0.01f;
            }
            if (super.random.nextFloat() < f) {
                final float sin = Mth.nextFloat(super.random, 0.0f, 360.0f) * 0.017453292f;
                final float cos = Mth.nextFloat(super.random, 25.0f, 60.0f);
                final double d = this.getX() + Mth.sin(sin) * cos * 0.1;
                final double d2 = Mth.floor(this.getY()) + 1.0f;
                final double d3 = this.getZ() + Mth.cos(sin) * cos * 0.1;
                final BlockState blockState = serverLevel.getBlockState(BlockPos.containing(d, d2 - 1.0, d3));
                if (blockState.is(Blocks.WATER)) {
                    serverLevel.sendParticles(ParticleTypes.SPLASH, d, d2, d3, 2 + super.random.nextInt(2), 0.10000000149011612, 0.0, 0.10000000149011612, 0.0);
                }
            }
            if (this.timeUntilLured <= 0) {
                this.fishAngle = Mth.nextFloat(super.random, this.minLureAngle, this.maxLureAngle);
                this.timeUntilHooked = Mth.nextInt(super.random, this.minLureTime, this.maxLureTime);
                if (this.getPlayerOwner() != null) {
                    final PlayerFishEvent playerFishEvent2 = new PlayerFishEvent((org.bukkit.entity.Player)this.getPlayerOwner().getBukkitEntity(), null, (FishHook)this.getBukkitEntity(), PlayerFishEvent.State.LURED);
                    if (!playerFishEvent2.callEvent()) {
                        this.timeUntilHooked = 0;
                    }
                }
            }
        }
        else {
            this.resetTimeUntilLured();
        }
    }
    
    public void resetTimeUntilLured() {
        this.timeUntilLured = Mth.nextInt(super.random, this.minWaitTime, this.maxWaitTime);
        this.timeUntilLured -= (this.applyLure ? ((this.lureSpeed >= this.maxWaitTime) ? (this.timeUntilLured - 1) : this.lureSpeed) : 0);
    }
    
    public boolean calculateOpenWater(final BlockPos pos) {
        OpenWaterType openWaterType = OpenWaterType.INVALID;
        for (int i = -1; i <= 2; ++i) {
            final OpenWaterType openWaterTypeForArea = this.getOpenWaterTypeForArea(pos.offset(-2, i, -2), pos.offset(2, i, 2));
            switch (openWaterTypeForArea.ordinal()) {
                case 0: {
                    if (openWaterType == OpenWaterType.INVALID) {
                        return false;
                    }
                    break;
                }
                case 1: {
                    if (openWaterType == OpenWaterType.ABOVE_WATER) {
                        return false;
                    }
                    break;
                }
                case 2: {
                    return false;
                }
            }
            openWaterType = openWaterTypeForArea;
        }
        return true;
    }
    
    private OpenWaterType getOpenWaterTypeForArea(final BlockPos pos1, final BlockPos pos2) {
        return BlockPos.betweenClosedStream(pos1, pos2).map((Function<? super BlockPos, ? extends OpenWaterType>)this::getOpenWaterTypeForBlock).reduce((type1, type2) -> (type1 == type2) ? type1 : OpenWaterType.INVALID).orElse(OpenWaterType.INVALID);
    }
    
    private OpenWaterType getOpenWaterTypeForBlock(final BlockPos pos) {
        final BlockState blockState = this.level().getBlockState(pos);
        if (!blockState.isAir() && !blockState.is(Blocks.LILY_PAD)) {
            final FluidState fluidState = blockState.getFluidState();
            return (fluidState.is(FluidTags.WATER) && fluidState.isSource() && blockState.getCollisionShape(this.level(), pos).isEmpty()) ? OpenWaterType.INSIDE_WATER : OpenWaterType.INVALID;
        }
        return OpenWaterType.ABOVE_WATER;
    }
    
    public boolean isOpenWaterFishing() {
        return this.openWater;
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
    }
    
    @Deprecated
    @DoNotUse
    public int retrieve(final ItemStack stack) {
        return this.retrieve(stack, InteractionHand.MAIN_HAND);
    }
    
    public int retrieve(final ItemStack stack, final InteractionHand hand) {
        final Player playerOwner = this.getPlayerOwner();
        if (!this.level().isClientSide() && playerOwner != null && !this.shouldStopFishing(playerOwner)) {
            int i = 0;
            if (this.hookedIn != null) {
                final PlayerFishEvent playerFishEvent = new PlayerFishEvent((org.bukkit.entity.Player)playerOwner.getBukkitEntity(), this.hookedIn.getBukkitEntity(), (FishHook)this.getBukkitEntity(), CraftEquipmentSlot.getHand(hand), PlayerFishEvent.State.CAUGHT_ENTITY);
                if (!playerFishEvent.callEvent()) {
                    return 0;
                }
                if (this.hookedIn != null) {
                    this.pullEntity(this.hookedIn);
                    CriteriaTriggers.FISHING_ROD_HOOKED.trigger((ServerPlayer)playerOwner, stack, this, (Collection<ItemStack>)Collections.emptyList());
                    this.level().broadcastEntityEvent(this, (byte)31);
                    i = ((this.hookedIn instanceof ItemEntity) ? 3 : 5);
                }
            }
            else if (this.nibble > 0) {
                final LootParams lootParams = new LootParams.Builder((ServerLevel)this.level()).withParameter(LootContextParams.ORIGIN, this.position()).withParameter(LootContextParams.TOOL, stack).withParameter(LootContextParams.THIS_ENTITY, this).withLuck(this.luck + playerOwner.getLuck()).create(LootContextParamSets.FISHING);
                final LootTable lootTable = this.level().getServer().reloadableRegistries().getLootTable(BuiltInLootTables.FISHING);
                final List<ItemStack> randomItems = lootTable.getRandomItems(lootParams);
                CriteriaTriggers.FISHING_ROD_HOOKED.trigger((ServerPlayer)playerOwner, stack, this, randomItems);
                for (final ItemStack itemStack : randomItems) {
                    final ItemEntity itemEntity = new ItemEntity(this.level(), this.getX(), this.getY(), this.getZ(), itemStack);
                    final PlayerFishEvent playerFishEvent2 = new PlayerFishEvent((org.bukkit.entity.Player)playerOwner.getBukkitEntity(), itemEntity.getBukkitEntity(), (FishHook)this.getBukkitEntity(), CraftEquipmentSlot.getHand(hand), PlayerFishEvent.State.CAUGHT_FISH);
                    playerFishEvent2.setExpToDrop(super.random.nextInt(6) + 1);
                    if (!playerFishEvent2.callEvent()) {
                        return 0;
                    }
                    final double d = playerOwner.getX() - this.getX();
                    final double d2 = playerOwner.getY() - this.getY();
                    final double d3 = playerOwner.getZ() - this.getZ();
                    final double d4 = 0.1;
                    itemEntity.setDeltaMovement(d * 0.1, d2 * 0.1 + Math.sqrt(Math.sqrt(d * d + d2 * d2 + d3 * d3)) * 0.08, d3 * 0.1);
                    this.level().addFreshEntity(itemEntity);
                    if (playerFishEvent2.getExpToDrop() > 0) {
                        playerOwner.level().addFreshEntity(new net.minecraft.world.entity.ExperienceOrb(playerOwner.level(), new Vec3(playerOwner.getX(), playerOwner.getY() + 0.5, playerOwner.getZ() + 0.5), Vec3.ZERO, playerFishEvent2.getExpToDrop(), ExperienceOrb.SpawnReason.FISHING, this.getPlayerOwner(), this));
                    }
                    if (!itemStack.is(ItemTags.FISHES)) {
                        continue;
                    }
                    playerOwner.awardStat(Stats.FISH_CAUGHT, 1);
                }
                i = 1;
            }
            if (this.onGround()) {
                final PlayerFishEvent playerFishEvent = new PlayerFishEvent((org.bukkit.entity.Player)playerOwner.getBukkitEntity(), null, (FishHook)this.getBukkitEntity(), CraftEquipmentSlot.getHand(hand), PlayerFishEvent.State.IN_GROUND);
                if (!playerFishEvent.callEvent()) {
                    return 0;
                }
                i = 2;
            }
            if (i == 0) {
                final PlayerFishEvent playerFishEvent = new PlayerFishEvent((org.bukkit.entity.Player)playerOwner.getBukkitEntity(), null, (FishHook)this.getBukkitEntity(), CraftEquipmentSlot.getHand(hand), PlayerFishEvent.State.REEL_IN);
                if (!playerFishEvent.callEvent()) {
                    return 0;
                }
            }
            this.discard(EntityRemoveEvent.Cause.DESPAWN);
            return i;
        }
        return 0;
    }
    
    @Override
    public void handleEntityEvent(final byte id) {
        if (id == 31 && this.level().isClientSide()) {
            final Entity hookedIn = this.hookedIn;
            if (hookedIn instanceof final Player player) {
                if (player.isLocalPlayer()) {
                    this.pullEntity(this.hookedIn);
                }
            }
        }
        super.handleEntityEvent(id);
    }
    
    public void pullEntity(final Entity entity) {
        final Entity owner = this.getOwner();
        if (owner != null && (UniverseConfig.fishingHooksPullEntities || entity instanceof ItemEntity)) {
            final Vec3 vec3 = new Vec3(owner.getX() - this.getX(), owner.getY() - this.getY(), owner.getZ() - this.getZ()).scale(0.1);
            entity.setDeltaMovement(entity.getDeltaMovement().add(vec3));
        }
    }
    
    @Override
    protected MovementEmission getMovementEmission() {
        return MovementEmission.NONE;
    }
    
    @Override
    public void remove(final RemovalReason reason, final EntityRemoveEvent.Cause cause) {
        this.updateOwnerInfo(null);
        super.remove(reason, cause);
    }
    
    @Override
    public void onClientRemoval() {
        this.updateOwnerInfo(null);
    }
    
    @Override
    public void setOwner(final Entity owner) {
        super.setOwner(owner);
        this.updateOwnerInfo(this);
    }
    
    private void updateOwnerInfo(final FishingHook fishingHook) {
        final Player playerOwner = this.getPlayerOwner();
        if (playerOwner != null) {
            playerOwner.fishing = fishingHook;
        }
    }
    
    public Player getPlayerOwner() {
        final Entity owner = this.getOwner();
        Player player2;
        if (owner instanceof final Player player3) {
            final Player player = player2 = player3;
        }
        else {
            player2 = null;
        }
        return player2;
    }
    
    public Entity getHookedIn() {
        return this.hookedIn;
    }
    
    @Override
    public boolean canUsePortal(final boolean allowPassengers) {
        return false;
    }
    
    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket(final ServerEntity entity) {
        final Entity owner = this.getOwner();
        return new ClientboundAddEntityPacket(this, entity, (owner == null) ? this.getId() : owner.getId());
    }
    
    @Override
    public void recreateFromPacket(final ClientboundAddEntityPacket packet) {
        super.recreateFromPacket(packet);
        if (this.getPlayerOwner() == null) {
            final int data = packet.getData();
            FishingHook.LOGGER.error("Failed to recreate fishing hook on client. {} (id: {}) is not a valid owner.", this.level().getEntity(data), data);
            this.discard(null);
        }
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        DATA_HOOKED_ENTITY = SynchedEntityData.defineId(FishingHook.class, EntityDataSerializers.INT);
        DATA_BITING = SynchedEntityData.defineId(FishingHook.class, EntityDataSerializers.BOOLEAN);
    }
    
    public enum FishHookState
    {
        FLYING, 
        HOOKED_IN_ENTITY, 
        BOBBING;
    }
    
    enum OpenWaterType
    {
        ABOVE_WATER, 
        INSIDE_WATER, 
        INVALID;
    }
}
