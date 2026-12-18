// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.item;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import com.mojang.logging.LogUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import io.papermc.paper.configuration.GlobalConfiguration;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.CrashReportCategory;
import java.util.function.Function;
import net.minecraft.world.level.block.GameMasterBlock;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.tags.BlockTags;
import java.util.function.Predicate;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.util.Mth;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.block.Fallable;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.DirectionalPlaceContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.level.ClipContext;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.ConcretePowderBlock;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.entity.MoverType;
import org.bukkit.event.entity.EntityRemoveEvent;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.server.level.ServerLevel;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import org.slf4j.Logger;
import net.minecraft.world.entity.Entity;

public class FallingBlockEntity extends Entity
{
    private static final Logger LOGGER;
    private static final BlockState DEFAULT_BLOCK_STATE;
    private static final int DEFAULT_TIME = 0;
    private static final float DEFAULT_FALL_DAMAGE_PER_DISTANCE = 0.0f;
    private static final int DEFAULT_MAX_FALL_DAMAGE = 40;
    private static final boolean DEFAULT_DROP_ITEM = true;
    private static final boolean DEFAULT_CANCEL_DROP = false;
    public BlockState blockState;
    public int time;
    public boolean dropItem;
    public boolean cancelDrop;
    public boolean hurtEntities;
    public int fallDamageMax;
    public float fallDamagePerDistance;
    public CompoundTag blockData;
    public boolean forceTickAfterTeleportToDuplicate;
    public static final EntityDataAccessor<BlockPos> DATA_START_POS;
    public boolean autoExpire;
    
    public FallingBlockEntity(final EntityType<? extends FallingBlockEntity> type, final Level level) {
        super(type, level);
        this.blockState = FallingBlockEntity.DEFAULT_BLOCK_STATE;
        this.time = 0;
        this.dropItem = true;
        this.cancelDrop = false;
        this.fallDamageMax = 40;
        this.fallDamagePerDistance = 0.0f;
        this.autoExpire = true;
    }
    
    public FallingBlockEntity(final Level level, final double x, final double y, final double z, final BlockState state) {
        this(EntityType.FALLING_BLOCK, level);
        this.blockState = state;
        super.blocksBuilding = true;
        this.setPos(x, y, z);
        this.setDeltaMovement(Vec3.ZERO);
        super.xo = x;
        super.yo = y;
        super.zo = z;
        this.setStartPos(this.blockPosition());
    }
    
    public static FallingBlockEntity fall(final Level level, final BlockPos pos, final BlockState state) {
        final FallingBlockEntity fallingBlockEntity = new FallingBlockEntity(level, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, state.hasProperty(BlockStateProperties.WATERLOGGED) ? ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)BlockStateProperties.WATERLOGGED, false) : state);
        if (!CraftEventFactory.callEntityChangeBlockEvent(fallingBlockEntity, pos, state.getFluidState().createLegacyBlock())) {
            return fallingBlockEntity;
        }
        level.setBlock(pos, state.getFluidState().createLegacyBlock(), 3);
        level.addFreshEntity(fallingBlockEntity);
        return fallingBlockEntity;
    }
    
    @Override
    public boolean isAttackable() {
        return false;
    }
    
    @Override
    public final boolean hurtServer(final ServerLevel level, final DamageSource damageSource, final float amount) {
        if (!this.isInvulnerableToBase(damageSource)) {
            this.markHurt();
        }
        return false;
    }
    
    public void setStartPos(final BlockPos startPos) {
        super.entityData.set(FallingBlockEntity.DATA_START_POS, startPos);
    }
    
    public BlockPos getStartPos() {
        return super.entityData.get(FallingBlockEntity.DATA_START_POS);
    }
    
    @Override
    protected MovementEmission getMovementEmission() {
        return MovementEmission.NONE;
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        builder.define(FallingBlockEntity.DATA_START_POS, BlockPos.ZERO);
    }
    
    @Override
    public boolean isPickable() {
        return !this.isRemoved();
    }
    
    @Override
    protected double getDefaultGravity() {
        return 0.04;
    }
    
    @Override
    public void tick() {
        if (this.blockState.isAir()) {
            this.discard(EntityRemoveEvent.Cause.DESPAWN);
        }
        else {
            final Block block = this.blockState.getBlock();
            ++this.time;
            this.applyGravity();
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.applyEffectsFromBlocks();
            if (this.level().paperConfig().fixes.fallingBlockHeightNerf.test(v -> this.getY() > v)) {
                if (this.dropItem) {
                    final Level level = this.level();
                    if (level instanceof final ServerLevel serverLevel) {
                        if (serverLevel.getGameRules().get(GameRules.ENTITY_DROPS)) {
                            this.spawnAtLocation(serverLevel, block);
                        }
                    }
                }
                this.discard(EntityRemoveEvent.Cause.OUT_OF_WORLD);
                return;
            }
            if (!UniverseConfig.enableParallelWorldTicking) {
                this.handlePortal();
            }
            final Level level2 = this.level();
            if (level2 instanceof final ServerLevel serverLevel) {
                if (this.isAlive() || this.forceTickAfterTeleportToDuplicate) {
                    BlockPos blockPos = this.blockPosition();
                    final boolean flag = this.blockState.getBlock() instanceof ConcretePowderBlock;
                    boolean flag2 = flag && this.level().getFluidState(blockPos).is(FluidTags.WATER);
                    final double d = this.getDeltaMovement().lengthSqr();
                    if (flag && d > 1.0) {
                        final BlockHitResult blockHitResult = this.level().clip(new ClipContext(new Vec3(super.xo, super.yo, super.zo), this.position(), ClipContext.Block.COLLIDER, ClipContext.Fluid.SOURCE_ONLY, this));
                        if (blockHitResult.getType() != HitResult.Type.MISS && this.level().getFluidState(blockHitResult.getBlockPos()).is(FluidTags.WATER)) {
                            blockPos = blockHitResult.getBlockPos();
                            flag2 = true;
                        }
                    }
                    if (!this.onGround() && !flag2) {
                        if ((this.time > 100 && this.autoExpire && (blockPos.getY() <= this.level().getMinY() || blockPos.getY() > this.level().getMaxY())) || (this.time > 600 && this.autoExpire)) {
                            if (this.dropItem && serverLevel.getGameRules().get(GameRules.ENTITY_DROPS)) {
                                this.spawnAtLocation(serverLevel, block);
                            }
                            this.discard(EntityRemoveEvent.Cause.DROP);
                        }
                    }
                    else {
                        final BlockState blockState = this.level().getBlockState(blockPos);
                        this.setDeltaMovement(this.getDeltaMovement().multiply(0.7, -0.5, 0.7));
                        if (!blockState.is(Blocks.MOVING_PISTON)) {
                            if (!this.cancelDrop) {
                                final boolean canBeReplaced = blockState.canBeReplaced(new DirectionalPlaceContext(this.level(), blockPos, Direction.DOWN, ItemStack.EMPTY, Direction.UP));
                                final boolean flag3 = FallingBlock.isFree(this.level().getBlockState(blockPos.below())) && (!flag || !flag2);
                                final boolean flag4 = this.blockState.canSurvive(this.level(), blockPos) && !flag3;
                                if (canBeReplaced && flag4) {
                                    if (this.blockState.hasProperty(BlockStateProperties.WATERLOGGED) && this.level().getFluidState(blockPos).getType() == Fluids.WATER) {
                                        this.blockState = ((StateHolder<O, BlockState>)this.blockState).setValue((Property<Comparable>)BlockStateProperties.WATERLOGGED, true);
                                    }
                                    if (!CraftEventFactory.callEntityChangeBlockEvent(this, blockPos, this.blockState)) {
                                        this.discard(EntityRemoveEvent.Cause.DESPAWN);
                                        return;
                                    }
                                    if (this.level().setBlock(blockPos, this.blockState, 3)) {
                                        serverLevel.getChunkSource().chunkMap.sendToTrackingPlayers(this, new ClientboundBlockUpdatePacket(blockPos, this.level().getBlockState(blockPos)));
                                        this.discard(EntityRemoveEvent.Cause.DESPAWN);
                                        if (block instanceof final Fallable fallable) {
                                            fallable.onLand(this.level(), blockPos, this.blockState, blockState, this);
                                        }
                                        if (this.blockData != null && this.blockState.hasBlockEntity()) {
                                            final BlockEntity blockEntity = this.level().getBlockEntity(blockPos);
                                            if (blockEntity != null) {
                                                try (final ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(blockEntity.problemPath(), FallingBlockEntity.LOGGER)) {
                                                    final RegistryAccess registryAccess = this.level().registryAccess();
                                                    final TagValueOutput tagValueOutput = TagValueOutput.createWithContext(scopedCollector, registryAccess);
                                                    blockEntity.saveWithoutMetadata(tagValueOutput);
                                                    final CompoundTag compoundTag = tagValueOutput.buildResult();
                                                    this.blockData.forEach((string, tag) -> compoundTag.put(string, tag.copy()));
                                                    blockEntity.loadWithComponents(TagValueInput.create(scopedCollector, registryAccess, compoundTag));
                                                }
                                                catch (final Exception var19) {
                                                    FallingBlockEntity.LOGGER.error("Failed to load block entity from falling block", var19);
                                                }
                                                blockEntity.setChanged();
                                            }
                                        }
                                    }
                                    else if (this.dropItem && serverLevel.getGameRules().get(GameRules.ENTITY_DROPS)) {
                                        this.discard(EntityRemoveEvent.Cause.DROP);
                                        this.callOnBrokenAfterFall(block, blockPos);
                                        this.spawnAtLocation(serverLevel, block);
                                    }
                                }
                                else {
                                    this.discard(EntityRemoveEvent.Cause.DROP);
                                    if (this.dropItem && serverLevel.getGameRules().get(GameRules.ENTITY_DROPS)) {
                                        this.callOnBrokenAfterFall(block, blockPos);
                                        this.spawnAtLocation(serverLevel, block);
                                    }
                                }
                            }
                            else {
                                this.discard(EntityRemoveEvent.Cause.DESPAWN);
                                this.callOnBrokenAfterFall(block, blockPos);
                            }
                        }
                    }
                }
            }
            this.setDeltaMovement(this.getDeltaMovement().scale(0.98));
        }
    }
    
    public void callOnBrokenAfterFall(final Block block, final BlockPos pos) {
        if (block instanceof final Fallable fallable) {
            fallable.onBrokenAfterFall(this.level(), pos, this);
        }
    }
    
    @Override
    public boolean causeFallDamage(final double fallDistance, final float damageMultiplier, final DamageSource damageSource) {
        if (!this.hurtEntities) {
            return false;
        }
        final int ceil = Mth.ceil(fallDistance - 1.0);
        if (ceil < 0) {
            return false;
        }
        final Predicate<Entity> predicate = EntitySelector.NO_CREATIVE_OR_SPECTATOR.and(EntitySelector.LIVING_ENTITY_STILL_ALIVE);
        final Block block = this.blockState.getBlock();
        DamageSource damageSource3;
        if (block instanceof final Fallable fallable) {
            damageSource3 = fallable.getFallDamageSource(this);
        }
        else {
            damageSource3 = this.damageSources().fallingBlock(this);
        }
        final DamageSource damageSource2 = damageSource3;
        final float f = (float)Math.min(Mth.floor(ceil * this.fallDamagePerDistance), this.fallDamageMax);
        this.level().getEntities(this, this.getBoundingBox(), predicate).forEach(entity -> entity.hurt(damageSource1, f));
        final boolean isAnvil = this.blockState.is(BlockTags.ANVIL);
        if (isAnvil && f > 0.0f && super.random.nextFloat() < 0.05f + ceil * 0.05f) {
            final BlockState blockState = AnvilBlock.damage(this.blockState);
            if (blockState == null) {
                this.cancelDrop = true;
            }
            else {
                this.blockState = blockState;
            }
        }
        return false;
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        output.store("BlockState", BlockState.CODEC, this.blockState);
        output.putInt("Time", this.time);
        output.putBoolean("DropItem", this.dropItem);
        output.putBoolean("HurtEntities", this.hurtEntities);
        output.putFloat("FallHurtAmount", this.fallDamagePerDistance);
        output.putInt("FallHurtMax", this.fallDamageMax);
        if (this.blockData != null) {
            output.store("TileEntityData", CompoundTag.CODEC, this.blockData);
        }
        output.putBoolean("CancelDrop", this.cancelDrop);
        if (!this.autoExpire) {
            output.putBoolean("Paper.AutoExpire", false);
        }
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        this.blockState = input.read("BlockState", BlockState.CODEC).orElse(FallingBlockEntity.DEFAULT_BLOCK_STATE);
        this.time = input.getIntOr("Time", 0);
        final boolean isAnvil = this.blockState.is(BlockTags.ANVIL);
        this.hurtEntities = input.getBooleanOr("HurtEntities", isAnvil);
        this.fallDamagePerDistance = input.getFloatOr("FallHurtAmount", 0.0f);
        this.fallDamageMax = input.getIntOr("FallHurtMax", 40);
        this.dropItem = input.getBooleanOr("DropItem", true);
        this.blockData = input.read("TileEntityData", CompoundTag.CODEC).map(blockData -> (this.level().paperConfig().entities.spawning.filterBadTileEntityNbtFromFallingBlocks && this.blockState.getBlock() instanceof GameMasterBlock) ? null : blockData).map((Function<? super Object, ? extends CompoundTag>)CompoundTag::copy).orElse(null);
        this.cancelDrop = input.getBooleanOr("CancelDrop", false);
        this.autoExpire = input.getBooleanOr("Paper.AutoExpire", true);
    }
    
    public void setHurtsEntities(final float fallDamagePerDistance, final int fallDamageMax) {
        this.hurtEntities = true;
        this.fallDamagePerDistance = fallDamagePerDistance;
        this.fallDamageMax = fallDamageMax;
    }
    
    public void disableDrop() {
        this.cancelDrop = true;
    }
    
    @Override
    public boolean displayFireAnimation() {
        return false;
    }
    
    @Override
    public void fillCrashReportCategory(final CrashReportCategory category) {
        super.fillCrashReportCategory(category);
        category.setDetail("Immitating BlockState", this.blockState.toString());
    }
    
    public BlockState getBlockState() {
        return this.blockState;
    }
    
    @Override
    protected Component getTypeName() {
        return Component.translatable("entity.minecraft.falling_block_type", this.blockState.getBlock().getName());
    }
    
    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket(final ServerEntity entity) {
        return new ClientboundAddEntityPacket(this, entity, Block.getId(this.getBlockState()));
    }
    
    @Override
    public void recreateFromPacket(final ClientboundAddEntityPacket packet) {
        super.recreateFromPacket(packet);
        this.blockState = Block.stateById(packet.getData());
        super.blocksBuilding = true;
        final double x = packet.getX();
        final double y = packet.getY();
        final double z = packet.getZ();
        this.setPos(x, y, z);
        this.setStartPos(this.blockPosition());
    }
    
    @Override
    public Entity teleport(final TeleportTransition teleportTransition) {
        final ResourceKey<Level> resourceKey = teleportTransition.newLevel().dimension();
        final ResourceKey<Level> resourceKey2 = this.level().dimension();
        final boolean flag = (resourceKey2 == Level.END || resourceKey == Level.END) && resourceKey2 != resourceKey;
        final Entity entity = super.teleport(teleportTransition);
        this.forceTickAfterTeleportToDuplicate = (entity != null && flag && GlobalConfiguration.get().unsupportedSettings.allowUnsafeEndPortalTeleportation);
        return entity;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        DEFAULT_BLOCK_STATE = Blocks.SAND.defaultBlockState();
        DATA_START_POS = SynchedEntityData.defineId(FallingBlockEntity.class, EntityDataSerializers.BLOCK_POS);
    }
}
