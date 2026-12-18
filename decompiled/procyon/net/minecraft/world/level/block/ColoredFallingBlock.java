// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.util.ColorRGBA;
import com.mojang.serialization.MapCodec;

public class ColoredFallingBlock extends FallingBlock
{
    public static final MapCodec<ColoredFallingBlock> CODEC;
    protected final ColorRGBA dustColor;
    
    public MapCodec<? extends ColoredFallingBlock> codec() {
        return ColoredFallingBlock.CODEC;
    }
    
    public ColoredFallingBlock(final ColorRGBA dustColor, final Properties properties) {
        super(properties);
        this.dustColor = dustColor;
    }
    
    @Override
    public int getDustColor(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return this.dustColor.rgba();
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(ColorRGBA.CODEC.fieldOf("falling_dust_color").forGetter(coloredFallingBlock -> coloredFallingBlock.dustColor), BlockBehaviour.propertiesCodec()).apply(instance, ColoredFallingBlock::new));
    }
}
