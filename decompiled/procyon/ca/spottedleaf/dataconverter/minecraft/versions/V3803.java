// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.datatypes.IDDataType;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import java.util.function.Function;
import ca.spottedleaf.dataconverter.minecraft.converters.itemstack.ConverterEnchantmentsRename;
import java.util.Objects;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import java.util.HashMap;
import java.util.Map;

public final class V3803
{
    private static final int VERSION = 3803;
    
    public static void register() {
        final Map<String, String> renames = new HashMap<String, String>((Map<? extends String, ? extends String>)Map.of("minecraft:sweeping", "minecraft:sweeping_edge"));
        final IDDataType item_STACK = MCTypeRegistry.ITEM_STACK;
        final int toVersion = 3803;
        final Map<String, String> obj = renames;
        Objects.requireNonNull((HashMap)obj);
        item_STACK.addStructureConverter(new ConverterEnchantmentsRename(toVersion, (Function<String, String>)obj::get));
    }
    
    private V3803() {
    }
}
