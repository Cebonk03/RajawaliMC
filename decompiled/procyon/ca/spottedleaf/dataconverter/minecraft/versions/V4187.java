// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.converters.attributes.ConverterEntityAttributesBaseValueUpdater;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V4187
{
    private static final int VERSION = 4187;
    
    public static void register() {
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:villager", new ConverterEntityAttributesBaseValueUpdater(4187, "minecraft:follow_range", curr -> (curr == 48.0) ? 16.0 : curr));
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:bee", new ConverterEntityAttributesBaseValueUpdater(4187, "minecraft:follow_range", curr -> (curr == 48.0) ? 16.0 : curr));
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:allay", new ConverterEntityAttributesBaseValueUpdater(4187, "minecraft:follow_range", curr -> (curr == 48.0) ? 16.0 : curr));
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:llama", new ConverterEntityAttributesBaseValueUpdater(4187, "minecraft:follow_range", curr -> (curr == 48.0) ? 16.0 : curr));
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:piglin_brute", new ConverterEntityAttributesBaseValueUpdater(4187, "minecraft:follow_range", curr -> (curr == 16.0) ? 12.0 : curr));
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:warden", new ConverterEntityAttributesBaseValueUpdater(4187, "minecraft:follow_range", curr -> (curr == 16.0) ? 24.0 : curr));
    }
    
    private V4187() {
    }
}
