// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.util.Mth;
import com.mojang.datafixers.DataFixUtils;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelReader;
import java.util.Optional;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.util.RandomSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.item.Item;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import com.mojang.serialization.MapCodec;

public class StemBlock extends VegetationBlock implements BonemealableBlock
{
    public static final MapCodec<StemBlock> CODEC;
    public static final int MAX_AGE = 7;
    public static final IntegerProperty AGE;
    private static final VoxelShape[] SHAPES;
    private final ResourceKey<Block> fruit;
    private final ResourceKey<Block> attachedStem;
    private final ResourceKey<Item> seed;
    
    public MapCodec<StemBlock> codec() {
        return StemBlock.CODEC;
    }
    
    protected StemBlock(final ResourceKey<Block> fruit, final ResourceKey<Block> attachedStem, final ResourceKey<Item> seed, final Properties properties) {
        super(properties);
        this.fruit = fruit;
        this.attachedStem = attachedStem;
        this.seed = seed;
        this.registerDefaultState(((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue((Property<Comparable>)StemBlock.AGE, 0));
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return StemBlock.SHAPES[state.getValue((Property<Integer>)StemBlock.AGE)];
    }
    
    @Override
    protected boolean mayPlaceOn(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return state.is(Blocks.FARMLAND);
    }
    
    @Override
    protected void randomTick(BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (level.getRawBrightness(pos, 0) >= 9) {
            final float growthSpeed = CropBlock.getGrowthSpeed(this, level, pos);
            if (random.nextFloat() < ((this == Blocks.PUMPKIN_STEM) ? level.spigotConfig.pumpkinModifier : level.spigotConfig.melonModifier) / (100.0 * Math.floor(25.0f / growthSpeed + 1.0f))) {
                final int ageValue = state.getValue((Property<Integer>)StemBlock.AGE);
                if (ageValue < 7) {
                    state = ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)StemBlock.AGE, ageValue + 1);
                    CraftEventFactory.handleBlockGrowEvent(level, pos, state, 2);
                }
                else {
                    final Direction randomDirection = Direction.Plane.HORIZONTAL.getRandomDirection(random);
                    final BlockPos blockPos = pos.relative(randomDirection);
                    final BlockState blockState = level.getBlockState(blockPos.below());
                    if (level.getBlockState(blockPos).isAir() && (blockState.is(Blocks.FARMLAND) || blockState.is(BlockTags.DIRT))) {
                        final Registry<Block> registry = level.registryAccess().lookupOrThrow((ResourceKey<? extends Registry<? extends Block>>)Registries.BLOCK);
                        final Optional<Block> optional = registry.getOptional(this.fruit);
                        final Optional<Block> optional2 = registry.getOptional(this.attachedStem);
                        if (optional.isPresent() && optional2.isPresent()) {
                            if (!CraftEventFactory.handleBlockGrowEvent(level, blockPos, optional.get().defaultBlockState(), 3)) {
                                return;
                            }
                            level.setBlockAndUpdate(pos, ((StateHolder<O, BlockState>)optional2.get().defaultBlockState()).setValue(HorizontalDirectionalBlock.FACING, randomDirection));
                        }
                    }
                }
            }
        }
    }
    
    @Override
    protected ItemStack getCloneItemStack(final LevelReader level, final BlockPos pos, final BlockState state, final boolean includeData) {
        return new ItemStack(DataFixUtils.orElse((Optional<? extends StemBlock>)level.registryAccess().lookupOrThrow((ResourceKey<? extends Registry<? extends Item>>)Registries.ITEM).getOptional(this.seed), this));
    }
    
    @Override
    public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state) {
        return state.getValue((Property<Integer>)StemBlock.AGE) != 7;
    }
    
    @Override
    public boolean isBonemealSuccess(final Level level, final RandomSource random, final BlockPos pos, final BlockState state) {
        return true;
    }
    
    @Override
    public void performBonemeal(final ServerLevel level, final RandomSource random, final BlockPos pos, final BlockState state) {
        final int min = Math.min(7, state.getValue((Property<Integer>)StemBlock.AGE) + Mth.nextInt(level.random, 2, 5));
        final BlockState blockState = ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)StemBlock.AGE, min);
        CraftEventFactory.handleBlockGrowEvent(level, pos, blockState, 2);
        if (min == 7) {
            blockState.randomTick(level, pos, level.random);
        }
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(StemBlock.AGE);
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(ResourceKey.codec((ResourceKey<? extends Registry<Object>>)Registries.BLOCK).fieldOf("fruit").forGetter(stemBlock -> stemBlock.fruit), ResourceKey.codec((ResourceKey<? extends Registry<Object>>)Registries.BLOCK).fieldOf("attached_stem").forGetter(stemBlock -> stemBlock.attachedStem), ResourceKey.codec((ResourceKey<? extends Registry<Object>>)Registries.ITEM).fieldOf("seed").forGetter(stemBlock -> stemBlock.seed), BlockBehaviour.propertiesCodec()).apply(instance, StemBlock::new));
        AGE = BlockStateProperties.AGE_7;
        SHAPES = Block.boxes(7, i -> Block.column(2.0, 0.0, 2 + i * 2));
    }
}
