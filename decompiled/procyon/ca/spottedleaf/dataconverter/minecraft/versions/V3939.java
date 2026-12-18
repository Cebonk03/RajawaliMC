// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import java.util.Set;
import ca.spottedleaf.dataconverter.minecraft.converters.leveldat.ConverterRemoveFeatureFlag;
import java.util.Collection;
import java.util.HashSet;
import java.util.Arrays;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V3939
{
    private static final int VERSION = 3939;
    
    public static void register() {
        MCTypeRegistry.LIGHTWEIGHT_LEVEL.addStructureConverter(new ConverterRemoveFeatureFlag(3939, new HashSet<String>(Arrays.asList("minecraft:update_1_21"))));
    }
    
    private V3939() {
    }
}
