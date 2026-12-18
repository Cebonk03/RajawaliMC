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

public class WoolCarpetBlock extends CarpetBlock
{
    public static final MapCodec<WoolCarpetBlock> CODEC;
    private final DyeColor color;
    
    @Override
    public MapCodec<WoolCarpetBlock> codec() {
        return WoolCarpetBlock.CODEC;
    }
    
    protected WoolCarpetBlock(final DyeColor color, final Properties properties) {
        super(properties);
        this.color = color;
    }
    
    public DyeColor getColor() {
        return this.color;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(DyeColor.CODEC.fieldOf("color").forGetter(WoolCarpetBlock::getColor), BlockBehaviour.propertiesCodec()).apply(instance, WoolCarpetBlock::new));
    }
}
