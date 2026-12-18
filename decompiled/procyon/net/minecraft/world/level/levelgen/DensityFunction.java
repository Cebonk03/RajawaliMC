// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen;

import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.minecraft.world.level.levelgen.blending.Blender;
import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.core.Holder;
import com.mojang.serialization.Codec;

public interface DensityFunction
{
    public static final Codec<DensityFunction> DIRECT_CODEC = DensityFunctions.DIRECT_CODEC;
    public static final Codec<Holder<DensityFunction>> CODEC = RegistryFileCodec.create(Registries.DENSITY_FUNCTION, DensityFunction.DIRECT_CODEC);
    public static final Codec<DensityFunction> HOLDER_HELPER_CODEC = DensityFunction.CODEC.xmap((Function<? super Holder<DensityFunction>, ? extends DensityFunction>)DensityFunctions.HolderHolder::new, holder -> {
        Holder<DensityFunction> function = null;
        if (holder instanceof final DensityFunctions.HolderHolder holderHolder) {
            function = holderHolder.function();
        }
        else {
            new(net.minecraft.core.Holder.Direct.class)();
            new Holder.Direct(holder);
        }
        return function;
    });
    
    double compute(final FunctionContext p0);
    
    void fillArray(final double[] p0, final ContextProvider p1);
    
    DensityFunction mapAll(final Visitor p0);
    
    double minValue();
    
    double maxValue();
    
    KeyDispatchDataCodec<? extends DensityFunction> codec();
    
    default DensityFunction clamp(final double minValue, final double maxValue) {
        return new DensityFunctions.Clamp(this, minValue, maxValue);
    }
    
    default DensityFunction abs() {
        return DensityFunctions.map(this, DensityFunctions.Mapped.Type.ABS);
    }
    
    default DensityFunction square() {
        return DensityFunctions.map(this, DensityFunctions.Mapped.Type.SQUARE);
    }
    
    default DensityFunction cube() {
        return DensityFunctions.map(this, DensityFunctions.Mapped.Type.CUBE);
    }
    
    default DensityFunction halfNegative() {
        return DensityFunctions.map(this, DensityFunctions.Mapped.Type.HALF_NEGATIVE);
    }
    
    default DensityFunction quarterNegative() {
        return DensityFunctions.map(this, DensityFunctions.Mapped.Type.QUARTER_NEGATIVE);
    }
    
    default DensityFunction invert() {
        return DensityFunctions.map(this, DensityFunctions.Mapped.Type.INVERT);
    }
    
    default DensityFunction squeeze() {
        return DensityFunctions.map(this, DensityFunctions.Mapped.Type.SQUEEZE);
    }
    
    public interface FunctionContext
    {
        int blockX();
        
        int blockY();
        
        int blockZ();
        
        default Blender getBlender() {
            return Blender.empty();
        }
    }
    
    record NoiseHolder(Holder<NormalNoise.NoiseParameters> noiseData, NormalNoise noise) {
        public static final Codec<NoiseHolder> CODEC;
        
        public NoiseHolder(final Holder<NormalNoise.NoiseParameters> noiseData) {
            this(noiseData, null);
        }
        
        public double getValue(final double x, final double y, final double z) {
            return (this.noise == null) ? 0.0 : this.noise.getValue(x, y, z);
        }
        
        public double maxValue() {
            return (this.noise == null) ? 2.0 : this.noise.maxValue();
        }
        
        static {
            CODEC = NormalNoise.NoiseParameters.CODEC.xmap(holder -> new NoiseHolder(holder, null), (Function<? super NoiseHolder, ? extends Holder<NormalNoise.NoiseParameters>>)NoiseHolder::noiseData);
        }
    }
    
    public interface SimpleFunction extends DensityFunction
    {
        default void fillArray(final double[] array, final ContextProvider contextProvider) {
            contextProvider.fillAllDirectly(array, this);
        }
        
        default DensityFunction mapAll(final Visitor visitor) {
            return visitor.apply(this);
        }
    }
    
    record SinglePointContext(int blockX, int blockY, int blockZ) implements FunctionContext {}
    
    public interface Visitor
    {
        DensityFunction apply(final DensityFunction p0);
        
        default NoiseHolder visitNoise(final NoiseHolder noiseHolder) {
            return noiseHolder;
        }
    }
    
    public interface ContextProvider
    {
        FunctionContext forIndex(final int p0);
        
        void fillAllDirectly(final double[] p0, final DensityFunction p1);
    }
}
