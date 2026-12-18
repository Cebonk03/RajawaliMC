// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.converters.chunk.ConverterRenameStatus;
import java.util.HashMap;
import java.util.Map;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V3450
{
    private static final int VERSION = 3450;
    
    public static void register() {
        MCTypeRegistry.CHUNK.addStructureConverter(new ConverterRenameStatus(3450, new HashMap<Object, String>((Map<? extends K, ? extends String>)Map.of("minecraft:liquid_carvers", "minecraft:carvers", "minecraft:heightmaps", "minecraft:spawn"))::get));
    }
    
    private V3450() {
    }
}
