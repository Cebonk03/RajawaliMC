// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.datatypes.DataType;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCDataType;
import ca.spottedleaf.dataconverter.minecraft.walkers.generic.WalkerUtils;
import java.util.Map;
import ca.spottedleaf.dataconverter.types.ListType;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V4312
{
    private static final int VERSION = 4312;
    
    public static void register() {
        MCTypeRegistry.PLAYER.addStructureConverter(new DataConverter<MapType, MapType>(4312) {
            private static final Int2ObjectOpenHashMap<String> SLOT_MOVE_MAPPING;
            
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final ListType inventory = data.getListUnchecked("Inventory");
                if (inventory == null) {
                    return null;
                }
                final MapType equipment = data.getTypeUtil().createEmptyMap();
                for (int i = 0; i < inventory.size(); ++i) {
                    final MapType item = inventory.getMap(i, null);
                    if (item != null) {
                        final int slot = item.getInt("Slot", Integer.MIN_VALUE);
                        final String equipmentKey = V4312$1.SLOT_MOVE_MAPPING.get(slot);
                        if (equipmentKey != null) {
                            inventory.remove(i--);
                            item.remove("Slot");
                            equipment.setMap(equipmentKey, item);
                        }
                    }
                }
                data.setMap("equipment", equipment);
                return null;
            }
            
            static {
                SLOT_MOVE_MAPPING = new Int2ObjectOpenHashMap<String>((Map<? extends Integer, ? extends String>)Map.of(100, "feet", 101, "legs", 102, "chest", 103, "head", -106, "offhand"));
            }
        });
        MCTypeRegistry.PLAYER.addStructureWalker(4312, (data, fromVersion, toVersion) -> {
            WalkerUtils.convert(MCTypeRegistry.ENTITY, data.getMap("RootVehicle"), "Entity", fromVersion, toVersion);
            WalkerUtils.convertList(MCTypeRegistry.ENTITY, data, "ender_pearls", fromVersion, toVersion);
            WalkerUtils.convertList(MCTypeRegistry.ITEM_STACK, data, "Inventory", fromVersion, toVersion);
            WalkerUtils.convertList(MCTypeRegistry.ITEM_STACK, data, "EnderItems", fromVersion, toVersion);
            WalkerUtils.convert(MCTypeRegistry.ENTITY, data, "ShoulderEntityLeft", fromVersion, toVersion);
            WalkerUtils.convert(MCTypeRegistry.ENTITY, data, "ShoulderEntityRight", fromVersion, toVersion);
            final MapType recipeBook = data.getMap("recipeBook");
            if (recipeBook != null) {
                WalkerUtils.convertList(MCTypeRegistry.RECIPE, recipeBook, "recipes", fromVersion, toVersion);
                WalkerUtils.convertList(MCTypeRegistry.RECIPE, recipeBook, "toBeDisplayed", fromVersion, toVersion);
            }
            WalkerUtils.convert(MCTypeRegistry.TEXT_COMPONENT, data, "CustomName", fromVersion, toVersion);
            return MCTypeRegistry.ENTITY_EQUIPMENT.convert(data, fromVersion, toVersion);
        });
    }
    
    private V4312() {
    }
}
