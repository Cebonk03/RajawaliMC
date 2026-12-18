// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.vehicle.boat;

import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;
import org.bukkit.event.entity.EntityRemoveEvent;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import com.google.common.collect.UnmodifiableIterator;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.vehicle.DismountHelper;
import com.google.common.collect.Lists;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.WaterlilyBlock;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.tags.FluidTags;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import java.util.Iterator;
import java.util.List;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.EntityTypeTags;
import com.universeprojects.config.UniverseConfig;
import java.util.function.Predicate;
import net.minecraft.world.entity.EntitySelector;
import org.bukkit.event.vehicle.VehicleMoveEvent;
import org.bukkit.event.vehicle.VehicleUpdateEvent;
import org.bukkit.craftbukkit.util.CraftLocation;
import net.minecraft.world.entity.MoverType;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundPaddleBoatPacket;
import org.bukkit.event.vehicle.VehicleEntityCollisionEvent;
import org.bukkit.entity.Vehicle;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.BlockUtil;
import net.minecraft.core.Direction;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import org.bukkit.Location;
import net.minecraft.world.item.Item;
import java.util.function.Supplier;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.vehicle.VehicleEntity;

public abstract class AbstractBoat extends VehicleEntity implements Leashable
{
    public static final EntityDataAccessor<Boolean> DATA_ID_PADDLE_LEFT;
    public static final EntityDataAccessor<Boolean> DATA_ID_PADDLE_RIGHT;
    public static final EntityDataAccessor<Integer> DATA_ID_BUBBLE_TIME;
    public static final int PADDLE_LEFT = 0;
    public static final int PADDLE_RIGHT = 1;
    private static final int TIME_TO_EJECT = 60;
    private static final float PADDLE_SPEED = 0.3926991f;
    public static final double PADDLE_SOUND_TIME = 0.7853981852531433;
    public static final int BUBBLE_TIME = 60;
    private final float[] paddlePositions;
    private float outOfControlTicks;
    private float deltaRotation;
    private final InterpolationHandler interpolation;
    private boolean inputLeft;
    private boolean inputRight;
    private boolean inputUp;
    private boolean inputDown;
    private double waterLevel;
    private float landFriction;
    public Status status;
    private Status oldStatus;
    private double lastYd;
    private boolean isAboveBubbleColumn;
    private boolean bubbleColumnDirectionIsDown;
    private float bubbleMultiplier;
    private float bubbleAngle;
    private float bubbleAngleO;
    private LeashData leashData;
    private final Supplier<Item> dropItem;
    public double maxSpeed;
    public double occupiedDeceleration;
    public double unoccupiedDeceleration;
    public boolean landBoats;
    private Location lastLocation;
    
    public AbstractBoat(final EntityType<? extends AbstractBoat> type, final Level level, final Supplier<Item> dropItem) {
        super(type, level);
        this.paddlePositions = new float[2];
        this.interpolation = new InterpolationHandler(this, 3);
        this.maxSpeed = 0.4;
        this.occupiedDeceleration = 0.2;
        this.unoccupiedDeceleration = -1.0;
        this.landBoats = false;
        this.dropItem = dropItem;
        super.blocksBuilding = true;
    }
    
    public void setInitialPos(final double x, final double y, final double z) {
        this.setPos(x, y, z);
        super.xo = x;
        super.yo = y;
        super.zo = z;
    }
    
    @Override
    protected MovementEmission getMovementEmission() {
        return MovementEmission.EVENTS;
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(AbstractBoat.DATA_ID_PADDLE_LEFT, false);
        builder.define(AbstractBoat.DATA_ID_PADDLE_RIGHT, false);
        builder.define(AbstractBoat.DATA_ID_BUBBLE_TIME, 0);
    }
    
    @Override
    public boolean canCollideWith(final Entity entity) {
        return canVehicleCollide(this, entity);
    }
    
    public static boolean canVehicleCollide(final Entity first, final Entity second) {
        return (second.canBeCollidedWith(first) || second.isPushable()) && !first.isPassengerOfSameVehicle(second);
    }
    
    @Override
    public boolean canBeCollidedWith(final Entity entity) {
        return true;
    }
    
    @Override
    public boolean isCollidable(final boolean ignoreClimbing) {
        return true;
    }
    
    @Override
    public Vec3 getRelativePortalPosition(final Direction.Axis axis, final BlockUtil.FoundRectangle portal) {
        return LivingEntity.resetForwardDirectionOfRelativePortalPosition(super.getRelativePortalPosition(axis, portal));
    }
    
    protected abstract double rideHeight(final EntityDimensions p0);
    
    @Override
    protected Vec3 getPassengerAttachmentPoint(final Entity entity, final EntityDimensions dimensions, final float partialTick) {
        float singlePassengerXOffset = this.getSinglePassengerXOffset();
        if (this.getPassengers().size() > 1) {
            final int index = this.getPassengers().indexOf(entity);
            if (index == 0) {
                singlePassengerXOffset = 0.2f;
            }
            else {
                singlePassengerXOffset = -0.6f;
            }
            if (entity instanceof Animal) {
                singlePassengerXOffset += 0.2f;
            }
        }
        return new Vec3(0.0, this.rideHeight(dimensions), singlePassengerXOffset).yRot(-this.getYRot() * 0.017453292f);
    }
    
    @Override
    public void onAboveBubbleColumn(final boolean downwards, final BlockPos pos) {
        if (this.level() instanceof ServerLevel) {
            this.isAboveBubbleColumn = true;
            this.bubbleColumnDirectionIsDown = downwards;
            if (this.getBubbleTime() == 0) {
                this.setBubbleTime(60);
            }
        }
        if (!this.isUnderWater() && super.random.nextInt(100) == 0) {
            this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), this.getSwimSplashSound(), this.getSoundSource(), 1.0f, 0.8f + 0.4f * super.random.nextFloat(), false);
            this.level().addParticle(ParticleTypes.SPLASH, this.getX() + super.random.nextFloat(), this.getY() + 0.7, this.getZ() + super.random.nextFloat(), 0.0, 0.0, 0.0);
            this.gameEvent(GameEvent.SPLASH, this.getControllingPassenger());
        }
    }
    
    @Override
    public void push(final Entity entity) {
        if (!this.level().paperConfig().collisions.allowVehicleCollisions && this.level().paperConfig().collisions.onlyPlayersCollide && !(entity instanceof Player)) {
            return;
        }
        if (entity instanceof AbstractBoat) {
            if (entity.getBoundingBox().minY < this.getBoundingBox().maxY) {
                if (!this.isPassengerOfSameVehicle(entity)) {
                    final VehicleEntityCollisionEvent event = new VehicleEntityCollisionEvent((Vehicle)this.getBukkitEntity(), entity.getBukkitEntity());
                    if (!event.callEvent()) {
                        return;
                    }
                }
                super.push(entity);
            }
        }
        else if (entity.getBoundingBox().minY <= this.getBoundingBox().minY) {
            if (!this.isPassengerOfSameVehicle(entity)) {
                final VehicleEntityCollisionEvent event = new VehicleEntityCollisionEvent((Vehicle)this.getBukkitEntity(), entity.getBukkitEntity());
                if (!event.callEvent()) {
                    return;
                }
            }
            super.push(entity);
        }
    }
    
    @Override
    public void animateHurt(final float yaw) {
        this.setHurtDir(-this.getHurtDir());
        this.setHurtTime(10);
        this.setDamage(this.getDamage() * 11.0f);
    }
    
    @Override
    public boolean isPickable() {
        return !this.isRemoved();
    }
    
    @Override
    public InterpolationHandler getInterpolation() {
        return this.interpolation;
    }
    
    @Override
    public Direction getMotionDirection() {
        return this.getDirection().getClockWise();
    }
    
    @Override
    public void tick() {
        this.oldStatus = this.status;
        this.status = this.getStatus();
        if (this.status != Status.UNDER_WATER && this.status != Status.UNDER_FLOWING_WATER) {
            this.outOfControlTicks = 0.0f;
        }
        else {
            ++this.outOfControlTicks;
        }
        if (!this.level().isClientSide() && this.outOfControlTicks >= 60.0f) {
            this.ejectPassengers();
        }
        if (this.getHurtTime() > 0) {
            this.setHurtTime(this.getHurtTime() - 1);
        }
        if (this.getDamage() > 0.0f) {
            this.setDamage(this.getDamage() - 1.0f);
        }
        super.tick();
        this.interpolation.interpolate();
        if (this.isLocalInstanceAuthoritative()) {
            if (!(this.getFirstPassenger() instanceof Player)) {
                this.setPaddleState(false, false);
            }
            this.floatBoat();
            if (this.level().isClientSide()) {
                this.controlBoat();
                this.level().sendPacketToServer(new ServerboundPaddleBoatPacket(this.getPaddleState(0), this.getPaddleState(1)));
            }
            this.move(MoverType.SELF, this.getDeltaMovement());
        }
        else {
            this.setDeltaMovement(Vec3.ZERO);
        }
        final Location to = CraftLocation.toBukkit(this.position(), this.level(), this.getYRot(), this.getXRot());
        final Vehicle vehicle = (Vehicle)this.getBukkitEntity();
        new VehicleUpdateEvent(vehicle).callEvent();
        if (this.lastLocation != null && !this.lastLocation.equals(to)) {
            final VehicleMoveEvent event = new VehicleMoveEvent(vehicle, this.lastLocation, to);
            event.callEvent();
        }
        this.lastLocation = vehicle.getLocation();
        this.applyEffectsFromBlocks();
        this.applyEffectsFromBlocks();
        this.tickBubbleColumn();
        for (int i = 0; i <= 1; ++i) {
            if (this.getPaddleState(i)) {
                if (!this.isSilent() && this.paddlePositions[i] % 6.2831855f <= 0.7853982f && (this.paddlePositions[i] + 0.3926991f) % 6.2831855f >= 0.7853982f) {
                    final SoundEvent paddleSound = this.getPaddleSound();
                    if (paddleSound != null) {
                        final Vec3 viewVector = this.getViewVector(1.0f);
                        final double d = (i == 1) ? (-viewVector.z) : viewVector.z;
                        final double d2 = (i == 1) ? viewVector.x : (-viewVector.x);
                        this.level().playSound(null, this.getX() + d, this.getY(), this.getZ() + d2, paddleSound, this.getSoundSource(), 1.0f, 0.8f + 0.4f * super.random.nextFloat());
                    }
                }
                this.paddlePositions[i] += 0.3926991f;
            }
            else {
                this.paddlePositions[i] = 0.0f;
            }
        }
        final List<Entity> entities = this.level().getEntities(this, this.getBoundingBox().inflate(0.20000000298023224, -0.009999999776482582, 0.20000000298023224), EntitySelector.pushableBy(this));
        if (!entities.isEmpty()) {
            final boolean flag = !this.level().isClientSide() && !(this.getControllingPassenger() instanceof Player);
            int boatCount = 0;
            for (final Entity entity : entities) {
                if (UniverseConfig.removeExcessBoats && entity instanceof AbstractBoat && boatCount++ >= UniverseConfig.excessBoatsLimit) {
                    entity.discard();
                    return;
                }
                if (entity.hasPassenger(this)) {
                    continue;
                }
                if (flag && this.getPassengers().size() < this.getMaxPassengers() && !entity.isPassenger() && this.hasEnoughSpaceFor(entity) && entity instanceof LivingEntity && !entity.getType().is(EntityTypeTags.CANNOT_BE_PUSHED_ONTO_BOATS)) {
                    entity.startRiding(this);
                }
                else {
                    this.push(entity);
                }
            }
        }
    }
    
    private void tickBubbleColumn() {
        if (this.level().isClientSide()) {
            final int bubbleTime = this.getBubbleTime();
            if (bubbleTime > 0) {
                this.bubbleMultiplier += 0.05f;
            }
            else {
                this.bubbleMultiplier -= 0.1f;
            }
            this.bubbleMultiplier = Mth.clamp(this.bubbleMultiplier, 0.0f, 1.0f);
            this.bubbleAngleO = this.bubbleAngle;
            this.bubbleAngle = 10.0f * (float)Math.sin(0.5 * super.tickCount) * this.bubbleMultiplier;
        }
        else {
            if (!this.isAboveBubbleColumn) {
                this.setBubbleTime(0);
            }
            int bubbleTime = this.getBubbleTime();
            if (bubbleTime > 0) {
                this.setBubbleTime(--bubbleTime);
                final int i = 60 - bubbleTime - 1;
                if (i > 0 && bubbleTime == 0) {
                    this.setBubbleTime(0);
                    final Vec3 deltaMovement = this.getDeltaMovement();
                    if (this.bubbleColumnDirectionIsDown) {
                        this.setDeltaMovement(deltaMovement.add(0.0, -0.7, 0.0));
                        this.ejectPassengers();
                    }
                    else {
                        this.setDeltaMovement(deltaMovement.x, this.hasPassenger(entity -> entity instanceof Player) ? 2.7 : 0.6, deltaMovement.z);
                    }
                }
                this.isAboveBubbleColumn = false;
            }
        }
    }
    
    protected SoundEvent getPaddleSound() {
        return switch (this.getStatus().ordinal()) {
            case 0,  1,  2 -> SoundEvents.BOAT_PADDLE_WATER;
            case 3 -> SoundEvents.BOAT_PADDLE_LAND;
            default -> null;
        };
    }
    
    public void setPaddleState(final boolean left, final boolean right) {
        super.entityData.set(AbstractBoat.DATA_ID_PADDLE_LEFT, left);
        super.entityData.set(AbstractBoat.DATA_ID_PADDLE_RIGHT, right);
    }
    
    public float getRowingTime(final int side, final float partialTick) {
        return this.getPaddleState(side) ? Mth.clampedLerp(partialTick, this.paddlePositions[side] - 0.3926991f, this.paddlePositions[side]) : 0.0f;
    }
    
    @Override
    public LeashData getLeashData() {
        return this.leashData;
    }
    
    @Override
    public void setLeashData(final LeashData leashData) {
        this.leashData = leashData;
    }
    
    @Override
    public Vec3 getLeashOffset() {
        return new Vec3(0.0, 0.88f * this.getBbHeight(), 0.64f * this.getBbWidth());
    }
    
    @Override
    public boolean supportQuadLeash() {
        return true;
    }
    
    @Override
    public Vec3[] getQuadLeashOffsets() {
        return Leashable.createQuadLeashOffsets(this, 0.0, 0.64, 0.382, 0.88);
    }
    
    public Status getStatus() {
        final Status status = this.isUnderwater();
        if (status != null) {
            this.waterLevel = this.getBoundingBox().maxY;
            return status;
        }
        if (this.checkInWater()) {
            return Status.IN_WATER;
        }
        final float groundFriction = this.getGroundFriction();
        if (groundFriction > 0.0f) {
            this.landFriction = groundFriction;
            return Status.ON_LAND;
        }
        return Status.IN_AIR;
    }
    
    public float getWaterLevelAbove() {
        final AABB boundingBox = this.getBoundingBox();
        final int floor = Mth.floor(boundingBox.minX);
        final int ceil = Mth.ceil(boundingBox.maxX);
        final int floor2 = Mth.floor(boundingBox.maxY);
        final int ceil2 = Mth.ceil(boundingBox.maxY - this.lastYd);
        final int floor3 = Mth.floor(boundingBox.minZ);
        final int ceil3 = Mth.ceil(boundingBox.maxZ);
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        int i = floor2;
    Label_0196_Outer:
        while (i < ceil2) {
            float f = 0.0f;
            int i2 = floor;
        Label_0196:
            while (true) {
                while (i2 < ceil) {
                    for (int i3 = floor3; i3 < ceil3; ++i3) {
                        mutableBlockPos.set(i2, i, i3);
                        final FluidState fluidState = this.level().getFluidState(mutableBlockPos);
                        if (fluidState.is(FluidTags.WATER)) {
                            f = Math.max(f, fluidState.getHeight(this.level(), mutableBlockPos));
                        }
                        if (f >= 1.0f) {
                            break Label_0196;
                        }
                    }
                    ++i2;
                    continue Label_0196_Outer;
                    ++i;
                    continue Label_0196_Outer;
                }
                if (f < 1.0f) {
                    return mutableBlockPos.getY() + f;
                }
                continue Label_0196;
            }
        }
        return (float)(ceil2 + 1);
    }
    
    public float getGroundFriction() {
        final AABB boundingBox = this.getBoundingBox();
        final AABB aabb = new AABB(boundingBox.minX, boundingBox.minY - 0.001, boundingBox.minZ, boundingBox.maxX, boundingBox.minY, boundingBox.maxZ);
        final int i = Mth.floor(aabb.minX) - 1;
        final int i2 = Mth.ceil(aabb.maxX) + 1;
        final int i3 = Mth.floor(aabb.minY) - 1;
        final int i4 = Mth.ceil(aabb.maxY) + 1;
        final int i5 = Mth.floor(aabb.minZ) - 1;
        final int i6 = Mth.ceil(aabb.maxZ) + 1;
        final VoxelShape voxelShape = Shapes.create(aabb);
        float f = 0.0f;
        int i7 = 0;
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        for (int i8 = i; i8 < i2; ++i8) {
            for (int i9 = i5; i9 < i6; ++i9) {
                final int i10 = ((i8 == i || i8 == i2 - 1) + (i9 == i5 || i9 == i6 - 1)) ? 1 : 0;
                if (i10 != 2) {
                    for (int i11 = i3; i11 < i4; ++i11) {
                        if (i10 <= 0 || (i11 != i3 && i11 != i4 - 1)) {
                            mutableBlockPos.set(i8, i11, i9);
                            final BlockState blockState = this.level().getBlockState(mutableBlockPos);
                            if (!(blockState.getBlock() instanceof WaterlilyBlock) && Shapes.joinIsNotEmpty(blockState.getCollisionShape(this.level(), mutableBlockPos).move(mutableBlockPos), voxelShape, BooleanOp.AND)) {
                                f += blockState.getBlock().getFriction();
                                ++i7;
                            }
                        }
                    }
                }
            }
        }
        return f / i7;
    }
    
    private boolean checkInWater() {
        final AABB boundingBox = this.getBoundingBox();
        final int floor = Mth.floor(boundingBox.minX);
        final int ceil = Mth.ceil(boundingBox.maxX);
        final int floor2 = Mth.floor(boundingBox.minY);
        final int ceil2 = Mth.ceil(boundingBox.minY + 0.001);
        final int floor3 = Mth.floor(boundingBox.minZ);
        final int ceil3 = Mth.ceil(boundingBox.maxZ);
        boolean flag = false;
        this.waterLevel = -1.7976931348623157E308;
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        for (int i = floor; i < ceil; ++i) {
            for (int i2 = floor2; i2 < ceil2; ++i2) {
                for (int i3 = floor3; i3 < ceil3; ++i3) {
                    mutableBlockPos.set(i, i2, i3);
                    final FluidState fluidState = this.level().getFluidState(mutableBlockPos);
                    if (fluidState.is(FluidTags.WATER)) {
                        final float f = i2 + fluidState.getHeight(this.level(), mutableBlockPos);
                        this.waterLevel = Math.max(f, this.waterLevel);
                        flag |= (boundingBox.minY < f);
                    }
                }
            }
        }
        return flag;
    }
    
    private Status isUnderwater() {
        final AABB boundingBox = this.getBoundingBox();
        final double d = boundingBox.maxY + 0.001;
        final int floor = Mth.floor(boundingBox.minX);
        final int ceil = Mth.ceil(boundingBox.maxX);
        final int floor2 = Mth.floor(boundingBox.maxY);
        final int ceil2 = Mth.ceil(d);
        final int floor3 = Mth.floor(boundingBox.minZ);
        final int ceil3 = Mth.ceil(boundingBox.maxZ);
        boolean flag = false;
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        for (int i = floor; i < ceil; ++i) {
            for (int i2 = floor2; i2 < ceil2; ++i2) {
                for (int i3 = floor3; i3 < ceil3; ++i3) {
                    mutableBlockPos.set(i, i2, i3);
                    final FluidState fluidState = this.level().getFluidState(mutableBlockPos);
                    if (fluidState.is(FluidTags.WATER) && d < mutableBlockPos.getY() + fluidState.getHeight(this.level(), mutableBlockPos)) {
                        if (!fluidState.isSource()) {
                            return Status.UNDER_FLOWING_WATER;
                        }
                        flag = true;
                    }
                }
            }
        }
        return flag ? Status.UNDER_WATER : null;
    }
    
    @Override
    protected double getDefaultGravity() {
        return 0.04;
    }
    
    private void floatBoat() {
        double d = -this.getGravity();
        double d2 = 0.0;
        float f = 0.05f;
        if (this.oldStatus == Status.IN_AIR && this.status != Status.IN_AIR && this.status != Status.ON_LAND) {
            this.waterLevel = this.getY(1.0);
            final double d3 = this.getWaterLevelAbove() - this.getBbHeight() + 0.101;
            if (this.level().noCollision(this, this.getBoundingBox().move(0.0, d3 - this.getY(), 0.0))) {
                this.move(MoverType.SELF, new Vec3(0.0, d3 - this.getY(), 0.0));
                this.setDeltaMovement(this.getDeltaMovement().multiply(1.0, 0.0, 1.0));
                this.lastYd = 0.0;
            }
            this.status = Status.IN_WATER;
        }
        else {
            if (this.status == Status.IN_WATER) {
                d2 = (this.waterLevel - this.getY()) / this.getBbHeight();
                f = 0.9f;
            }
            else if (this.status == Status.UNDER_FLOWING_WATER) {
                d = -7.0E-4;
                f = 0.9f;
            }
            else if (this.status == Status.UNDER_WATER) {
                d2 = 0.009999999776482582;
                f = 0.45f;
            }
            else if (this.status == Status.IN_AIR) {
                f = 0.9f;
            }
            else if (this.status == Status.ON_LAND) {
                f = this.landFriction;
                if (this.getControllingPassenger() instanceof Player) {
                    this.landFriction /= 2.0f;
                }
            }
            final Vec3 deltaMovement = this.getDeltaMovement();
            this.setDeltaMovement(deltaMovement.x * f, deltaMovement.y + d, deltaMovement.z * f);
            this.deltaRotation *= f;
            if (d2 > 0.0) {
                final Vec3 deltaMovement2 = this.getDeltaMovement();
                this.setDeltaMovement(deltaMovement2.x, (deltaMovement2.y + d2 * (this.getDefaultGravity() / 0.65)) * 0.75, deltaMovement2.z);
            }
        }
    }
    
    private void controlBoat() {
        if (this.isVehicle()) {
            float f = 0.0f;
            if (this.inputLeft) {
                --this.deltaRotation;
            }
            if (this.inputRight) {
                ++this.deltaRotation;
            }
            if (this.inputRight != this.inputLeft && !this.inputUp && !this.inputDown) {
                f += 0.005f;
            }
            this.setYRot(this.getYRot() + this.deltaRotation);
            if (this.inputUp) {
                f += 0.04f;
            }
            if (this.inputDown) {
                f -= 0.005f;
            }
            this.setDeltaMovement(this.getDeltaMovement().add(Mth.sin(-this.getYRot() * 0.017453292f) * f, 0.0, Mth.cos(this.getYRot() * 0.017453292f) * f));
            this.setPaddleState((this.inputRight && !this.inputLeft) || this.inputUp, (this.inputLeft && !this.inputRight) || this.inputUp);
        }
    }
    
    protected float getSinglePassengerXOffset() {
        return 0.0f;
    }
    
    public boolean hasEnoughSpaceFor(final Entity entity) {
        return entity.getBbWidth() < this.getBbWidth();
    }
    
    @Override
    protected void positionRider(final Entity passenger, final MoveFunction callback) {
        super.positionRider(passenger, callback);
        if (!passenger.getType().is(EntityTypeTags.CAN_TURN_IN_BOATS)) {
            passenger.setYRot(passenger.getYRot() + this.deltaRotation);
            passenger.setYHeadRot(passenger.getYHeadRot() + this.deltaRotation);
            this.clampRotation(passenger);
            if (passenger instanceof Animal && this.getPassengers().size() == this.getMaxPassengers()) {
                final int i = (passenger.getId() % 2 == 0) ? 90 : 270;
                passenger.setYBodyRot(((Animal)passenger).yBodyRot + i);
                passenger.setYHeadRot(passenger.getYHeadRot() + i);
            }
        }
    }
    
    @Override
    public Vec3 getDismountLocationForPassenger(final LivingEntity passenger) {
        final Vec3 collisionHorizontalEscapeVector = Entity.getCollisionHorizontalEscapeVector(this.getBbWidth() * Mth.SQRT_OF_TWO, passenger.getBbWidth(), passenger.getYRot());
        final double d = this.getX() + collisionHorizontalEscapeVector.x;
        final double d2 = this.getZ() + collisionHorizontalEscapeVector.z;
        final BlockPos blockPos = BlockPos.containing(d, this.getBoundingBox().maxY, d2);
        final BlockPos blockPos2 = blockPos.below();
        if (!this.level().isWaterAt(blockPos2)) {
            final List<Vec3> list = (List<Vec3>)Lists.newArrayList();
            final double blockFloorHeight = this.level().getBlockFloorHeight(blockPos);
            if (DismountHelper.isBlockFloorValid(blockFloorHeight)) {
                list.add(new Vec3(d, blockPos.getY() + blockFloorHeight, d2));
            }
            final double blockFloorHeight2 = this.level().getBlockFloorHeight(blockPos2);
            if (DismountHelper.isBlockFloorValid(blockFloorHeight2)) {
                list.add(new Vec3(d, blockPos2.getY() + blockFloorHeight2, d2));
            }
            for (final Pose pose : passenger.getDismountPoses()) {
                for (final Vec3 vec3 : list) {
                    if (DismountHelper.canDismountTo(this.level(), vec3, passenger, pose)) {
                        passenger.setPose(pose);
                        return vec3;
                    }
                }
            }
        }
        return super.getDismountLocationForPassenger(passenger);
    }
    
    protected void clampRotation(final Entity entity) {
        entity.setYBodyRot(this.getYRot());
        final float f = Mth.wrapDegrees(entity.getYRot() - this.getYRot());
        final float f2 = Mth.clamp(f, -105.0f, 105.0f);
        entity.yRotO += f2 - f;
        entity.setYRot(entity.getYRot() + f2 - f);
        entity.setYHeadRot(entity.getYRot());
    }
    
    @Override
    public void onPassengerTurned(final Entity entityToUpdate) {
        this.clampRotation(entityToUpdate);
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        this.writeLeashData(output, this.leashData);
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        this.readLeashData(input);
    }
    
    @Override
    public InteractionResult interact(final Player player, final InteractionHand hand) {
        final InteractionResult interactionResult = super.interact(player, hand);
        if (interactionResult != InteractionResult.PASS) {
            return interactionResult;
        }
        return (player.isSecondaryUseActive() || this.outOfControlTicks >= 60.0f || (!this.level().isClientSide() && !player.startRiding(this))) ? InteractionResult.PASS : InteractionResult.SUCCESS;
    }
    
    @Override
    public void remove(final RemovalReason reason, final EntityRemoveEvent.Cause eventCause) {
        if (!this.level().isClientSide() && reason.shouldDestroy() && this.isLeashed()) {
            this.dropLeash();
        }
        super.remove(reason, eventCause);
    }
    
    @Override
    protected void checkFallDamage(final double y, final boolean onGround, final BlockState state, final BlockPos pos) {
        this.lastYd = this.getDeltaMovement().y;
        if (!this.isPassenger()) {
            if (onGround) {
                this.resetFallDistance();
            }
            else if (!this.level().getFluidState(this.blockPosition().below()).is(FluidTags.WATER) && y < 0.0) {
                super.fallDistance -= (float)y;
            }
        }
    }
    
    public boolean getPaddleState(final int side) {
        return super.entityData.get((side == 0) ? AbstractBoat.DATA_ID_PADDLE_LEFT : AbstractBoat.DATA_ID_PADDLE_RIGHT) && this.getControllingPassenger() != null;
    }
    
    private void setBubbleTime(final int bubbleTime) {
        super.entityData.set(AbstractBoat.DATA_ID_BUBBLE_TIME, bubbleTime);
    }
    
    private int getBubbleTime() {
        return super.entityData.get(AbstractBoat.DATA_ID_BUBBLE_TIME);
    }
    
    public float getBubbleAngle(final float partialTick) {
        return Mth.lerp(partialTick, this.bubbleAngleO, this.bubbleAngle);
    }
    
    @Override
    protected boolean canAddPassenger(final Entity passenger) {
        return this.getPassengers().size() < this.getMaxPassengers() && !super.isEyeInWater;
    }
    
    protected int getMaxPassengers() {
        return 2;
    }
    
    @Override
    public LivingEntity getControllingPassenger() {
        final Entity firstPassenger = this.getFirstPassenger();
        LivingEntity controllingPassenger;
        if (firstPassenger instanceof final LivingEntity livingEntity2) {
            final LivingEntity livingEntity = controllingPassenger = livingEntity2;
        }
        else {
            controllingPassenger = super.getControllingPassenger();
        }
        return controllingPassenger;
    }
    
    @Override
    public boolean hasControllingPassenger() {
        return this.getFirstPassenger() instanceof LivingEntity || super.hasControllingPassenger();
    }
    
    public void setInput(final boolean left, final boolean right, final boolean up, final boolean down) {
        this.inputLeft = left;
        this.inputRight = right;
        this.inputUp = up;
        this.inputDown = down;
    }
    
    @Override
    public boolean isUnderWater() {
        return this.status == Status.UNDER_WATER || this.status == Status.UNDER_FLOWING_WATER;
    }
    
    @Override
    public final Item getDropItem() {
        return this.dropItem.get();
    }
    
    @Override
    public final ItemStack getPickResult() {
        return new ItemStack(this.dropItem.get());
    }
    
    static {
        DATA_ID_PADDLE_LEFT = SynchedEntityData.defineId(AbstractBoat.class, EntityDataSerializers.BOOLEAN);
        DATA_ID_PADDLE_RIGHT = SynchedEntityData.defineId(AbstractBoat.class, EntityDataSerializers.BOOLEAN);
        DATA_ID_BUBBLE_TIME = SynchedEntityData.defineId(AbstractBoat.class, EntityDataSerializers.INT);
    }
    
    public enum Status
    {
        IN_WATER, 
        UNDER_WATER, 
        UNDER_FLOWING_WATER, 
        ON_LAND, 
        IN_AIR;
    }
}
