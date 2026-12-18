// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.monster;

import org.joml.Vector3fc;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.projectile.ShulkerBullet;
import net.minecraft.world.Difficulty;
import java.util.EnumSet;
import net.minecraft.util.Util;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.core.Vec3i;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.DyeColor;
import java.util.Optional;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import org.bukkit.event.entity.CreatureSpawnEvent;
import io.papermc.paper.event.entity.ShulkerDuplicateEvent;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.InterpolationHandler;
import org.bukkit.event.entity.EntityTeleportEvent;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.level.ServerLevelAccessor;
import java.util.Iterator;
import net.minecraft.world.entity.MoverType;
import java.util.function.Predicate;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.core.BlockPos;
import org.joml.Vector3f;
import net.minecraft.core.Direction;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.animal.golem.AbstractGolem;

public class Shulker extends AbstractGolem implements Enemy
{
    private static final Identifier COVERED_ARMOR_MODIFIER_ID;
    private static final AttributeModifier COVERED_ARMOR_MODIFIER;
    public static final EntityDataAccessor<Direction> DATA_ATTACH_FACE_ID;
    public static final EntityDataAccessor<Byte> DATA_PEEK_ID;
    public static final EntityDataAccessor<Byte> DATA_COLOR_ID;
    private static final int TELEPORT_STEPS = 6;
    private static final byte NO_COLOR = 16;
    private static final byte DEFAULT_COLOR = 16;
    private static final int MAX_TELEPORT_DISTANCE = 8;
    private static final int OTHER_SHULKER_SCAN_RADIUS = 8;
    private static final int OTHER_SHULKER_LIMIT = 5;
    private static final float PEEK_PER_TICK = 0.05f;
    private static final byte DEFAULT_PEEK = 0;
    private static final Direction DEFAULT_ATTACH_FACE;
    static final Vector3f FORWARD;
    private static final float MAX_SCALE = 3.0f;
    private float currentPeekAmountO;
    private float currentPeekAmount;
    private BlockPos clientOldAttachPosition;
    private int clientSideTeleportInterpolation;
    private static final float MAX_LID_OPEN = 1.0f;
    
    public Shulker(final EntityType<? extends Shulker> type, final Level level) {
        super(type, level);
        super.xpReward = 5;
        super.lookControl = new ShulkerLookControl(this);
    }
    
    @Override
    protected void registerGoals() {
        super.goalSelector.addGoal(1, new LookAtPlayerGoal(this, Player.class, 8.0f, 0.02f, true));
        super.goalSelector.addGoal(4, new ShulkerAttackGoal());
        super.goalSelector.addGoal(7, new ShulkerPeekGoal());
        super.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        super.targetSelector.addGoal(1, new HurtByTargetGoal(this, (Class<?>[])new Class[] { this.getClass() }).setAlertOthers((Class<?>[])new Class[0]));
        super.targetSelector.addGoal(2, new ShulkerNearestAttackGoal(this));
        super.targetSelector.addGoal(3, new ShulkerDefenseAttackGoal(this));
    }
    
    @Override
    protected MovementEmission getMovementEmission() {
        return MovementEmission.NONE;
    }
    
    @Override
    public SoundSource getSoundSource() {
        return SoundSource.HOSTILE;
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return SoundEvents.SHULKER_AMBIENT;
    }
    
    @Override
    public void playAmbientSound() {
        if (!this.isClosed()) {
            super.playAmbientSound();
        }
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.SHULKER_DEATH;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return this.isClosed() ? SoundEvents.SHULKER_HURT_CLOSED : SoundEvents.SHULKER_HURT;
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(Shulker.DATA_ATTACH_FACE_ID, Shulker.DEFAULT_ATTACH_FACE);
        builder.define(Shulker.DATA_PEEK_ID, (Byte)0);
        builder.define(Shulker.DATA_COLOR_ID, (Byte)16);
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 30.0);
    }
    
    @Override
    protected BodyRotationControl createBodyControl() {
        return new ShulkerBodyRotationControl(this);
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setAttachFace(input.read("AttachFace", Direction.LEGACY_ID_CODEC).orElse(Shulker.DEFAULT_ATTACH_FACE));
        super.entityData.set(Shulker.DATA_PEEK_ID, input.getByteOr("Peek", (byte)0));
        super.entityData.set(Shulker.DATA_COLOR_ID, input.getByteOr("Color", (byte)16));
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("AttachFace", Direction.LEGACY_ID_CODEC, this.getAttachFace());
        output.putByte("Peek", super.entityData.get(Shulker.DATA_PEEK_ID));
        output.putByte("Color", super.entityData.get(Shulker.DATA_COLOR_ID));
    }
    
    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide() && !this.isPassenger() && !this.canStayAt(this.blockPosition(), this.getAttachFace())) {
            this.findNewAttachment();
        }
        if (this.updatePeekAmount()) {
            this.onPeekAmountChange();
        }
        if (this.level().isClientSide()) {
            if (this.clientSideTeleportInterpolation > 0) {
                --this.clientSideTeleportInterpolation;
            }
            else {
                this.clientOldAttachPosition = null;
            }
        }
    }
    
    private void findNewAttachment() {
        final Direction direction = this.findAttachableSurface(this.blockPosition());
        if (direction != null) {
            this.setAttachFace(direction);
        }
        else {
            this.teleportSomewhere();
        }
    }
    
    @Override
    protected AABB makeBoundingBox(final Vec3 position) {
        final float physicalPeek = getPhysicalPeek(this.currentPeekAmount);
        final Direction opposite = this.getAttachFace().getOpposite();
        return getProgressAabb(this.getScale(), opposite, physicalPeek, position);
    }
    
    private static float getPhysicalPeek(final float peek) {
        return 0.5f - Mth.sin((0.5f + peek) * 3.1415927f) * 0.5f;
    }
    
    private boolean updatePeekAmount() {
        this.currentPeekAmountO = this.currentPeekAmount;
        final float f = this.getRawPeekAmount() * 0.01f;
        if (this.currentPeekAmount == f) {
            return false;
        }
        if (this.currentPeekAmount > f) {
            this.currentPeekAmount = Mth.clamp(this.currentPeekAmount - 0.05f, f, 1.0f);
        }
        else {
            this.currentPeekAmount = Mth.clamp(this.currentPeekAmount + 0.05f, 0.0f, f);
        }
        return true;
    }
    
    private void onPeekAmountChange() {
        this.reapplyPosition();
        final float physicalPeek = getPhysicalPeek(this.currentPeekAmount);
        final float physicalPeek2 = getPhysicalPeek(this.currentPeekAmountO);
        final Direction opposite = this.getAttachFace().getOpposite();
        final float f = (physicalPeek - physicalPeek2) * this.getScale();
        if (f > 0.0f) {
            for (final Entity entity : this.level().getEntities(this, getProgressDeltaAabb(this.getScale(), opposite, physicalPeek2, physicalPeek, this.position()), EntitySelector.NO_SPECTATORS.and(entity1 -> !entity1.isPassengerOfSameVehicle(this)))) {
                if (!(entity instanceof Shulker) && !entity.noPhysics) {
                    entity.move(MoverType.SHULKER, new Vec3(f * opposite.getStepX(), f * opposite.getStepY(), f * opposite.getStepZ()));
                }
            }
        }
    }
    
    public static AABB getProgressAabb(final float scale, final Direction expansionDirection, final float peek, final Vec3 position) {
        return getProgressDeltaAabb(scale, expansionDirection, -1.0f, peek, position);
    }
    
    public static AABB getProgressDeltaAabb(final float scale, final Direction expansionDirection, final float currentPeek, final float oldPeek, final Vec3 position) {
        final AABB aabb = new AABB(-scale * 0.5, 0.0, -scale * 0.5, scale * 0.5, scale, scale * 0.5);
        final double d = Math.max(currentPeek, oldPeek);
        final double d2 = Math.min(currentPeek, oldPeek);
        final AABB aabb2 = aabb.expandTowards(expansionDirection.getStepX() * d * scale, expansionDirection.getStepY() * d * scale, expansionDirection.getStepZ() * d * scale).contract(-expansionDirection.getStepX() * (1.0 + d2) * scale, -expansionDirection.getStepY() * (1.0 + d2) * scale, -expansionDirection.getStepZ() * (1.0 + d2) * scale);
        return aabb2.move(position.x, position.y, position.z);
    }
    
    @Override
    public boolean startRiding(final Entity entity, final boolean force, final boolean triggerEvents) {
        if (this.level().isClientSide()) {
            this.clientOldAttachPosition = null;
            this.clientSideTeleportInterpolation = 0;
        }
        this.setAttachFace(Direction.DOWN);
        return super.startRiding(entity, force, triggerEvents);
    }
    
    @Override
    public void stopRiding(final boolean suppressCancellation) {
        super.stopRiding(suppressCancellation);
        if (this.level().isClientSide()) {
            this.clientOldAttachPosition = this.blockPosition();
        }
        super.yBodyRotO = 0.0f;
        super.yBodyRot = 0.0f;
    }
    
    @Override
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, final SpawnGroupData spawnGroupData) {
        this.setYRot(0.0f);
        super.yHeadRot = this.getYRot();
        this.setOldPosAndRot();
        return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
    }
    
    @Override
    public void move(final MoverType type, final Vec3 movement) {
        if (type == MoverType.SHULKER_BOX) {
            this.teleportSomewhere();
        }
        else {
            super.move(type, movement);
        }
    }
    
    @Override
    public Vec3 getDeltaMovement() {
        return Vec3.ZERO;
    }
    
    @Override
    public void setDeltaMovement(final Vec3 deltaMovement) {
    }
    
    @Override
    public void setPos(final double x, final double y, final double z) {
        final BlockPos blockPos = this.blockPosition();
        if (this.isPassenger()) {
            super.setPos(x, y, z);
        }
        else {
            super.setPos(Mth.floor(x) + 0.5, Mth.floor(y + 0.5), Mth.floor(z) + 0.5);
        }
        if (super.tickCount != 0) {
            final BlockPos blockPos2 = this.blockPosition();
            if (!blockPos2.equals(blockPos)) {
                super.entityData.set(Shulker.DATA_PEEK_ID, (Byte)0);
                super.needsSync = true;
                if (this.level().isClientSide() && !this.isPassenger() && !blockPos2.equals(this.clientOldAttachPosition)) {
                    this.clientOldAttachPosition = blockPos;
                    this.clientSideTeleportInterpolation = 6;
                    super.xOld = this.getX();
                    super.yOld = this.getY();
                    super.zOld = this.getZ();
                }
            }
        }
    }
    
    protected Direction findAttachableSurface(final BlockPos pos) {
        for (final Direction direction : Direction.VALUES) {
            if (this.canStayAt(pos, direction)) {
                return direction;
            }
        }
        return null;
    }
    
    boolean canStayAt(final BlockPos pos, final Direction facing) {
        if (this.isPositionBlocked(pos)) {
            return false;
        }
        final Direction opposite = facing.getOpposite();
        if (!this.level().loadedAndEntityCanStandOnFace(pos.relative(facing), this, opposite)) {
            return false;
        }
        final AABB aabb = getProgressAabb(this.getScale(), opposite, 1.0f, pos.getBottomCenter()).deflate(1.0E-6);
        return this.level().noCollision(this, aabb);
    }
    
    private boolean isPositionBlocked(final BlockPos pos) {
        final BlockState blockState = this.level().getBlockState(pos);
        if (blockState.isAir()) {
            return false;
        }
        final boolean flag = blockState.is(Blocks.MOVING_PISTON) && pos.equals(this.blockPosition());
        return !flag;
    }
    
    protected boolean teleportSomewhere() {
        if (!this.isNoAi() && this.isAlive()) {
            final BlockPos blockPos = this.blockPosition();
            for (int i = 0; i < 5; ++i) {
                BlockPos blockPos2 = blockPos.offset(Mth.randomBetweenInclusive(super.random, -8, 8), Mth.randomBetweenInclusive(super.random, -8, 8), Mth.randomBetweenInclusive(super.random, -8, 8));
                if (blockPos2.getY() > this.level().getMinY() && this.level().isEmptyBlock(blockPos2) && this.level().getWorldBorder().isWithinBounds(blockPos2) && this.level().noCollision(this, new AABB(blockPos2).deflate(1.0E-6))) {
                    final Direction direction = this.findAttachableSurface(blockPos2);
                    final EntityTeleportEvent teleportEvent = CraftEventFactory.callEntityTeleportEvent(this, blockPos2.getX(), blockPos2.getY(), blockPos2.getZ());
                    if (teleportEvent.isCancelled() || teleportEvent.getTo() == null) {
                        return false;
                    }
                    blockPos2 = CraftLocation.toBlockPosition(teleportEvent.getTo());
                    if (direction != null) {
                        this.unRide();
                        this.setAttachFace(direction);
                        this.playSound(SoundEvents.SHULKER_TELEPORT, 1.0f, 1.0f);
                        this.setPos(blockPos2.getX() + 0.5, blockPos2.getY(), blockPos2.getZ() + 0.5);
                        this.level().gameEvent(GameEvent.TELEPORT, blockPos, GameEvent.Context.of(this));
                        super.entityData.set(Shulker.DATA_PEEK_ID, (Byte)0);
                        this.setTarget(null);
                        return true;
                    }
                }
            }
            return false;
        }
        return false;
    }
    
    @Override
    public InterpolationHandler getInterpolation() {
        return null;
    }
    
    @Override
    public boolean hurtServer(final ServerLevel level, final DamageSource damageSource, final float amount) {
        if (this.isClosed()) {
            final Entity directEntity = damageSource.getDirectEntity();
            if (directEntity instanceof AbstractArrow) {
                return false;
            }
        }
        if (!super.hurtServer(level, damageSource, amount)) {
            return false;
        }
        if (this.getHealth() < this.getMaxHealth() * 0.5 && super.random.nextInt(4) == 0) {
            this.teleportSomewhere();
        }
        else if (damageSource.is(DamageTypeTags.IS_PROJECTILE)) {
            final Entity directEntity = damageSource.getDirectEntity();
            if (directEntity != null && directEntity.getType() == EntityType.SHULKER_BULLET) {
                this.hitByShulkerBullet();
            }
        }
        return true;
    }
    
    private boolean isClosed() {
        return this.getRawPeekAmount() == 0;
    }
    
    private void hitByShulkerBullet() {
        final Vec3 vec3 = this.position();
        final AABB boundingBox = this.getBoundingBox();
        if (!this.isClosed() && this.teleportSomewhere()) {
            final int size = this.level().getEntities((EntityTypeTest<Entity, Entity>)EntityType.SHULKER, boundingBox.inflate(8.0), Entity::isAlive).size();
            final float f = (size - 1) / 5.0f;
            if (this.level().random.nextFloat() >= f) {
                final Shulker shulker = EntityType.SHULKER.create(this.level(), EntitySpawnReason.BREEDING);
                if (shulker != null) {
                    shulker.setVariant(this.getVariant());
                    shulker.snapTo(vec3);
                    if (!new ShulkerDuplicateEvent((org.bukkit.entity.Shulker)shulker.getBukkitEntity(), (org.bukkit.entity.Shulker)this.getBukkitEntity()).callEvent()) {
                        return;
                    }
                    this.level().addFreshEntity(shulker, CreatureSpawnEvent.SpawnReason.BREEDING);
                }
            }
        }
    }
    
    @Override
    public boolean canBeCollidedWith(final Entity entity) {
        return this.isAlive();
    }
    
    public Direction getAttachFace() {
        return super.entityData.get(Shulker.DATA_ATTACH_FACE_ID);
    }
    
    public void setAttachFace(final Direction attachFace) {
        super.entityData.set(Shulker.DATA_ATTACH_FACE_ID, attachFace);
    }
    
    @Override
    public void onSyncedDataUpdated(final EntityDataAccessor<?> key) {
        if (Shulker.DATA_ATTACH_FACE_ID.equals(key)) {
            this.setBoundingBox(this.makeBoundingBox());
        }
        super.onSyncedDataUpdated(key);
    }
    
    public int getRawPeekAmount() {
        return super.entityData.get(Shulker.DATA_PEEK_ID);
    }
    
    public void setRawPeekAmount(final int peekAmount) {
        if (!this.level().isClientSide()) {
            this.getAttribute(Attributes.ARMOR).removeModifier(Shulker.COVERED_ARMOR_MODIFIER_ID);
            if (peekAmount == 0) {
                this.getAttribute(Attributes.ARMOR).addPermanentModifier(Shulker.COVERED_ARMOR_MODIFIER);
                this.playSound(SoundEvents.SHULKER_CLOSE, 1.0f, 1.0f);
                this.gameEvent(GameEvent.CONTAINER_CLOSE);
            }
            else {
                this.playSound(SoundEvents.SHULKER_OPEN, 1.0f, 1.0f);
                this.gameEvent(GameEvent.CONTAINER_OPEN);
            }
        }
        super.entityData.set(Shulker.DATA_PEEK_ID, (byte)peekAmount);
    }
    
    public float getClientPeekAmount(final float partialTick) {
        return Mth.lerp(partialTick, this.currentPeekAmountO, this.currentPeekAmount);
    }
    
    @Override
    public void recreateFromPacket(final ClientboundAddEntityPacket packet) {
        super.recreateFromPacket(packet);
        super.yBodyRot = 0.0f;
        super.yBodyRotO = 0.0f;
    }
    
    @Override
    public int getMaxHeadXRot() {
        return 180;
    }
    
    @Override
    public int getMaxHeadYRot() {
        return 180;
    }
    
    @Override
    public void push(final Entity entity) {
    }
    
    public Vec3 getRenderPosition(final float partialTick) {
        if (this.clientOldAttachPosition != null && this.clientSideTeleportInterpolation > 0) {
            double d = (this.clientSideTeleportInterpolation - partialTick) / 6.0;
            d *= d;
            d *= this.getScale();
            final BlockPos blockPos = this.blockPosition();
            final double d2 = (blockPos.getX() - this.clientOldAttachPosition.getX()) * d;
            final double d3 = (blockPos.getY() - this.clientOldAttachPosition.getY()) * d;
            final double d4 = (blockPos.getZ() - this.clientOldAttachPosition.getZ()) * d;
            return new Vec3(-d2, -d3, -d4);
        }
        return null;
    }
    
    @Override
    protected float sanitizeScale(final float scale) {
        return Math.min(scale, 3.0f);
    }
    
    private void setVariant(final Optional<DyeColor> variant) {
        super.entityData.set(Shulker.DATA_COLOR_ID, (Byte)variant.map(color -> Byte.valueOf((byte)color.getId())).orElse((T)16));
    }
    
    public Optional<DyeColor> getVariant() {
        return Optional.ofNullable(this.getColor());
    }
    
    public DyeColor getColor() {
        final byte b = super.entityData.get(Shulker.DATA_COLOR_ID);
        return (b != 16 && b <= 15) ? DyeColor.byId(b) : null;
    }
    
    @Override
    public <T> T get(final DataComponentType<? extends T> component) {
        return (component == DataComponents.SHULKER_COLOR) ? Entity.castComponentValue((DataComponentType<T>)component, this.getColor()) : super.get(component);
    }
    
    @Override
    protected void applyImplicitComponents(final DataComponentGetter componentGetter) {
        this.applyImplicitComponentIfPresent(componentGetter, DataComponents.SHULKER_COLOR);
        super.applyImplicitComponents(componentGetter);
    }
    
    @Override
    protected <T> boolean applyImplicitComponent(final DataComponentType<T> component, final T value) {
        if (component == DataComponents.SHULKER_COLOR) {
            this.setVariant(Optional.of((DyeColor)Entity.castComponentValue((DataComponentType<T>)DataComponents.SHULKER_COLOR, value)));
            return true;
        }
        return super.applyImplicitComponent(component, value);
    }
    
    static {
        COVERED_ARMOR_MODIFIER_ID = Identifier.withDefaultNamespace("covered");
        COVERED_ARMOR_MODIFIER = new AttributeModifier(Shulker.COVERED_ARMOR_MODIFIER_ID, 20.0, AttributeModifier.Operation.ADD_VALUE);
        DATA_ATTACH_FACE_ID = SynchedEntityData.defineId(Shulker.class, EntityDataSerializers.DIRECTION);
        DATA_PEEK_ID = SynchedEntityData.defineId(Shulker.class, EntityDataSerializers.BYTE);
        DATA_COLOR_ID = SynchedEntityData.defineId(Shulker.class, EntityDataSerializers.BYTE);
        DEFAULT_ATTACH_FACE = Direction.DOWN;
        FORWARD = Util.make(() -> {
            final Vec3i unitVec3i = Direction.SOUTH.getUnitVec3i();
            return new Vector3f((float)unitVec3i.getX(), (float)unitVec3i.getY(), (float)unitVec3i.getZ());
        });
    }
    
    class ShulkerAttackGoal extends Goal
    {
        private int attackTime;
        
        public ShulkerAttackGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }
        
        @Override
        public boolean canUse() {
            final LivingEntity target = Shulker.this.getTarget();
            return target != null && target.isAlive() && Shulker.this.level().getDifficulty() != Difficulty.PEACEFUL;
        }
        
        @Override
        public void start() {
            this.attackTime = 20;
            Shulker.this.setRawPeekAmount(100);
        }
        
        @Override
        public void stop() {
            Shulker.this.setRawPeekAmount(0);
        }
        
        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }
        
        @Override
        public void tick() {
            if (Shulker.this.level().getDifficulty() != Difficulty.PEACEFUL) {
                --this.attackTime;
                final LivingEntity target = Shulker.this.getTarget();
                if (target != null) {
                    Shulker.this.getLookControl().setLookAt(target, 180.0f, 180.0f);
                    final double d = Shulker.this.distanceToSqr(target);
                    if (d < 400.0) {
                        if (this.attackTime <= 0) {
                            this.attackTime = 20 + Shulker.this.random.nextInt(10) * 20 / 2;
                            Shulker.this.level().addFreshEntity(new ShulkerBullet(Shulker.this.level(), Shulker.this, target, Shulker.this.getAttachFace().getAxis()));
                            Shulker.this.playSound(SoundEvents.SHULKER_SHOOT, 2.0f, (Shulker.this.random.nextFloat() - Shulker.this.random.nextFloat()) * 0.2f + 1.0f);
                        }
                    }
                    else {
                        Shulker.this.setTarget(null);
                    }
                    super.tick();
                }
            }
        }
    }
    
    static class ShulkerBodyRotationControl extends BodyRotationControl
    {
        public ShulkerBodyRotationControl(final Mob mob) {
            super(mob);
        }
        
        @Override
        public void clientTick() {
        }
    }
    
    static class ShulkerDefenseAttackGoal extends NearestAttackableTargetGoal<LivingEntity>
    {
        public ShulkerDefenseAttackGoal(final Shulker shulker) {
            super(shulker, LivingEntity.class, 10, true, false, (entity, level) -> entity instanceof Enemy);
        }
        
        @Override
        public boolean canUse() {
            return super.mob.getTeam() != null && super.canUse();
        }
        
        @Override
        protected AABB getTargetSearchArea(final double targetDistance) {
            final Direction attachFace = ((Shulker)super.mob).getAttachFace();
            if (attachFace.getAxis() == Direction.Axis.X) {
                return super.mob.getBoundingBox().inflate(4.0, targetDistance, targetDistance);
            }
            return (attachFace.getAxis() == Direction.Axis.Z) ? super.mob.getBoundingBox().inflate(targetDistance, targetDistance, 4.0) : super.mob.getBoundingBox().inflate(targetDistance, 4.0, targetDistance);
        }
    }
    
    class ShulkerLookControl extends LookControl
    {
        public ShulkerLookControl(final Mob mob) {
            super(mob);
        }
        
        @Override
        protected void clampHeadRotationToBody() {
        }
        
        @Override
        protected Optional<Float> getYRotD() {
            final Direction opposite = Shulker.this.getAttachFace().getOpposite();
            final Vector3f vector3f = opposite.getRotation().transform(new Vector3f(Shulker.FORWARD));
            final Vec3i unitVec3i = opposite.getUnitVec3i();
            final Vector3f vector3f2 = new Vector3f((float)unitVec3i.getX(), (float)unitVec3i.getY(), (float)unitVec3i.getZ());
            vector3f2.cross(vector3f);
            final double d = super.wantedX - super.mob.getX();
            final double d2 = super.wantedY - super.mob.getEyeY();
            final double d3 = super.wantedZ - super.mob.getZ();
            final Vector3f vector3f3 = new Vector3f((float)d, (float)d2, (float)d3);
            final float f = vector3f2.dot(vector3f3);
            final float f2 = vector3f.dot(vector3f3);
            return (Math.abs(f) <= 1.0E-5f && Math.abs(f2) <= 1.0E-5f) ? Optional.empty() : Optional.of((float)(Mth.atan2(-f, f2) * 180.0 / 3.1415927410125732));
        }
        
        @Override
        protected Optional<Float> getXRotD() {
            return Optional.of(0.0f);
        }
    }
    
    class ShulkerNearestAttackGoal extends NearestAttackableTargetGoal<Player>
    {
        public ShulkerNearestAttackGoal(final Shulker shulker) {
            super(shulker, Player.class, true);
        }
        
        @Override
        public boolean canUse() {
            return Shulker.this.level().getDifficulty() != Difficulty.PEACEFUL && super.canUse();
        }
        
        @Override
        protected AABB getTargetSearchArea(final double targetDistance) {
            final Direction attachFace = ((Shulker)super.mob).getAttachFace();
            if (attachFace.getAxis() == Direction.Axis.X) {
                return super.mob.getBoundingBox().inflate(4.0, targetDistance, targetDistance);
            }
            return (attachFace.getAxis() == Direction.Axis.Z) ? super.mob.getBoundingBox().inflate(targetDistance, targetDistance, 4.0) : super.mob.getBoundingBox().inflate(targetDistance, 4.0, targetDistance);
        }
    }
    
    class ShulkerPeekGoal extends Goal
    {
        private int peekTime;
        
        @Override
        public boolean canUse() {
            return Shulker.this.getTarget() == null && Shulker.this.random.nextInt(Goal.reducedTickDelay(40)) == 0 && Shulker.this.canStayAt(Shulker.this.blockPosition(), Shulker.this.getAttachFace());
        }
        
        @Override
        public boolean canContinueToUse() {
            return Shulker.this.getTarget() == null && this.peekTime > 0;
        }
        
        @Override
        public void start() {
            this.peekTime = this.adjustedTickDelay(20 * (1 + Shulker.this.random.nextInt(3)));
            Shulker.this.setRawPeekAmount(30);
        }
        
        @Override
        public void stop() {
            if (Shulker.this.getTarget() == null) {
                Shulker.this.setRawPeekAmount(0);
            }
        }
        
        @Override
        public void tick() {
            --this.peekTime;
        }
    }
}
