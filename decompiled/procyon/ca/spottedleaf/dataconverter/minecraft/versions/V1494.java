// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.ObjectType;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;

public final class V1494
{
    private static final int VERSION = 1494;
    private static final Int2ObjectOpenHashMap<String> ENCH_ID_TO_NAME;
    
    public static void register() {
        MCTypeRegistry.ITEM_STACK.addStructureConverter(new DataConverter<MapType, MapType>(1494) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final MapType tag = data.getMap("tag");
                if (tag == null) {
                    return null;
                }
                final ListType enchants = tag.getList("ench", ObjectType.MAP);
                if (enchants != null) {
                    tag.remove("ench");
                    tag.setList("Enchantments", enchants);
                    for (int i = 0, len = enchants.size(); i < len; ++i) {
                        final MapType enchant = enchants.getMap(i);
                        enchant.setString("id", V1494.ENCH_ID_TO_NAME.getOrDefault(enchant.getInt("id"), "null"));
                    }
                }
                final ListType storedEnchants = tag.getList("StoredEnchantments", ObjectType.MAP);
                if (storedEnchants != null) {
                    for (int j = 0, len2 = storedEnchants.size(); j < len2; ++j) {
                        final MapType enchant2 = storedEnchants.getMap(j);
                        enchant2.setString("id", V1494.ENCH_ID_TO_NAME.getOrDefault(enchant2.getInt("id"), "null"));
                    }
                }
                return null;
            }
        });
    }
    
    private V1494() {
    }
    
    static {
        (ENCH_ID_TO_NAME = new Int2ObjectOpenHashMap<String>()).put(0, "minecraft:protection");
        V1494.ENCH_ID_TO_NAME.put(1, "minecraft:fire_protection");
        V1494.ENCH_ID_TO_NAME.put(2, "minecraft:feather_falling");
        V1494.ENCH_ID_TO_NAME.put(3, "minecraft:blast_protection");
        V1494.ENCH_ID_TO_NAME.put(4, "minecraft:projectile_protection");
        V1494.ENCH_ID_TO_NAME.put(5, "minecraft:respiration");
        V1494.ENCH_ID_TO_NAME.put(6, "minecraft:aqua_affinity");
        V1494.ENCH_ID_TO_NAME.put(7, "minecraft:thorns");
        V1494.ENCH_ID_TO_NAME.put(8, "minecraft:depth_strider");
        V1494.ENCH_ID_TO_NAME.put(9, "minecraft:frost_walker");
        V1494.ENCH_ID_TO_NAME.put(10, "minecraft:binding_curse");
        V1494.ENCH_ID_TO_NAME.put(16, "minecraft:sharpness");
        V1494.ENCH_ID_TO_NAME.put(17, "minecraft:smite");
        V1494.ENCH_ID_TO_NAME.put(18, "minecraft:bane_of_arthropods");
        V1494.ENCH_ID_TO_NAME.put(19, "minecraft:knockback");
        V1494.ENCH_ID_TO_NAME.put(20, "minecraft:fire_aspect");
        V1494.ENCH_ID_TO_NAME.put(21, "minecraft:looting");
        V1494.ENCH_ID_TO_NAME.put(22, "minecraft:sweeping");
        V1494.ENCH_ID_TO_NAME.put(32, "minecraft:efficiency");
        V1494.ENCH_ID_TO_NAME.put(33, "minecraft:silk_touch");
        V1494.ENCH_ID_TO_NAME.put(34, "minecraft:unbreaking");
        V1494.ENCH_ID_TO_NAME.put(35, "minecraft:fortune");
        V1494.ENCH_ID_TO_NAME.put(48, "minecraft:power");
        V1494.ENCH_ID_TO_NAME.put(49, "minecraft:punch");
        V1494.ENCH_ID_TO_NAME.put(50, "minecraft:flame");
        V1494.ENCH_ID_TO_NAME.put(51, "minecraft:infinity");
        V1494.ENCH_ID_TO_NAME.put(61, "minecraft:luck_of_the_sea");
        V1494.ENCH_ID_TO_NAME.put(62, "minecraft:lure");
        V1494.ENCH_ID_TO_NAME.put(65, "minecraft:loyalty");
        V1494.ENCH_ID_TO_NAME.put(66, "minecraft:impaling");
        V1494.ENCH_ID_TO_NAME.put(67, "minecraft:riptide");
        V1494.ENCH_ID_TO_NAME.put(68, "minecraft:channeling");
        V1494.ENCH_ID_TO_NAME.put(70, "minecraft:mending");
        V1494.ENCH_ID_TO_NAME.put(71, "minecraft:vanishing_curse");
    }
}
