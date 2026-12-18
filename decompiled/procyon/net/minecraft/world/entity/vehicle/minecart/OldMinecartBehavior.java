// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.vehicle.minecart;

import net.kyori.adventure.util.TriState;
import net.minecraft.core.Direction;
import java.util.Iterator;
import java.util.List;
import net.minecraft.world.phys.AABB;
import org.bukkit.event.vehicle.VehicleEntityCollisionEvent;
import org.bukkit.entity.Vehicle;
import net.minecraft.world.entity.animal.golem.IronGolem;
import com.universeprojects.config.UniverseConfig;
import java.util.function.Predicate;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.tags.BlockTags;
import com.mojang.datafixers.util.Pair;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.PoweredRailBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.InterpolationHandler;

public class OldMinecartBehavior extends MinecartBehavior
{
    private static final double MINECART_RIDABLE_THRESHOLD = 0.01;
    private static final double MAX_SPEED_IN_WATER = 0.2;
    private static final double MAX_SPEED_ON_LAND = 0.4;
    private static final double ABSOLUTE_MAX_SPEED = 0.4;
    private final InterpolationHandler interpolation;
    private Vec3 targetDeltaMovement;
    
    public OldMinecartBehavior(final AbstractMinecart minecart) {
        super(minecart);
        this.targetDeltaMovement = Vec3.ZERO;
        this.interpolation = new InterpolationHandler(minecart, this::onInterpolation);
    }
    
    @Override
    public InterpolationHandler getInterpolation() {
        return this.interpolation;
    }
    
    public void onInterpolation(final InterpolationHandler handler) {
        this.setDeltaMovement(this.targetDeltaMovement);
    }
    
    @Override
    public void lerpMotion(final Vec3 movement) {
        this.setDeltaMovement(this.targetDeltaMovement = movement);
    }
    
    @Override
    public void tick() {
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            super.minecart.applyGravity();
            final BlockPos var11 = super.minecart.getCurrentBlockPosOrRailBelow();
            final BlockState blockState = this.level().getBlockState(var11);
            final boolean isRail = BaseRailBlock.isRail(blockState);
            super.minecart.setOnRails(isRail);
            if (isRail) {
                this.moveAlongTrack(serverLevel);
                if (blockState.is(Blocks.ACTIVATOR_RAIL)) {
                    super.minecart.activateMinecart(serverLevel, var11.getX(), var11.getY(), var11.getZ(), blockState.getValue((Property<Boolean>)PoweredRailBlock.POWERED));
                }
            }
            else {
                super.minecart.comeOffTrack(serverLevel);
            }
            super.minecart.applyEffectsFromBlocks();
            this.setXRot(0.0f);
            final double d = super.minecart.xo - this.getX();
            final double d2 = super.minecart.zo - this.getZ();
            if (d * d + d2 * d2 > 0.001) {
                this.setYRot((float)(Mth.atan2(d2, d) * 180.0 / 3.141592653589793));
                if (super.minecart.isFlipped()) {
                    this.setYRot(this.getYRot() + 180.0f);
                }
            }
            final double d3 = Mth.wrapDegrees(this.getYRot() - super.minecart.yRotO);
            if (d3 < -170.0 || d3 >= 170.0) {
                this.setYRot(this.getYRot() + 180.0f);
                super.minecart.setFlipped(!super.minecart.isFlipped());
            }
            this.setXRot(this.getXRot() % 360.0f);
            this.setYRot(this.getYRot() % 360.0f);
            this.pushAndPickupEntities();
        }
        else if (this.interpolation.hasActiveInterpolation()) {
            this.interpolation.interpolate();
        }
        else {
            super.minecart.reapplyPosition();
            this.setXRot(this.getXRot() % 360.0f);
            this.setYRot(this.getYRot() % 360.0f);
        }
    }
    
    @Override
    public void moveAlongTrack(final ServerLevel level) {
        final BlockPos currentBlockPosOrRailBelow = super.minecart.getCurrentBlockPosOrRailBelow();
        final BlockState blockState = this.level().getBlockState(currentBlockPosOrRailBelow);
        super.minecart.resetFallDistance();
        double x = super.minecart.getX();
        double y = super.minecart.getY();
        double z = super.minecart.getZ();
        final Vec3 pos = this.getPos(x, y, z);
        y = currentBlockPosOrRailBelow.getY();
        boolean flag = false;
        boolean flag2 = false;
        if (blockState.is(Blocks.POWERED_RAIL)) {
            flag = blockState.getValue((Property<Boolean>)PoweredRailBlock.POWERED);
            flag2 = !flag;
        }
        double d = 0.0078125;
        if (super.minecart.isInWater()) {
            d *= 0.2;
        }
        Vec3 deltaMovement = this.getDeltaMovement();
        final RailShape railShape = blockState.getValue(((BaseRailBlock)blockState.getBlock()).getShapeProperty());
        switch (railShape) {
            case ASCENDING_EAST: {
                this.setDeltaMovement(deltaMovement.add(-d, 0.0, 0.0));
                ++y;
                break;
            }
            case ASCENDING_WEST: {
                this.setDeltaMovement(deltaMovement.add(d, 0.0, 0.0));
                ++y;
                break;
            }
            case ASCENDING_NORTH: {
                this.setDeltaMovement(deltaMovement.add(0.0, 0.0, d));
                ++y;
                break;
            }
            case ASCENDING_SOUTH: {
                this.setDeltaMovement(deltaMovement.add(0.0, 0.0, -d));
                ++y;
                break;
            }
        }
        deltaMovement = this.getDeltaMovement();
        final Pair<Vec3i, Vec3i> pair = AbstractMinecart.exits(railShape);
        final Vec3i vec3i = pair.getFirst();
        final Vec3i vec3i2 = pair.getSecond();
        double d2 = vec3i2.getX() - vec3i.getX();
        double d3 = vec3i2.getZ() - vec3i.getZ();
        final double squareRoot = Math.sqrt(d2 * d2 + d3 * d3);
        final double d4 = deltaMovement.x * d2 + deltaMovement.z * d3;
        if (d4 < 0.0) {
            d2 = -d2;
            d3 = -d3;
        }
        final double min = Math.min(2.0, deltaMovement.horizontalDistance());
        deltaMovement = new Vec3(min * d2 / squareRoot, deltaMovement.y, min * d3 / squareRoot);
        this.setDeltaMovement(deltaMovement);
        final Entity firstPassenger = super.minecart.getFirstPassenger();
        final Entity firstPassenger2 = super.minecart.getFirstPassenger();
        Vec3 lastClientMoveIntent;
        if (firstPassenger2 instanceof final ServerPlayer serverPlayer) {
            lastClientMoveIntent = serverPlayer.getLastClientMoveIntent();
        }
        else {
            lastClientMoveIntent = Vec3.ZERO;
        }
        if (firstPassenger instanceof Player && lastClientMoveIntent.lengthSqr() > 0.0) {
            final Vec3 vec3 = lastClientMoveIntent.normalize();
            final double d5 = this.getDeltaMovement().horizontalDistanceSqr();
            if (vec3.lengthSqr() > 0.0 && d5 < 0.01) {
                this.setDeltaMovement(this.getDeltaMovement().add(lastClientMoveIntent.x * 0.001, 0.0, lastClientMoveIntent.z * 0.001));
                flag2 = false;
            }
        }
        if (flag2) {
            final double d6 = this.getDeltaMovement().horizontalDistance();
            if (d6 < 0.03) {
                this.setDeltaMovement(Vec3.ZERO);
            }
            else {
                this.setDeltaMovement(this.getDeltaMovement().multiply(0.5, 0.0, 0.5));
            }
        }
        final double d6 = currentBlockPosOrRailBelow.getX() + 0.5 + vec3i.getX() * 0.5;
        final double d7 = currentBlockPosOrRailBelow.getZ() + 0.5 + vec3i.getZ() * 0.5;
        final double d8 = currentBlockPosOrRailBelow.getX() + 0.5 + vec3i2.getX() * 0.5;
        final double d9 = currentBlockPosOrRailBelow.getZ() + 0.5 + vec3i2.getZ() * 0.5;
        d2 = d8 - d6;
        d3 = d9 - d7;
        double d10;
        if (d2 == 0.0) {
            d10 = z - currentBlockPosOrRailBelow.getZ();
        }
        else if (d3 == 0.0) {
            d10 = x - currentBlockPosOrRailBelow.getX();
        }
        else {
            final double d11 = x - d6;
            final double d12 = z - d7;
            d10 = (d11 * d2 + d12 * d3) * 2.0;
        }
        x = d6 + d2 * d10;
        z = d7 + d3 * d10;
        this.setPos(x, y, z);
        final double d11 = super.minecart.isVehicle() ? 0.75 : 1.0;
        final double d12 = super.minecart.getMaxSpeed(level);
        deltaMovement = this.getDeltaMovement();
        super.minecart.move(MoverType.SELF, new Vec3(Mth.clamp(d11 * deltaMovement.x, -d12, d12), 0.0, Mth.clamp(d11 * deltaMovement.z, -d12, d12)));
        if (vec3i.getY() != 0 && Mth.floor(super.minecart.getX()) - currentBlockPosOrRailBelow.getX() == vec3i.getX() && Mth.floor(super.minecart.getZ()) - currentBlockPosOrRailBelow.getZ() == vec3i.getZ()) {
            this.setPos(super.minecart.getX(), super.minecart.getY() + vec3i.getY(), super.minecart.getZ());
        }
        else if (vec3i2.getY() != 0 && Mth.floor(super.minecart.getX()) - currentBlockPosOrRailBelow.getX() == vec3i2.getX() && Mth.floor(super.minecart.getZ()) - currentBlockPosOrRailBelow.getZ() == vec3i2.getZ()) {
            this.setPos(super.minecart.getX(), super.minecart.getY() + vec3i2.getY(), super.minecart.getZ());
        }
        this.setDeltaMovement(super.minecart.applyNaturalSlowdown(this.getDeltaMovement()));
        final Vec3 pos2 = this.getPos(super.minecart.getX(), super.minecart.getY(), super.minecart.getZ());
        if (pos2 != null && pos != null) {
            final double d13 = (pos.y - pos2.y) * 0.05;
            final Vec3 deltaMovement2 = this.getDeltaMovement();
            final double d14 = deltaMovement2.horizontalDistance();
            if (d14 > 0.0) {
                this.setDeltaMovement(deltaMovement2.multiply((d14 + d13) / d14, 1.0, (d14 + d13) / d14));
            }
            this.setPos(super.minecart.getX(), pos2.y, super.minecart.getZ());
        }
        final int floor = Mth.floor(super.minecart.getX());
        final int floor2 = Mth.floor(super.minecart.getZ());
        if (floor != currentBlockPosOrRailBelow.getX() || floor2 != currentBlockPosOrRailBelow.getZ()) {
            final Vec3 deltaMovement2 = this.getDeltaMovement();
            final double d14 = deltaMovement2.horizontalDistance();
            this.setDeltaMovement(d14 * (floor - currentBlockPosOrRailBelow.getX()), deltaMovement2.y, d14 * (floor2 - currentBlockPosOrRailBelow.getZ()));
        }
        if (flag) {
            final Vec3 deltaMovement2 = this.getDeltaMovement();
            final double d14 = deltaMovement2.horizontalDistance();
            if (d14 > 0.01) {
                final double d15 = 0.06;
                this.setDeltaMovement(deltaMovement2.add(deltaMovement2.x / d14 * 0.06, 0.0, deltaMovement2.z / d14 * 0.06));
            }
            else {
                final Vec3 deltaMovement3 = this.getDeltaMovement();
                double d16 = deltaMovement3.x;
                double d17 = deltaMovement3.z;
                if (railShape == RailShape.EAST_WEST) {
                    if (super.minecart.isRedstoneConductor(currentBlockPosOrRailBelow.west())) {
                        d16 = 0.02;
                    }
                    else if (super.minecart.isRedstoneConductor(currentBlockPosOrRailBelow.east())) {
                        d16 = -0.02;
                    }
                }
                else {
                    if (railShape != RailShape.NORTH_SOUTH) {
                        return;
                    }
                    if (super.minecart.isRedstoneConductor(currentBlockPosOrRailBelow.north())) {
                        d17 = 0.02;
                    }
                    else if (super.minecart.isRedstoneConductor(currentBlockPosOrRailBelow.south())) {
                        d17 = -0.02;
                    }
                }
                this.setDeltaMovement(d16, deltaMovement3.y, d17);
            }
        }
    }
    
    public Vec3 getPosOffs(double x, double y, double z, final double scale) {
        final int floor = Mth.floor(x);
        int floor2 = Mth.floor(y);
        final int floor3 = Mth.floor(z);
        if (this.level().getBlockState(new BlockPos(floor, floor2 - 1, floor3)).is(BlockTags.RAILS)) {
            --floor2;
        }
        final BlockState blockState = this.level().getBlockState(new BlockPos(floor, floor2, floor3));
        if (BaseRailBlock.isRail(blockState)) {
            final RailShape railShape = blockState.getValue(((BaseRailBlock)blockState.getBlock()).getShapeProperty());
            y = floor2;
            if (railShape.isSlope()) {
                y = floor2 + 1;
            }
            final Pair<Vec3i, Vec3i> pair = AbstractMinecart.exits(railShape);
            final Vec3i vec3i = pair.getFirst();
            final Vec3i vec3i2 = pair.getSecond();
            double d = vec3i2.getX() - vec3i.getX();
            double d2 = vec3i2.getZ() - vec3i.getZ();
            final double squareRoot = Math.sqrt(d * d + d2 * d2);
            d /= squareRoot;
            d2 /= squareRoot;
            x += d * scale;
            z += d2 * scale;
            if (vec3i.getY() != 0 && Mth.floor(x) - floor == vec3i.getX() && Mth.floor(z) - floor3 == vec3i.getZ()) {
                y += vec3i.getY();
            }
            else if (vec3i2.getY() != 0 && Mth.floor(x) - floor == vec3i2.getX() && Mth.floor(z) - floor3 == vec3i2.getZ()) {
                y += vec3i2.getY();
            }
            return this.getPos(x, y, z);
        }
        return null;
    }
    
    public Vec3 getPos(double x, double y, double z) {
        final int floor = Mth.floor(x);
        int floor2 = Mth.floor(y);
        final int floor3 = Mth.floor(z);
        if (this.level().getBlockState(new BlockPos(floor, floor2 - 1, floor3)).is(BlockTags.RAILS)) {
            --floor2;
        }
        final BlockState blockState = this.level().getBlockState(new BlockPos(floor, floor2, floor3));
        if (BaseRailBlock.isRail(blockState)) {
            final RailShape railShape = blockState.getValue(((BaseRailBlock)blockState.getBlock()).getShapeProperty());
            final Pair<Vec3i, Vec3i> pair = AbstractMinecart.exits(railShape);
            final Vec3i vec3i = pair.getFirst();
            final Vec3i vec3i2 = pair.getSecond();
            final double d = floor + 0.5 + vec3i.getX() * 0.5;
            final double d2 = floor2 + 0.0625 + vec3i.getY() * 0.5;
            final double d3 = floor3 + 0.5 + vec3i.getZ() * 0.5;
            final double d4 = floor + 0.5 + vec3i2.getX() * 0.5;
            final double d5 = floor2 + 0.0625 + vec3i2.getY() * 0.5;
            final double d6 = floor3 + 0.5 + vec3i2.getZ() * 0.5;
            final double d7 = d4 - d;
            final double d8 = (d5 - d2) * 2.0;
            final double d9 = d6 - d3;
            double d10;
            if (d7 == 0.0) {
                d10 = z - floor3;
            }
            else if (d9 == 0.0) {
                d10 = x - floor;
            }
            else {
                final double d11 = x - d;
                final double d12 = z - d3;
                d10 = (d11 * d7 + d12 * d9) * 2.0;
            }
            x = d + d7 * d10;
            y = d2 + d8 * d10;
            z = d3 + d9 * d10;
            if (d8 < 0.0) {
                ++y;
            }
            else if (d8 > 0.0) {
                y += 0.5;
            }
            return new Vec3(x, y, z);
        }
        return null;
    }
    
    @Override
    public double stepAlongTrack(final BlockPos pos, final RailShape railShape, final double speed) {
        return 0.0;
    }
    
    @Override
    public boolean pushAndPickupEntities() {
        final AABB aabb = super.minecart.getBoundingBox().inflate(0.20000000298023224, 0.0, 0.20000000298023224);
        int minecartCount = 0;
        if (super.minecart.isRideable() && this.getDeltaMovement().horizontalDistanceSqr() >= 0.01) {
            final List<Entity> entities = this.level().getEntities(super.minecart, aabb, EntitySelector.pushableBy(super.minecart));
            if (!entities.isEmpty()) {
                for (final Entity entity : entities) {
                    if (UniverseConfig.removeExcessMinecarts && entity instanceof AbstractMinecart && minecartCount++ >= UniverseConfig.excessMinecartsLimit) {
                        entity.discard();
                        return false;
                    }
                    if (!(entity instanceof Player) && !(entity instanceof IronGolem) && !(entity instanceof AbstractMinecart) && !super.minecart.isVehicle() && !entity.isPassenger()) {
                        final VehicleEntityCollisionEvent collisionEvent = new VehicleEntityCollisionEvent((Vehicle)super.minecart.getBukkitEntity(), entity.getBukkitEntity());
                        if (!collisionEvent.callEvent()) {
                            continue;
                        }
                        entity.startRiding(super.minecart);
                    }
                    else {
                        if (!super.minecart.isPassengerOfSameVehicle(entity)) {
                            final VehicleEntityCollisionEvent collisionEvent = new VehicleEntityCollisionEvent((Vehicle)super.minecart.getBukkitEntity(), entity.getBukkitEntity());
                            if (!collisionEvent.callEvent()) {
                                continue;
                            }
                        }
                        entity.push(super.minecart);
                    }
                }
            }
        }
        else {
            for (final Entity entity2 : this.level().getEntities(super.minecart, aabb)) {
                if (UniverseConfig.removeExcessMinecarts && entity2 instanceof AbstractMinecart && minecartCount++ >= UniverseConfig.excessMinecartsLimit) {
                    entity2.discard();
                    return false;
                }
                if (super.minecart.hasPassenger(entity2) || !entity2.isPushable() || !(entity2 instanceof AbstractMinecart)) {
                    continue;
                }
                final VehicleEntityCollisionEvent collisionEvent2 = new VehicleEntityCollisionEvent((Vehicle)super.minecart.getBukkitEntity(), entity2.getBukkitEntity());
                if (!collisionEvent2.callEvent()) {
                    continue;
                }
                entity2.push(super.minecart);
            }
        }
        return false;
    }
    
    @Override
    public Direction getMotionDirection() {
        return super.minecart.isFlipped() ? super.minecart.getDirection().getOpposite().getClockWise() : super.minecart.getDirection().getClockWise();
    }
    
    @Override
    public Vec3 getKnownMovement(final Vec3 movement) {
        return (Double.isNaN(movement.x) || Double.isNaN(movement.y) || Double.isNaN(movement.z)) ? Vec3.ZERO : new Vec3(Mth.clamp(movement.x, -0.4, 0.4), movement.y, Mth.clamp(movement.z, -0.4, 0.4));
    }
    
    @Override
    public double getMaxSpeed(final ServerLevel level) {
        final Double maxSpeed = super.minecart.maxSpeed;
        if (maxSpeed != null) {
            return super.minecart.isInWater() ? (maxSpeed / 2.0) : maxSpeed;
        }
        return super.minecart.isInWater() ? 0.2 : 0.4;
    }
    
    @Override
    public double getSlowdownFactor() {
        if (super.minecart.frictionState == TriState.FALSE) {
            return 1.0;
        }
        return (super.minecart.isVehicle() || !super.minecart.slowWhenEmpty) ? 0.997 : 0.96;
    }
}
