// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.vehicle.minecart;

import com.google.common.collect.Maps;
import net.minecraft.util.Util;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.bukkit.util.Vector;
import net.minecraft.world.flag.FeatureFlags;
import java.util.function.Supplier;
import net.minecraft.world.level.storage.ValueOutput;
import com.mojang.logging.LogUtils;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.PoweredRailBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.entity.MoverType;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.server.level.ServerLevel;
import org.bukkit.World;
import org.bukkit.event.vehicle.VehicleMoveEvent;
import org.bukkit.event.vehicle.VehicleUpdateEvent;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.Location;
import net.minecraft.tags.BlockTags;
import com.google.common.collect.UnmodifiableIterator;
import net.minecraft.util.Mth;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.util.BlockUtil;
import net.minecraft.core.Direction;
import org.bukkit.event.vehicle.VehicleEntityCollisionEvent;
import org.bukkit.entity.Vehicle;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.kyori.adventure.util.TriState;
import net.minecraft.core.Vec3i;
import com.mojang.datafixers.util.Pair;
import net.minecraft.world.level.block.state.properties.RailShape;
import java.util.Map;
import com.google.common.collect.ImmutableList;
import net.minecraft.world.entity.Pose;
import com.google.common.collect.ImmutableMap;
import net.minecraft.world.level.block.state.BlockState;
import java.util.Optional;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.vehicle.VehicleEntity;

public abstract class AbstractMinecart extends VehicleEntity
{
    private static final Vec3 LOWERED_PASSENGER_ATTACHMENT;
    public static final EntityDataAccessor<Optional<BlockState>> DATA_ID_CUSTOM_DISPLAY_BLOCK;
    public static final EntityDataAccessor<Integer> DATA_ID_DISPLAY_OFFSET;
    private static final ImmutableMap<Pose, ImmutableList<Integer>> POSE_DISMOUNT_HEIGHTS;
    protected static final float WATER_SLOWDOWN_FACTOR = 0.95f;
    private static final boolean DEFAULT_FLIPPED_ROTATION = false;
    private boolean onRails;
    private boolean flipped;
    private final MinecartBehavior behavior;
    private static final Map<RailShape, Pair<Vec3i, Vec3i>> EXITS;
    public boolean slowWhenEmpty;
    private double derailedX;
    private double derailedY;
    private double derailedZ;
    private double flyingX;
    private double flyingY;
    private double flyingZ;
    public Double maxSpeed;
    public TriState frictionState;
    
    protected AbstractMinecart(final EntityType<?> type, final Level level) {
        super(type, level);
        this.flipped = false;
        this.slowWhenEmpty = true;
        this.derailedX = 0.5;
        this.derailedY = 0.5;
        this.derailedZ = 0.5;
        this.flyingX = 0.95;
        this.flyingY = 0.95;
        this.flyingZ = 0.95;
        this.frictionState = TriState.NOT_SET;
        super.blocksBuilding = true;
        if (useExperimentalMovement(level)) {
            this.behavior = new NewMinecartBehavior(this);
        }
        else {
            this.behavior = new OldMinecartBehavior(this);
        }
    }
    
    protected AbstractMinecart(final EntityType<?> type, final Level level, final double x, final double y, final double z) {
        this(type, level);
        this.setInitialPos(x, y, z);
    }
    
    public void setInitialPos(final double x, final double y, final double z) {
        this.setPos(x, y, z);
        super.xo = x;
        super.yo = y;
        super.zo = z;
    }
    
    public static <T extends AbstractMinecart> T createMinecart(final Level level, final double x, final double y, final double z, final EntityType<T> type, final EntitySpawnReason spawnReason, final ItemStack spawnedFrom, final Player player) {
        final T abstractMinecart = type.create(level, spawnReason);
        if (abstractMinecart != null) {
            abstractMinecart.setInitialPos(x, y, z);
            EntityType.createDefaultStackConfig(level, spawnedFrom, player).accept(abstractMinecart);
            final MinecartBehavior behavior = abstractMinecart.getBehavior();
            if (behavior instanceof final NewMinecartBehavior newMinecartBehavior) {
                final BlockPos currentBlockPosOrRailBelow = abstractMinecart.getCurrentBlockPosOrRailBelow();
                final BlockState blockState = level.getBlockState(currentBlockPosOrRailBelow);
                newMinecartBehavior.adjustToRails(currentBlockPosOrRailBelow, blockState, true);
            }
        }
        return abstractMinecart;
    }
    
    public MinecartBehavior getBehavior() {
        return this.behavior;
    }
    
    @Override
    protected MovementEmission getMovementEmission() {
        return MovementEmission.EVENTS;
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(AbstractMinecart.DATA_ID_CUSTOM_DISPLAY_BLOCK, Optional.empty());
        builder.define(AbstractMinecart.DATA_ID_DISPLAY_OFFSET, this.getDefaultDisplayOffset());
    }
    
    @Override
    public boolean canCollideWith(final Entity entity) {
        final boolean collides = AbstractBoat.canVehicleCollide(this, entity);
        if (!collides) {
            return false;
        }
        final VehicleEntityCollisionEvent collisionEvent = new VehicleEntityCollisionEvent((Vehicle)this.getBukkitEntity(), entity.getBukkitEntity());
        return collisionEvent.callEvent();
    }
    
    @Override
    public boolean isCollidable(final boolean ignoreClimbing) {
        return true;
    }
    
    @Override
    public Vec3 getRelativePortalPosition(final Direction.Axis axis, final BlockUtil.FoundRectangle portal) {
        return LivingEntity.resetForwardDirectionOfRelativePortalPosition(super.getRelativePortalPosition(axis, portal));
    }
    
    @Override
    protected Vec3 getPassengerAttachmentPoint(final Entity entity, final EntityDimensions dimensions, final float partialTick) {
        final boolean flag = entity instanceof Villager || entity instanceof WanderingTrader;
        return flag ? AbstractMinecart.LOWERED_PASSENGER_ATTACHMENT : super.getPassengerAttachmentPoint(entity, dimensions, partialTick);
    }
    
    @Override
    public Vec3 getDismountLocationForPassenger(final LivingEntity livingEntity) {
        final Direction motionDirection = this.getMotionDirection();
        if (motionDirection.getAxis() == Direction.Axis.Y) {
            return super.getDismountLocationForPassenger(livingEntity);
        }
        final int[][] ints = DismountHelper.offsetsForDirection(motionDirection);
        final BlockPos blockPos = this.blockPosition();
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        final ImmutableList<Pose> dismountPoses = livingEntity.getDismountPoses();
        for (final Pose pose : dismountPoses) {
            final EntityDimensions dimensions = livingEntity.getDimensions(pose);
            final float f = Math.min(dimensions.width(), 1.0f) / 2.0f;
            for (final int i : AbstractMinecart.POSE_DISMOUNT_HEIGHTS.get(pose)) {
                for (final int[] ints2 : ints) {
                    mutableBlockPos.set(blockPos.getX() + ints2[0], blockPos.getY() + i, blockPos.getZ() + ints2[1]);
                    final double blockFloorHeight = this.level().getBlockFloorHeight(DismountHelper.nonClimbableShape(this.level(), mutableBlockPos), () -> DismountHelper.nonClimbableShape(this.level(), mutableBlockPos.below()));
                    if (DismountHelper.isBlockFloorValid(blockFloorHeight)) {
                        final AABB aabb = new AABB(-f, 0.0, -f, f, dimensions.height(), f);
                        final Vec3 vec3 = Vec3.upFromBottomCenterOf(mutableBlockPos, blockFloorHeight);
                        if (DismountHelper.canDismountTo(this.level(), livingEntity, aabb.move(vec3))) {
                            livingEntity.setPose(pose);
                            return vec3;
                        }
                    }
                }
            }
        }
        final double d = this.getBoundingBox().maxY;
        mutableBlockPos.set(blockPos.getX(), d, blockPos.getZ());
        for (final Pose pose2 : dismountPoses) {
            final double d2 = livingEntity.getDimensions(pose2).height();
            final int ceil = Mth.ceil(d - mutableBlockPos.getY() + d2);
            final double d3 = DismountHelper.findCeilingFrom((BlockPos)mutableBlockPos, ceil, pos -> this.level().getBlockState(pos).getCollisionShape(this.level(), pos));
            if (d + d2 <= d3) {
                livingEntity.setPose(pose2);
                break;
            }
        }
        return super.getDismountLocationForPassenger(livingEntity);
    }
    
    @Override
    protected float getBlockSpeedFactor() {
        final BlockState blockState = this.level().getBlockState(this.blockPosition());
        return blockState.is(BlockTags.RAILS) ? 1.0f : super.getBlockSpeedFactor();
    }
    
    @Override
    public void animateHurt(final float yaw) {
        this.setHurtDir(-this.getHurtDir());
        this.setHurtTime(10);
        this.setDamage(this.getDamage() + this.getDamage() * 10.0f);
    }
    
    @Override
    public boolean isPickable() {
        return !this.isRemoved();
    }
    
    public static Pair<Vec3i, Vec3i> exits(final RailShape shape) {
        return AbstractMinecart.EXITS.get(shape);
    }
    
    @Override
    public Direction getMotionDirection() {
        return this.behavior.getMotionDirection();
    }
    
    @Override
    protected double getDefaultGravity() {
        return this.isInWater() ? 0.005 : 0.04;
    }
    
    @Override
    public void tick() {
        final double prevX = this.getX();
        final double prevY = this.getY();
        final double prevZ = this.getZ();
        final float prevYaw = this.getYRot();
        final float prevPitch = this.getXRot();
        if (this.getHurtTime() > 0) {
            this.setHurtTime(this.getHurtTime() - 1);
        }
        if (this.getDamage() > 0.0f) {
            this.setDamage(this.getDamage() - 1.0f);
        }
        this.checkBelowWorld();
        this.computeSpeed();
        this.behavior.tick();
        final World bworld = this.level().getWorld();
        final Location from = new Location(bworld, prevX, prevY, prevZ, prevYaw, prevPitch);
        final Location to = CraftLocation.toBukkit(this.position(), this.level(), this.getYRot(), this.getXRot());
        final Vehicle vehicle = (Vehicle)this.getBukkitEntity();
        new VehicleUpdateEvent(vehicle).callEvent();
        if (!from.equals(to)) {
            new VehicleMoveEvent(vehicle, from, to).callEvent();
        }
        this.updateInWaterStateAndDoFluidPushing();
        if (this.isInLava()) {
            this.lavaIgnite();
            this.lavaHurt();
            super.fallDistance *= 0.5;
        }
        super.firstTick = false;
    }
    
    public boolean isFirstTick() {
        return super.firstTick;
    }
    
    public BlockPos getCurrentBlockPosOrRailBelow() {
        final int floor = Mth.floor(this.getX());
        int floor2 = Mth.floor(this.getY());
        final int floor3 = Mth.floor(this.getZ());
        if (useExperimentalMovement(this.level())) {
            final double d = this.getY() - 0.1 - 9.999999747378752E-6;
            if (this.level().getBlockState(BlockPos.containing(floor, d, floor3)).is(BlockTags.RAILS)) {
                floor2 = Mth.floor(d);
            }
        }
        else if (this.level().getBlockState(new BlockPos(floor, floor2 - 1, floor3)).is(BlockTags.RAILS)) {
            --floor2;
        }
        return new BlockPos(floor, floor2, floor3);
    }
    
    protected double getMaxSpeed(final ServerLevel level) {
        return this.behavior.getMaxSpeed(level);
    }
    
    public void activateMinecart(final ServerLevel level, final int x, final int y, final int z, final boolean powered) {
    }
    
    public void lerpPositionAndRotationStep(final int steps, final double targetX, final double targetY, final double targetZ, final double targetYRot, final double targetXRot) {
        super.lerpPositionAndRotationStep(steps, targetX, targetY, targetZ, targetYRot, targetXRot);
    }
    
    public void applyGravity() {
        super.applyGravity();
    }
    
    public void reapplyPosition() {
        super.reapplyPosition();
    }
    
    public boolean updateInWaterStateAndDoFluidPushing() {
        return super.updateInWaterStateAndDoFluidPushing();
    }
    
    @Override
    public Vec3 getKnownMovement() {
        return this.behavior.getKnownMovement(super.getKnownMovement());
    }
    
    @Override
    public InterpolationHandler getInterpolation() {
        return this.behavior.getInterpolation();
    }
    
    @Override
    public void recreateFromPacket(final ClientboundAddEntityPacket packet) {
        super.recreateFromPacket(packet);
        this.behavior.lerpMotion(this.getDeltaMovement());
    }
    
    @Override
    public void lerpMotion(final Vec3 movement) {
        this.behavior.lerpMotion(movement);
    }
    
    protected void moveAlongTrack(final ServerLevel level) {
        this.behavior.moveAlongTrack(level);
    }
    
    protected void comeOffTrack(final ServerLevel level) {
        final double maxSpeed = this.getMaxSpeed(level);
        final Vec3 deltaMovement = this.getDeltaMovement();
        this.setDeltaMovement(Mth.clamp(deltaMovement.x, -maxSpeed, maxSpeed), deltaMovement.y, Mth.clamp(deltaMovement.z, -maxSpeed, maxSpeed));
        if (this.onGround()) {
            this.setDeltaMovement(new Vec3(this.getDeltaMovement().x * this.derailedX, this.getDeltaMovement().y * this.derailedY, this.getDeltaMovement().z * this.derailedZ));
        }
        this.move(MoverType.SELF, this.getDeltaMovement());
        if (!this.onGround()) {
            this.setDeltaMovement(new Vec3(this.getDeltaMovement().x * this.flyingX, this.getDeltaMovement().y * this.flyingY, this.getDeltaMovement().z * this.flyingZ));
        }
    }
    
    protected double makeStepAlongTrack(final BlockPos pos, final RailShape railShape, final double speed) {
        return this.behavior.stepAlongTrack(pos, railShape, speed);
    }
    
    @Override
    public void move(final MoverType type, final Vec3 movement) {
        if (useExperimentalMovement(this.level())) {
            final Vec3 vec3 = this.position().add(movement);
            super.move(type, movement);
            final boolean flag = this.behavior.pushAndPickupEntities();
            if (flag) {
                super.move(type, vec3.subtract(this.position()));
            }
            if (type.equals(MoverType.PISTON)) {
                this.onRails = false;
            }
        }
        else {
            super.move(type, movement);
            this.applyEffectsFromBlocks();
        }
    }
    
    public void applyEffectsFromBlocks() {
        if (useExperimentalMovement(this.level())) {
            super.applyEffectsFromBlocks();
        }
        else {
            this.applyEffectsFromBlocks(this.position(), this.position());
            this.clearMovementThisTick();
        }
    }
    
    @Override
    public boolean isOnRails() {
        return this.onRails;
    }
    
    public void setOnRails(final boolean onRails) {
        this.onRails = onRails;
    }
    
    public boolean isFlipped() {
        return this.flipped;
    }
    
    public void setFlipped(final boolean flipped) {
        this.flipped = flipped;
    }
    
    public Vec3 getRedstoneDirection(final BlockPos pos) {
        final BlockState blockState = this.level().getBlockState(pos);
        if (blockState.is(Blocks.POWERED_RAIL) && blockState.getValue((Property<Boolean>)PoweredRailBlock.POWERED)) {
            final RailShape railShape = blockState.getValue(((BaseRailBlock)blockState.getBlock()).getShapeProperty());
            if (railShape == RailShape.EAST_WEST) {
                if (this.isRedstoneConductor(pos.west())) {
                    return new Vec3(1.0, 0.0, 0.0);
                }
                if (this.isRedstoneConductor(pos.east())) {
                    return new Vec3(-1.0, 0.0, 0.0);
                }
            }
            else if (railShape == RailShape.NORTH_SOUTH) {
                if (this.isRedstoneConductor(pos.north())) {
                    return new Vec3(0.0, 0.0, 1.0);
                }
                if (this.isRedstoneConductor(pos.south())) {
                    return new Vec3(0.0, 0.0, -1.0);
                }
            }
            return Vec3.ZERO;
        }
        return Vec3.ZERO;
    }
    
    public boolean isRedstoneConductor(final BlockPos pos) {
        return this.level().getBlockState(pos).isRedstoneConductor(this.level(), pos);
    }
    
    protected Vec3 applyNaturalSlowdown(final Vec3 speed) {
        final double slowdownFactor = this.behavior.getSlowdownFactor();
        Vec3 vec3 = speed.multiply(slowdownFactor, 0.0, slowdownFactor);
        if (this.isInWater()) {
            vec3 = vec3.scale(0.949999988079071);
        }
        return vec3;
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        this.setCustomDisplayBlockState(input.read("DisplayState", BlockState.CODEC));
        this.setDisplayOffset(input.getIntOr("DisplayOffset", this.getDefaultDisplayOffset()));
        this.flipped = input.getBooleanOr("FlippedRotation", false);
        super.firstTick = input.getBooleanOr("HasTicked", false);
        input.getString("Paper.FrictionState").ifPresent(frictionState -> {
            try {
                this.frictionState = TriState.valueOf(frictionState);
            }
            catch (final Exception ignored) {
                LogUtils.getLogger().error("Unknown friction state {} for {}", frictionState, this);
            }
        });
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        this.getCustomDisplayBlockState().ifPresent(blockState -> output.store("DisplayState", BlockState.CODEC, blockState));
        final int displayOffset = this.getDisplayOffset();
        if (displayOffset != this.getDefaultDisplayOffset()) {
            output.putInt("DisplayOffset", displayOffset);
        }
        output.putBoolean("FlippedRotation", this.flipped);
        output.putBoolean("HasTicked", super.firstTick);
        if (this.frictionState != TriState.NOT_SET) {
            output.putString("Paper.FrictionState", this.frictionState.toString());
        }
    }
    
    @Override
    public void push(final Entity entity) {
        if (!this.level().isClientSide() && !entity.noPhysics && !super.noPhysics) {
            if (!this.level().paperConfig().collisions.allowVehicleCollisions && this.level().paperConfig().collisions.onlyPlayersCollide && !(entity instanceof Player)) {
                return;
            }
            if (!this.hasPassenger(entity)) {
                final VehicleEntityCollisionEvent collisionEvent = new VehicleEntityCollisionEvent((Vehicle)this.getBukkitEntity(), entity.getBukkitEntity());
                if (!collisionEvent.callEvent()) {
                    return;
                }
                double d = entity.getX() - this.getX();
                double d2 = entity.getZ() - this.getZ();
                double d3 = d * d + d2 * d2;
                if (d3 >= 9.999999747378752E-5) {
                    d3 = Math.sqrt(d3);
                    d /= d3;
                    d2 /= d3;
                    double d4 = 1.0 / d3;
                    if (d4 > 1.0) {
                        d4 = 1.0;
                    }
                    d *= d4;
                    d2 *= d4;
                    d *= 0.10000000149011612;
                    d2 *= 0.10000000149011612;
                    d *= 0.5;
                    d2 *= 0.5;
                    if (entity instanceof final AbstractMinecart abstractMinecart) {
                        this.pushOtherMinecart(abstractMinecart, d, d2);
                    }
                    else {
                        this.push(-d, 0.0, -d2);
                        entity.push(d / 4.0, 0.0, d2 / 4.0);
                    }
                }
            }
        }
    }
    
    private void pushOtherMinecart(final AbstractMinecart otherMinecart, final double deltaX, final double deltaZ) {
        double d;
        double d2;
        if (useExperimentalMovement(this.level())) {
            d = this.getDeltaMovement().x;
            d2 = this.getDeltaMovement().z;
        }
        else {
            d = otherMinecart.getX() - this.getX();
            d2 = otherMinecart.getZ() - this.getZ();
        }
        final Vec3 vec3 = new Vec3(d, 0.0, d2).normalize();
        final Vec3 vec4 = new Vec3(Mth.cos(this.getYRot() * 0.017453292f), 0.0, Mth.sin(this.getYRot() * 0.017453292f)).normalize();
        final double abs = Math.abs(vec3.dot(vec4));
        if (abs >= 0.800000011920929 || useExperimentalMovement(this.level())) {
            final Vec3 deltaMovement = this.getDeltaMovement();
            final Vec3 deltaMovement2 = otherMinecart.getDeltaMovement();
            if (otherMinecart.isFurnace() && !this.isFurnace()) {
                this.setDeltaMovement(deltaMovement.multiply(0.2, 1.0, 0.2));
                this.push(deltaMovement2.x - deltaX, 0.0, deltaMovement2.z - deltaZ);
                otherMinecart.setDeltaMovement(deltaMovement2.multiply(0.95, 1.0, 0.95));
            }
            else if (!otherMinecart.isFurnace() && this.isFurnace()) {
                otherMinecart.setDeltaMovement(deltaMovement2.multiply(0.2, 1.0, 0.2));
                otherMinecart.push(deltaMovement.x + deltaX, 0.0, deltaMovement.z + deltaZ);
                this.setDeltaMovement(deltaMovement.multiply(0.95, 1.0, 0.95));
            }
            else {
                final double d3 = (deltaMovement2.x + deltaMovement.x) / 2.0;
                final double d4 = (deltaMovement2.z + deltaMovement.z) / 2.0;
                this.setDeltaMovement(deltaMovement.multiply(0.2, 1.0, 0.2));
                this.push(d3 - deltaX, 0.0, d4 - deltaZ);
                otherMinecart.setDeltaMovement(deltaMovement2.multiply(0.2, 1.0, 0.2));
                otherMinecart.push(d3 + deltaX, 0.0, d4 + deltaZ);
            }
        }
    }
    
    public BlockState getDisplayBlockState() {
        return this.getCustomDisplayBlockState().orElseGet(this::getDefaultDisplayBlockState);
    }
    
    private Optional<BlockState> getCustomDisplayBlockState() {
        return this.getEntityData().get(AbstractMinecart.DATA_ID_CUSTOM_DISPLAY_BLOCK);
    }
    
    public BlockState getDefaultDisplayBlockState() {
        return Blocks.AIR.defaultBlockState();
    }
    
    public int getDisplayOffset() {
        return this.getEntityData().get(AbstractMinecart.DATA_ID_DISPLAY_OFFSET);
    }
    
    public int getDefaultDisplayOffset() {
        return 6;
    }
    
    public void setCustomDisplayBlockState(final Optional<BlockState> customDisplayBlockState) {
        this.getEntityData().set(AbstractMinecart.DATA_ID_CUSTOM_DISPLAY_BLOCK, customDisplayBlockState);
    }
    
    public void setDisplayOffset(final int displayOffset) {
        this.getEntityData().set(AbstractMinecart.DATA_ID_DISPLAY_OFFSET, displayOffset);
    }
    
    public static boolean useExperimentalMovement(final Level level) {
        return level.enabledFeatures().contains(FeatureFlags.MINECART_IMPROVEMENTS);
    }
    
    @Override
    public abstract ItemStack getPickResult();
    
    public boolean isRideable() {
        return false;
    }
    
    public boolean isFurnace() {
        return false;
    }
    
    public Vector getFlyingVelocityMod() {
        return new Vector(this.flyingX, this.flyingY, this.flyingZ);
    }
    
    public void setFlyingVelocityMod(final Vector flying) {
        this.flyingX = flying.getX();
        this.flyingY = flying.getY();
        this.flyingZ = flying.getZ();
    }
    
    public Vector getDerailedVelocityMod() {
        return new Vector(this.derailedX, this.derailedY, this.derailedZ);
    }
    
    public void setDerailedVelocityMod(final Vector derailed) {
        this.derailedX = derailed.getX();
        this.derailedY = derailed.getY();
        this.derailedZ = derailed.getZ();
    }
    
    static {
        LOWERED_PASSENGER_ATTACHMENT = new Vec3(0.0, 0.0, 0.0);
        DATA_ID_CUSTOM_DISPLAY_BLOCK = SynchedEntityData.defineId(AbstractMinecart.class, EntityDataSerializers.OPTIONAL_BLOCK_STATE);
        DATA_ID_DISPLAY_OFFSET = SynchedEntityData.defineId(AbstractMinecart.class, EntityDataSerializers.INT);
        POSE_DISMOUNT_HEIGHTS = ImmutableMap.of(Pose.STANDING, ImmutableList.of(0, 1, -1), Pose.CROUCHING, ImmutableList.of(0, 1, -1), Pose.SWIMMING, ImmutableList.of(0, 1));
        EXITS = Maps.newEnumMap((Map<Enum, ?>)Util.make(() -> {
            final Vec3i unitVec3i = Direction.WEST.getUnitVec3i();
            final Vec3i unitVec3i2 = Direction.EAST.getUnitVec3i();
            final Vec3i unitVec3i3 = Direction.NORTH.getUnitVec3i();
            final Vec3i unitVec3i4 = Direction.SOUTH.getUnitVec3i();
            final Vec3i vec3i = unitVec3i.below();
            final Vec3i vec3i2 = unitVec3i2.below();
            final Vec3i vec3i3 = unitVec3i3.below();
            final Vec3i vec3i4 = unitVec3i4.below();
            return ImmutableMap.of(RailShape.NORTH_SOUTH, Pair.of(unitVec3i3, unitVec3i4), RailShape.EAST_WEST, Pair.of(unitVec3i, unitVec3i2), RailShape.ASCENDING_EAST, Pair.of(vec3i, unitVec3i2), RailShape.ASCENDING_WEST, Pair.of(unitVec3i, vec3i2), RailShape.ASCENDING_NORTH, Pair.of(unitVec3i3, vec3i4), RailShape.ASCENDING_SOUTH, Pair.of(vec3i3, unitVec3i4), RailShape.SOUTH_EAST, Pair.of(unitVec3i4, unitVec3i2), RailShape.SOUTH_WEST, Pair.of(unitVec3i4, unitVec3i), RailShape.NORTH_WEST, Pair.of(unitVec3i3, unitVec3i), RailShape.NORTH_EAST, Pair.of(unitVec3i3, unitVec3i2));
        }));
    }
}
