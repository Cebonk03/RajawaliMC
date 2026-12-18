// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.phys.shapes.Shapes;
import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.block.state.StateDefinition;
import com.mojang.datafixers.DataFixUtils;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;
import java.util.Optional;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.item.Item;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.phys.shapes.VoxelShape;
import java.util.Map;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import com.mojang.serialization.MapCodec;

public class AttachedStemBlock extends VegetationBlock
{
    public static final MapCodec<AttachedStemBlock> CODEC;
    public static final EnumProperty<Direction> FACING;
    private static final Map<Direction, VoxelShape> SHAPES;
    private final ResourceKey<Block> fruit;
    private final ResourceKey<Block> stem;
    private final ResourceKey<Item> seed;
    
    public MapCodec<AttachedStemBlock> codec() {
        return AttachedStemBlock.CODEC;
    }
    
    protected AttachedStemBlock(final ResourceKey<Block> stem, final ResourceKey<Block> fruit, final ResourceKey<Item> seed, final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue(AttachedStemBlock.FACING, Direction.NORTH));
        this.stem = stem;
        this.fruit = fruit;
        this.seed = seed;
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return AttachedStemBlock.SHAPES.get(state.getValue(AttachedStemBlock.FACING));
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        if (!neighborState.is(this.fruit) && direction == state.getValue(AttachedStemBlock.FACING)) {
            final Optional<Block> optional = level.registryAccess().lookupOrThrow((ResourceKey<? extends Registry<? extends Block>>)Registries.BLOCK).getOptional(this.stem);
            if (optional.isPresent()) {
                return ((StateHolder<O, BlockState>)optional.get().defaultBlockState()).trySetValue((Property<Comparable>)StemBlock.AGE, 7);
            }
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    @Override
    protected boolean mayPlaceOn(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return state.is(Blocks.FARMLAND);
    }
    
    @Override
    protected ItemStack getCloneItemStack(final LevelReader level, final BlockPos pos, final BlockState state, final boolean includeData) {
        return new ItemStack(DataFixUtils.orElse((Optional<? extends AttachedStemBlock>)level.registryAccess().lookupOrThrow((ResourceKey<? extends Registry<? extends Item>>)Registries.ITEM).getOptional(this.seed), this));
    }
    
    @Override
    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        return ((StateHolder<O, BlockState>)state).setValue(AttachedStemBlock.FACING, rotation.rotate(state.getValue(AttachedStemBlock.FACING)));
    }
    
    @Override
    protected BlockState mirror(final BlockState state, final Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(AttachedStemBlock.FACING)));
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AttachedStemBlock.FACING);
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(ResourceKey.codec((ResourceKey<? extends Registry<Object>>)Registries.BLOCK).fieldOf("fruit").forGetter(attachedStemBlock -> attachedStemBlock.fruit), ResourceKey.codec((ResourceKey<? extends Registry<Object>>)Registries.BLOCK).fieldOf("stem").forGetter(attachedStemBlock -> attachedStemBlock.stem), ResourceKey.codec((ResourceKey<? extends Registry<Object>>)Registries.ITEM).fieldOf("seed").forGetter(attachedStemBlock -> attachedStemBlock.seed), BlockBehaviour.propertiesCodec()).apply(instance, AttachedStemBlock::new));
        FACING = HorizontalDirectionalBlock.FACING;
        SHAPES = Shapes.rotateHorizontal(Block.boxZ(4.0, 0.0, 10.0, 0.0, 10.0));
    }
}
