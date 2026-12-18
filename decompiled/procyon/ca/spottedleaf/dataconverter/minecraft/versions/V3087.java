// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.datatypes.IDDataType;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import java.util.function.IntFunction;
import ca.spottedleaf.dataconverter.minecraft.converters.entity.ConverterEntityToVariant;
import java.util.Objects;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;

public final class V3087
{
    private static final int VERSION = 3087;
    private static final Int2ObjectOpenHashMap<String> FROG_ID_CONVERSION;
    
    public static void register() {
        final IDDataType entity = MCTypeRegistry.ENTITY;
        final String id = "minecraft:frog";
        final int toVersion = 3087;
        final String path = "Variant";
        final Int2ObjectOpenHashMap<String> frog_ID_CONVERSION = V3087.FROG_ID_CONVERSION;
        Objects.requireNonNull(frog_ID_CONVERSION);
        entity.addConverterForId(id, new ConverterEntityToVariant(toVersion, path, (IntFunction<String>)frog_ID_CONVERSION::get));
    }
    
    private V3087() {
    }
    
    static {
        (FROG_ID_CONVERSION = new Int2ObjectOpenHashMap<String>()).put(0, "minecraft:temperate");
        V3087.FROG_ID_CONVERSION.put(1, "minecraft:warm");
        V3087.FROG_ID_CONVERSION.put(2, "minecraft:cold");
    }
}
