// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.item.DyeColor;
import com.mojang.serialization.MapCodec;

public class StainedGlassPaneBlock extends IronBarsBlock implements BeaconBeamBlock
{
    public static final MapCodec<StainedGlassPaneBlock> CODEC;
    private final DyeColor color;
    
    @Override
    public MapCodec<StainedGlassPaneBlock> codec() {
        return StainedGlassPaneBlock.CODEC;
    }
    
    public StainedGlassPaneBlock(final DyeColor color, final Properties properties) {
        super(properties);
        this.color = color;
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue((Property<Comparable>)CrossCollisionBlock.NORTH, false)).setValue((Property<Comparable>)CrossCollisionBlock.EAST, false)).setValue((Property<Comparable>)CrossCollisionBlock.SOUTH, false)).setValue((Property<Comparable>)CrossCollisionBlock.WEST, false)).setValue((Property<Comparable>)CrossCollisionBlock.WATERLOGGED, false));
    }
    
    @Override
    public DyeColor getColor() {
        return this.color;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(DyeColor.CODEC.fieldOf("color").forGetter(StainedGlassPaneBlock::getColor), BlockBehaviour.propertiesCodec()).apply(instance, StainedGlassPaneBlock::new));
    }
}
