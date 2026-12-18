// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.item.DyeColor;
import com.mojang.serialization.MapCodec;

public class StainedGlassBlock extends TransparentBlock implements BeaconBeamBlock
{
    public static final MapCodec<StainedGlassBlock> CODEC;
    private final DyeColor color;
    
    public MapCodec<StainedGlassBlock> codec() {
        return StainedGlassBlock.CODEC;
    }
    
    public StainedGlassBlock(final DyeColor color, final Properties properties) {
        super(properties);
        this.color = color;
    }
    
    @Override
    public DyeColor getColor() {
        return this.color;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(DyeColor.CODEC.fieldOf("color").forGetter(StainedGlassBlock::getColor), BlockBehaviour.propertiesCodec()).apply(instance, StainedGlassBlock::new));
    }
}
