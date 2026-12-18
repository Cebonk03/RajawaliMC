// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.Container;
import org.bukkit.craftbukkit.inventory.CraftBlockInventoryHolder;
import net.minecraft.world.SimpleContainer;
import net.minecraft.util.Util;
import it.unimi.dsi.fastutil.objects.Object2FloatOpenHashMap;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.block.state.StateDefinition;
import io.papermc.paper.event.entity.EntityCompostItemEvent;
import io.papermc.paper.event.block.CompostItemEvent;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.Vec3;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.craftbukkit.util.DummyGeneratorAccess;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.stats.Stat;
import net.minecraft.stats.Stats;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.util.RandomSource;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.ItemLike;
import it.unimi.dsi.fastutil.objects.Object2FloatMap;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.WorldlyContainerHolder;

public class ComposterBlock extends Block implements WorldlyContainerHolder
{
    public static final MapCodec<ComposterBlock> CODEC;
    public static final int READY = 8;
    public static final int MIN_LEVEL = 0;
    public static final int MAX_LEVEL = 7;
    public static final IntegerProperty LEVEL;
    public static final Object2FloatMap<ItemLike> COMPOSTABLES;
    private static final int HOLE_WIDTH = 12;
    private static final VoxelShape[] SHAPES;
    
    public MapCodec<ComposterBlock> codec() {
        return ComposterBlock.CODEC;
    }
    
    public static void bootStrap() {
        ComposterBlock.COMPOSTABLES.defaultReturnValue(-1.0f);
        final float f = 0.3f;
        final float f2 = 0.5f;
        final float f3 = 0.65f;
        final float f4 = 0.85f;
        final float f5 = 1.0f;
        add(0.3f, Items.JUNGLE_LEAVES);
        add(0.3f, Items.OAK_LEAVES);
        add(0.3f, Items.SPRUCE_LEAVES);
        add(0.3f, Items.DARK_OAK_LEAVES);
        add(0.3f, Items.PALE_OAK_LEAVES);
        add(0.3f, Items.ACACIA_LEAVES);
        add(0.3f, Items.CHERRY_LEAVES);
        add(0.3f, Items.BIRCH_LEAVES);
        add(0.3f, Items.AZALEA_LEAVES);
        add(0.3f, Items.MANGROVE_LEAVES);
        add(0.3f, Items.OAK_SAPLING);
        add(0.3f, Items.SPRUCE_SAPLING);
        add(0.3f, Items.BIRCH_SAPLING);
        add(0.3f, Items.JUNGLE_SAPLING);
        add(0.3f, Items.ACACIA_SAPLING);
        add(0.3f, Items.CHERRY_SAPLING);
        add(0.3f, Items.DARK_OAK_SAPLING);
        add(0.3f, Items.PALE_OAK_SAPLING);
        add(0.3f, Items.MANGROVE_PROPAGULE);
        add(0.3f, Items.BEETROOT_SEEDS);
        add(0.3f, Items.DRIED_KELP);
        add(0.3f, Items.SHORT_GRASS);
        add(0.3f, Items.KELP);
        add(0.3f, Items.MELON_SEEDS);
        add(0.3f, Items.PUMPKIN_SEEDS);
        add(0.3f, Items.SEAGRASS);
        add(0.3f, Items.SWEET_BERRIES);
        add(0.3f, Items.GLOW_BERRIES);
        add(0.3f, Items.WHEAT_SEEDS);
        add(0.3f, Items.MOSS_CARPET);
        add(0.3f, Items.PALE_MOSS_CARPET);
        add(0.3f, Items.PALE_HANGING_MOSS);
        add(0.3f, Items.PINK_PETALS);
        add(0.3f, Items.WILDFLOWERS);
        add(0.3f, Items.LEAF_LITTER);
        add(0.3f, Items.SMALL_DRIPLEAF);
        add(0.3f, Items.HANGING_ROOTS);
        add(0.3f, Items.MANGROVE_ROOTS);
        add(0.3f, Items.TORCHFLOWER_SEEDS);
        add(0.3f, Items.PITCHER_POD);
        add(0.3f, Items.FIREFLY_BUSH);
        add(0.3f, Items.BUSH);
        add(0.3f, Items.CACTUS_FLOWER);
        add(0.3f, Items.DRY_SHORT_GRASS);
        add(0.3f, Items.DRY_TALL_GRASS);
        add(0.5f, Items.DRIED_KELP_BLOCK);
        add(0.5f, Items.TALL_GRASS);
        add(0.5f, Items.FLOWERING_AZALEA_LEAVES);
        add(0.5f, Items.CACTUS);
        add(0.5f, Items.SUGAR_CANE);
        add(0.5f, Items.VINE);
        add(0.5f, Items.NETHER_SPROUTS);
        add(0.5f, Items.WEEPING_VINES);
        add(0.5f, Items.TWISTING_VINES);
        add(0.5f, Items.MELON_SLICE);
        add(0.5f, Items.GLOW_LICHEN);
        add(0.65f, Items.SEA_PICKLE);
        add(0.65f, Items.LILY_PAD);
        add(0.65f, Items.PUMPKIN);
        add(0.65f, Items.CARVED_PUMPKIN);
        add(0.65f, Items.MELON);
        add(0.65f, Items.APPLE);
        add(0.65f, Items.BEETROOT);
        add(0.65f, Items.CARROT);
        add(0.65f, Items.COCOA_BEANS);
        add(0.65f, Items.POTATO);
        add(0.65f, Items.WHEAT);
        add(0.65f, Items.BROWN_MUSHROOM);
        add(0.65f, Items.RED_MUSHROOM);
        add(0.65f, Items.MUSHROOM_STEM);
        add(0.65f, Items.CRIMSON_FUNGUS);
        add(0.65f, Items.WARPED_FUNGUS);
        add(0.65f, Items.NETHER_WART);
        add(0.65f, Items.CRIMSON_ROOTS);
        add(0.65f, Items.WARPED_ROOTS);
        add(0.65f, Items.SHROOMLIGHT);
        add(0.65f, Items.DANDELION);
        add(0.65f, Items.POPPY);
        add(0.65f, Items.BLUE_ORCHID);
        add(0.65f, Items.ALLIUM);
        add(0.65f, Items.AZURE_BLUET);
        add(0.65f, Items.RED_TULIP);
        add(0.65f, Items.ORANGE_TULIP);
        add(0.65f, Items.WHITE_TULIP);
        add(0.65f, Items.PINK_TULIP);
        add(0.65f, Items.OXEYE_DAISY);
        add(0.65f, Items.CORNFLOWER);
        add(0.65f, Items.LILY_OF_THE_VALLEY);
        add(0.65f, Items.WITHER_ROSE);
        add(0.65f, Items.OPEN_EYEBLOSSOM);
        add(0.65f, Items.CLOSED_EYEBLOSSOM);
        add(0.65f, Items.FERN);
        add(0.65f, Items.SUNFLOWER);
        add(0.65f, Items.LILAC);
        add(0.65f, Items.ROSE_BUSH);
        add(0.65f, Items.PEONY);
        add(0.65f, Items.LARGE_FERN);
        add(0.65f, Items.SPORE_BLOSSOM);
        add(0.65f, Items.AZALEA);
        add(0.65f, Items.MOSS_BLOCK);
        add(0.65f, Items.PALE_MOSS_BLOCK);
        add(0.65f, Items.BIG_DRIPLEAF);
        add(0.85f, Items.HAY_BLOCK);
        add(0.85f, Items.BROWN_MUSHROOM_BLOCK);
        add(0.85f, Items.RED_MUSHROOM_BLOCK);
        add(0.85f, Items.NETHER_WART_BLOCK);
        add(0.85f, Items.WARPED_WART_BLOCK);
        add(0.85f, Items.FLOWERING_AZALEA);
        add(0.85f, Items.BREAD);
        add(0.85f, Items.BAKED_POTATO);
        add(0.85f, Items.COOKIE);
        add(0.85f, Items.TORCHFLOWER);
        add(0.85f, Items.PITCHER_PLANT);
        add(1.0f, Items.CAKE);
        add(1.0f, Items.PUMPKIN_PIE);
    }
    
    private static void add(final float chance, final ItemLike item) {
        ComposterBlock.COMPOSTABLES.put(item.asItem(), chance);
    }
    
    public ComposterBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue((Property<Comparable>)ComposterBlock.LEVEL, 0));
    }
    
    public static void handleFill(final Level level, final BlockPos pos, final boolean success) {
        final BlockState blockState = level.getBlockState(pos);
        level.playLocalSound(pos, success ? SoundEvents.COMPOSTER_FILL_SUCCESS : SoundEvents.COMPOSTER_FILL, SoundSource.BLOCKS, 1.0f, 1.0f, false);
        final double d = blockState.getShape(level, pos).max(Direction.Axis.Y, 0.5, 0.5) + 0.03125;
        final double d2 = 2.0;
        final double d3 = 0.1875;
        final double d4 = 0.625;
        final RandomSource random = level.getRandom();
        for (int i = 0; i < 10; ++i) {
            final double d5 = random.nextGaussian() * 0.02;
            final double d6 = random.nextGaussian() * 0.02;
            final double d7 = random.nextGaussian() * 0.02;
            level.addParticle(ParticleTypes.COMPOSTER, pos.getX() + 0.1875 + 0.625 * random.nextFloat(), pos.getY() + d + random.nextFloat() * (1.0 - d), pos.getZ() + 0.1875 + 0.625 * random.nextFloat(), d5, d6, d7);
        }
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return ComposterBlock.SHAPES[state.getValue((Property<Integer>)ComposterBlock.LEVEL)];
    }
    
    @Override
    protected VoxelShape getInteractionShape(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return Shapes.block();
    }
    
    @Override
    public VoxelShape getCollisionShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return ComposterBlock.SHAPES[0];
    }
    
    @Override
    protected void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston) {
        if (state.getValue((Property<Integer>)ComposterBlock.LEVEL) == 7) {
            level.scheduleTick(pos, state.getBlock(), 20);
        }
    }
    
    @Override
    protected InteractionResult useItemOn(final ItemStack stack, final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final BlockHitResult hitResult) {
        final int levelValue = state.getValue((Property<Integer>)ComposterBlock.LEVEL);
        if (levelValue < 8 && ComposterBlock.COMPOSTABLES.containsKey(stack.getItem())) {
            if (levelValue < 7 && !level.isClientSide()) {
                final BlockState blockState = addItem(player, state, level, pos, stack);
                if (blockState == null) {
                    return InteractionResult.PASS;
                }
                level.levelEvent(1500, pos, (state != blockState) ? 1 : 0);
                player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
                stack.consume(1, player);
            }
            return InteractionResult.SUCCESS;
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }
    
    @Override
    protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
        final int levelValue = state.getValue((Property<Integer>)ComposterBlock.LEVEL);
        if (levelValue == 8) {
            extractProduce(player, state, level, pos);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }
    
    public static BlockState insertItem(final Entity entity, final BlockState state, final ServerLevel level, final ItemStack stack, final BlockPos pos) {
        final int levelValue = state.getValue((Property<Integer>)ComposterBlock.LEVEL);
        if (levelValue >= 7 || !ComposterBlock.COMPOSTABLES.containsKey(stack.getItem())) {
            return state;
        }
        final double rand = level.getRandom().nextDouble();
        BlockState blockState = null;
        blockState = addItem(entity, state, level, pos, stack, rand);
        if (blockState == null) {
            return state;
        }
        stack.shrink(1);
        return blockState;
    }
    
    public static BlockState extractProduce(final Entity entity, final BlockState state, final Level level, final BlockPos pos) {
        if (entity != null && !(entity instanceof Player)) {
            final BlockState emptyState = empty(entity, state, DummyGeneratorAccess.INSTANCE, pos);
            if (!CraftEventFactory.callEntityChangeBlockEvent(entity, pos, emptyState)) {
                return state;
            }
        }
        if (!level.isClientSide()) {
            final Vec3 vec3 = Vec3.atLowerCornerWithOffset(pos, 0.5, 1.01, 0.5).offsetRandomXZ(level.random, 0.7f);
            final ItemEntity itemEntity = new ItemEntity(level, vec3.x(), vec3.y(), vec3.z(), new ItemStack(Items.BONE_MEAL));
            itemEntity.setDefaultPickUpDelay();
            level.addFreshEntity(itemEntity);
        }
        final BlockState blockState = empty(entity, state, level, pos);
        level.playSound(null, pos, SoundEvents.COMPOSTER_EMPTY, SoundSource.BLOCKS, 1.0f, 1.0f);
        return blockState;
    }
    
    static BlockState empty(final Entity entity, final BlockState state, final LevelAccessor level, final BlockPos pos) {
        final BlockState blockState = ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)ComposterBlock.LEVEL, 0);
        level.setBlock(pos, blockState, 3);
        level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(entity, blockState));
        return blockState;
    }
    
    static BlockState addItem(final Entity entity, final BlockState state, final LevelAccessor level, final BlockPos pos, final ItemStack stack) {
        return addItem(entity, state, level, pos, stack, level.getRandom().nextDouble());
    }
    
    static BlockState addItem(final Entity entity, final BlockState state, final LevelAccessor level, final BlockPos pos, final ItemStack stack, final double rand) {
        final int levelValue = state.getValue((Property<Integer>)ComposterBlock.LEVEL);
        final float _float = ComposterBlock.COMPOSTABLES.getFloat(stack.getItem());
        boolean willRaiseLevel = (levelValue == 0 && _float > 0.0f) || rand < _float;
        CompostItemEvent event;
        if (entity == null) {
            event = new CompostItemEvent(CraftBlock.at(level, pos), stack.getBukkitStack(), willRaiseLevel);
        }
        else {
            event = new EntityCompostItemEvent(entity.getBukkitEntity(), CraftBlock.at(level, pos), stack.getBukkitStack(), willRaiseLevel);
        }
        if (!event.callEvent()) {
            return null;
        }
        willRaiseLevel = event.willRaiseLevel();
        if (!willRaiseLevel) {
            return state;
        }
        final int i = levelValue + 1;
        final BlockState blockState = ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)ComposterBlock.LEVEL, i);
        if (entity != null && !CraftEventFactory.callEntityChangeBlockEvent(entity, pos, blockState)) {
            return null;
        }
        level.setBlock(pos, blockState, 3);
        level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(entity, blockState));
        if (i == 7) {
            level.scheduleTick(pos, state.getBlock(), 20);
        }
        return blockState;
    }
    
    @Override
    protected void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (state.getValue((Property<Integer>)ComposterBlock.LEVEL) == 7) {
            level.setBlock(pos, ((StateHolder<O, BlockState>)state).cycle((Property<Comparable>)ComposterBlock.LEVEL), 3);
            level.playSound(null, pos, SoundEvents.COMPOSTER_READY, SoundSource.BLOCKS, 1.0f, 1.0f);
        }
    }
    
    @Override
    protected boolean hasAnalogOutputSignal(final BlockState state) {
        return true;
    }
    
    @Override
    protected int getAnalogOutputSignal(final BlockState state, final Level level, final BlockPos pos, final Direction direction) {
        return state.getValue((Property<Integer>)ComposterBlock.LEVEL);
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ComposterBlock.LEVEL);
    }
    
    @Override
    protected boolean isPathfindable(final BlockState state, final PathComputationType pathComputationType) {
        return false;
    }
    
    @Override
    public WorldlyContainer getContainer(final BlockState state, final LevelAccessor level, final BlockPos pos) {
        final int levelValue = state.getValue((Property<Integer>)ComposterBlock.LEVEL);
        if (levelValue == 8) {
            return new OutputContainer(state, level, pos, new ItemStack(Items.BONE_MEAL));
        }
        return (levelValue < 7) ? new InputContainer(state, level, pos) : new EmptyContainer(level, pos);
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(ComposterBlock::new);
        LEVEL = BlockStateProperties.LEVEL_COMPOSTER;
        COMPOSTABLES = new Object2FloatOpenHashMap<ItemLike>();
        SHAPES = Util.make(() -> {
            final VoxelShape[] voxelShapes = Block.boxes(8, i -> Shapes.join(Shapes.block(), Block.column(12.0, Math.clamp(1 + i * 2, 2, 16), 16.0), BooleanOp.ONLY_FIRST));
            voxelShapes[8] = voxelShapes[7];
            return voxelShapes;
        });
    }
    
    public static class EmptyContainer extends SimpleContainer implements WorldlyContainer
    {
        public EmptyContainer(final LevelAccessor levelAccessor, final BlockPos blockPos) {
            super(0);
            super.bukkitOwner = new CraftBlockInventoryHolder(levelAccessor, blockPos, this);
        }
        
        @Override
        public boolean stillValid() {
            return false;
        }
        
        @Override
        public int[] getSlotsForFace(final Direction side) {
            return new int[0];
        }
        
        @Override
        public boolean canPlaceItemThroughFace(final int index, final ItemStack stack, final Direction direction) {
            return false;
        }
        
        @Override
        public boolean canTakeItemThroughFace(final int index, final ItemStack stack, final Direction direction) {
            return false;
        }
    }
    
    public static class InputContainer extends SimpleContainer implements WorldlyContainer
    {
        private final BlockState state;
        private final LevelAccessor level;
        private final BlockPos pos;
        private boolean changed;
        
        public InputContainer(final BlockState state, final LevelAccessor level, final BlockPos pos) {
            super(1);
            super.bukkitOwner = new CraftBlockInventoryHolder(level, pos, this);
            this.state = state;
            this.level = level;
            this.pos = pos;
        }
        
        @Override
        public boolean stillValid() {
            return false;
        }
        
        @Override
        public int getMaxStackSize() {
            return 1;
        }
        
        @Override
        public int[] getSlotsForFace(final Direction side) {
            return (side == Direction.UP) ? new int[] { 0 } : new int[0];
        }
        
        @Override
        public boolean canPlaceItemThroughFace(final int index, final ItemStack stack, final Direction direction) {
            return !this.changed && direction == Direction.UP && ComposterBlock.COMPOSTABLES.containsKey(stack.getItem());
        }
        
        @Override
        public boolean canTakeItemThroughFace(final int index, final ItemStack stack, final Direction direction) {
            return false;
        }
        
        @Override
        public void setChanged() {
            final ItemStack item = this.getItem(0);
            if (!item.isEmpty()) {
                this.changed = true;
                final BlockState blockState = ComposterBlock.addItem(null, this.state, this.level, this.pos, item);
                if (blockState == null) {
                    return;
                }
                this.level.levelEvent(1500, this.pos, (blockState != this.state) ? 1 : 0);
                this.removeItemNoUpdate(0);
            }
        }
    }
    
    public static class OutputContainer extends SimpleContainer implements WorldlyContainer
    {
        private final BlockState state;
        private final LevelAccessor level;
        private final BlockPos pos;
        private boolean changed;
        
        public OutputContainer(final BlockState state, final LevelAccessor level, final BlockPos pos, final ItemStack stack) {
            super(new ItemStack[] { stack });
            super.bukkitOwner = new CraftBlockInventoryHolder(level, pos, this);
            this.state = state;
            this.level = level;
            this.pos = pos;
        }
        
        @Override
        public boolean stillValid() {
            return false;
        }
        
        @Override
        public int getMaxStackSize() {
            return 1;
        }
        
        @Override
        public int[] getSlotsForFace(final Direction side) {
            return (side == Direction.DOWN) ? new int[] { 0 } : new int[0];
        }
        
        @Override
        public boolean canPlaceItemThroughFace(final int index, final ItemStack stack, final Direction direction) {
            return false;
        }
        
        @Override
        public boolean canTakeItemThroughFace(final int index, final ItemStack stack, final Direction direction) {
            return !this.changed && direction == Direction.DOWN && stack.is(Items.BONE_MEAL);
        }
        
        @Override
        public void setChanged() {
            if (this.isEmpty()) {
                ComposterBlock.empty(null, this.state, this.level, this.pos);
                this.changed = true;
            }
            else {
                this.level.setBlock(this.pos, this.state, 3);
                this.changed = false;
            }
        }
    }
}
