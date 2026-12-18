// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.block.sounds.AmbientDesertBlockSoundsPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.util.ColorRGBA;
import com.mojang.serialization.MapCodec;

public class SandBlock extends ColoredFallingBlock
{
    public static final MapCodec<SandBlock> CODEC;
    
    @Override
    public MapCodec<SandBlock> codec() {
        return SandBlock.CODEC;
    }
    
    public SandBlock(final ColorRGBA dustColor, final Properties properties) {
        super(dustColor, properties);
    }
    
    @Override
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        super.animateTick(state, level, pos, random);
        AmbientDesertBlockSoundsPlayer.playAmbientSandSounds(level, pos, random);
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(ColorRGBA.CODEC.fieldOf("falling_dust_color").forGetter(sandBlock -> sandBlock.dustColor), BlockBehaviour.propertiesCodec()).apply(instance, SandBlock::new));
    }
}
