// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import com.mojang.logging.LogUtils;
import ca.spottedleaf.dataconverter.types.Types;
import ca.spottedleaf.dataconverter.types.ObjectType;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.minecraft.converters.helpers.HelperItemNameV102;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import org.slf4j.Logger;

public final class V102
{
    private static final Logger LOGGER;
    private static final int VERSION = 102;
    
    public static void register() {
        MCTypeRegistry.ITEM_NAME.addConverter(new DataConverter<Object, Object>(102) {
            @Override
            public Object convert(final Object data, final long sourceVersion, final long toVersion) {
                if (!(data instanceof Number)) {
                    return null;
                }
                final int id = ((Number)data).intValue();
                final String remap = HelperItemNameV102.getNameFromId(id);
                if (remap == null) {
                    V102.LOGGER.warn("Unknown legacy integer id (V102) " + id);
                }
                return (remap == null) ? HelperItemNameV102.getNameFromId(0) : remap;
            }
        });
        MCTypeRegistry.ITEM_STACK.addStructureConverter(new DataConverter<MapType, MapType>(102) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                if (!data.hasKey("id", ObjectType.NUMBER)) {
                    return null;
                }
                final int id = data.getInt("id");
                String remap = HelperItemNameV102.getNameFromId(id);
                if (remap == null) {
                    V102.LOGGER.warn("Unknown legacy integer id (V102) " + id);
                    remap = HelperItemNameV102.getNameFromId(0);
                }
                data.setString("id", remap);
                return null;
            }
        });
        MCTypeRegistry.ITEM_STACK.addConverterForId("minecraft:potion", new DataConverter<MapType, MapType>(102) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final short damage = data.getShort("Damage");
                if (damage != 0) {
                    data.setShort("Damage", (short)0);
                }
                MapType tag = data.getMap("tag");
                if (tag == null) {
                    tag = Types.NBT.createEmptyMap();
                    data.setMap("tag", tag);
                }
                if (!tag.hasKey("Potion", ObjectType.STRING)) {
                    final String converted = HelperItemNameV102.getPotionNameFromId(damage);
                    tag.setString("Potion", (converted == null) ? "minecraft:water" : converted);
                    if ((damage & 0x4000) == 0x4000) {
                        data.setString("id", "minecraft:splash_potion");
                    }
                }
                return null;
            }
        });
    }
    
    private V102() {
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
