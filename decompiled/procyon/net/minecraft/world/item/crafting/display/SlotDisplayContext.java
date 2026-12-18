// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.crafting.display;

import net.minecraft.util.context.ContextMap;
import net.minecraft.world.level.Level;
import net.minecraft.util.context.ContextKeySet;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.block.entity.FuelValues;
import net.minecraft.util.context.ContextKey;

public class SlotDisplayContext
{
    public static final ContextKey<FuelValues> FUEL_VALUES;
    public static final ContextKey<HolderLookup.Provider> REGISTRIES;
    public static final ContextKeySet CONTEXT;
    
    public static ContextMap fromLevel(final Level level) {
        return new ContextMap.Builder().withParameter(SlotDisplayContext.FUEL_VALUES, level.fuelValues()).withParameter(SlotDisplayContext.REGISTRIES, level.registryAccess()).create(SlotDisplayContext.CONTEXT);
    }
    
    static {
        FUEL_VALUES = ContextKey.vanilla("fuel_values");
        REGISTRIES = ContextKey.vanilla("registries");
        CONTEXT = new ContextKeySet.Builder().optional(SlotDisplayContext.FUEL_VALUES).optional(SlotDisplayContext.REGISTRIES).build();
    }
}
