// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.converters.chunk.ConverterAddBlendingData;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V4185
{
    private static final int VERSION = 4185;
    
    public static void register() {
        MCTypeRegistry.CHUNK.addStructureConverter(new ConverterAddBlendingData(4185));
    }
    
    private V4185() {
    }
}
