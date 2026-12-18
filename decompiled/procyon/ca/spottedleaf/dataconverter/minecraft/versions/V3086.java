// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import java.util.HashMap;
import com.google.common.collect.ImmutableMap;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCDataType;
import ca.spottedleaf.dataconverter.minecraft.datatypes.IDDataType;
import java.util.function.Function;
import ca.spottedleaf.dataconverter.minecraft.converters.advancements.ConverterCriteriaRename;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import java.util.function.IntFunction;
import ca.spottedleaf.dataconverter.minecraft.converters.entity.ConverterEntityToVariant;
import java.util.Objects;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import java.util.Map;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;

public final class V3086
{
    private static final int VERSION = 3086;
    private static final Int2ObjectOpenHashMap<String> CAT_ID_CONVERSION;
    private static final Map<String, String> CAT_ADVANCEMENTS_CONVERSION;
    
    public static void register() {
        final IDDataType entity = MCTypeRegistry.ENTITY;
        final String id = "minecraft:cat";
        final int toVersion = 3086;
        final String path = "CatType";
        final Int2ObjectOpenHashMap<String> cat_ID_CONVERSION = V3086.CAT_ID_CONVERSION;
        Objects.requireNonNull(cat_ID_CONVERSION);
        entity.addConverterForId(id, new ConverterEntityToVariant(toVersion, path, (IntFunction<String>)cat_ID_CONVERSION::get));
        final MCDataType advancements = MCTypeRegistry.ADVANCEMENTS;
        final int toVersion2 = 3086;
        final String path2 = "minecraft:husbandry/complete_catalogue";
        final Map<String, String> cat_ADVANCEMENTS_CONVERSION = V3086.CAT_ADVANCEMENTS_CONVERSION;
        Objects.requireNonNull(cat_ADVANCEMENTS_CONVERSION);
        advancements.addStructureConverter(new ConverterCriteriaRename(toVersion2, path2, (Function<String, String>)cat_ADVANCEMENTS_CONVERSION::get));
    }
    
    private V3086() {
    }
    
    static {
        (CAT_ID_CONVERSION = new Int2ObjectOpenHashMap<String>()).defaultReturnValue("minecraft:tabby");
        V3086.CAT_ID_CONVERSION.put(0, "minecraft:tabby");
        V3086.CAT_ID_CONVERSION.put(1, "minecraft:black");
        V3086.CAT_ID_CONVERSION.put(2, "minecraft:red");
        V3086.CAT_ID_CONVERSION.put(3, "minecraft:siamese");
        V3086.CAT_ID_CONVERSION.put(4, "minecraft:british");
        V3086.CAT_ID_CONVERSION.put(5, "minecraft:calico");
        V3086.CAT_ID_CONVERSION.put(6, "minecraft:persian");
        V3086.CAT_ID_CONVERSION.put(7, "minecraft:ragdoll");
        V3086.CAT_ID_CONVERSION.put(8, "minecraft:white");
        V3086.CAT_ID_CONVERSION.put(9, "minecraft:jellie");
        V3086.CAT_ID_CONVERSION.put(10, "minecraft:all_black");
        CAT_ADVANCEMENTS_CONVERSION = new HashMap<String, String>(ImmutableMap.builder().put("textures/entity/cat/tabby.png", "minecraft:tabby").put("textures/entity/cat/black.png", "minecraft:black").put("textures/entity/cat/red.png", "minecraft:red").put("textures/entity/cat/siamese.png", "minecraft:siamese").put("textures/entity/cat/british_shorthair.png", "minecraft:british").put("textures/entity/cat/calico.png", "minecraft:calico").put("textures/entity/cat/persian.png", "minecraft:persian").put("textures/entity/cat/ragdoll.png", "minecraft:ragdoll").put("textures/entity/cat/white.png", "minecraft:white").put("textures/entity/cat/jellie.png", "minecraft:jellie").put("textures/entity/cat/all_black.png", "minecraft:all_black").build());
    }
}
