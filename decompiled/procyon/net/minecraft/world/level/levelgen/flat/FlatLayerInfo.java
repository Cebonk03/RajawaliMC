// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.flat;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.world.level.block.Blocks;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Block;
import com.mojang.serialization.Codec;

public class FlatLayerInfo
{
    public static final Codec<FlatLayerInfo> CODEC;
    private final Block block;
    private final int height;
    
    public FlatLayerInfo(final int height, final Block block) {
        this.height = height;
        this.block = block;
    }
    
    public int getHeight() {
        return this.height;
    }
    
    public BlockState getBlockState() {
        return this.block.defaultBlockState();
    }
    
    public FlatLayerInfo heightLimited(final int height) {
        return (this.height > height) ? new FlatLayerInfo(height, this.block) : this;
    }
    
    @Override
    public String toString() {
        return ((this.height != 1) ? ("" + this.height) : "") + String.valueOf(BuiltInRegistries.BLOCK.getKey(this.block));
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.intRange(0, 4064).fieldOf("height").forGetter(FlatLayerInfo::getHeight), BuiltInRegistries.BLOCK.byNameCodec().fieldOf("block").orElse(Blocks.AIR).forGetter(flatLayerInfo -> flatLayerInfo.getBlockState().getBlock())).apply(instance, FlatLayerInfo::new));
    }
}
