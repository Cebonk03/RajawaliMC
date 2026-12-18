// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.vehicle.minecart;

import net.minecraft.network.codec.ByteBufCodecs;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.bukkit.event.vehicle.VehicleEntityCollisionEvent;
import org.bukkit.entity.Vehicle;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.player.Player;
import java.util.function.Predicate;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.phys.AABB;
import net.kyori.adventure.util.TriState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.core.Position;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.PoweredRailBlock;
import net.minecraft.world.level.block.Blocks;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Mth;
import java.util.Iterator;
import java.util.Collection;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.server.level.ServerLevel;
import java.util.LinkedList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import com.universeprojects.config.UniverseConfig;
import java.util.List;

public class NewMinecartBehavior extends MinecartBehavior
{
    public static final int POS_ROT_LERP_TICKS = 3;
    public static final double ON_RAIL_Y_OFFSET = 0.1;
    public static final double OPPOSING_SLOPES_REST_AT_SPEED_THRESHOLD = 0.005;
    private StepPartialTicks cacheIndexAlpha;
    private int cachedLerpDelay;
    private float cachedPartialTick;
    private int lerpDelay;
    public final List<MinecartStep> lerpSteps;
    public final List<MinecartStep> currentLerpSteps;
    public double currentLerpStepsTotalWeight;
    public MinecartStep oldLerp;
    
    public NewMinecartBehavior(final AbstractMinecart minecart) {
        super(minecart);
        this.lerpDelay = 0;
        this.lerpSteps = (UniverseConfig.enableAsynchronousTracker ? ObjectLists.synchronize((ObjectList)new ObjectArrayList()) : new ObjectArrayList<MinecartStep>());
        this.currentLerpSteps = new LinkedList<MinecartStep>();
        this.currentLerpStepsTotalWeight = 0.0;
        this.oldLerp = MinecartStep.ZERO;
    }
    
    @Override
    public void tick() {
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            final BlockPos var5 = super.minecart.getCurrentBlockPosOrRailBelow();
            final BlockState blockState = this.level().getBlockState(var5);
            if (super.minecart.isFirstTick()) {
                super.minecart.setOnRails(BaseRailBlock.isRail(blockState));
                this.adjustToRails(var5, blockState, true);
            }
            super.minecart.applyGravity();
            super.minecart.moveAlongTrack(serverLevel);
        }
        else {
            this.lerpClientPositionAndRotation();
            final boolean isRail = BaseRailBlock.isRail(this.level().getBlockState(super.minecart.getCurrentBlockPosOrRailBelow()));
            super.minecart.setOnRails(isRail);
        }
    }
    
    private void lerpClientPositionAndRotation() {
        final int lerpDelay = this.lerpDelay - 1;
        this.lerpDelay = lerpDelay;
        if (lerpDelay <= 0) {
            this.setOldLerpValues();
            this.currentLerpSteps.clear();
            if (!this.lerpSteps.isEmpty()) {
                this.currentLerpSteps.addAll(this.lerpSteps);
                this.lerpSteps.clear();
                this.currentLerpStepsTotalWeight = 0.0;
                for (final MinecartStep minecartStep : this.currentLerpSteps) {
                    this.currentLerpStepsTotalWeight += minecartStep.weight;
                }
                this.lerpDelay = ((this.currentLerpStepsTotalWeight == 0.0) ? 0 : 3);
            }
        }
        if (this.cartHasPosRotLerp()) {
            this.setPos(this.getCartLerpPosition(1.0f));
            this.setDeltaMovement(this.getCartLerpMovements(1.0f));
            this.setXRot(this.getCartLerpXRot(1.0f));
            this.setYRot(this.getCartLerpYRot(1.0f));
        }
    }
    
    public void setOldLerpValues() {
        this.oldLerp = new MinecartStep(this.position(), this.getDeltaMovement(), this.getYRot(), this.getXRot(), 0.0f);
    }
    
    public boolean cartHasPosRotLerp() {
        return !this.currentLerpSteps.isEmpty();
    }
    
    public float getCartLerpXRot(final float partialTick) {
        final StepPartialTicks currentLerpStep = this.getCurrentLerpStep(partialTick);
        return Mth.rotLerp(currentLerpStep.partialTicksInStep, currentLerpStep.previousStep.xRot, currentLerpStep.currentStep.xRot);
    }
    
    public float getCartLerpYRot(final float partialTick) {
        final StepPartialTicks currentLerpStep = this.getCurrentLerpStep(partialTick);
        return Mth.rotLerp(currentLerpStep.partialTicksInStep, currentLerpStep.previousStep.yRot, currentLerpStep.currentStep.yRot);
    }
    
    public Vec3 getCartLerpPosition(final float partialTick) {
        final StepPartialTicks currentLerpStep = this.getCurrentLerpStep(partialTick);
        return Mth.lerp(currentLerpStep.partialTicksInStep, currentLerpStep.previousStep.position, currentLerpStep.currentStep.position);
    }
    
    public Vec3 getCartLerpMovements(final float partialTick) {
        final StepPartialTicks currentLerpStep = this.getCurrentLerpStep(partialTick);
        return Mth.lerp(currentLerpStep.partialTicksInStep, currentLerpStep.previousStep.movement, currentLerpStep.currentStep.movement);
    }
    
    private StepPartialTicks getCurrentLerpStep(final float partialTick) {
        if (partialTick == this.cachedPartialTick && this.lerpDelay == this.cachedLerpDelay && this.cacheIndexAlpha != null) {
            return this.cacheIndexAlpha;
        }
        final float f = (3 - this.lerpDelay + partialTick) / 3.0f;
        float f2 = 0.0f;
        float f3 = 1.0f;
        boolean flag = false;
        int i;
        for (i = 0; i < this.currentLerpSteps.size(); ++i) {
            final float f4 = this.currentLerpSteps.get(i).weight;
            if (f4 > 0.0f) {
                f2 += f4;
                if (f2 >= this.currentLerpStepsTotalWeight * f) {
                    final float f5 = f2 - f4;
                    f3 = (float)((f * this.currentLerpStepsTotalWeight - f5) / f4);
                    flag = true;
                    break;
                }
            }
        }
        if (!flag) {
            i = this.currentLerpSteps.size() - 1;
        }
        final MinecartStep minecartStep = this.currentLerpSteps.get(i);
        final MinecartStep minecartStep2 = (i > 0) ? this.currentLerpSteps.get(i - 1) : this.oldLerp;
        this.cacheIndexAlpha = new StepPartialTicks(f3, minecartStep, minecartStep2);
        this.cachedLerpDelay = this.lerpDelay;
        this.cachedPartialTick = partialTick;
        return this.cacheIndexAlpha;
    }
    
    public void adjustToRails(final BlockPos pos, final BlockState state, final boolean snapToStart) {
        if (BaseRailBlock.isRail(state)) {
            final RailShape railShape = state.getValue(((BaseRailBlock)state.getBlock()).getShapeProperty());
            final Pair<Vec3i, Vec3i> pair = AbstractMinecart.exits(railShape);
            final Vec3 vec3 = new Vec3(pair.getFirst()).scale(0.5);
            final Vec3 vec4 = new Vec3(pair.getSecond()).scale(0.5);
            Vec3 vec5 = vec3.horizontal();
            Vec3 vec6 = vec4.horizontal();
            if ((this.getDeltaMovement().length() > 9.999999747378752E-6 && this.getDeltaMovement().dot(vec5) < this.getDeltaMovement().dot(vec6)) || this.isDecending(vec6, railShape)) {
                final Vec3 vec7 = vec5;
                vec5 = vec6;
                vec6 = vec7;
            }
            float f = 180.0f - (float)(Math.atan2(vec5.z, vec5.x) * 180.0 / 3.141592653589793);
            f += (super.minecart.isFlipped() ? 180.0f : 0.0f);
            final Vec3 vec8 = this.position();
            final boolean flag = vec3.x() != vec4.x() && vec3.z() != vec4.z();
            Vec3 vec12;
            if (flag) {
                final Vec3 vec9 = vec4.subtract(vec3);
                final Vec3 vec10 = vec8.subtract(pos.getBottomCenter()).subtract(vec3);
                final Vec3 vec11 = vec9.scale(vec9.dot(vec10) / vec9.dot(vec9));
                vec12 = pos.getBottomCenter().add(vec3).add(vec11);
                f = 180.0f - (float)(Math.atan2(vec11.z, vec11.x) * 180.0 / 3.141592653589793);
                f += (super.minecart.isFlipped() ? 180.0f : 0.0f);
            }
            else {
                final boolean flag2 = vec3.subtract(vec4).x != 0.0;
                final boolean flag3 = vec3.subtract(vec4).z != 0.0;
                vec12 = new Vec3(flag3 ? pos.getCenter().x : vec8.x, pos.getY(), flag2 ? pos.getCenter().z : vec8.z);
            }
            final Vec3 vec9 = vec12.subtract(vec8);
            this.setPos(vec8.add(vec9));
            float f2 = 0.0f;
            final boolean flag4 = vec3.y() != vec4.y();
            if (flag4) {
                final Vec3 vec13 = pos.getBottomCenter().add(vec6);
                final double d = vec13.distanceTo(this.position());
                this.setPos(this.position().add(0.0, d + 0.1, 0.0));
                f2 = (super.minecart.isFlipped() ? 45.0f : -45.0f);
            }
            else {
                this.setPos(this.position().add(0.0, 0.1, 0.0));
            }
            this.setRotation(f, f2);
            final double d2 = vec8.distanceTo(this.position());
            if (d2 > 0.0) {
                this.lerpSteps.add(new MinecartStep(this.position(), this.getDeltaMovement(), this.getYRot(), this.getXRot(), snapToStart ? 0.0f : ((float)d2)));
            }
        }
    }
    
    private void setRotation(float yRot, float xRot) {
        final double d = Math.abs(yRot - this.getYRot());
        if (d >= 175.0 && d <= 185.0) {
            super.minecart.setFlipped(!super.minecart.isFlipped());
            yRot -= 180.0f;
            xRot *= -1.0f;
        }
        xRot = Math.clamp(xRot, -45.0f, 45.0f);
        this.setXRot(xRot % 360.0f);
        this.setYRot(yRot % 360.0f);
    }
    
    @Override
    public void moveAlongTrack(final ServerLevel level) {
        final TrackIteration trackIteration = new TrackIteration();
        while (trackIteration.shouldIterate() && super.minecart.isAlive()) {
            final Vec3 deltaMovement = this.getDeltaMovement();
            final BlockPos currentBlockPosOrRailBelow = super.minecart.getCurrentBlockPosOrRailBelow();
            final BlockState blockState = this.level().getBlockState(currentBlockPosOrRailBelow);
            final boolean isRail = BaseRailBlock.isRail(blockState);
            if (super.minecart.isOnRails() != isRail) {
                super.minecart.setOnRails(isRail);
                this.adjustToRails(currentBlockPosOrRailBelow, blockState, false);
            }
            if (isRail) {
                super.minecart.resetFallDistance();
                super.minecart.setOldPosAndRot();
                if (blockState.is(Blocks.ACTIVATOR_RAIL)) {
                    super.minecart.activateMinecart(level, currentBlockPosOrRailBelow.getX(), currentBlockPosOrRailBelow.getY(), currentBlockPosOrRailBelow.getZ(), blockState.getValue((Property<Boolean>)PoweredRailBlock.POWERED));
                }
                final RailShape railShape = blockState.getValue(((BaseRailBlock)blockState.getBlock()).getShapeProperty());
                final Vec3 vec3 = this.calculateTrackSpeed(level, deltaMovement.horizontal(), trackIteration, currentBlockPosOrRailBelow, blockState, railShape);
                if (trackIteration.firstIteration) {
                    trackIteration.movementLeft = vec3.horizontalDistance();
                }
                else {
                    trackIteration.movementLeft += vec3.horizontalDistance() - deltaMovement.horizontalDistance();
                }
                this.setDeltaMovement(vec3);
                trackIteration.movementLeft = super.minecart.makeStepAlongTrack(currentBlockPosOrRailBelow, railShape, trackIteration.movementLeft);
            }
            else {
                super.minecart.comeOffTrack(level);
                trackIteration.movementLeft = 0.0;
            }
            final Vec3 vec4 = this.position();
            final Vec3 vec3 = vec4.subtract(super.minecart.oldPosition());
            final double len = vec3.length();
            if (len > 9.999999747378752E-6) {
                if (vec3.horizontalDistanceSqr() <= 9.999999747378752E-6) {
                    if (!super.minecart.isOnRails()) {
                        this.setXRot(super.minecart.onGround() ? 0.0f : Mth.rotLerp(0.2f, this.getXRot(), 0.0f));
                    }
                }
                else {
                    float f = 180.0f - (float)(Math.atan2(vec3.z, vec3.x) * 180.0 / 3.141592653589793);
                    float f2 = (super.minecart.onGround() && !super.minecart.isOnRails()) ? 0.0f : (90.0f - (float)(Math.atan2(vec3.horizontalDistance(), vec3.y) * 180.0 / 3.141592653589793));
                    f += (super.minecart.isFlipped() ? 180.0f : 0.0f);
                    f2 *= (super.minecart.isFlipped() ? -1.0f : 1.0f);
                    this.setRotation(f, f2);
                }
                this.lerpSteps.add(new MinecartStep(vec4, this.getDeltaMovement(), this.getYRot(), this.getXRot(), (float)Math.min(len, this.getMaxSpeed(level))));
            }
            else if (deltaMovement.horizontalDistanceSqr() > 0.0) {
                this.lerpSteps.add(new MinecartStep(vec4, this.getDeltaMovement(), this.getYRot(), this.getXRot(), 1.0f));
            }
            if (len > 9.999999747378752E-6 || trackIteration.firstIteration) {
                super.minecart.applyEffectsFromBlocks();
                super.minecart.applyEffectsFromBlocks();
            }
            trackIteration.firstIteration = false;
        }
    }
    
    private Vec3 calculateTrackSpeed(final ServerLevel level, final Vec3 speed, final TrackIteration trackIteration, final BlockPos pos, final BlockState state, final RailShape railShape) {
        Vec3 vec3 = speed;
        if (!trackIteration.hasGainedSlopeSpeed) {
            final Vec3 vec4 = this.calculateSlopeSpeed(speed, railShape);
            if (vec4.horizontalDistanceSqr() != speed.horizontalDistanceSqr()) {
                trackIteration.hasGainedSlopeSpeed = true;
                vec3 = vec4;
            }
        }
        if (trackIteration.firstIteration) {
            final Vec3 vec4 = this.calculatePlayerInputSpeed(vec3);
            if (vec4.horizontalDistanceSqr() != vec3.horizontalDistanceSqr()) {
                trackIteration.hasHalted = true;
                vec3 = vec4;
            }
        }
        if (!trackIteration.hasHalted) {
            final Vec3 vec4 = this.calculateHaltTrackSpeed(vec3, state);
            if (vec4.horizontalDistanceSqr() != vec3.horizontalDistanceSqr()) {
                trackIteration.hasHalted = true;
                vec3 = vec4;
            }
        }
        if (trackIteration.firstIteration) {
            vec3 = super.minecart.applyNaturalSlowdown(vec3);
            if (vec3.lengthSqr() > 0.0) {
                final double min = Math.min(vec3.length(), super.minecart.getMaxSpeed(level));
                vec3 = vec3.normalize().scale(min);
            }
        }
        if (!trackIteration.hasBoosted) {
            final Vec3 vec4 = this.calculateBoostTrackSpeed(vec3, pos, state);
            if (vec4.horizontalDistanceSqr() != vec3.horizontalDistanceSqr()) {
                trackIteration.hasBoosted = true;
                vec3 = vec4;
            }
        }
        return vec3;
    }
    
    private Vec3 calculateSlopeSpeed(final Vec3 speed, final RailShape railShape) {
        double max = Math.max(0.0078125, speed.horizontalDistance() * 0.02);
        if (super.minecart.isInWater()) {
            max *= 0.2;
        }
        return switch (railShape) {
            case ASCENDING_EAST -> speed.add(-max, 0.0, 0.0);
            case ASCENDING_WEST -> speed.add(max, 0.0, 0.0);
            case ASCENDING_NORTH -> speed.add(0.0, 0.0, max);
            case ASCENDING_SOUTH -> speed.add(0.0, 0.0, -max);
            default -> speed;
        };
    }
    
    private Vec3 calculatePlayerInputSpeed(final Vec3 speed) {
        final Entity firstPassenger = super.minecart.getFirstPassenger();
        if (firstPassenger instanceof final ServerPlayer serverPlayer) {
            final Vec3 lastClientMoveIntent = serverPlayer.getLastClientMoveIntent();
            if (lastClientMoveIntent.lengthSqr() > 0.0) {
                final Vec3 vec3 = lastClientMoveIntent.normalize();
                final double d = speed.horizontalDistanceSqr();
                if (vec3.lengthSqr() > 0.0 && d < 0.01) {
                    return speed.add(new Vec3(vec3.x, 0.0, vec3.z).normalize().scale(0.001));
                }
            }
            return speed;
        }
        return speed;
    }
    
    private Vec3 calculateHaltTrackSpeed(final Vec3 speed, final BlockState state) {
        if (state.is(Blocks.POWERED_RAIL) && !state.getValue((Property<Boolean>)PoweredRailBlock.POWERED)) {
            return (speed.length() < 0.03) ? Vec3.ZERO : speed.scale(0.5);
        }
        return speed;
    }
    
    private Vec3 calculateBoostTrackSpeed(final Vec3 speed, final BlockPos pos, final BlockState state) {
        if (!state.is(Blocks.POWERED_RAIL) || !state.getValue((Property<Boolean>)PoweredRailBlock.POWERED)) {
            return speed;
        }
        if (speed.length() > 0.01) {
            return speed.normalize().scale(speed.length() + 0.06);
        }
        final Vec3 redstoneDirection = super.minecart.getRedstoneDirection(pos);
        return (redstoneDirection.lengthSqr() <= 0.0) ? speed : redstoneDirection.scale(speed.length() + 0.2);
    }
    
    @Override
    public double stepAlongTrack(final BlockPos pos, final RailShape railShape, double speed) {
        if (speed < 9.999999747378752E-6) {
            return 0.0;
        }
        final Vec3 vec3 = this.position();
        final Pair<Vec3i, Vec3i> pair = AbstractMinecart.exits(railShape);
        final Vec3i vec3i = pair.getFirst();
        final Vec3i vec3i2 = pair.getSecond();
        Vec3 vec4 = this.getDeltaMovement().horizontal();
        if (vec4.length() < 9.999999747378752E-6) {
            this.setDeltaMovement(Vec3.ZERO);
            return 0.0;
        }
        final boolean flag = vec3i.getY() != vec3i2.getY();
        final Vec3 vec5 = new Vec3(vec3i2).scale(0.5).horizontal();
        Vec3 vec6 = new Vec3(vec3i).scale(0.5).horizontal();
        if (vec4.dot(vec6) < vec4.dot(vec5)) {
            vec6 = vec5;
        }
        Vec3 vec7 = pos.getBottomCenter().add(vec6).add(0.0, 0.1, 0.0).add(vec6.normalize().scale(9.999999747378752E-6));
        if (flag && !this.isDecending(vec4, railShape)) {
            vec7 = vec7.add(0.0, 1.0, 0.0);
        }
        final Vec3 vec8 = vec7.subtract(this.position()).normalize();
        vec4 = vec8.scale(vec4.length() / vec8.horizontalDistance());
        Vec3 vec9 = vec3.add(vec4.normalize().scale(speed * (flag ? Mth.SQRT_OF_TWO : 1.0f)));
        if (vec3.distanceToSqr(vec7) <= vec3.distanceToSqr(vec9)) {
            speed = vec7.subtract(vec9).horizontalDistance();
            vec9 = vec7;
        }
        else {
            speed = 0.0;
        }
        super.minecart.move(MoverType.SELF, vec9.subtract(vec3));
        final BlockState blockState = this.level().getBlockState(BlockPos.containing(vec9));
        if (flag) {
            if (BaseRailBlock.isRail(blockState)) {
                final RailShape railShape2 = blockState.getValue(((BaseRailBlock)blockState.getBlock()).getShapeProperty());
                if (this.restAtVShape(railShape, railShape2)) {
                    return 0.0;
                }
            }
            final double d = vec7.horizontal().distanceTo(this.position().horizontal());
            final double d2 = vec7.y + (this.isDecending(vec4, railShape) ? d : (-d));
            if (this.position().y < d2) {
                this.setPos(this.position().x, d2, this.position().z);
            }
        }
        if (this.position().distanceTo(vec3) < 9.999999747378752E-6 && vec9.distanceTo(vec3) > 9.999999747378752E-6) {
            this.setDeltaMovement(Vec3.ZERO);
            return 0.0;
        }
        this.setDeltaMovement(vec4);
        return speed;
    }
    
    private boolean restAtVShape(final RailShape shape1, final RailShape shape2) {
        if (this.getDeltaMovement().lengthSqr() < 0.005 && shape2.isSlope() && this.isDecending(this.getDeltaMovement(), shape1) && !this.isDecending(this.getDeltaMovement(), shape2)) {
            this.setDeltaMovement(Vec3.ZERO);
            return true;
        }
        return false;
    }
    
    @Override
    public double getMaxSpeed(final ServerLevel level) {
        final Double maxSpeed = super.minecart.maxSpeed;
        if (maxSpeed != null) {
            return super.minecart.isInWater() ? (maxSpeed / 2.0) : maxSpeed;
        }
        return level.getGameRules().get(GameRules.MAX_MINECART_SPEED) * (super.minecart.isInWater() ? 0.5 : 1.0) / 20.0;
    }
    
    private boolean isDecending(final Vec3 speed, final RailShape railShape) {
        return switch (railShape) {
            case ASCENDING_EAST -> speed.x < 0.0;
            case ASCENDING_WEST -> speed.x > 0.0;
            case ASCENDING_NORTH -> speed.z > 0.0;
            case ASCENDING_SOUTH -> speed.z < 0.0;
            default -> false;
        };
    }
    
    @Override
    public double getSlowdownFactor() {
        if (super.minecart.frictionState == TriState.FALSE) {
            return 1.0;
        }
        return (super.minecart.isVehicle() || !super.minecart.slowWhenEmpty) ? 0.997 : 0.975;
    }
    
    @Override
    public boolean pushAndPickupEntities() {
        final boolean flag = this.pickupEntities(super.minecart.getBoundingBox().inflate(0.2, 0.0, 0.2));
        if (!super.minecart.horizontalCollision && !super.minecart.verticalCollision) {
            return false;
        }
        final boolean flag2 = this.pushEntities(super.minecart.getBoundingBox().inflate(1.0E-7));
        return flag && !flag2;
    }
    
    public boolean pickupEntities(final AABB box) {
        if (super.minecart.isRideable() && !super.minecart.isVehicle()) {
            final List<Entity> entities = this.level().getEntities(super.minecart, box, EntitySelector.pushableBy(super.minecart));
            if (!entities.isEmpty()) {
                for (final Entity entity : entities) {
                    if (!(entity instanceof Player) && !(entity instanceof IronGolem) && !(entity instanceof AbstractMinecart) && !super.minecart.isVehicle() && !entity.isPassenger()) {
                        final VehicleEntityCollisionEvent collisionEvent = new VehicleEntityCollisionEvent((Vehicle)super.minecart.getBukkitEntity(), entity.getBukkitEntity());
                        if (!collisionEvent.callEvent()) {
                            continue;
                        }
                        final boolean flag = entity.startRiding(super.minecart);
                        if (flag) {
                            return true;
                        }
                        continue;
                    }
                }
            }
        }
        return false;
    }
    
    public boolean pushEntities(final AABB box) {
        boolean flag = false;
        if (super.minecart.isRideable()) {
            final List<Entity> entities = this.level().getEntities(super.minecart, box, EntitySelector.pushableBy(super.minecart));
            if (!entities.isEmpty()) {
                for (final Entity entity : entities) {
                    if (entity instanceof Player || entity instanceof IronGolem || entity instanceof AbstractMinecart || super.minecart.isVehicle() || entity.isPassenger()) {
                        if (!super.minecart.isPassengerOfSameVehicle(entity)) {
                            final VehicleEntityCollisionEvent collisionEvent = new VehicleEntityCollisionEvent((Vehicle)super.minecart.getBukkitEntity(), entity.getBukkitEntity());
                            if (!collisionEvent.callEvent()) {
                                continue;
                            }
                        }
                        entity.push(super.minecart);
                        flag = true;
                    }
                }
            }
        }
        else {
            for (final Entity entity2 : this.level().getEntities(super.minecart, box)) {
                if (!super.minecart.hasPassenger(entity2) && entity2.isPushable() && entity2 instanceof AbstractMinecart) {
                    final VehicleEntityCollisionEvent collisionEvent2 = new VehicleEntityCollisionEvent((Vehicle)super.minecart.getBukkitEntity(), entity2.getBukkitEntity());
                    if (!collisionEvent2.callEvent()) {
                        continue;
                    }
                    entity2.push(super.minecart);
                    flag = true;
                }
            }
        }
        return flag;
    }
    
    record MinecartStep(Vec3 position, Vec3 movement, float yRot, float xRot, float weight) {
        public static final StreamCodec<ByteBuf, MinecartStep> STREAM_CODEC;
        public static MinecartStep ZERO;
        
        static {
            STREAM_CODEC = StreamCodec.composite((StreamCodec<? super ByteBuf, Vec3>)Vec3.STREAM_CODEC, MinecartStep::position, (StreamCodec<? super ByteBuf, Vec3>)Vec3.STREAM_CODEC, MinecartStep::movement, (StreamCodec<? super ByteBuf, Float>)ByteBufCodecs.ROTATION_BYTE, MinecartStep::yRot, (StreamCodec<? super ByteBuf, Float>)ByteBufCodecs.ROTATION_BYTE, MinecartStep::xRot, (StreamCodec<? super ByteBuf, Float>)ByteBufCodecs.FLOAT, MinecartStep::weight, MinecartStep::new);
            MinecartStep.ZERO = new MinecartStep(Vec3.ZERO, Vec3.ZERO, 0.0f, 0.0f, 0.0f);
        }
    }
    
    record StepPartialTicks(float partialTicksInStep, MinecartStep currentStep, MinecartStep previousStep) {}
    
    static class TrackIteration
    {
        double movementLeft;
        boolean firstIteration;
        boolean hasGainedSlopeSpeed;
        boolean hasHalted;
        boolean hasBoosted;
        
        TrackIteration() {
            this.movementLeft = 0.0;
            this.firstIteration = true;
            this.hasGainedSlopeSpeed = false;
            this.hasHalted = false;
            this.hasBoosted = false;
        }
        
        public boolean shouldIterate() {
            return this.firstIteration || this.movementLeft > 9.999999747378752E-6;
        }
    }
}
