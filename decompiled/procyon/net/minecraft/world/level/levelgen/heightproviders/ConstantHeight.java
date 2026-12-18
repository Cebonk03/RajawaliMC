// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.heightproviders;

import java.util.function.Function;
import net.minecraft.world.level.levelgen.WorldGenerationContext;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import com.mojang.serialization.MapCodec;

public class ConstantHeight extends HeightProvider
{
    public static final ConstantHeight ZERO;
    public static final MapCodec<ConstantHeight> CODEC;
    private final VerticalAnchor value;
    
    public static ConstantHeight of(final VerticalAnchor value) {
        return new ConstantHeight(value);
    }
    
    private ConstantHeight(final VerticalAnchor value) {
        this.value = value;
    }
    
    public VerticalAnchor getValue() {
        return this.value;
    }
    
    @Override
    public int sample(final RandomSource random, final WorldGenerationContext context) {
        return this.value.resolveY(context);
    }
    
    @Override
    public HeightProviderType<?> getType() {
        return HeightProviderType.CONSTANT;
    }
    
    @Override
    public String toString() {
        return this.value.toString();
    }
    
    static {
        ZERO = new ConstantHeight(VerticalAnchor.absolute(0));
        CODEC = VerticalAnchor.CODEC.fieldOf("value").xmap((Function<? super VerticalAnchor, ? extends ConstantHeight>)ConstantHeight::new, (Function<? super ConstantHeight, ? extends VerticalAnchor>)ConstantHeight::getValue);
    }
}
