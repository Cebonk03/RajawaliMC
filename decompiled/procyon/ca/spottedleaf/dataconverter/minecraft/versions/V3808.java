// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.walkers.itemstack.DataWalkerItemLists;
import ca.spottedleaf.dataconverter.converters.datatypes.DataWalker;
import ca.spottedleaf.dataconverter.minecraft.walkers.itemstack.DataWalkerItems;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.ObjectType;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;

public final class V3808
{
    private static final int VERSION = 3808;
    
    public static void register() {
        class BodyArmorConverter extends DataConverter<MapType, MapType>
        {
            private final String path = true;
            private final boolean clearArmor;
            
            public BodyArmorConverter(final int toVersion, final String path, final boolean clearArmor) {
                this(toVersion, 0, path, clearArmor);
            }
            
            public BodyArmorConverter(final int toVersion, final int versionStep, final String path, final boolean clearArmor) {
                super(toVersion, versionStep);
                this.clearArmor = clearArmor;
            }
            
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final MapType prev = data.getMap(this.path);
                if (prev == null) {
                    return null;
                }
                data.remove(this.path);
                data.setMap("body_armor_item", prev);
                data.setFloat("body_armor_drop_chance", 2.0f);
                if (this.clearArmor) {
                    final ListType armor = data.getList("ArmorItems", ObjectType.MAP);
                    if (armor != null && armor.size() > 2) {
                        armor.setMap(2, data.getTypeUtil().createEmptyMap());
                    }
                    final ListType chances = data.getList("ArmorDropChances", ObjectType.FLOAT);
                    if (chances != null && chances.size() > 2) {
                        chances.setFloat(2, 0.085f);
                    }
                }
                return null;
            }
        }
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:horse", new BodyArmorConverter(3808, "ArmorItem"));
        MCTypeRegistry.ENTITY.addWalker(3808, "minecraft:horse", new DataWalkerItems(new String[] { "SaddleItem" }));
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:llama", new BodyArmorConverter(3808, 1, false));
        MCTypeRegistry.ENTITY.addWalker(3808, 1, "minecraft:llama", new DataWalkerItemLists(new String[] { "Items" }));
        MCTypeRegistry.ENTITY.addWalker(3808, 1, "minecraft:llama", new DataWalkerItems(new String[] { "SaddleItem" }));
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:trader_llama", new BodyArmorConverter(3808, 2, false));
        MCTypeRegistry.ENTITY.addWalker(3808, 2, "minecraft:trader_llama", new DataWalkerItemLists(new String[] { "Items" }));
        MCTypeRegistry.ENTITY.addWalker(3808, 2, "minecraft:trader_llama", new DataWalkerItems(new String[] { "SaddleItem" }));
    }
    
    private V3808() {
    }
}
