// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.rootplacers;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.serialization.MapCodec;

public class RootPlacerType<P extends RootPlacer>
{
    public static final RootPlacerType<MangroveRootPlacer> MANGROVE_ROOT_PLACER;
    private final MapCodec<P> codec;
    
    private static <P extends RootPlacer> RootPlacerType<P> register(final String name, final MapCodec<P> codec) {
        return Registry.register(BuiltInRegistries.ROOT_PLACER_TYPE, name, new RootPlacerType<P>(codec));
    }
    
    private RootPlacerType(final MapCodec<P> codec) {
        this.codec = codec;
    }
    
    public MapCodec<P> codec() {
        return this.codec;
    }
    
    static {
        MANGROVE_ROOT_PLACER = register("mangrove_root_placer", MangroveRootPlacer.CODEC);
    }
}
