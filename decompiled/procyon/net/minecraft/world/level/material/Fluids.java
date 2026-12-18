// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.material;

import com.google.common.collect.UnmodifiableIterator;
import java.util.Iterator;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

public class Fluids
{
    public static final Fluid EMPTY;
    public static final FlowingFluid FLOWING_WATER;
    public static final FlowingFluid WATER;
    public static final FlowingFluid FLOWING_LAVA;
    public static final FlowingFluid LAVA;
    
    private static <T extends Fluid> T register(final String key, final T fluid) {
        return Registry.register(BuiltInRegistries.FLUID, key, fluid);
    }
    
    static {
        EMPTY = register("empty", new EmptyFluid());
        FLOWING_WATER = register("flowing_water", new WaterFluid.Flowing());
        WATER = register("water", new WaterFluid.Source());
        FLOWING_LAVA = register("flowing_lava", new LavaFluid.Flowing());
        LAVA = register("lava", new LavaFluid.Source());
        for (final Fluid fluid : BuiltInRegistries.FLUID) {
            for (final FluidState fluidState : fluid.getStateDefinition().getPossibleStates()) {
                Fluid.FLUID_STATE_REGISTRY.add(fluidState);
            }
        }
    }
}
