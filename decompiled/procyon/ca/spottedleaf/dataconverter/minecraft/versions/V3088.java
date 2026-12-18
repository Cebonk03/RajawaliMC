// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.converters.chunk.ConverterAddBlendingData;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V3088
{
    private static final int VERSION = 3088;
    
    public static void register() {
        MCTypeRegistry.CHUNK.addStructureConverter(new ConverterAddBlendingData(3088));
    }
    
    private V3088() {
    }
}
