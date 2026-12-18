// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import java.util.function.Function;
import java.util.Objects;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import com.mojang.serialization.Codec;
import java.util.Map;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import com.mojang.serialization.MapCodec;

public class SkullBlock extends AbstractSkullBlock
{
    public static final MapCodec<SkullBlock> CODEC;
    public static final int MAX;
    private static final int ROTATIONS;
    public static final IntegerProperty ROTATION;
    private static final VoxelShape SHAPE;
    private static final VoxelShape SHAPE_PIGLIN;
    
    public MapCodec<? extends SkullBlock> codec() {
        return SkullBlock.CODEC;
    }
    
    protected SkullBlock(final Type type, final Properties properties) {
        super(type, properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)this.defaultBlockState()).setValue((Property<Comparable>)SkullBlock.ROTATION, 0));
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return (this.getType() == Types.PIGLIN) ? SkullBlock.SHAPE_PIGLIN : SkullBlock.SHAPE;
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        return ((StateHolder<O, BlockState>)super.getStateForPlacement(context)).setValue((Property<Comparable>)SkullBlock.ROTATION, RotationSegment.convertToSegment(context.getRotation()));
    }
    
    @Override
    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        return ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)SkullBlock.ROTATION, rotation.rotate(state.getValue((Property<Integer>)SkullBlock.ROTATION), SkullBlock.ROTATIONS));
    }
    
    @Override
    protected BlockState mirror(final BlockState state, final Mirror mirror) {
        return ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)SkullBlock.ROTATION, mirror.mirror(state.getValue((Property<Integer>)SkullBlock.ROTATION), SkullBlock.ROTATIONS));
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(SkullBlock.ROTATION);
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Type.CODEC.fieldOf("kind").forGetter(AbstractSkullBlock::getType), BlockBehaviour.propertiesCodec()).apply(instance, SkullBlock::new));
        MAX = RotationSegment.getMaxSegmentIndex();
        ROTATIONS = SkullBlock.MAX + 1;
        ROTATION = BlockStateProperties.ROTATION_16;
        SHAPE = Block.column(8.0, 0.0, 8.0);
        SHAPE_PIGLIN = Block.column(10.0, 0.0, 8.0);
    }
    
    public interface Type extends StringRepresentable
    {
        public static final Map<String, Type> TYPES = new Object2ObjectArrayMap<String, Type>();
        public static final Codec<Type> CODEC = Codec.stringResolver((Function<Type, String>)toString, (Function<String, Type>)types::get);
        
        default static {
            final Function<E, String> toString = StringRepresentable::getSerializedName;
            final Map<String, Type> types = Type.TYPES;
            Objects.requireNonNull(types);
        }
    }
    
    public enum Types implements Type
    {
        SKELETON("skeleton"), 
        WITHER_SKELETON("wither_skeleton"), 
        PLAYER("player"), 
        ZOMBIE("zombie"), 
        CREEPER("creeper"), 
        PIGLIN("piglin"), 
        DRAGON("dragon");
        
        private final String name;
        
        private Types(final String name) {
            this.name = name;
            Types.TYPES.put(name, this);
        }
        
        @Override
        public String getSerializedName() {
            return this.name;
        }
    }
}
