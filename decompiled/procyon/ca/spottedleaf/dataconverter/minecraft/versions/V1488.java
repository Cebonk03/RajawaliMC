// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.datatypes.DataWalker;
import ca.spottedleaf.dataconverter.converters.datatypes.DataType;
import ca.spottedleaf.dataconverter.minecraft.walkers.generic.DataWalkerTypePaths;
import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.ObjectType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.minecraft.converters.itemname.ConverterAbstractItemRename;
import ca.spottedleaf.dataconverter.minecraft.converters.blockname.ConverterAbstractBlockRename;
import java.util.Map;
import java.util.HashMap;
import com.google.common.collect.ImmutableMap;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V1488
{
    private static final int VERSION = 1488;
    
    private static boolean isIglooPiece(final MapType piece) {
        return "Iglu".equals(piece.getString("id"));
    }
    
    public static void register() {
        ConverterAbstractBlockRename.register(1488, new HashMap<Object, String>((Map<? extends K, ? extends String>)ImmutableMap.of("minecraft:kelp_top", "minecraft:kelp", "minecraft:kelp", "minecraft:kelp_plant"))::get);
        ConverterAbstractItemRename.register(1488, new HashMap<Object, String>((Map<? extends K, ? extends String>)ImmutableMap.of("minecraft:kelp_top", "minecraft:kelp"))::get);
        MCTypeRegistry.TILE_ENTITY.addConverterForId("minecraft:command_block", new DataConverter<MapType, MapType>(1488) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                return V1458.updateCustomName(data);
            }
        });
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:commandblock_minecart", new DataConverter<MapType, MapType>(1488) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                return V1458.updateCustomName(data);
            }
        });
        MCTypeRegistry.STRUCTURE_FEATURE.addStructureConverter(new DataConverter<MapType, MapType>(1488) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final ListType children = data.getList("Children", ObjectType.MAP);
                boolean isIgloo;
                if (children != null) {
                    isIgloo = true;
                    for (int i = 0, len = children.size(); i < len; ++i) {
                        if (!V1488.isIglooPiece(children.getMap(i))) {
                            isIgloo = false;
                            break;
                        }
                    }
                }
                else {
                    isIgloo = false;
                }
                if (isIgloo) {
                    data.remove("Children");
                    data.setString("id", "Igloo");
                    return null;
                }
                if (children != null) {
                    int i = 0;
                    while (i < children.size()) {
                        final MapType child = children.getMap(i);
                        if (V1488.isIglooPiece(child)) {
                            children.remove(i);
                        }
                        else {
                            ++i;
                        }
                    }
                }
                return null;
            }
        });
        MCTypeRegistry.TILE_ENTITY.addWalker(1488, "minecraft:command_block", new DataWalkerTypePaths<Object, Object>(MCTypeRegistry.DATACONVERTER_CUSTOM_TYPE_COMMAND, new String[] { "Command" }));
        MCTypeRegistry.TILE_ENTITY.addWalker(1488, "minecraft:command_block", new DataWalkerTypePaths<Object, Object>(MCTypeRegistry.TEXT_COMPONENT, new String[] { "CustomName", "LastOutput" }));
    }
    
    private V1488() {
    }
}
