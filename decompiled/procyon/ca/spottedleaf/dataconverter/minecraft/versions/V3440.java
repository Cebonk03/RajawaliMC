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
import ca.spottedleaf.dataconverter.minecraft.converters.helpers.ConverterAbstractStringValueTypeRename;
import ca.spottedleaf.dataconverter.util.NamespaceUtil;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V3440
{
    private static final int VERSION = 3440;
    
    public static void register() {
        ConverterAbstractStringValueTypeRename.register(3440, MCTypeRegistry.MULTI_NOISE_BIOME_SOURCE_PARAMETER_LIST, in -> "minecraft:overworld_update_1_20".equals(NamespaceUtil.correctNamespace(in)) ? "minecraft:overworld" : null);
        MCTypeRegistry.LIGHTWEIGHT_LEVEL.addStructureConverter(new ConverterRemoveFeatureFlag(3440, new HashSet<String>(Arrays.asList("minecraft:update_1_20"))));
    }
    
    private V3440() {
    }
}
