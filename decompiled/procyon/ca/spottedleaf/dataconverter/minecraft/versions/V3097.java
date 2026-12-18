// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.datatypes.MCDataType;
import ca.spottedleaf.dataconverter.minecraft.datatypes.IDDataType;
import java.util.function.Predicate;
import ca.spottedleaf.dataconverter.minecraft.converters.poi.ConverterPoiDelete;
import ca.spottedleaf.dataconverter.minecraft.converters.advancements.ConverterCriteriaRename;
import java.util.function.Function;
import ca.spottedleaf.dataconverter.minecraft.converters.entity.ConverterEntityVariantRename;
import java.util.Objects;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.HashMap;
import java.util.Map;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;

public final class V3097
{
    private static final int VERSION = 3097;
    
    public static void register() {
        final DataConverter<MapType, MapType> removeFilteredBookText = new DataConverter<MapType, MapType>(3097) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final MapType tag = data.getMap("tag");
                if (tag == null) {
                    return null;
                }
                tag.remove("filtered_title");
                tag.remove("filtered_pages");
                return null;
            }
        };
        MCTypeRegistry.ITEM_STACK.addConverterForId("minecraft:writable_book", removeFilteredBookText);
        MCTypeRegistry.ITEM_STACK.addConverterForId("minecraft:written_book", removeFilteredBookText);
        MCTypeRegistry.TILE_ENTITY.addConverterForId("minecraft:sign", new DataConverter<MapType, MapType>(3097) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                data.remove("FilteredText1");
                data.remove("FilteredText2");
                data.remove("FilteredText3");
                data.remove("FilteredText4");
                return null;
            }
        });
        final Map<String, String> britishRenamer = new HashMap<String, String>((Map<? extends String, ? extends String>)Map.of("minecraft:british", "minecraft:british_shorthair"));
        final Set<String> poiRemove = new HashSet<String>(Set.of("minecraft:unemployed", "minecraft:nitwit"));
        final IDDataType entity = MCTypeRegistry.ENTITY;
        final String id = "minecraft:cat";
        final int toVersion = 3097;
        final Map<String, String> obj = britishRenamer;
        Objects.requireNonNull((HashMap)obj);
        entity.addConverterForId(id, new ConverterEntityVariantRename(toVersion, (Function<String, String>)obj::get));
        final MCDataType advancements = MCTypeRegistry.ADVANCEMENTS;
        final int toVersion2 = 3097;
        final String path = "minecraft:husbandry/complete_catalogue";
        final Map<String, String> obj2 = britishRenamer;
        Objects.requireNonNull((HashMap)obj2);
        advancements.addStructureConverter(new ConverterCriteriaRename(toVersion2, path, (Function<String, String>)obj2::get));
        final MCDataType poi_CHUNK = MCTypeRegistry.POI_CHUNK;
        final int toVersion3 = 3097;
        final Set<String> obj3 = poiRemove;
        Objects.requireNonNull((HashSet)obj3);
        poi_CHUNK.addStructureConverter(new ConverterPoiDelete(toVersion3, (Predicate<String>)obj3::contains));
    }
    
    private V3097() {
    }
}
