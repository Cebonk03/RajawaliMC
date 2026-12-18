// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import java.lang.annotation.ElementType;
import java.lang.annotation.Target;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Retention;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.CacheBuilder;
import com.mojang.logging.LogUtils;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.block.state.StateHolder;
import java.util.stream.Collectors;
import java.util.Arrays;
import java.util.Map;
import java.util.Objects;
import com.google.common.collect.ImmutableMap;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.LivingEntity;
import org.bukkit.event.entity.EntityExhaustionEvent;
import net.minecraft.stats.Stat;
import net.minecraft.stats.Stats;
import io.papermc.paper.annotation.DoNotUse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Explosion;
import org.bukkit.entity.ExperienceOrb;
import net.minecraft.world.level.gamerules.GameRules;
import java.util.function.Supplier;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import io.papermc.paper.event.block.BlockBreakBlockEvent;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import java.util.ArrayList;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootParams;
import java.util.function.Function;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import java.util.function.BiConsumer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.SharedConstants;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import java.util.stream.IntStream;
import java.util.function.IntFunction;
import java.util.Iterator;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.item.BlockItem;
import io.papermc.paper.configuration.GlobalConfiguration;
import it.unimi.dsi.fastutil.objects.Object2ByteLinkedOpenHashMap;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.VoxelShape;
import com.google.common.cache.LoadingCache;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.IdMapper;
import net.minecraft.core.Holder;
import org.slf4j.Logger;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class Block extends BlockBehaviour implements ItemLike
{
    public static final MapCodec<Block> CODEC;
    private static final Logger LOGGER;
    private final Holder.Reference<Block> builtInRegistryHolder;
    public static final IdMapper<BlockState> BLOCK_STATE_REGISTRY;
    private static final LoadingCache<VoxelShape, Boolean> SHAPE_FULL_BLOCK_CACHE;
    public static final int UPDATE_NEIGHBORS = 1;
    public static final int UPDATE_CLIENTS = 2;
    public static final int UPDATE_INVISIBLE = 4;
    public static final int UPDATE_IMMEDIATE = 8;
    public static final int UPDATE_KNOWN_SHAPE = 16;
    public static final int UPDATE_SUPPRESS_DROPS = 32;
    public static final int UPDATE_MOVE_BY_PISTON = 64;
    public static final int UPDATE_SKIP_SHAPE_UPDATE_ON_WIRE = 128;
    public static final int UPDATE_SKIP_BLOCK_ENTITY_SIDEEFFECTS = 256;
    public static final int UPDATE_SKIP_ON_PLACE = 512;
    @UpdateFlags
    public static final int UPDATE_NONE = 260;
    @UpdateFlags
    public static final int UPDATE_ALL = 3;
    @UpdateFlags
    public static final int UPDATE_ALL_IMMEDIATE = 11;
    @UpdateFlags
    public static final int UPDATE_SKIP_ALL_SIDEEFFECTS = 816;
    public static final float INDESTRUCTIBLE = -1.0f;
    public static final float INSTANT = 0.0f;
    public static final int UPDATE_LIMIT = 512;
    protected final StateDefinition<Block, BlockState> stateDefinition;
    private BlockState defaultBlockState;
    private Item item;
    private static final int CACHE_SIZE = 256;
    private static final ThreadLocal<Object2ByteLinkedOpenHashMap<ShapePairKey>> OCCLUSION_CACHE;
    public byte tileIdentifier;
    
    public final boolean isDestroyable() {
        return GlobalConfiguration.get().unsupportedSettings.allowPermanentBlockBreakExploits || (this != Blocks.BARRIER && this != Blocks.BEDROCK && this != Blocks.END_PORTAL_FRAME && this != Blocks.END_PORTAL && this != Blocks.END_GATEWAY && this != Blocks.COMMAND_BLOCK && this != Blocks.REPEATING_COMMAND_BLOCK && this != Blocks.CHAIN_COMMAND_BLOCK && this != Blocks.STRUCTURE_BLOCK && this != Blocks.JIGSAW);
    }
    
    @Override
    protected MapCodec<? extends Block> codec() {
        return Block.CODEC;
    }
    
    public static int getId(final BlockState state) {
        if (state == null) {
            return 0;
        }
        final int id = Block.BLOCK_STATE_REGISTRY.getId(state);
        return (id == -1) ? 0 : id;
    }
    
    public static BlockState stateById(final int id) {
        final BlockState blockState = Block.BLOCK_STATE_REGISTRY.byId(id);
        return (blockState == null) ? Blocks.AIR.defaultBlockState() : blockState;
    }
    
    public static Block byItem(final Item item) {
        return (item instanceof BlockItem) ? ((BlockItem)item).getBlock() : Blocks.AIR;
    }
    
    public static BlockState pushEntitiesUp(final BlockState oldState, final BlockState newState, final LevelAccessor level, final BlockPos pos) {
        final VoxelShape voxelShape = Shapes.joinUnoptimized(oldState.getCollisionShape(level, pos), newState.getCollisionShape(level, pos), BooleanOp.ONLY_SECOND).move(pos);
        if (voxelShape.isEmpty()) {
            return newState;
        }
        for (final Entity entity : level.getEntities(null, voxelShape.bounds())) {
            final double d = Shapes.collide(Direction.Axis.Y, entity.getBoundingBox().move(0.0, 1.0, 0.0), List.of(voxelShape), -1.0);
            entity.teleportRelative(0.0, 1.0 + d, 0.0);
        }
        return newState;
    }
    
    public static VoxelShape box(final double x1, final double y1, final double z1, final double x2, final double y2, final double z2) {
        return Shapes.box(x1 / 16.0, y1 / 16.0, z1 / 16.0, x2 / 16.0, y2 / 16.0, z2 / 16.0);
    }
    
    public static VoxelShape[] boxes(final int count, final IntFunction<VoxelShape> boxCreator) {
        return IntStream.rangeClosed(0, count).mapToObj((IntFunction<?>)boxCreator).toArray(VoxelShape[]::new);
    }
    
    public static VoxelShape cube(final double size) {
        return cube(size, size, size);
    }
    
    public static VoxelShape cube(final double xSize, final double ySize, final double zSize) {
        final double d = ySize / 2.0;
        return column(xSize, zSize, 8.0 - d, 8.0 + d);
    }
    
    public static VoxelShape column(final double size, final double y1, final double y2) {
        return column(size, size, y1, y2);
    }
    
    public static VoxelShape column(final double xSize, final double zSize, final double y1, final double y2) {
        final double d = xSize / 2.0;
        final double d2 = zSize / 2.0;
        return box(8.0 - d, y1, 8.0 - d2, 8.0 + d, y2, 8.0 + d2);
    }
    
    public static VoxelShape boxZ(final double size, final double z1, final double z2) {
        return boxZ(size, size, z1, z2);
    }
    
    public static VoxelShape boxZ(final double xSize, final double ySize, final double z1, final double z2) {
        final double d = ySize / 2.0;
        return boxZ(xSize, 8.0 - d, 8.0 + d, z1, z2);
    }
    
    public static VoxelShape boxZ(final double xSize, final double y1, final double y2, final double z1, final double z2) {
        final double d = xSize / 2.0;
        return box(8.0 - d, y1, z1, 8.0 + d, y2, z2);
    }
    
    public static BlockState updateFromNeighbourShapes(final BlockState currentState, final LevelAccessor level, final BlockPos pos) {
        BlockState blockState = currentState;
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        for (final Direction direction : BlockBehaviour.UPDATE_SHAPE_ORDER) {
            mutableBlockPos.setWithOffset(pos, direction);
            blockState = blockState.updateShape(level, level, pos, direction, mutableBlockPos, level.getBlockState(mutableBlockPos), level.getRandom());
        }
        return blockState;
    }
    
    public static void updateOrDestroy(final BlockState oldState, final BlockState newState, final LevelAccessor level, final BlockPos pos, @UpdateFlags final int flags) {
        updateOrDestroy(oldState, newState, level, pos, flags, 512);
    }
    
    public static void updateOrDestroy(final BlockState oldState, final BlockState newState, final LevelAccessor level, final BlockPos pos, @UpdateFlags final int flags, final int recursionLeft) {
        if (newState != oldState) {
            if (newState.isAir()) {
                if (!level.isClientSide()) {
                    level.destroyBlock(pos, (flags & 0x20) == 0x0, null, recursionLeft);
                }
            }
            else {
                level.setBlock(pos, newState, flags & 0xFFFFFFDF, recursionLeft);
            }
        }
    }
    
    public Block(final Properties properties) {
        super(properties);
        this.builtInRegistryHolder = BuiltInRegistries.BLOCK.createIntrusiveHolder(this);
        final StateDefinition.Builder<Block, BlockState> builder = new StateDefinition.Builder<Block, BlockState>(this);
        this.createBlockStateDefinition(builder);
        this.stateDefinition = builder.create(Block::defaultBlockState, BlockState::new);
        this.registerDefaultState(this.stateDefinition.any());
        if (SharedConstants.IS_RUNNING_IN_IDE) {
            final String simpleName = this.getClass().getSimpleName();
            if (!simpleName.endsWith("Block")) {
                Block.LOGGER.error("Block classes should end with Block and {} doesn't.", simpleName);
            }
        }
    }
    
    public static boolean isExceptionForConnection(final BlockState state) {
        return state.getBlock() instanceof LeavesBlock || state.is(Blocks.BARRIER) || state.is(Blocks.CARVED_PUMPKIN) || state.is(Blocks.JACK_O_LANTERN) || state.is(Blocks.MELON) || state.is(Blocks.PUMPKIN) || state.is(BlockTags.SHULKER_BOXES);
    }
    
    protected static boolean dropFromBlockInteractLootTable(final ServerLevel level, final ResourceKey<LootTable> lootTable, final BlockState state, final BlockEntity blockEntity, final ItemStack tool, final Entity entity, final BiConsumer<ServerLevel, ItemStack> dropConsumer) {
        return dropFromLootTable(level, lootTable, builder -> builder.withParameter(LootContextParams.BLOCK_STATE, state).withOptionalParameter(LootContextParams.BLOCK_ENTITY, blockEntity).withOptionalParameter(LootContextParams.INTERACTING_ENTITY, entity).withOptionalParameter(LootContextParams.TOOL, tool).create(LootContextParamSets.BLOCK_INTERACT), dropConsumer);
    }
    
    protected static boolean dropFromLootTable(final ServerLevel level, final ResourceKey<LootTable> lootTable, final Function<LootParams.Builder, LootParams> params, final BiConsumer<ServerLevel, ItemStack> dropConsumer) {
        final LootTable lootTable2 = level.getServer().reloadableRegistries().getLootTable(lootTable);
        final LootParams lootParams = params.apply(new LootParams.Builder(level));
        final List<ItemStack> randomItems = lootTable2.getRandomItems(lootParams);
        if (!randomItems.isEmpty()) {
            randomItems.forEach(itemStack -> dropConsumer.accept(level, itemStack));
            return true;
        }
        return false;
    }
    
    public static boolean shouldRenderFace(final BlockState currentState, final BlockState neighborState, final Direction face) {
        final VoxelShape faceOcclusionShape = neighborState.getFaceOcclusionShape(face.getOpposite());
        if (faceOcclusionShape == Shapes.block()) {
            return false;
        }
        if (currentState.skipRendering(neighborState, face)) {
            return false;
        }
        if (faceOcclusionShape == Shapes.empty()) {
            return true;
        }
        final VoxelShape faceOcclusionShape2 = currentState.getFaceOcclusionShape(face);
        if (faceOcclusionShape2 == Shapes.empty()) {
            return true;
        }
        final ShapePairKey shapePairKey = new ShapePairKey(faceOcclusionShape2, faceOcclusionShape);
        final Object2ByteLinkedOpenHashMap<ShapePairKey> map = Block.OCCLUSION_CACHE.get();
        final byte andMoveToFirst = map.getAndMoveToFirst(shapePairKey);
        if (andMoveToFirst != 127) {
            return andMoveToFirst != 0;
        }
        final boolean flag = Shapes.joinIsNotEmpty(faceOcclusionShape2, faceOcclusionShape, BooleanOp.ONLY_FIRST);
        if (map.size() == 256) {
            map.removeLastByte();
        }
        map.putAndMoveToFirst(shapePairKey, (byte)(flag ? 1 : 0));
        return flag;
    }
    
    public static boolean canSupportRigidBlock(final BlockGetter level, final BlockPos pos) {
        return level.getBlockState(pos).isFaceSturdy(level, pos, Direction.UP, SupportType.RIGID);
    }
    
    public static boolean canSupportCenter(final LevelReader level, final BlockPos pos, final Direction direction) {
        final BlockState blockState = level.getBlockState(pos);
        return (direction != Direction.DOWN || !blockState.is(BlockTags.UNSTABLE_BOTTOM_CENTER)) && blockState.isFaceSturdy(level, pos, direction, SupportType.CENTER);
    }
    
    public static boolean isFaceFull(final VoxelShape shape, final Direction face) {
        final VoxelShape faceShape = shape.getFaceShape(face);
        return isShapeFullBlock(faceShape);
    }
    
    public static boolean isShapeFullBlock(final VoxelShape shape) {
        return shape.moonrise$isFullBlock();
    }
    
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
    }
    
    public void destroy(final LevelAccessor level, final BlockPos pos, final BlockState state) {
    }
    
    public static List<ItemStack> getDrops(final BlockState state, final ServerLevel level, final BlockPos pos, final BlockEntity blockEntity) {
        final LootParams.Builder builder = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos)).withParameter(LootContextParams.TOOL, ItemStack.EMPTY).withOptionalParameter(LootContextParams.BLOCK_ENTITY, blockEntity);
        return state.getDrops(builder);
    }
    
    public static List<ItemStack> getDrops(final BlockState state, final ServerLevel level, final BlockPos pos, final BlockEntity blockEntity, final Entity entity, final ItemStack tool) {
        final LootParams.Builder builder = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos)).withParameter(LootContextParams.TOOL, tool).withOptionalParameter(LootContextParams.THIS_ENTITY, entity).withOptionalParameter(LootContextParams.BLOCK_ENTITY, blockEntity);
        return state.getDrops(builder);
    }
    
    public static boolean dropResources(final BlockState state, final LevelAccessor levelAccessor, final BlockPos pos, final BlockEntity blockEntity, final BlockPos source) {
        if (levelAccessor instanceof final ServerLevel serverLevel) {
            final List<org.bukkit.inventory.ItemStack> items = new ArrayList<org.bukkit.inventory.ItemStack>();
            for (final ItemStack drop : getDrops(state, serverLevel, pos, blockEntity)) {
                items.add(CraftItemStack.asBukkitCopy(drop));
            }
            final Block block = state.getBlock();
            final BlockBreakBlockEvent event = new BlockBreakBlockEvent(CraftBlock.at(levelAccessor, pos), CraftBlock.at(levelAccessor, source), items);
            event.setExpToDrop(block.getExpDrop(state, serverLevel, pos, ItemStack.EMPTY, true));
            event.callEvent();
            for (final org.bukkit.inventory.ItemStack drop2 : event.getDrops()) {
                popResource(serverLevel, pos, CraftItemStack.asNMSCopy(drop2));
            }
            state.spawnAfterBreak(serverLevel, pos, ItemStack.EMPTY, false);
            block.popExperience(serverLevel, pos, event.getExpToDrop());
        }
        return true;
    }
    
    public static void dropResources(final BlockState state, final Level level, final BlockPos pos) {
        if (level instanceof final ServerLevel serverLevel) {
            getDrops(state, serverLevel, pos, null).forEach(stack -> popResource(level, pos, stack));
            state.spawnAfterBreak((ServerLevel)level, pos, ItemStack.EMPTY, true);
        }
    }
    
    public static void dropResources(final BlockState state, final LevelAccessor level, final BlockPos pos, final BlockEntity blockEntity) {
        if (level instanceof final ServerLevel serverLevel) {
            getDrops(state, serverLevel, pos, blockEntity).forEach(stack -> popResource((Level)level, pos, stack));
            state.spawnAfterBreak((ServerLevel)level, pos, ItemStack.EMPTY, true);
        }
    }
    
    public static void dropResources(final BlockState state, final Level level, final BlockPos pos, final BlockEntity blockEntity, final Entity entity, final ItemStack tool) {
        dropResources(state, level, pos, blockEntity, entity, tool, true);
    }
    
    public static void dropResources(final BlockState state, final Level level, final BlockPos pos, final BlockEntity blockEntity, final Entity entity, final ItemStack tool, final boolean dropExperience) {
        if (level instanceof final ServerLevel serverLevel) {
            getDrops(state, serverLevel, pos, blockEntity, entity, tool).forEach(stack -> popResource(level, pos, stack));
            state.spawnAfterBreak((ServerLevel)level, pos, tool, dropExperience);
        }
    }
    
    public static void popResource(final Level level, final BlockPos pos, final ItemStack stack) {
        final double d = EntityType.ITEM.getHeight() / 2.0;
        final double d2 = pos.getX() + 0.5 + Mth.nextDouble(level.random, -0.25, 0.25);
        final double d3 = pos.getY() + 0.5 + Mth.nextDouble(level.random, -0.25, 0.25) - d;
        final double d4 = pos.getZ() + 0.5 + Mth.nextDouble(level.random, -0.25, 0.25);
        popResource(level, () -> new ItemEntity(level, d1, d2, d3, stack), stack);
    }
    
    public static void popResourceFromFace(final Level level, final BlockPos pos, final Direction direction, final ItemStack stack) {
        final int stepX = direction.getStepX();
        final int stepY = direction.getStepY();
        final int stepZ = direction.getStepZ();
        final double d = EntityType.ITEM.getWidth() / 2.0;
        final double d2 = EntityType.ITEM.getHeight() / 2.0;
        final double d3 = pos.getX() + 0.5 + ((stepX == 0) ? Mth.nextDouble(level.random, -0.25, 0.25) : (stepX * (0.5 + d)));
        final double d4 = pos.getY() + 0.5 + ((stepY == 0) ? Mth.nextDouble(level.random, -0.25, 0.25) : (stepY * (0.5 + d2))) - d2;
        final double d5 = pos.getZ() + 0.5 + ((stepZ == 0) ? Mth.nextDouble(level.random, -0.25, 0.25) : (stepZ * (0.5 + d)));
        final double d6 = (stepX == 0) ? Mth.nextDouble(level.random, -0.1, 0.1) : (stepX * 0.1);
        final double d7 = (stepY == 0) ? Mth.nextDouble(level.random, 0.0, 0.1) : (stepY * 0.1 + 0.1);
        final double d8 = (stepZ == 0) ? Mth.nextDouble(level.random, -0.1, 0.1) : (stepZ * 0.1);
        popResource(level, () -> new ItemEntity(level, d2, d3, d4, stack, d5, d6, d7), stack);
    }
    
    private static void popResource(final Level level, final Supplier<ItemEntity> itemEntitySupplier, final ItemStack stack) {
        if (level instanceof final ServerLevel serverLevel) {
            if (!stack.isEmpty() && serverLevel.getGameRules().get(GameRules.BLOCK_DROPS)) {
                final ItemEntity itemEntity = itemEntitySupplier.get();
                itemEntity.setDefaultPickUpDelay();
                if (level.captureDrops != null) {
                    level.captureDrops.add(itemEntity);
                }
                else {
                    level.addFreshEntity(itemEntity);
                }
            }
        }
    }
    
    public void popExperience(final ServerLevel level, final BlockPos pos, final int amount) {
        this.popExperience(level, pos, amount, null);
    }
    
    public void popExperience(final ServerLevel level, final BlockPos pos, final int amount, final Entity entity) {
        if (level.getGameRules().get(GameRules.BLOCK_DROPS)) {
            net.minecraft.world.entity.ExperienceOrb.awardWithDirection(level, Vec3.atCenterOf(pos), Vec3.ZERO, amount, ExperienceOrb.SpawnReason.BLOCK_BREAK, entity, null);
        }
    }
    
    public float getExplosionResistance() {
        return super.explosionResistance;
    }
    
    public void wasExploded(final ServerLevel level, final BlockPos pos, final Explosion explosion) {
    }
    
    public void stepOn(final Level level, final BlockPos pos, final BlockState state, final Entity entity) {
    }
    
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        return this.defaultBlockState();
    }
    
    @Deprecated
    @DoNotUse
    public void playerDestroy(final Level level, final Player player, final BlockPos pos, final BlockState state, final BlockEntity blockEntity, final ItemStack tool) {
        this.playerDestroy(level, player, pos, state, blockEntity, tool, true, true);
    }
    
    public void playerDestroy(final Level level, final Player player, final BlockPos pos, final BlockState state, final BlockEntity blockEntity, final ItemStack tool, final boolean includeDrops, final boolean dropExp) {
        player.awardStat(Stats.BLOCK_MINED.get(this));
        player.causeFoodExhaustion(0.005f, EntityExhaustionEvent.ExhaustionReason.BLOCK_MINED);
        if (includeDrops) {
            dropResources(state, level, pos, blockEntity, player, tool, dropExp);
        }
    }
    
    public void setPlacedBy(final Level level, final BlockPos pos, final BlockState state, final LivingEntity placer, final ItemStack stack) {
    }
    
    public boolean isPossibleToRespawnInThis(final BlockState state) {
        return !state.isSolid() && !state.liquid();
    }
    
    public MutableComponent getName() {
        return Component.translatable(this.getDescriptionId());
    }
    
    public void fallOn(final Level level, final BlockState state, final BlockPos pos, final Entity entity, final double fallDistance) {
        entity.causeFallDamage(fallDistance, 1.0f, entity.damageSources().fall());
    }
    
    public void updateEntityMovementAfterFallOn(final BlockGetter level, final Entity entity) {
        entity.setDeltaMovement(entity.getDeltaMovement().multiply(1.0, 0.0, 1.0));
    }
    
    public float getFriction() {
        return super.friction;
    }
    
    public float getSpeedFactor() {
        return super.speedFactor;
    }
    
    public float getJumpFactor() {
        return super.jumpFactor;
    }
    
    protected void spawnDestroyParticles(final Level level, final Player player, final BlockPos pos, final BlockState state) {
        level.levelEvent(player, 2001, pos, getId(state));
    }
    
    public BlockState playerWillDestroy(final Level level, final BlockPos pos, final BlockState state, final Player player) {
        if (!UniverseConfig.disableBlockBreakParticles) {
            this.spawnDestroyParticles(level, player, pos, state);
        }
        if (state.is(BlockTags.GUARDED_BY_PIGLINS) && level instanceof ServerLevel) {
            final ServerLevel serverLevel = (ServerLevel)level;
            PiglinAi.angerNearbyPiglins(serverLevel, player, false);
        }
        level.gameEvent(GameEvent.BLOCK_DESTROY, pos, GameEvent.Context.of(player, state));
        return state;
    }
    
    public void handlePrecipitation(final BlockState state, final Level level, final BlockPos pos, final Biome.Precipitation precipitation) {
    }
    
    public boolean dropFromExplosion(final Explosion explosion) {
        return true;
    }
    
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
    }
    
    public StateDefinition<Block, BlockState> getStateDefinition() {
        return this.stateDefinition;
    }
    
    protected final void registerDefaultState(final BlockState state) {
        this.defaultBlockState = state;
    }
    
    public final BlockState defaultBlockState() {
        return this.defaultBlockState;
    }
    
    public final BlockState withPropertiesOf(final BlockState state) {
        BlockState blockState = this.defaultBlockState();
        for (final Property<?> property : state.getBlock().getStateDefinition().getProperties()) {
            if (blockState.hasProperty(property)) {
                blockState = copyProperty(state, blockState, property);
            }
        }
        return blockState;
    }
    
    private static <T extends Comparable<T>> BlockState copyProperty(final BlockState sourceState, final BlockState targetState, final Property<T> property) {
        return ((StateHolder<O, BlockState>)targetState).setValue(property, (Comparable)sourceState.getValue((Property<V>)property));
    }
    
    @Override
    public Item asItem() {
        if (this.item == null) {
            this.item = Item.byBlock(this);
        }
        return this.item;
    }
    
    public boolean hasDynamicShape() {
        return super.dynamicShape;
    }
    
    @Override
    public String toString() {
        return "Block{" + BuiltInRegistries.BLOCK.wrapAsHolder(this).getRegisteredName();
    }
    
    @Override
    protected Block asBlock() {
        return this;
    }
    
    protected Function<BlockState, VoxelShape> getShapeForEachState(final Function<BlockState, VoxelShape> shapeGetter) {
        final ImmutableMap<Object, Object> obj = this.stateDefinition.getPossibleStates().stream().collect(ImmutableMap.toImmutableMap((Function<? super Object, ?>)Function.identity(), (Function<? super Object, ?>)shapeGetter));
        Objects.requireNonNull(obj);
        return (Function<BlockState, VoxelShape>)obj::get;
    }
    
    protected Function<BlockState, VoxelShape> getShapeForEachState(final Function<BlockState, VoxelShape> shapeGetter, final Property<?>... properties) {
        final Map<? extends Property<?>, Object> map = Arrays.stream(properties).collect(Collectors.toMap(property -> property, property -> property.getPossibleValues().getFirst()));
        final ImmutableMap<BlockState, VoxelShape> map2 = this.stateDefinition.getPossibleStates().stream().filter(state -> map.entrySet().stream().allMatch(entry -> state.getValue(entry.getKey()) == entry.getValue())).collect(ImmutableMap.toImmutableMap((Function<? super Object, ? extends BlockState>)Function.identity(), (Function<? super Object, ? extends VoxelShape>)shapeGetter));
        return (Function<BlockState, VoxelShape>)(state -> {
            map.entrySet().iterator();
            final Iterator iterator;
            while (iterator.hasNext()) {
                final Map.Entry<? extends Property<?>, Object> entry2 = iterator.next();
                state = setValueHelper(state, (Property<Comparable>)entry2.getKey(), entry2.getValue());
            }
            return (VoxelShape)map1.get(state);
        });
    }
    
    private static <S extends StateHolder<?, S>, T extends Comparable<T>> S setValueHelper(final S stateHolder, final Property<T> property, final Object value) {
        return ((StateHolder<O, S>)stateHolder).setValue(property, value);
    }
    
    @Deprecated
    public Holder.Reference<Block> builtInRegistryHolder() {
        return this.builtInRegistryHolder;
    }
    
    protected int tryDropExperience(final ServerLevel level, final BlockPos pos, final ItemStack heldItem, final IntProvider amount) {
        final int i = EnchantmentHelper.processBlockExperience(level, heldItem, amount.sample(level.getRandom()));
        if (i > 0) {
            return i;
        }
        return 0;
    }
    
    public int getExpDrop(final BlockState state, final ServerLevel level, final BlockPos pos, final ItemStack stack, final boolean dropExperience) {
        return 0;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(Block::new);
        LOGGER = LogUtils.getLogger();
        BLOCK_STATE_REGISTRY = new IdMapper<BlockState>();
        SHAPE_FULL_BLOCK_CACHE = CacheBuilder.newBuilder().maximumSize(512L).weakKeys().build((CacheLoader<? super VoxelShape, Boolean>)new CacheLoader<VoxelShape, Boolean>() {
            @Override
            public Boolean load(final VoxelShape shape) {
                return !Shapes.joinIsNotEmpty(Shapes.block(), shape, BooleanOp.NOT_SAME);
            }
        });
        OCCLUSION_CACHE = ThreadLocal.withInitial(() -> {
            final Object2ByteLinkedOpenHashMap<ShapePairKey> map = new Object2ByteLinkedOpenHashMap<ShapePairKey>(256, 0.25f) {
                @Override
                protected void rehash(final int newN) {
                }
            };
            map.defaultReturnValue((byte)127);
            return map;
        });
    }
    
    record ShapePairKey(VoxelShape first, VoxelShape second) {
        @Override
        public boolean equals(final Object other) {
            if (other instanceof final ShapePairKey shapePairKey) {
                if (this.first == shapePairKey.first && this.second == shapePairKey.second) {
                    return true;
                }
            }
            return false;
        }
        
        @Override
        public int hashCode() {
            return System.identityHashCode(this.first) * 31 + System.identityHashCode(this.second);
        }
    }
    
    @Retention(RetentionPolicy.CLASS)
    @Target({ ElementType.FIELD, ElementType.PARAMETER, ElementType.LOCAL_VARIABLE, ElementType.METHOD, ElementType.TYPE_USE })
    public @interface UpdateFlags {
    }
}
