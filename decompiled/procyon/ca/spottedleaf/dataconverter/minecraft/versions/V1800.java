// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import java.util.HashMap;
import com.google.common.collect.ImmutableMap;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.datatypes.DataWalker;
import ca.spottedleaf.dataconverter.minecraft.walkers.itemstack.DataWalkerItemLists;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import java.util.function.Function;
import ca.spottedleaf.dataconverter.minecraft.converters.itemname.ConverterAbstractItemRename;
import java.util.Objects;
import java.util.Map;

public final class V1800
{
    private static final int VERSION = 1800;
    public static final Map<String, String> RENAMED_ITEM_IDS;
    
    public static void register() {
        final int version = 1800;
        final Map<String, String> renamed_ITEM_IDS = V1800.RENAMED_ITEM_IDS;
        Objects.requireNonNull(renamed_ITEM_IDS);
        ConverterAbstractItemRename.register(version, (Function<String, String>)renamed_ITEM_IDS::get);
        MCTypeRegistry.ENTITY.addWalker(1800, "minecraft:pillager", new DataWalkerItemLists(new String[] { "Inventory" }));
    }
    
    private V1800() {
    }
    
    static {
        RENAMED_ITEM_IDS = new HashMap<String, String>(ImmutableMap.builder().put("minecraft:cactus_green", "minecraft:green_dye").put("minecraft:rose_red", "minecraft:red_dye").put("minecraft:dandelion_yellow", "minecraft:yellow_dye").build());
    }
}
