// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.state;

import net.minecraft.world.flag.FeatureFlag;
import java.util.Objects;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.DependantName;
import java.util.function.ToIntFunction;
import com.mojang.serialization.Codec;
import com.universeprojects.util.pos.PositionUtil;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.Locale;
import net.minecraft.util.Util;
import java.util.Arrays;
import net.minecraft.world.level.block.SupportType;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.EntityBlock;
import java.util.stream.Stream;
import net.minecraft.core.HolderSet;
import java.util.function.Predicate;
import net.minecraft.tags.TagKey;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.entity.EntityType;
import net.minecraft.core.Holder;
import net.minecraft.world.phys.AABB;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import it.unimi.dsi.fastutil.HashCommon;
import net.minecraft.world.level.block.state.properties.Property;
import it.unimi.dsi.fastutil.objects.Reference2ObjectArrayMap;
import net.minecraft.world.level.pathfinder.PathType;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.PushReaction;
import ca.spottedleaf.moonrise.patches.collisions.block.CollisionBlockState;
import ca.spottedleaf.moonrise.patches.starlight.blockstate.StarlightAbstractBlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.util.Mth;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import java.util.Collections;
import java.util.List;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import java.util.function.BiConsumer;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.server.level.ServerLevel;
import org.spigotmc.AsyncCatcher;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.level.Level;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import java.util.function.Function;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.block.Block;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.resources.ResourceKey;
import java.util.Optional;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.core.Direction;
import net.minecraft.world.flag.FeatureElement;

public abstract class BlockBehaviour implements FeatureElement
{
    protected static final Direction[] UPDATE_SHAPE_ORDER;
    public final boolean hasCollision;
    protected final float explosionResistance;
    protected final boolean isRandomlyTicking;
    protected final SoundType soundType;
    protected final float friction;
    protected final float speedFactor;
    protected final float jumpFactor;
    protected final boolean dynamicShape;
    protected final FeatureFlagSet requiredFeatures;
    protected final Properties properties;
    protected final Optional<ResourceKey<LootTable>> drops;
    protected final String descriptionId;
    
    public BlockBehaviour(final Properties properties) {
        this.hasCollision = properties.hasCollision;
        this.drops = properties.effectiveDrops();
        this.descriptionId = properties.effectiveDescriptionId();
        this.explosionResistance = properties.explosionResistance;
        this.isRandomlyTicking = properties.isRandomlyTicking;
        this.soundType = properties.soundType;
        this.friction = properties.friction;
        this.speedFactor = properties.speedFactor;
        this.jumpFactor = properties.jumpFactor;
        this.dynamicShape = properties.dynamicShape;
        this.requiredFeatures = properties.requiredFeatures;
        this.properties = properties;
    }
    
    public Properties properties() {
        return this.properties;
    }
    
    protected abstract MapCodec<? extends Block> codec();
    
    protected static <B extends Block> RecordCodecBuilder<B, Properties> propertiesCodec() {
        return Properties.CODEC.fieldOf("properties").forGetter(BlockBehaviour::properties);
    }
    
    public static <B extends Block> MapCodec<B> simpleCodec(final Function<Properties, B> factory) {
        return RecordCodecBuilder.mapCodec(instance -> instance.group(propertiesCodec()).apply(instance, factory));
    }
    
    protected void updateIndirectNeighbourShapes(final BlockState state, final LevelAccessor level, final BlockPos pos, @Block.UpdateFlags final int flags, final int recursionLeft) {
    }
    
    protected boolean isPathfindable(final BlockState state, final PathComputationType pathComputationType) {
        switch (pathComputationType) {
            case LAND: {
                return !state.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
            }
            case WATER: {
                return state.getFluidState().is(FluidTags.WATER);
            }
            case AIR: {
                return !state.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
            }
            default: {
                return false;
            }
        }
    }
    
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        return state;
    }
    
    protected boolean skipRendering(final BlockState state, final BlockState adjacentState, final Direction direction) {
        return false;
    }
    
    protected void neighborChanged(final BlockState state, final Level level, final BlockPos pos, final Block neighborBlock, final Orientation orientation, final boolean movedByPiston) {
    }
    
    protected void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston) {
        AsyncCatcher.catchOp("block onPlace");
    }
    
    protected void affectNeighborsAfterRemoval(final BlockState state, final ServerLevel level, final BlockPos pos, final boolean movedByPiston) {
    }
    
    protected void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston, final UseOnContext context) {
        this.onPlace(state, level, pos, oldState, movedByPiston);
    }
    
    protected void onExplosionHit(final BlockState state, final ServerLevel level, final BlockPos pos, final Explosion explosion, final BiConsumer<ItemStack, BlockPos> dropConsumer) {
        if (!state.isAir() && explosion.getBlockInteraction() != Explosion.BlockInteraction.TRIGGER_BLOCK && state.isDestroyable()) {
            final Block block = state.getBlock();
            final boolean flag = explosion.getIndirectSourceEntity() instanceof Player;
            if (block.dropFromExplosion(explosion)) {
                final BlockEntity blockEntity = state.hasBlockEntity() ? level.getBlockEntity(pos) : null;
                final LootParams.Builder builder = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos)).withParameter(LootContextParams.TOOL, ItemStack.EMPTY).withOptionalParameter(LootContextParams.BLOCK_ENTITY, blockEntity).withOptionalParameter(LootContextParams.THIS_ENTITY, explosion.getDirectSourceEntity());
                if (explosion instanceof final ServerExplosion serverExplosion) {
                    if (serverExplosion.yield < 1.0f) {
                        builder.withParameter(LootContextParams.EXPLOSION_RADIUS, 1.0f / serverExplosion.yield);
                    }
                }
                state.spawnAfterBreak(level, pos, ItemStack.EMPTY, flag);
                state.getDrops(builder).forEach(stack -> dropConsumer.accept(stack, pos));
            }
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
            block.wasExploded(level, pos, explosion);
        }
    }
    
    protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
        return InteractionResult.PASS;
    }
    
    protected InteractionResult useItemOn(final ItemStack stack, final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final BlockHitResult hitResult) {
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }
    
    protected boolean triggerEvent(final BlockState state, final Level level, final BlockPos pos, final int id, final int param) {
        return false;
    }
    
    protected RenderShape getRenderShape(final BlockState state) {
        return RenderShape.MODEL;
    }
    
    protected boolean useShapeForLightOcclusion(final BlockState state) {
        return false;
    }
    
    protected boolean isSignalSource(final BlockState state) {
        return false;
    }
    
    protected FluidState getFluidState(final BlockState state) {
        return Fluids.EMPTY.defaultFluidState();
    }
    
    protected boolean hasAnalogOutputSignal(final BlockState state) {
        return false;
    }
    
    protected float getMaxHorizontalOffset() {
        return 0.25f;
    }
    
    protected float getMaxVerticalOffset() {
        return 0.2f;
    }
    
    @Override
    public FeatureFlagSet requiredFeatures() {
        return this.requiredFeatures;
    }
    
    protected boolean shouldChangedStateKeepBlockEntity(final BlockState state) {
        return false;
    }
    
    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        return state;
    }
    
    protected BlockState mirror(final BlockState state, final Mirror mirror) {
        return state;
    }
    
    protected boolean canBeReplaced(final BlockState state, final BlockPlaceContext useContext) {
        return state.canBeReplaced() && (useContext.getItemInHand().isEmpty() || !useContext.getItemInHand().is(this.asItem())) && (state.isDestroyable() || (useContext.getPlayer() != null && useContext.getPlayer().getAbilities().instabuild));
    }
    
    protected boolean canBeReplaced(final BlockState state, final Fluid fluid) {
        return state.canBeReplaced() || !state.isSolid();
    }
    
    protected List<ItemStack> getDrops(final BlockState state, final LootParams.Builder params) {
        if (this.drops.isEmpty()) {
            return Collections.emptyList();
        }
        final LootParams lootParams = params.withParameter(LootContextParams.BLOCK_STATE, state).create(LootContextParamSets.BLOCK);
        final ServerLevel level = lootParams.getLevel();
        final LootTable lootTable = level.getServer().reloadableRegistries().getLootTable(this.drops.get());
        return lootTable.getRandomItems(lootParams);
    }
    
    protected long getSeed(final BlockState state, final BlockPos pos) {
        return Mth.getSeed(pos);
    }
    
    protected VoxelShape getOcclusionShape(final BlockState state) {
        return state.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
    }
    
    protected VoxelShape getBlockSupportShape(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return this.getCollisionShape(state, level, pos, CollisionContext.empty());
    }
    
    protected VoxelShape getInteractionShape(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return Shapes.empty();
    }
    
    protected int getLightBlock(final BlockState state) {
        if (state.isSolidRender()) {
            return 15;
        }
        return state.propagatesSkylightDown() ? 0 : 1;
    }
    
    public MenuProvider getMenuProvider(final BlockState state, final Level level, final BlockPos pos) {
        return null;
    }
    
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        return true;
    }
    
    protected float getShadeBrightness(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return state.isCollisionShapeFullBlock(level, pos) ? 0.2f : 1.0f;
    }
    
    protected int getAnalogOutputSignal(final BlockState state, final Level level, final BlockPos pos, final Direction direction) {
        return 0;
    }
    
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return Shapes.block();
    }
    
    public VoxelShape getCollisionShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return this.hasCollision ? state.getShape(level, pos) : Shapes.empty();
    }
    
    protected VoxelShape getEntityInsideCollisionShape(final BlockState state, final BlockGetter level, final BlockPos pos, final Entity entity) {
        return Shapes.block();
    }
    
    protected boolean isCollisionShapeFullBlock(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return Block.isShapeFullBlock(state.getCollisionShape(level, pos));
    }
    
    protected VoxelShape getVisualShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return this.getCollisionShape(state, level, pos, context);
    }
    
    protected void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
    }
    
    protected void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
    }
    
    protected float getDestroyProgress(final BlockState state, final Player player, final BlockGetter level, final BlockPos pos) {
        final float destroySpeed = state.getDestroySpeed(level, pos);
        if (destroySpeed == -1.0f) {
            return 0.0f;
        }
        final int i = player.hasCorrectToolForDrops(state) ? 30 : 100;
        return player.getDestroySpeed(state) / destroySpeed / i;
    }
    
    protected void spawnAfterBreak(final BlockState state, final ServerLevel level, final BlockPos pos, final ItemStack stack, final boolean dropExperience) {
    }
    
    protected void attack(final BlockState state, final Level level, final BlockPos pos, final Player player) {
    }
    
    protected int getSignal(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction direction) {
        return 0;
    }
    
    protected void entityInside(final BlockState state, final Level level, final BlockPos pos, final Entity entity, final InsideBlockEffectApplier effectApplier, final boolean pastEdges) {
    }
    
    protected int getDirectSignal(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction direction) {
        return 0;
    }
    
    public final Optional<ResourceKey<LootTable>> getLootTable() {
        return this.drops;
    }
    
    public final String getDescriptionId() {
        return this.descriptionId;
    }
    
    protected void onProjectileHit(final Level level, final BlockState state, final BlockHitResult hit, final Projectile projectile) {
    }
    
    protected boolean propagatesSkylightDown(final BlockState state) {
        return !Block.isShapeFullBlock(state.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO)) && state.getFluidState().isEmpty();
    }
    
    protected boolean isRandomlyTicking(final BlockState state) {
        return this.isRandomlyTicking;
    }
    
    protected SoundType getSoundType(final BlockState state) {
        return this.soundType;
    }
    
    protected ItemStack getCloneItemStack(final LevelReader level, final BlockPos pos, final BlockState state, final boolean includeData) {
        return new ItemStack(this.asItem());
    }
    
    public abstract Item asItem();
    
    protected abstract Block asBlock();
    
    public MapColor defaultMapColor() {
        return this.properties.mapColor.apply(this.asBlock().defaultBlockState());
    }
    
    public float defaultDestroyTime() {
        return this.properties.destroyTime;
    }
    
    static {
        UPDATE_SHAPE_ORDER = new Direction[] { Direction.WEST, Direction.EAST, Direction.NORTH, Direction.SOUTH, Direction.DOWN, Direction.UP };
    }
    
    public abstract static class BlockStateBase extends StateHolder<Block, BlockState> implements StarlightAbstractBlockState, CollisionBlockState
    {
        private static final Direction[] DIRECTIONS;
        private static final VoxelShape[] EMPTY_OCCLUSION_SHAPES;
        private static final VoxelShape[] FULL_BLOCK_OCCLUSION_SHAPES;
        private final int lightEmission;
        private final boolean useShapeForLightOcclusion;
        private final boolean isAir;
        private final boolean ignitedByLava;
        @Deprecated
        private final boolean liquid;
        @Deprecated
        private boolean legacySolid;
        private final PushReaction pushReaction;
        private final MapColor mapColor;
        public final float destroySpeed;
        private final boolean requiresCorrectToolForDrops;
        private final boolean canOcclude;
        private final StatePredicate isRedstoneConductor;
        private final StatePredicate isSuffocating;
        private final StatePredicate isViewBlocking;
        private final StatePredicate hasPostProcess;
        private final StatePredicate emissiveRendering;
        private final OffsetFunction offsetFunction;
        private final boolean spawnTerrainParticles;
        private final NoteBlockInstrument instrument;
        private final boolean replaceable;
        private Cache cache;
        private FluidState fluidState;
        private boolean isRandomlyTicking;
        private boolean solidRender;
        private VoxelShape occlusionShape;
        private VoxelShape[] occlusionShapesByFace;
        private boolean propagatesSkylightDown;
        private int lightBlock;
        private boolean isConditionallyFullOpaque;
        private static final int RANDOM_OFFSET = 704237939;
        private static final Direction[] DIRECTIONS_CACHED;
        private static final AtomicInteger ID_GENERATOR;
        private final int id1;
        private final int id2;
        private boolean occludesFullBlock;
        private boolean emptyCollisionShape;
        private boolean emptyConstantCollisionShape;
        private VoxelShape constantCollisionShape;
        public PathType pathType;
        public boolean canHoldFluid;
        public int tagFlag;
        protected boolean shapeExceedsCube;
        
        @Override
        public final boolean starlight$isConditionallyFullOpaque() {
            return this.isConditionallyFullOpaque;
        }
        
        private static void initCaches(final VoxelShape shape, final boolean neighbours) {
            shape.moonrise$isFullBlock();
            shape.moonrise$occludesFullBlock();
            shape.toAabbs();
            if (!shape.isEmpty()) {
                shape.bounds();
            }
            if (neighbours) {
                for (final Direction direction : BlockStateBase.DIRECTIONS_CACHED) {
                    initCaches(shape.moonrise$getFaceShapeClamped(direction), false);
                    initCaches(shape.getFaceShape(direction), false);
                }
            }
        }
        
        @Override
        public final boolean moonrise$hasCache() {
            return this.cache != null;
        }
        
        @Override
        public final boolean moonrise$occludesFullBlock() {
            return this.occludesFullBlock;
        }
        
        @Override
        public final boolean moonrise$emptyCollisionShape() {
            return this.emptyCollisionShape;
        }
        
        @Override
        public final boolean moonrise$emptyContextCollisionShape() {
            return this.emptyConstantCollisionShape;
        }
        
        @Override
        public final int moonrise$uniqueId1() {
            return this.id1;
        }
        
        @Override
        public final int moonrise$uniqueId2() {
            return this.id2;
        }
        
        @Override
        public final VoxelShape moonrise$getConstantContextCollisionShape() {
            return this.constantCollisionShape;
        }
        
        protected BlockStateBase(final Block owner, final Reference2ObjectArrayMap<Property<?>, Comparable<?>> values, final MapCodec<BlockState> propertiesCodec) {
            super(owner, values, propertiesCodec);
            this.fluidState = Fluids.EMPTY.defaultFluidState();
            this.id1 = HashCommon.murmurHash3(HashCommon.murmurHash3(BlockStateBase.ID_GENERATOR.getAndIncrement() + 704237939) + 704237939);
            this.id2 = HashCommon.murmurHash3(HashCommon.murmurHash3(BlockStateBase.ID_GENERATOR.getAndIncrement() + 704237939) + 704237939);
            this.shapeExceedsCube = true;
            final Properties properties = owner.properties;
            this.lightEmission = properties.lightEmission.applyAsInt(this.asState());
            this.useShapeForLightOcclusion = owner.useShapeForLightOcclusion(this.asState());
            this.isAir = properties.isAir;
            this.ignitedByLava = properties.ignitedByLava;
            this.liquid = properties.liquid;
            this.pushReaction = properties.pushReaction;
            this.mapColor = properties.mapColor.apply(this.asState());
            this.destroySpeed = properties.destroyTime;
            this.requiresCorrectToolForDrops = properties.requiresCorrectToolForDrops;
            this.canOcclude = properties.canOcclude;
            this.isRedstoneConductor = properties.isRedstoneConductor;
            this.isSuffocating = properties.isSuffocating;
            this.isViewBlocking = properties.isViewBlocking;
            this.hasPostProcess = properties.hasPostProcess;
            this.emissiveRendering = properties.emissiveRendering;
            this.offsetFunction = properties.offsetFunction;
            this.spawnTerrainParticles = properties.spawnTerrainParticles;
            this.instrument = properties.instrument;
            this.replaceable = properties.replaceable;
        }
        
        public CraftBlockData createCraftBlockData() {
            final BlockState state = this.asState();
            return state.cachedCraftBlockData.apply(state);
        }
        
        private boolean calculateSolid() {
            if (((Block)super.owner).properties.forceSolidOn) {
                return true;
            }
            if (((Block)super.owner).properties.forceSolidOff) {
                return false;
            }
            if (this.cache == null) {
                return false;
            }
            final VoxelShape voxelShape = this.cache.collisionShape;
            if (voxelShape.isEmpty()) {
                return false;
            }
            final AABB aabb = voxelShape.bounds();
            return aabb.getSize() >= 0.7291666666666666 || aabb.getYsize() >= 1.0;
        }
        
        public void initCache() {
            this.fluidState = ((Block)super.owner).getFluidState(this.asState());
            this.isRandomlyTicking = ((Block)super.owner).isRandomlyTicking(this.asState());
            if (!this.getBlock().hasDynamicShape()) {
                this.cache = new Cache(this.asState());
            }
            this.shapeExceedsCube = (this.cache == null || this.cache.largeCollisionShape);
            this.legacySolid = this.calculateSolid();
            this.occlusionShape = (this.canOcclude ? ((Block)super.owner).getOcclusionShape(this.asState()) : Shapes.empty());
            this.solidRender = Block.isShapeFullBlock(this.occlusionShape);
            if (this.occlusionShape.isEmpty()) {
                this.occlusionShapesByFace = BlockStateBase.EMPTY_OCCLUSION_SHAPES;
            }
            else if (this.solidRender) {
                this.occlusionShapesByFace = BlockStateBase.FULL_BLOCK_OCCLUSION_SHAPES;
            }
            else {
                this.occlusionShapesByFace = new VoxelShape[BlockStateBase.DIRECTIONS.length];
                for (final Direction direction : BlockStateBase.DIRECTIONS) {
                    this.occlusionShapesByFace[direction.ordinal()] = this.occlusionShape.getFaceShape(direction);
                }
            }
            this.propagatesSkylightDown = ((Block)super.owner).propagatesSkylightDown(this.asState());
            this.lightBlock = ((Block)super.owner).getLightBlock(this.asState());
            this.isConditionallyFullOpaque = (this.canOcclude & this.useShapeForLightOcclusion);
            if (this.cache != null) {
                final VoxelShape collisionShape = this.cache.collisionShape;
                if (this.isAir()) {
                    this.constantCollisionShape = Shapes.empty();
                }
                else {
                    this.constantCollisionShape = null;
                }
                this.occludesFullBlock = collisionShape.moonrise$occludesFullBlock();
                this.emptyCollisionShape = collisionShape.isEmpty();
                this.emptyConstantCollisionShape = (this.constantCollisionShape != null && this.constantCollisionShape.isEmpty());
                initCaches(collisionShape, true);
                if (this.constantCollisionShape != null) {
                    initCaches(this.constantCollisionShape, true);
                }
            }
            else {
                this.occludesFullBlock = false;
                this.emptyCollisionShape = false;
                this.emptyConstantCollisionShape = false;
                this.constantCollisionShape = null;
            }
            if (this.occlusionShape != null) {
                initCaches(this.occlusionShape, true);
            }
            if (this.occlusionShapesByFace != null) {
                for (final VoxelShape shape : this.occlusionShapesByFace) {
                    initCaches(shape, true);
                }
            }
        }
        
        public Block getBlock() {
            return (Block)super.owner;
        }
        
        public Holder<Block> getBlockHolder() {
            return ((Block)super.owner).builtInRegistryHolder();
        }
        
        @Deprecated
        public boolean blocksMotion() {
            final Block block = this.getBlock();
            return block != Blocks.COBWEB && block != Blocks.BAMBOO_SAPLING && this.isSolid();
        }
        
        @Deprecated
        public boolean isSolid() {
            return this.legacySolid;
        }
        
        public final boolean isDestroyable() {
            return this.getBlock().isDestroyable();
        }
        
        public boolean isValidSpawn(final BlockGetter level, final BlockPos pos, final EntityType<?> entityType) {
            return this.getBlock().properties.isValidSpawn.test(this.asState(), level, pos, entityType);
        }
        
        public boolean propagatesSkylightDown() {
            return this.propagatesSkylightDown;
        }
        
        public int getLightBlock() {
            return this.lightBlock;
        }
        
        public VoxelShape getFaceOcclusionShape(final Direction face) {
            return this.occlusionShapesByFace[face.ordinal()];
        }
        
        public VoxelShape getOcclusionShape() {
            return this.occlusionShape;
        }
        
        public final boolean hasLargeCollisionShape() {
            return this.shapeExceedsCube;
        }
        
        public final boolean useShapeForLightOcclusion() {
            return this.useShapeForLightOcclusion;
        }
        
        public final int getLightEmission() {
            return this.lightEmission;
        }
        
        public final boolean isAir() {
            return this.isAir;
        }
        
        public boolean ignitedByLava() {
            return this.ignitedByLava;
        }
        
        @Deprecated
        public boolean liquid() {
            return this.liquid;
        }
        
        public MapColor getMapColor(final BlockGetter level, final BlockPos pos) {
            return this.mapColor;
        }
        
        public BlockState rotate(final Rotation rotation) {
            return this.getBlock().rotate(this.asState(), rotation);
        }
        
        public BlockState mirror(final Mirror mirror) {
            return this.getBlock().mirror(this.asState(), mirror);
        }
        
        public RenderShape getRenderShape() {
            return this.getBlock().getRenderShape(this.asState());
        }
        
        public boolean emissiveRendering(final BlockGetter level, final BlockPos pos) {
            return this.emissiveRendering.test(this.asState(), level, pos);
        }
        
        public float getShadeBrightness(final BlockGetter level, final BlockPos pos) {
            return this.getBlock().getShadeBrightness(this.asState(), level, pos);
        }
        
        public boolean isRedstoneConductor(final BlockGetter level, final BlockPos pos) {
            return this.isRedstoneConductor.test(this.asState(), level, pos);
        }
        
        public boolean isSignalSource() {
            return this.getBlock().isSignalSource(this.asState());
        }
        
        public int getSignal(final BlockGetter level, final BlockPos pos, final Direction direction) {
            return this.getBlock().getSignal(this.asState(), level, pos, direction);
        }
        
        public boolean hasAnalogOutputSignal() {
            return this.getBlock().hasAnalogOutputSignal(this.asState());
        }
        
        public int getAnalogOutputSignal(final Level level, final BlockPos pos, final Direction direction) {
            return this.getBlock().getAnalogOutputSignal(this.asState(), level, pos, direction);
        }
        
        public float getDestroySpeed(final BlockGetter level, final BlockPos pos) {
            return this.destroySpeed;
        }
        
        public float getDestroyProgress(final Player player, final BlockGetter level, final BlockPos pos) {
            return this.getBlock().getDestroyProgress(this.asState(), player, level, pos);
        }
        
        public int getDirectSignal(final BlockGetter level, final BlockPos pos, final Direction direction) {
            return this.getBlock().getDirectSignal(this.asState(), level, pos, direction);
        }
        
        public PushReaction getPistonPushReaction() {
            return this.isDestroyable() ? this.pushReaction : PushReaction.BLOCK;
        }
        
        public boolean isSolidRender() {
            return this.solidRender;
        }
        
        public final boolean canOcclude() {
            return this.canOcclude;
        }
        
        public boolean skipRendering(final BlockState state, final Direction face) {
            return this.getBlock().skipRendering(this.asState(), state, face);
        }
        
        public VoxelShape getShape(final BlockGetter level, final BlockPos pos) {
            return this.getShape(level, pos, CollisionContext.empty());
        }
        
        public VoxelShape getShape(final BlockGetter level, final BlockPos pos, final CollisionContext context) {
            return this.getBlock().getShape(this.asState(), level, pos, context);
        }
        
        public VoxelShape getCollisionShape(final BlockGetter level, final BlockPos pos) {
            return (this.cache != null) ? this.cache.collisionShape : this.getCollisionShape(level, pos, CollisionContext.empty());
        }
        
        public VoxelShape getCollisionShape(final BlockGetter level, final BlockPos pos, final CollisionContext context) {
            return ((Block)super.owner).getCollisionShape(this.asState(), level, pos, context);
        }
        
        public VoxelShape getEntityInsideCollisionShape(final BlockGetter level, final BlockPos pos, final Entity entity) {
            return this.getBlock().getEntityInsideCollisionShape(this.asState(), level, pos, entity);
        }
        
        public VoxelShape getBlockSupportShape(final BlockGetter level, final BlockPos pos) {
            return this.getBlock().getBlockSupportShape(this.asState(), level, pos);
        }
        
        public VoxelShape getVisualShape(final BlockGetter level, final BlockPos pos, final CollisionContext context) {
            return this.getBlock().getVisualShape(this.asState(), level, pos, context);
        }
        
        public VoxelShape getInteractionShape(final BlockGetter level, final BlockPos pos) {
            return this.getBlock().getInteractionShape(this.asState(), level, pos);
        }
        
        public final boolean entityCanStandOn(final BlockGetter level, final BlockPos pos, final Entity entity) {
            return this.entityCanStandOnFace(level, pos, entity, Direction.UP);
        }
        
        public final boolean entityCanStandOnFace(final BlockGetter level, final BlockPos pos, final Entity entity, final Direction face) {
            return Block.isFaceFull(this.getCollisionShape(level, pos, CollisionContext.of(entity)), face);
        }
        
        public Vec3 getOffset(final BlockPos pos) {
            final OffsetFunction offsetFunction = this.offsetFunction;
            return (offsetFunction != null) ? offsetFunction.evaluate(this.asState(), pos) : Vec3.ZERO;
        }
        
        public boolean hasOffsetFunction() {
            return this.offsetFunction != null;
        }
        
        public boolean triggerEvent(final Level level, final BlockPos pos, final int id, final int param) {
            return this.getBlock().triggerEvent(this.asState(), level, pos, id, param);
        }
        
        public void handleNeighborChanged(final Level level, final BlockPos pos, final Block neighborBlock, final Orientation orientation, final boolean movedByPiston) {
            this.getBlock().neighborChanged(this.asState(), level, pos, neighborBlock, orientation, movedByPiston);
        }
        
        public final void updateNeighbourShapes(final LevelAccessor level, final BlockPos pos, @Block.UpdateFlags final int flags) {
            this.updateNeighbourShapes(level, pos, flags, 512);
        }
        
        public final void updateNeighbourShapes(final LevelAccessor level, final BlockPos pos, @Block.UpdateFlags final int flags, final int recursionLeft) {
            final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
            for (final Direction direction : BlockBehaviour.UPDATE_SHAPE_ORDER) {
                mutableBlockPos.setWithOffset(pos, direction);
                level.neighborShapeChanged(direction.getOpposite(), mutableBlockPos, pos, this.asState(), flags, recursionLeft);
            }
        }
        
        public final void updateIndirectNeighbourShapes(final LevelAccessor level, final BlockPos pos, @Block.UpdateFlags final int flags) {
            this.updateIndirectNeighbourShapes(level, pos, flags, 512);
        }
        
        public void updateIndirectNeighbourShapes(final LevelAccessor level, final BlockPos pos, @Block.UpdateFlags final int flags, final int recursionLeft) {
            this.getBlock().updateIndirectNeighbourShapes(this.asState(), level, pos, flags, recursionLeft);
        }
        
        public void onPlace(final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston) {
            this.onPlace(level, pos, oldState, movedByPiston, null);
        }
        
        public void onPlace(final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston, final UseOnContext context) {
            this.getBlock().onPlace(this.asState(), level, pos, oldState, movedByPiston, context);
        }
        
        public void affectNeighborsAfterRemoval(final ServerLevel level, final BlockPos pos, final boolean movedByPiston) {
            this.getBlock().affectNeighborsAfterRemoval(this.asState(), level, pos, movedByPiston);
        }
        
        public void onExplosionHit(final ServerLevel level, final BlockPos pos, final Explosion explosion, final BiConsumer<ItemStack, BlockPos> dropConsumer) {
            this.getBlock().onExplosionHit(this.asState(), level, pos, explosion, dropConsumer);
        }
        
        public void tick(final ServerLevel level, final BlockPos pos, final RandomSource random) {
            this.getBlock().tick(this.asState(), level, pos, random);
        }
        
        public void randomTick(final ServerLevel level, final BlockPos pos, final RandomSource random) {
            this.getBlock().randomTick(this.asState(), level, pos, random);
        }
        
        public void entityInside(final Level level, final BlockPos pos, final Entity entity, final InsideBlockEffectApplier effectApplier, final boolean pastEdges) {
            this.getBlock().entityInside(this.asState(), level, pos, entity, effectApplier, pastEdges);
        }
        
        public void spawnAfterBreak(final ServerLevel level, final BlockPos pos, final ItemStack stack, final boolean dropExperience) {
            this.getBlock().spawnAfterBreak(this.asState(), level, pos, stack, dropExperience);
            if (dropExperience) {
                this.getBlock().popExperience(level, pos, this.getBlock().getExpDrop(this.asState(), level, pos, stack, true));
            }
        }
        
        public List<ItemStack> getDrops(final LootParams.Builder lootParams) {
            return this.getBlock().getDrops(this.asState(), lootParams);
        }
        
        public InteractionResult useItemOn(final ItemStack stack, final Level level, final Player player, final InteractionHand hand, final BlockHitResult hitResult) {
            return this.getBlock().useItemOn(stack, this.asState(), level, hitResult.getBlockPos(), player, hand, hitResult);
        }
        
        public InteractionResult useWithoutItem(final Level level, final Player player, final BlockHitResult hitResult) {
            return this.getBlock().useWithoutItem(this.asState(), level, hitResult.getBlockPos(), player, hitResult);
        }
        
        public void attack(final Level level, final BlockPos pos, final Player player) {
            this.getBlock().attack(this.asState(), level, pos, player);
        }
        
        public boolean isSuffocating(final BlockGetter level, final BlockPos pos) {
            return this.isSuffocating.test(this.asState(), level, pos);
        }
        
        public boolean isViewBlocking(final BlockGetter level, final BlockPos pos) {
            return this.isViewBlocking.test(this.asState(), level, pos);
        }
        
        public BlockState updateShape(final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
            return this.getBlock().updateShape(this.asState(), level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
        }
        
        public boolean isPathfindable(final PathComputationType type) {
            return this.getBlock().isPathfindable(this.asState(), type);
        }
        
        public boolean canBeReplaced(final BlockPlaceContext useContext) {
            return this.getBlock().canBeReplaced(this.asState(), useContext);
        }
        
        public boolean canBeReplaced(final Fluid fluid) {
            return this.getBlock().canBeReplaced(this.asState(), fluid);
        }
        
        public boolean canBeReplaced() {
            return this.replaceable;
        }
        
        public boolean canSurvive(final LevelReader level, final BlockPos pos) {
            return UniverseConfig.disableBlockSurvivalChecks || this.getBlock().canSurvive(this.asState(), level, pos);
        }
        
        public boolean hasPostProcess(final BlockGetter level, final BlockPos pos) {
            return this.hasPostProcess.test(this.asState(), level, pos);
        }
        
        public MenuProvider getMenuProvider(final Level level, final BlockPos pos) {
            return this.getBlock().getMenuProvider(this.asState(), level, pos);
        }
        
        public boolean is(final TagKey<Block> tag) {
            return ((Block)super.owner).builtInRegistryHolder().is(tag);
        }
        
        public boolean is(final TagKey<Block> tag, final Predicate<BlockStateBase> predicate) {
            return ((Block)super.owner).builtInRegistryHolder().is(tag) && predicate.test(this);
        }
        
        public boolean is(final HolderSet<Block> holder) {
            return holder.contains(((Block)super.owner).builtInRegistryHolder());
        }
        
        public boolean is(final Holder<Block> block) {
            final Holder<Block> thisHolder = ((Block)super.owner).builtInRegistryHolder();
            return thisHolder == block || super.owner == block.value();
        }
        
        public Stream<TagKey<Block>> getTags() {
            return ((Block)super.owner).builtInRegistryHolder().tags();
        }
        
        public boolean hasBlockEntity() {
            return super.owner instanceof EntityBlock;
        }
        
        public boolean shouldChangedStateKeepBlockEntity(final BlockState state) {
            return this.getBlock().shouldChangedStateKeepBlockEntity(state);
        }
        
        public <T extends BlockEntity> BlockEntityTicker<T> getTicker(final Level level, final BlockEntityType<T> blockEntityType) {
            return (this.getBlock() instanceof EntityBlock) ? ((EntityBlock)this.getBlock()).getTicker(level, this.asState(), blockEntityType) : null;
        }
        
        public boolean is(final Block block) {
            return super.owner == block;
        }
        
        public boolean is(final ResourceKey<Block> block) {
            return ((Block)super.owner).builtInRegistryHolder().is(block);
        }
        
        public final FluidState getFluidState() {
            return this.fluidState;
        }
        
        public final boolean isRandomlyTicking() {
            return this.isRandomlyTicking;
        }
        
        public long getSeed(final BlockPos pos) {
            return this.getBlock().getSeed(this.asState(), pos);
        }
        
        public SoundType getSoundType() {
            return this.getBlock().getSoundType(this.asState());
        }
        
        public void onProjectileHit(final Level level, final BlockState state, final BlockHitResult hit, final Projectile projectile) {
            this.getBlock().onProjectileHit(level, state, hit, projectile);
        }
        
        public boolean isFaceSturdy(final BlockGetter level, final BlockPos pos, final Direction direction) {
            return this.isFaceSturdy(level, pos, direction, SupportType.FULL);
        }
        
        public boolean isFaceSturdy(final BlockGetter level, final BlockPos pos, final Direction face, final SupportType supportType) {
            return (this.cache != null) ? this.cache.isFaceSturdy(face, supportType) : supportType.isSupporting(this.asState(), level, pos, face);
        }
        
        public boolean isCollisionShapeFullBlock(final BlockGetter level, final BlockPos pos) {
            return (this.cache != null) ? this.cache.isCollisionShapeFullBlock : this.getBlock().isCollisionShapeFullBlock(this.asState(), level, pos);
        }
        
        public ItemStack getCloneItemStack(final LevelReader level, final BlockPos pos, final boolean includeData) {
            return this.getBlock().getCloneItemStack(level, pos, this.asState(), includeData);
        }
        
        protected abstract BlockState asState();
        
        public boolean requiresCorrectToolForDrops() {
            return this.requiresCorrectToolForDrops;
        }
        
        public boolean shouldSpawnTerrainParticles() {
            return this.spawnTerrainParticles;
        }
        
        public NoteBlockInstrument instrument() {
            return this.instrument;
        }
        
        static {
            DIRECTIONS = Direction.VALUES;
            EMPTY_OCCLUSION_SHAPES = Util.make(new VoxelShape[BlockStateBase.DIRECTIONS.length], shape -> Arrays.fill(shape, Shapes.empty()));
            FULL_BLOCK_OCCLUSION_SHAPES = Util.make(new VoxelShape[BlockStateBase.DIRECTIONS.length], shape -> Arrays.fill(shape, Shapes.block()));
            DIRECTIONS_CACHED = Direction.VALUES;
            ID_GENERATOR = new AtomicInteger();
        }
        
        static final class Cache
        {
            private static final Direction[] DIRECTIONS;
            private static final int SUPPORT_TYPE_COUNT;
            protected final VoxelShape collisionShape;
            protected final boolean largeCollisionShape;
            private final boolean[] faceSturdy;
            protected final boolean isCollisionShapeFullBlock;
            
            Cache(final BlockState state) {
                final Block block = state.getBlock();
                this.collisionShape = block.getCollisionShape(state, EmptyBlockGetter.INSTANCE, BlockPos.ZERO, CollisionContext.empty());
                if (!this.collisionShape.isEmpty() && state.hasOffsetFunction()) {
                    throw new IllegalStateException(String.format(Locale.ROOT, "%s has a collision shape and an offset type, but is not marked as dynamicShape in its properties.", BuiltInRegistries.BLOCK.getKey(block)));
                }
                this.largeCollisionShape = PositionUtil.collisionShapeMatchesAxis(this.collisionShape);
                this.faceSturdy = new boolean[Cache.DIRECTIONS.length * Cache.SUPPORT_TYPE_COUNT];
                for (final Direction direction : Cache.DIRECTIONS) {
                    for (final SupportType supportType : SupportType.values()) {
                        this.faceSturdy[getFaceSupportIndex(direction, supportType)] = supportType.isSupporting(state, EmptyBlockGetter.INSTANCE, BlockPos.ZERO, direction);
                    }
                }
                this.isCollisionShapeFullBlock = Block.isShapeFullBlock(state.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO));
            }
            
            public boolean isFaceSturdy(final Direction direction, final SupportType supportType) {
                return this.faceSturdy[getFaceSupportIndex(direction, supportType)];
            }
            
            private static int getFaceSupportIndex(final Direction direction, final SupportType supportType) {
                return direction.ordinal() * Cache.SUPPORT_TYPE_COUNT + supportType.ordinal();
            }
            
            static {
                DIRECTIONS = Direction.VALUES;
                SUPPORT_TYPE_COUNT = SupportType.values().length;
            }
        }
    }
    
    public enum OffsetType
    {
        NONE, 
        XZ, 
        XYZ;
    }
    
    public static class Properties
    {
        public static final Codec<Properties> CODEC;
        Function<BlockState, MapColor> mapColor;
        boolean hasCollision;
        SoundType soundType;
        ToIntFunction<BlockState> lightEmission;
        float explosionResistance;
        float destroyTime;
        boolean requiresCorrectToolForDrops;
        boolean isRandomlyTicking;
        float friction;
        float speedFactor;
        float jumpFactor;
        private ResourceKey<Block> id;
        private DependantName<Block, Optional<ResourceKey<LootTable>>> drops;
        private DependantName<Block, String> descriptionId;
        boolean canOcclude;
        boolean isAir;
        boolean ignitedByLava;
        @Deprecated
        boolean liquid;
        @Deprecated
        boolean forceSolidOff;
        boolean forceSolidOn;
        PushReaction pushReaction;
        boolean spawnTerrainParticles;
        NoteBlockInstrument instrument;
        boolean replaceable;
        StateArgumentPredicate<EntityType<?>> isValidSpawn;
        StatePredicate isRedstoneConductor;
        StatePredicate isSuffocating;
        StatePredicate isViewBlocking;
        StatePredicate hasPostProcess;
        StatePredicate emissiveRendering;
        boolean dynamicShape;
        FeatureFlagSet requiredFeatures;
        OffsetFunction offsetFunction;
        
        private Properties() {
            this.mapColor = (Function<BlockState, MapColor>)(state -> MapColor.NONE);
            this.hasCollision = true;
            this.soundType = SoundType.STONE;
            this.lightEmission = (state -> 0);
            this.friction = 0.6f;
            this.speedFactor = 1.0f;
            this.jumpFactor = 1.0f;
            this.drops = (DependantName<Block, Optional<ResourceKey<LootTable>>>)(key -> Optional.of(ResourceKey.create((ResourceKey<? extends Registry<Object>>)Registries.LOOT_TABLE, key.identifier().withPrefix("blocks/"))));
            this.descriptionId = (DependantName<Block, String>)(key -> Util.makeDescriptionId("block", key.identifier()));
            this.canOcclude = true;
            this.pushReaction = PushReaction.NORMAL;
            this.spawnTerrainParticles = true;
            this.instrument = NoteBlockInstrument.HARP;
            this.isValidSpawn = ((state, level, pos, random) -> state.isFaceSturdy(level, pos, Direction.UP) && (UniverseConfig.disableSpawnerLightChecks || state.getLightEmission() < 14));
            this.isRedstoneConductor = ((state, level, pos) -> state.isCollisionShapeFullBlock(level, pos));
            this.isSuffocating = ((state, level, pos) -> state.blocksMotion() && state.isCollisionShapeFullBlock(level, pos));
            this.isViewBlocking = this.isSuffocating;
            this.hasPostProcess = ((state, level, pos) -> false);
            this.emissiveRendering = ((state, level, pos) -> false);
            this.requiredFeatures = FeatureFlags.VANILLA_SET;
        }
        
        public static Properties of() {
            return new Properties();
        }
        
        public static Properties ofFullCopy(final BlockBehaviour blockBehaviour) {
            final Properties properties = ofLegacyCopy(blockBehaviour);
            final Properties properties2 = blockBehaviour.properties;
            properties.jumpFactor = properties2.jumpFactor;
            properties.isRedstoneConductor = properties2.isRedstoneConductor;
            properties.isValidSpawn = properties2.isValidSpawn;
            properties.hasPostProcess = properties2.hasPostProcess;
            properties.isSuffocating = properties2.isSuffocating;
            properties.isViewBlocking = properties2.isViewBlocking;
            properties.drops = properties2.drops;
            properties.descriptionId = properties2.descriptionId;
            return properties;
        }
        
        @Deprecated
        public static Properties ofLegacyCopy(final BlockBehaviour blockBehaviour) {
            final Properties properties = new Properties();
            final Properties properties2 = blockBehaviour.properties;
            properties.destroyTime = properties2.destroyTime;
            properties.explosionResistance = properties2.explosionResistance;
            properties.hasCollision = properties2.hasCollision;
            properties.isRandomlyTicking = properties2.isRandomlyTicking;
            properties.lightEmission = properties2.lightEmission;
            properties.mapColor = properties2.mapColor;
            properties.soundType = properties2.soundType;
            properties.friction = properties2.friction;
            properties.speedFactor = properties2.speedFactor;
            properties.dynamicShape = properties2.dynamicShape;
            properties.canOcclude = properties2.canOcclude;
            properties.isAir = properties2.isAir;
            properties.ignitedByLava = properties2.ignitedByLava;
            properties.liquid = properties2.liquid;
            properties.forceSolidOff = properties2.forceSolidOff;
            properties.forceSolidOn = properties2.forceSolidOn;
            properties.pushReaction = properties2.pushReaction;
            properties.requiresCorrectToolForDrops = properties2.requiresCorrectToolForDrops;
            properties.offsetFunction = properties2.offsetFunction;
            properties.spawnTerrainParticles = properties2.spawnTerrainParticles;
            properties.requiredFeatures = properties2.requiredFeatures;
            properties.emissiveRendering = properties2.emissiveRendering;
            properties.instrument = properties2.instrument;
            properties.replaceable = properties2.replaceable;
            return properties;
        }
        
        public Properties mapColor(final DyeColor mapColor) {
            this.mapColor = (Function<BlockState, MapColor>)(state -> mapColor.getMapColor());
            return this;
        }
        
        public Properties mapColor(final MapColor mapColor) {
            this.mapColor = (Function<BlockState, MapColor>)(state -> mapColor);
            return this;
        }
        
        public Properties mapColor(final Function<BlockState, MapColor> mapColor) {
            this.mapColor = mapColor;
            return this;
        }
        
        public Properties noCollision() {
            this.hasCollision = false;
            this.canOcclude = false;
            return this;
        }
        
        public Properties noOcclusion() {
            this.canOcclude = false;
            return this;
        }
        
        public Properties friction(final float friction) {
            this.friction = friction;
            return this;
        }
        
        public Properties speedFactor(final float speedFactor) {
            this.speedFactor = speedFactor;
            return this;
        }
        
        public Properties jumpFactor(final float jumpFactor) {
            this.jumpFactor = jumpFactor;
            return this;
        }
        
        public Properties sound(final SoundType soundType) {
            this.soundType = soundType;
            return this;
        }
        
        public Properties lightLevel(final ToIntFunction<BlockState> lightEmission) {
            this.lightEmission = lightEmission;
            return this;
        }
        
        public Properties strength(final float destroyTime, final float explosionResistance) {
            return this.destroyTime(destroyTime).explosionResistance(explosionResistance);
        }
        
        public Properties instabreak() {
            return this.strength(0.0f);
        }
        
        public Properties strength(final float strength) {
            this.strength(strength, strength);
            return this;
        }
        
        public Properties randomTicks() {
            this.isRandomlyTicking = true;
            return this;
        }
        
        public Properties dynamicShape() {
            this.dynamicShape = true;
            return this;
        }
        
        public Properties noLootTable() {
            this.drops = DependantName.fixed(Optional.empty());
            return this;
        }
        
        public Properties overrideLootTable(final Optional<ResourceKey<LootTable>> lootTable) {
            this.drops = DependantName.fixed(lootTable);
            return this;
        }
        
        protected Optional<ResourceKey<LootTable>> effectiveDrops() {
            return this.drops.get(Objects.requireNonNull(this.id, "Block id not set"));
        }
        
        public Properties ignitedByLava() {
            this.ignitedByLava = true;
            return this;
        }
        
        public Properties liquid() {
            this.liquid = true;
            return this;
        }
        
        public Properties forceSolidOn() {
            this.forceSolidOn = true;
            return this;
        }
        
        @Deprecated
        public Properties forceSolidOff() {
            this.forceSolidOff = true;
            return this;
        }
        
        public Properties pushReaction(final PushReaction pushReaction) {
            this.pushReaction = pushReaction;
            return this;
        }
        
        public Properties air() {
            this.isAir = true;
            return this;
        }
        
        public Properties isValidSpawn(final StateArgumentPredicate<EntityType<?>> isValidSpawn) {
            this.isValidSpawn = isValidSpawn;
            return this;
        }
        
        public Properties isRedstoneConductor(final StatePredicate isRedstoneConductor) {
            this.isRedstoneConductor = isRedstoneConductor;
            return this;
        }
        
        public Properties isSuffocating(final StatePredicate isSuffocating) {
            this.isSuffocating = isSuffocating;
            return this;
        }
        
        public Properties isViewBlocking(final StatePredicate isViewBlocking) {
            this.isViewBlocking = isViewBlocking;
            return this;
        }
        
        public Properties hasPostProcess(final StatePredicate hasPostProcess) {
            this.hasPostProcess = hasPostProcess;
            return this;
        }
        
        public Properties emissiveRendering(final StatePredicate emissiveRendering) {
            this.emissiveRendering = emissiveRendering;
            return this;
        }
        
        public Properties requiresCorrectToolForDrops() {
            this.requiresCorrectToolForDrops = true;
            return this;
        }
        
        public Properties destroyTime(final float destroyTime) {
            this.destroyTime = destroyTime;
            return this;
        }
        
        public Properties explosionResistance(final float explosionResistance) {
            this.explosionResistance = Math.max(0.0f, explosionResistance);
            return this;
        }
        
        public Properties offsetType(final OffsetType offsetType) {
            this.offsetFunction = switch (offsetType.ordinal()) {
                default -> throw new MatchException(null, null);
                case 0 -> null;
                case 1 -> (state, pos) -> {
                    final Block block = state.getBlock();
                    final long seed = Mth.getSeed(pos.getX(), 0, pos.getZ());
                    final float maxHorizontalOffset = block.getMaxHorizontalOffset();
                    final double d = Mth.clamp(((seed & 0xFL) / 15.0f - 0.5) * 0.5, -maxHorizontalOffset, maxHorizontalOffset);
                    final double d2 = Mth.clamp(((seed >> 8 & 0xFL) / 15.0f - 0.5) * 0.5, -maxHorizontalOffset, maxHorizontalOffset);
                    return new Vec3(d, 0.0, d2);
                };
                case 2 -> (state, pos) -> {
                    final Block block2 = state.getBlock();
                    final long seed2 = Mth.getSeed(pos.getX(), 0, pos.getZ());
                    final double d3 = ((seed2 >> 4 & 0xFL) / 15.0f - 1.0) * block2.getMaxVerticalOffset();
                    final float maxHorizontalOffset2 = block2.getMaxHorizontalOffset();
                    final double d4 = Mth.clamp(((seed2 & 0xFL) / 15.0f - 0.5) * 0.5, -maxHorizontalOffset2, maxHorizontalOffset2);
                    final double d5 = Mth.clamp(((seed2 >> 8 & 0xFL) / 15.0f - 0.5) * 0.5, -maxHorizontalOffset2, maxHorizontalOffset2);
                    return new Vec3(d4, d3, d5);
                };
            };
            return this;
        }
        
        public Properties noTerrainParticles() {
            this.spawnTerrainParticles = false;
            return this;
        }
        
        public Properties requiredFeatures(final FeatureFlag... requiredFeatures) {
            this.requiredFeatures = FeatureFlags.REGISTRY.subset(requiredFeatures);
            return this;
        }
        
        public Properties instrument(final NoteBlockInstrument instrument) {
            this.instrument = instrument;
            return this;
        }
        
        public Properties replaceable() {
            this.replaceable = true;
            return this;
        }
        
        public Properties setId(final ResourceKey<Block> id) {
            this.id = id;
            return this;
        }
        
        public Properties overrideDescription(final String description) {
            this.descriptionId = DependantName.fixed(description);
            return this;
        }
        
        protected String effectiveDescriptionId() {
            return this.descriptionId.get(Objects.requireNonNull(this.id, "Block id not set"));
        }
        
        static {
            CODEC = MapCodec.unitCodec(() -> of());
        }
    }
    
    @FunctionalInterface
    public interface StateArgumentPredicate<A>
    {
        boolean test(final BlockState p0, final BlockGetter p1, final BlockPos p2, final A p3);
    }
    
    @FunctionalInterface
    public interface StatePredicate
    {
        boolean test(final BlockState p0, final BlockGetter p1, final BlockPos p2);
    }
    
    @FunctionalInterface
    public interface OffsetFunction
    {
        Vec3 evaluate(final BlockState p0, final BlockPos p1);
    }
}
