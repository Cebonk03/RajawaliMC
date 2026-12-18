// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.datatypes.DataWalker;
import ca.spottedleaf.dataconverter.minecraft.walkers.itemstack.DataWalkerItemLists;
import java.util.Collection;
import java.util.HashSet;
import java.util.Arrays;
import ca.spottedleaf.dataconverter.minecraft.converters.helpers.RenameHelper;
import java.util.Set;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V4300
{
    private static final int VERSION = 4300;
    
    public static void register() {
        MCTypeRegistry.ENTITY.addStructureConverter(new DataConverter<MapType, MapType>(4300) {
            private static final Set<String> SADDLE_ITEM_ENTITIES;
            private static final Set<String> SADDLE_FLAG_ENTITIES;
            
            private static void setGuaranteedSaddleDropChance(final MapType data) {
                data.getOrCreateMap("drop_chances").setFloat("saddle", 2.0f);
            }
            
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final String id = data.getString("id");
                if (V4300$1.SADDLE_ITEM_ENTITIES.contains(id)) {
                    if (!RenameHelper.renameSingle(data, "SaddleItem", "saddle")) {
                        return null;
                    }
                    setGuaranteedSaddleDropChance(data);
                    return null;
                }
                else {
                    if (!V4300$1.SADDLE_FLAG_ENTITIES.contains(id)) {
                        return null;
                    }
                    final boolean saddle = data.getBoolean("Saddle");
                    data.remove("Saddle");
                    if (!saddle) {
                        return null;
                    }
                    final MapType saddleItem = data.getTypeUtil().createEmptyMap();
                    data.setMap("saddle", saddleItem);
                    saddleItem.setString("id", "minecraft:saddle");
                    saddleItem.setInt("count", 1);
                    setGuaranteedSaddleDropChance(data);
                    return null;
                }
            }
            
            static {
                SADDLE_ITEM_ENTITIES = new HashSet<String>(Arrays.asList("minecraft:horse", "minecraft:skeleton_horse", "minecraft:zombie_horse", "minecraft:donkey", "minecraft:mule", "minecraft:camel", "minecraft:llama", "minecraft:trader_llama"));
                SADDLE_FLAG_ENTITIES = new HashSet<String>(Arrays.asList("minecraft:pig", "minecraft:strider"));
            }
        });
        MCTypeRegistry.ENTITY.addWalker(4300, "minecraft:llama", new DataWalkerItemLists(new String[] { "Items" }));
        MCTypeRegistry.ENTITY.addWalker(4300, "minecraft:trader_llama", new DataWalkerItemLists(new String[] { "Items" }));
        MCTypeRegistry.ENTITY.addWalker(4300, "minecraft:donkey", new DataWalkerItemLists(new String[] { "Items" }));
        MCTypeRegistry.ENTITY.addWalker(4300, "minecraft:mule", new DataWalkerItemLists(new String[] { "Items" }));
        MCTypeRegistry.ENTITY.addWalker(4300, "minecraft:horse", DataWalker.noOp());
        MCTypeRegistry.ENTITY.addWalker(4300, "minecraft:skeleton_horse", DataWalker.noOp());
        MCTypeRegistry.ENTITY.addWalker(4300, "minecraft:zombie_horse", DataWalker.noOp());
    }
    
    private V4300() {
    }
}
